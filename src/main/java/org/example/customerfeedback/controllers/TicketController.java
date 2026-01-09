package org.example.customerfeedback.controllers;

import org.example.customerfeedback.dto.ComentariuDTO;
import org.example.customerfeedback.dto.TicketDTO;
import org.example.customerfeedback.enums.Prioritate;
import org.example.customerfeedback.enums.TicketStatus;
import org.example.customerfeedback.services.TicketService;
import org.example.customerfeedback.services.audit.AuditService;
import org.example.customerfeedback.repository.TicketRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tickets")
public class TicketController {

    private final TicketService ticketService;
    private final AuditService auditService;
    private final TicketRepository ticketRepository;

    public TicketController(TicketService ticketService, 
                            AuditService auditService,
                            TicketRepository ticketRepository) {
        this.ticketService = ticketService;
        this.auditService = auditService;
        this.ticketRepository = ticketRepository;
    }

    // ==================== CREATE ====================

    @PostMapping("/feedback/{feedbackId}")
    public ResponseEntity<TicketDTO> creeazaTicket(
            @PathVariable Long feedbackId,
            @RequestParam(required = false) Prioritate prioritate) {
        TicketDTO created = ticketService.creeazaTicket(feedbackId, prioritate);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PostMapping("/feedback/{feedbackId}/auto")
    public ResponseEntity<TicketDTO> creeazaTicketAutomat(@PathVariable Long feedbackId) {
        TicketDTO created = ticketService.creeazaTicketAutomat(feedbackId);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    // ==================== READ ====================

    @GetMapping("/{id}")
    public ResponseEntity<TicketDTO> getTicket(@PathVariable Long id) {
        return ResponseEntity.ok(ticketService.getTicket(id));
    }

    @GetMapping
    public ResponseEntity<List<TicketDTO>> getToateTicketele() {
        return ResponseEntity.ok(ticketService.getToateTicketele());
    }

    @GetMapping("/status/{status}")
    public ResponseEntity<List<TicketDTO>> getTicketeByStatus(@PathVariable TicketStatus status) {
        return ResponseEntity.ok(ticketService.getTicketeByStatus(status));
    }

    @GetMapping("/agent/{agentId}")
    public ResponseEntity<List<TicketDTO>> getTicketeByAgent(@PathVariable Long agentId) {
        return ResponseEntity.ok(ticketService.getTicketeByAgent(agentId));
    }

    @GetMapping("/active")
    public ResponseEntity<List<TicketDTO>> getTicketeActive() {
        return ResponseEntity.ok(ticketService.getTicketeActive());
    }

    @GetMapping("/neatribuite")
    public ResponseEntity<List<TicketDTO>> getTicketeNeatribuite() {
        return ResponseEntity.ok(ticketService.getTicketeNeatribuite());
    }

    // ==================== WORKFLOW ====================

    @PutMapping("/{id}/triaza")
    public ResponseEntity<TicketDTO> triazaTicket(
            @PathVariable Long id,
            @RequestParam String triatDe) {
        return ResponseEntity.ok(ticketService.triazaTicket(id, triatDe));
    }

    @PutMapping("/{id}/atribuie/{agentId}")
    public ResponseEntity<TicketDTO> atribuieAgent(
            @PathVariable Long id,
            @PathVariable Long agentId,
            @RequestParam String atribuitDe) {
        return ResponseEntity.ok(ticketService.atribuieAgent(id, agentId, atribuitDe));
    }

    @PutMapping("/{id}/asteptare")
    public ResponseEntity<TicketDTO> puneInAsteptare(
            @PathVariable Long id,
            @RequestParam String pusInAsteptareDe) {
        return ResponseEntity.ok(ticketService.puneInAsteptare(id, pusInAsteptareDe));
    }

    @PutMapping("/{id}/escaleaza")
    public ResponseEntity<TicketDTO> escaladeazaTicket(
            @PathVariable Long id,
            @RequestParam String motiv,
            @RequestParam String escaladatDe) {
        return ResponseEntity.ok(ticketService.escaladeazaTicket(id, motiv, escaladatDe));
    }

    @PutMapping("/{id}/rezolvat")
    public ResponseEntity<TicketDTO> marcheazaRezolvat(
            @PathVariable Long id,
            @RequestParam String rezolvatDe) {
        return ResponseEntity.ok(ticketService.marcheazaRezolvat(id, rezolvatDe));
    }

    @PutMapping("/{id}/inchide")
    public ResponseEntity<TicketDTO> inchideTicket(
            @PathVariable Long id,
            @RequestParam String inchisDe) {
        return ResponseEntity.ok(ticketService.inchideTicket(id, inchisDe));
    }

    @PutMapping("/{id}/redeschide")
    public ResponseEntity<TicketDTO> redeschideTicket(
            @PathVariable Long id,
            @RequestParam String motiv,
            @RequestParam String redeschisDe) {
        return ResponseEntity.ok(ticketService.redeschideTicket(id, motiv, redeschisDe));
    }

    // ==================== DELETE ====================

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> stergeTicket(@PathVariable Long id) {
        ticketService.stergeTicket(id);
        return ResponseEntity.noContent().build();
    }

    // ==================== COMENTARII ====================

    @PostMapping("/{id}/comentarii")
    public ResponseEntity<ComentariuDTO> adaugaComentariu(
            @PathVariable Long id,
            @RequestParam String autor,
            @RequestParam String text,
            @RequestParam(defaultValue = "false") boolean isInternal) {
        ComentariuDTO created = ticketService.adaugaComentariu(id, autor, text, isInternal);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @DeleteMapping("/{ticketId}/comentarii/{comentariuId}")
    public ResponseEntity<Void> stergeComentariu(
            @PathVariable Long ticketId,
            @PathVariable Long comentariuId) {
        ticketService.stergeComentariu(ticketId, comentariuId);
        return ResponseEntity.noContent().build();
    }

    // ==================== AUDIT ====================

    @GetMapping("/{id}/audit")
    public ResponseEntity<String> getAuditReport(@PathVariable Long id) {
        return ticketRepository.findById(id)
                .map(ticket -> ResponseEntity.ok(auditService.generateAuditReport(ticket)))
                .orElse(ResponseEntity.notFound().build());
    }
}
