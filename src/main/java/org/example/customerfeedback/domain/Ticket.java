package org.example.customerfeedback.domain;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import org.example.customerfeedback.enums.Prioritate;
import org.example.customerfeedback.enums.TicketStatus;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Entitatea centrală - reprezintă un ticket de suport.
 * 
 * Date stocate: status, prioritate, date creare/actualizare
 * 
 * Funcții cheie:
 * - getElapsedHours() - ore trecute de la creare
 * - isOverdue() - verifică dacă a depășit SLA
 * - changeStatus() - schimbă statusul și înregistrează istoricul
 * 
 * Relații:
 * - Aparține unui Feedback și poate fi atribuit unui Agent
 * - Are comentarii și istoric de statusuri
 */
@Entity
@Table(name = "tickets")
public class Ticket {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long ticketId;

    @NotNull(message = "Statusul este obligatoriu")
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private TicketStatus status;

    @NotNull(message = "Prioritatea este obligatorie")
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Prioritate prioritate;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @Column(name = "resolved_at")
    private LocalDateTime resolvedAt;

    @Column(name = "closed_at")
    private LocalDateTime closedAt;

    @Size(max = 1000, message = "Notele nu pot depăși 1000 caractere")
    @Column(length = 1000)
    private String note;

    // Relații
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "agent_id")
    private Agent atribuitLui;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "feedback_id", nullable = false)
    @NotNull(message = "Feedback-ul este obligatoriu")
    private Feedback feedback;

    @OneToMany(
            mappedBy = "ticket",
            cascade = CascadeType.ALL,
            orphanRemoval = true,
            fetch = FetchType.LAZY
    )
    private List<Comentariu> comentarii = new ArrayList<>();

    @OneToMany(
            mappedBy = "ticket",
            cascade = CascadeType.ALL,
            orphanRemoval = true,
            fetch = FetchType.LAZY
    )
    private List<StatusIstoric> istorice = new ArrayList<>();

    // Constructori
    public Ticket() {
        this.createdAt = LocalDateTime.now();
        this.status = TicketStatus.NOU;
        this.prioritate = Prioritate.MEDIE;
    }

    public Ticket(TicketStatus status, Prioritate prioritate) {
        this();
        this.status = status;
        this.prioritate = prioritate;
    }

    public Ticket(TicketStatus status, Prioritate prioritate, Feedback feedback) {
        this(status, prioritate);
        this.feedback = feedback;
    }

    // Business Methods

    /**
     * Calculează orele trecute de la creare.
     */
    public long getElapsedHours() {
        return ChronoUnit.HOURS.between(createdAt, LocalDateTime.now());
    }

    /**
     * Verifică dacă ticket-ul a depășit SLA-ul bazat pe prioritate.
     */
    public boolean isOverdue() {
        if (status.isTerminalStatus()) return false;
        return getElapsedHours() > prioritate.getTimpRezolvareOre();
    }

    /**
     * Calculează procentul de timp consumat din SLA.
     */
    public double getSlaProgressPercentage() {
        if (status.isTerminalStatus()) return 100.0;
        double elapsed = getElapsedHours();
        double total = prioritate.getTimpRezolvareOre();
        return Math.min((elapsed / total) * 100.0, 100.0);
    }

    /**
     * Verifică dacă ticket-ul este activ.
     */
    public boolean isActive() {
        return status != null && status.isActiveStatus();
    }

    /**
     * Schimbă statusul și înregistrează în istoric.
     */
    public void changeStatus(TicketStatus newStatus, String modificatDe) {
        TicketStatus oldStatus = this.status;
        this.status = newStatus;

        StatusIstoric istoric = new StatusIstoric();
        istoric.setTicket(this);
        istoric.setVechiulStatus(oldStatus);
        istoric.setNoulStatus(newStatus);
        istoric.setModificatDe(modificatDe);

        istorice.add(istoric);
        updateLastModified();

        // Setează timestamp-uri speciale
        if (newStatus == TicketStatus.REZOLVAT) {
            this.resolvedAt = LocalDateTime.now();
        } else if (newStatus == TicketStatus.INCHIS) {
            this.closedAt = LocalDateTime.now();
        }
    }

    /**
     * Adaugă un comentariu.
     */
    public void adaugaComentariu(Comentariu comentariu) {
        comentarii.add(comentariu);
        comentariu.setTicket(this);
        updateLastModified();
    }

    /**
     * Elimină un comentariu.
     */
    public void stergeComentariu(Comentariu comentariu) {
        comentarii.remove(comentariu);
        comentariu.setTicket(null);
        updateLastModified();
    }

    /**
     * Adaugă o intrare în istoric.
     */
    public void adaugaStatus(StatusIstoric status) {
        istorice.add(status);
        status.setTicket(this);
    }

    /**
     * Elimină o intrare din istoric.
     */
    public void stergeStatus(StatusIstoric status) {
        istorice.remove(status);
        status.setTicket(null);
    }

    /**
     * Actualizează timestamp-ul ultimei modificări.
     */
    private void updateLastModified() {
        this.updatedAt = LocalDateTime.now();
    }

    /**
     * Calculează timpul de rezolvare în ore (dacă e rezolvat).
     */
    public Long getResolutionTimeHours() {
        if (resolvedAt == null) return null;
        return ChronoUnit.HOURS.between(createdAt, resolvedAt);
    }

    // Getters și Setters
    public Long getTicketId() {
        return ticketId;
    }

    public void setTicketId(Long ticketId) {
        this.ticketId = ticketId;
    }

    public TicketStatus getStatus() {
        return status;
    }

    public void setStatus(TicketStatus status) {
        this.status = status;
        updateLastModified();
    }

    public Prioritate getPrioritate() {
        return prioritate;
    }

    public void setPrioritate(Prioritate prioritate) {
        this.prioritate = prioritate;
        updateLastModified();
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    public LocalDateTime getResolvedAt() {
        return resolvedAt;
    }

    public void setResolvedAt(LocalDateTime resolvedAt) {
        this.resolvedAt = resolvedAt;
    }

    public LocalDateTime getClosedAt() {
        return closedAt;
    }

    public void setClosedAt(LocalDateTime closedAt) {
        this.closedAt = closedAt;
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
        updateLastModified();
    }

    public Agent getAtribuitLui() {
        return atribuitLui;
    }

    public void setAtribuitLui(Agent atribuitLui) {
        this.atribuitLui = atribuitLui;
        updateLastModified();
    }

    public Feedback getFeedback() {
        return feedback;
    }

    public void setFeedback(Feedback feedback) {
        this.feedback = feedback;
    }

    public List<Comentariu> getComentarii() {
        return comentarii;
    }

    public void setComentarii(List<Comentariu> comentarii) {
        this.comentarii = comentarii;
    }

    public List<StatusIstoric> getIstorice() {
        return istorice;
    }

    public void setIstorice(List<StatusIstoric> istorice) {
        this.istorice = istorice;
    }

    // equals, hashCode și toString
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Ticket)) return false;
        Ticket ticket = (Ticket) o;
        return Objects.equals(ticketId, ticket.ticketId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(ticketId);
    }

    @Override
    public String toString() {
        return "Ticket{" +
                "ticketId=" + ticketId +
                ", status=" + status +
                ", prioritate=" + prioritate +
                ", elapsedHours=" + getElapsedHours() +
                ", isOverdue=" + isOverdue() +
                ", agent=" + (atribuitLui != null ? atribuitLui.getNume() : "neatribuit") +
                '}';
    }
}
