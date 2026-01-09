package org.example.customerfeedback.services.workflow;

import org.example.customerfeedback.domain.*;
import org.example.customerfeedback.domain.factories.TicketFactory;
import org.example.customerfeedback.enums.*;
import org.example.customerfeedback.repository.TicketRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class WorkflowServiceTest {

    private WorkflowService workflowService;

    @Mock
    private TicketRepository ticketRepository;

    private Ticket ticket;
    private Client client;
    private Categorie categorie;
    private Feedback feedback;
    private Agent agent;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        workflowService = new WorkflowServiceImpl(ticketRepository);

        // Setup test data
        client = new Client("Test Client", "test@email.com", false);
        client.setClientId(1L);

        categorie = new Categorie("Test Categorie", Prioritate.MEDIE);
        categorie.setCategorieId(1L);

        feedback = new Feedback("Test Titlu", "Test descriere lunga pentru validare", FeedbackType.BUG);
        feedback.setFeedbackId(1L);
        feedback.setClient(client);
        feedback.setCategorie(categorie);

        ticket = TicketFactory.createTicket(feedback, Prioritate.MEDIE);
        ticket.setTicketId(1L);

        agent = new Agent("Test Agent", "agent@test.com", true);
        agent.setAgentId(1L);
        agent.setMaxTickets(10);

        when(ticketRepository.save(any(Ticket.class))).thenAnswer(i -> i.getArgument(0));
    }

    @Test
    void testTriazaTicket() {
        // Given
        assertThat(ticket.getStatus()).isEqualTo(TicketStatus.NOU);

        // When
        workflowService.triazaTicket(ticket, "admin");

        // Then
        assertThat(ticket.getStatus()).isEqualTo(TicketStatus.TRIAT);
        assertThat(ticket.getIstorice()).hasSize(1);
        verify(ticketRepository, times(1)).save(ticket);
    }

    @Test
    void testAtribuieTicket() {
        // Given
        ticket.setStatus(TicketStatus.TRIAT);

        // When
        workflowService.atribuieTicket(ticket, agent, "manager");

        // Then
        assertThat(ticket.getStatus()).isEqualTo(TicketStatus.IN_LUCRU);
        assertThat(ticket.getAtribuitLui()).isEqualTo(agent);
        verify(ticketRepository, times(1)).save(ticket);
    }

    @Test
    void testMarcheazaRezolvat() {
        // Given
        ticket.setStatus(TicketStatus.IN_LUCRU);

        // When
        workflowService.marcheazaRezolvat(ticket, "agent");

        // Then
        assertThat(ticket.getStatus()).isEqualTo(TicketStatus.REZOLVAT);
        assertThat(ticket.getResolvedAt()).isNotNull();
        verify(ticketRepository, times(1)).save(ticket);
    }

    @Test
    void testInchideTicket() {
        // Given
        ticket.setStatus(TicketStatus.REZOLVAT);

        // When
        workflowService.inchideTicket(ticket, "system");

        // Then
        assertThat(ticket.getStatus()).isEqualTo(TicketStatus.INCHIS);
        assertThat(ticket.getClosedAt()).isNotNull();
        verify(ticketRepository, times(1)).save(ticket);
    }

    @Test
    void testCannotTransitionFromClosedToActive() {
        // Given
        ticket.setStatus(TicketStatus.INCHIS);

        // Then
        assertThatThrownBy(() -> workflowService.marcheazaRezolvat(ticket, "agent"))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("Nu se poate tranziționa");

        verify(ticketRepository, never()).save(any());
    }

    @Test
    void testEscaladeazaTicket() {
        // Given
        ticket.setStatus(TicketStatus.IN_LUCRU);

        // When
        workflowService.escaladeazaTicket(ticket, "Problemă complexă", "agent");

        // Then
        assertThat(ticket.getStatus()).isEqualTo(TicketStatus.ESCALADAT);
        verify(ticketRepository, times(1)).save(ticket);
    }

    @Test
    void testRedeschideTicket() {
        // Given
        ticket.setStatus(TicketStatus.INCHIS);

        // When
        workflowService.redeschideTicket(ticket, "Problema nu e rezolvată", "client");

        // Then
        assertThat(ticket.getStatus()).isEqualTo(TicketStatus.REDESCHIS);
        verify(ticketRepository, times(1)).save(ticket);
    }

    @Test
    void testCanTransitionTo() {
        // NOU -> TRIAT = allowed
        ticket.setStatus(TicketStatus.NOU);
        assertThat(workflowService.canTransitionTo(ticket, TicketStatus.TRIAT)).isTrue();

        // NOU -> REZOLVAT = not allowed
        assertThat(workflowService.canTransitionTo(ticket, TicketStatus.REZOLVAT)).isFalse();

        // TRIAT -> IN_LUCRU = allowed
        ticket.setStatus(TicketStatus.TRIAT);
        assertThat(workflowService.canTransitionTo(ticket, TicketStatus.IN_LUCRU)).isTrue();

        // IN_LUCRU -> REZOLVAT = allowed
        ticket.setStatus(TicketStatus.IN_LUCRU);
        assertThat(workflowService.canTransitionTo(ticket, TicketStatus.REZOLVAT)).isTrue();

        // REZOLVAT -> INCHIS = allowed
        ticket.setStatus(TicketStatus.REZOLVAT);
        assertThat(workflowService.canTransitionTo(ticket, TicketStatus.INCHIS)).isTrue();

        // INCHIS -> NOU = not allowed
        ticket.setStatus(TicketStatus.INCHIS);
        assertThat(workflowService.canTransitionTo(ticket, TicketStatus.NOU)).isFalse();
    }
}
