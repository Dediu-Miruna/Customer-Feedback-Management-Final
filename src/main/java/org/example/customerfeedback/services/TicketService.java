package org.example.customerfeedback.services;

import org.example.customerfeedback.domain.*;
import org.example.customerfeedback.domain.factories.TicketFactory;
import org.example.customerfeedback.dto.*;
import org.example.customerfeedback.enums.Prioritate;
import org.example.customerfeedback.enums.TicketStatus;
import org.example.customerfeedback.repository.*;
import org.example.customerfeedback.services.workflow.WorkflowService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class TicketService {

    private final TicketRepository ticketRepository;
    private final FeedbackRepository feedbackRepository;
    private final AgentRepository agentRepository;
    private final ComentariuRepository comentariuRepository;
    private final WorkflowService workflowService;
    private final EntityMapper mapper;

    public TicketService(TicketRepository ticketRepository,
                         FeedbackRepository feedbackRepository,
                         AgentRepository agentRepository,
                         ComentariuRepository comentariuRepository,
                         WorkflowService workflowService,
                         EntityMapper mapper) {
        this.ticketRepository = ticketRepository;
        this.feedbackRepository = feedbackRepository;
        this.agentRepository = agentRepository;
        this.comentariuRepository = comentariuRepository;
        this.workflowService = workflowService;
        this.mapper = mapper;
    }

    // ==================== CREATE ====================

    public TicketDTO creeazaTicket(Long feedbackId, Prioritate prioritate) {
        Feedback feedback = feedbackRepository.findById(feedbackId)
                .orElseThrow(() -> new RuntimeException("Feedback-ul nu a fost găsit: " + feedbackId));

        Ticket ticket = TicketFactory.createTicket(feedback, prioritate);
        Ticket saved = ticketRepository.save(ticket);
        
        return mapper.toDTO(saved);
    }

    public TicketDTO creeazaTicketAutomat(Long feedbackId) {
        Feedback feedback = feedbackRepository.findById(feedbackId)
                .orElseThrow(() -> new RuntimeException("Feedback-ul nu a fost găsit: " + feedbackId));

        Ticket ticket = TicketFactory.createTicketFromFeedback(feedback);
        Ticket saved = ticketRepository.save(ticket);
        
        return mapper.toDTO(saved);
    }

    // ==================== READ ====================

    @Transactional(readOnly = true)
    public TicketDTO getTicket(Long id) {
        return ticketRepository.findById(id)
                .map(mapper::toDTO)
                .orElseThrow(() -> new RuntimeException("Tichetul nu există: " + id));
    }

    @Transactional(readOnly = true)
    public List<TicketDTO> getToateTicketele() {
        return ticketRepository.findAll().stream()
                .map(mapper::toDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<TicketDTO> getTicketeByStatus(TicketStatus status) {
        return ticketRepository.findByStatus(status).stream()
                .map(mapper::toDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<TicketDTO> getTicketeByAgent(Long agentId) {
        return ticketRepository.findByAtribuitLuiAgentId(agentId).stream()
                .map(mapper::toDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<TicketDTO> getTicketeActive() {
        List<TicketStatus> activeStatuses = Arrays.asList(
                TicketStatus.NOU, TicketStatus.TRIAT, TicketStatus.IN_LUCRU,
                TicketStatus.IN_ASTEPTARE_CLIENT, TicketStatus.ESCALADAT, TicketStatus.REDESCHIS
        );
        return ticketRepository.findByStatusIn(activeStatuses).stream()
                .map(mapper::toDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<TicketDTO> getTicketeNeatribuite() {
        return ticketRepository.findUnassignedByStatus(TicketStatus.NOU).stream()
                .map(mapper::toDTOSimple)
                .collect(Collectors.toList());
    }

    // ==================== WORKFLOW ====================

    public TicketDTO triazaTicket(Long ticketId, String triatDe) {
        Ticket ticket = getTicketEntity(ticketId);
        workflowService.triazaTicket(ticket, triatDe);
        return mapper.toDTO(ticket);
    }

    public TicketDTO atribuieAgent(Long ticketId, Long agentId, String atribuitDe) {
        Ticket ticket = getTicketEntity(ticketId);
        Agent agent = agentRepository.findById(agentId)
                .orElseThrow(() -> new RuntimeException("Agentul nu există: " + agentId));
        
        workflowService.atribuieTicket(ticket, agent, atribuitDe);
        return mapper.toDTO(ticket);
    }

    public TicketDTO puneInAsteptare(Long ticketId, String pusInAsteptareDe) {
        Ticket ticket = getTicketEntity(ticketId);
        workflowService.puneInAsteptare(ticket, pusInAsteptareDe);
        return mapper.toDTO(ticket);
    }

    public TicketDTO escaladeazaTicket(Long ticketId, String motiv, String escaladatDe) {
        Ticket ticket = getTicketEntity(ticketId);
        workflowService.escaladeazaTicket(ticket, motiv, escaladatDe);
        return mapper.toDTO(ticket);
    }

    public TicketDTO marcheazaRezolvat(Long ticketId, String rezolvatDe) {
        Ticket ticket = getTicketEntity(ticketId);
        workflowService.marcheazaRezolvat(ticket, rezolvatDe);
        return mapper.toDTO(ticket);
    }

    public TicketDTO inchideTicket(Long ticketId, String inchisDe) {
        Ticket ticket = getTicketEntity(ticketId);
        workflowService.inchideTicket(ticket, inchisDe);
        return mapper.toDTO(ticket);
    }

    public TicketDTO redeschideTicket(Long ticketId, String motiv, String redeschisDe) {
        Ticket ticket = getTicketEntity(ticketId);
        workflowService.redeschideTicket(ticket, motiv, redeschisDe);
        return mapper.toDTO(ticket);
    }

    // ==================== DELETE ====================

    public void stergeTicket(Long id) {
        if (!ticketRepository.existsById(id)) {
            throw new RuntimeException("Tichetul nu există: " + id);
        }
        ticketRepository.deleteById(id);
    }

    // ==================== COMENTARII ====================

    public ComentariuDTO adaugaComentariu(Long ticketId, String autor, String text, boolean isInternal) {
        Ticket ticket = getTicketEntity(ticketId);
        
        Comentariu comentariu = TicketFactory.createComentariu(autor, text, isInternal);
        ticket.adaugaComentariu(comentariu);
        
        ticketRepository.save(ticket);
        
        return mapper.toDTO(comentariu);
    }

    public void stergeComentariu(Long ticketId, Long comentariuId) {
        Ticket ticket = getTicketEntity(ticketId);
        
        Comentariu comentariu = comentariuRepository.findById(comentariuId)
                .orElseThrow(() -> new RuntimeException("Comentariul nu există: " + comentariuId));
        
        ticket.stergeComentariu(comentariu);
        ticketRepository.save(ticket);
    }

    // ==================== HELPER ====================

    private Ticket getTicketEntity(Long id) {
        return ticketRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Tichetul nu există: " + id));
    }
}
