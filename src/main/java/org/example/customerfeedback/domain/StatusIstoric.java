package org.example.customerfeedback.domain;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import org.example.customerfeedback.enums.TicketStatus;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Înregistrează istoricul schimbărilor de status ale unui ticket.
 * Utilizare: Audit trail pentru urmărirea modificărilor.
 */
@Entity
@Table(name = "status_history")
public class StatusIstoric {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long istoricId;

    @Enumerated(EnumType.STRING)
    @Column(name = "old_status", length = 30)
    private TicketStatus vechiulStatus;

    @NotNull(message = "Noul status este obligatoriu")
    @Enumerated(EnumType.STRING)
    @Column(name = "new_status", nullable = false, length = 30)
    private TicketStatus noulStatus;

    @Size(max = 100, message = "Numele celui care a modificat nu poate depăși 100 caractere")
    @Column(name = "modified_by", length = 100)
    private String modificatDe;

    @Column(name = "modified_at", nullable = false)
    private LocalDateTime modificatLa;

    @Size(max = 500, message = "Motivul nu poate depăși 500 caractere")
    @Column(length = 500)
    private String motiv;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ticket_id", nullable = false)
    @NotNull(message = "Ticket-ul este obligatoriu")
    private Ticket ticket;

    // Constructori
    public StatusIstoric() {
        this.modificatLa = LocalDateTime.now();
    }

    public StatusIstoric(TicketStatus vechiulStatus, TicketStatus noulStatus, String modificatDe) {
        this();
        this.vechiulStatus = vechiulStatus;
        this.noulStatus = noulStatus;
        this.modificatDe = modificatDe;
    }

    public StatusIstoric(TicketStatus vechiulStatus, TicketStatus noulStatus, 
                         String modificatDe, String motiv) {
        this(vechiulStatus, noulStatus, modificatDe);
        this.motiv = motiv;
    }

    // Getters și Setters
    public Long getIstoricId() {
        return istoricId;
    }

    public void setIstoricId(Long istoricId) {
        this.istoricId = istoricId;
    }

    public TicketStatus getVechiulStatus() {
        return vechiulStatus;
    }

    public void setVechiulStatus(TicketStatus vechiulStatus) {
        this.vechiulStatus = vechiulStatus;
    }

    public TicketStatus getNoulStatus() {
        return noulStatus;
    }

    public void setNoulStatus(TicketStatus noulStatus) {
        this.noulStatus = noulStatus;
    }

    public String getModificatDe() {
        return modificatDe;
    }

    public void setModificatDe(String modificatDe) {
        this.modificatDe = modificatDe;
    }

    public LocalDateTime getModificatLa() {
        return modificatLa;
    }

    public void setModificatLa(LocalDateTime modificatLa) {
        this.modificatLa = modificatLa;
    }

    public String getMotiv() {
        return motiv;
    }

    public void setMotiv(String motiv) {
        this.motiv = motiv;
    }

    public Ticket getTicket() {
        return ticket;
    }

    public void setTicket(Ticket ticket) {
        this.ticket = ticket;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof StatusIstoric)) return false;
        StatusIstoric that = (StatusIstoric) o;
        return Objects.equals(istoricId, that.istoricId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(istoricId);
    }

    @Override
    public String toString() {
        return "StatusIstoric{" +
                "istoricId=" + istoricId +
                ", vechiulStatus=" + vechiulStatus +
                ", noulStatus=" + noulStatus +
                ", modificatDe='" + modificatDe + '\'' +
                ", modificatLa=" + modificatLa +
                '}';
    }
}
