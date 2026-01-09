package org.example.customerfeedback;

import org.example.customerfeedback.domain.*;
import org.example.customerfeedback.enums.*;
import org.example.customerfeedback.repository.*;
import org.example.customerfeedback.services.workflow.WorkflowService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Transactional
class IntegrationTests {

    @Autowired
    private TicketRepository ticketRepository;

    @Autowired
    private FeedbackRepository feedbackRepository;

    @Autowired
    private ClientRepository clientRepository;

    @Autowired
    private CategorieRepository categorieRepository;

    @Autowired
    private AgentRepository agentRepository;

    @Autowired
    private WorkflowService workflowService;

    private Client client;
    private Categorie categorie;
    private Agent agent;

    @BeforeEach
    void setUp() {
        // Create test data
        client = new Client("Test Client", "test@integration.com", false);
        client = clientRepository.save(client);

        categorie = new Categorie("Test Categorie", Prioritate.MEDIE);
        categorie = categorieRepository.save(categorie);

        agent = new Agent("Test Agent", "agent@integration.com", true);
        agent.setDepartament("Test Dept");
        agent = agentRepository.save(agent);
    }

    @Test
    void testCreateFeedbackAndTicketWorkflow() {
        // 1. Create Feedback
        Feedback feedback = new Feedback("Test Bug", "Descrierea bug-ului este detaliata", FeedbackType.BUG);
        feedback.setClient(client);
        feedback.setCategorie(categorie);
        feedback = feedbackRepository.save(feedback);

        assertThat(feedback.getFeedbackId()).isNotNull();

        // 2. Create Ticket from Feedback
        Ticket ticket = new Ticket(TicketStatus.NOU, Prioritate.MEDIE, feedback);
        ticket = ticketRepository.save(ticket);

        assertThat(ticket.getTicketId()).isNotNull();
        assertThat(ticket.getStatus()).isEqualTo(TicketStatus.NOU);

        // 3. Triaza ticket
        workflowService.triazaTicket(ticket, "admin");
        assertThat(ticket.getStatus()).isEqualTo(TicketStatus.TRIAT);

        // 4. Atribuie agent
        workflowService.atribuieTicket(ticket, agent, "manager");
        assertThat(ticket.getStatus()).isEqualTo(TicketStatus.IN_LUCRU);
        assertThat(ticket.getAtribuitLui()).isEqualTo(agent);

        // 5. Rezolva ticket
        workflowService.marcheazaRezolvat(ticket, agent.getNume());
        assertThat(ticket.getStatus()).isEqualTo(TicketStatus.REZOLVAT);
        assertThat(ticket.getResolvedAt()).isNotNull();

        // 6. Inchide ticket
        workflowService.inchideTicket(ticket, "system");
        assertThat(ticket.getStatus()).isEqualTo(TicketStatus.INCHIS);
        assertThat(ticket.getClosedAt()).isNotNull();

        // 7. Verify status history
        assertThat(ticket.getIstorice()).hasSize(4);
    }

    @Test
    void testTicketCalculations() {
        // Create Feedback
        Feedback feedback = new Feedback("Test Calculation", "Testam calculele ticket-ului", FeedbackType.INTREBARE);
        feedback.setClient(client);
        feedback.setCategorie(categorie);
        feedback = feedbackRepository.save(feedback);

        // Create Ticket with CRITICA priority (4h SLA)
        Ticket ticket = new Ticket(TicketStatus.NOU, Prioritate.CRITICA, feedback);
        ticket = ticketRepository.save(ticket);

        // Verify calculations
        assertThat(ticket.getElapsedHours()).isGreaterThanOrEqualTo(0);
        assertThat(ticket.isActive()).isTrue();
        assertThat(ticket.getSlaProgressPercentage()).isGreaterThanOrEqualTo(0);
    }

    @Test
    void testAgentCapacity() {
        // Set agent capacity
        agent.setMaxTickets(2);
        agent = agentRepository.save(agent);

        // Create first ticket
        Feedback feedback1 = new Feedback("Test 1", "Primul feedback pentru testare", FeedbackType.BUG);
        feedback1.setClient(client);
        feedback1.setCategorie(categorie);
        feedback1 = feedbackRepository.save(feedback1);

        Ticket ticket1 = new Ticket(TicketStatus.TRIAT, Prioritate.MEDIE, feedback1);
        ticket1 = ticketRepository.save(ticket1);
        workflowService.atribuieTicket(ticket1, agent, "admin");

        // Create second ticket
        Feedback feedback2 = new Feedback("Test 2", "Al doilea feedback pentru testare", FeedbackType.BUG);
        feedback2.setClient(client);
        feedback2.setCategorie(categorie);
        feedback2 = feedbackRepository.save(feedback2);

        Ticket ticket2 = new Ticket(TicketStatus.TRIAT, Prioritate.MEDIE, feedback2);
        ticket2 = ticketRepository.save(ticket2);
        workflowService.atribuieTicket(ticket2, agent, "admin");

        // Verify agent has 2 active tickets using repository query
        // (more reliable than in-memory collection which may not be synced)
        List<TicketStatus> activeStatuses = List.of(
            TicketStatus.NOU, TicketStatus.TRIAT, TicketStatus.IN_LUCRU,
            TicketStatus.IN_ASTEPTARE_CLIENT, TicketStatus.ESCALADAT, TicketStatus.REDESCHIS
        );
        long activeTickets = ticketRepository.countActiveByAgent(agent.getAgentId(), activeStatuses);
        assertThat(activeTickets).isEqualTo(2);
        
        // Verify tickets are correctly assigned
        assertThat(ticket1.getAtribuitLui()).isEqualTo(agent);
        assertThat(ticket2.getAtribuitLui()).isEqualTo(agent);
        assertThat(ticket1.getStatus()).isEqualTo(TicketStatus.IN_LUCRU);
        assertThat(ticket2.getStatus()).isEqualTo(TicketStatus.IN_LUCRU);
    }
}
