package org.example.customerfeedback.domain;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Reprezintă un comentariu pe un ticket.
 */
@Entity
@Table(name = "comments")
public class Comentariu {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long comentariuId;

    @NotBlank(message = "Autorul este obligatoriu")
    @Size(max = 100, message = "Numele autorului nu poate depăși 100 caractere")
    @Column(nullable = false, length = 100)
    private String autor;

    @NotBlank(message = "Textul comentariului este obligatoriu")
    @Size(min = 1, max = 2000, message = "Comentariul trebuie să aibă între 1 și 2000 caractere")
    @Column(nullable = false, length = 2000)
    private String text;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "is_internal")
    private Boolean isInternal = false;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ticket_id", nullable = false)
    @NotNull(message = "Ticket-ul este obligatoriu")
    private Ticket ticket;

    // Constructori
    public Comentariu() {
        this.createdAt = LocalDateTime.now();
        this.isInternal = false;
    }

    public Comentariu(String autor, String text) {
        this();
        this.autor = autor;
        this.text = text;
    }

    public Comentariu(String autor, String text, boolean isInternal) {
        this(autor, text);
        this.isInternal = isInternal;
    }

    // Getters și Setters
    public Long getComentariuId() {
        return comentariuId;
    }

    public void setComentariuId(Long comentariuId) {
        this.comentariuId = comentariuId;
    }

    public String getAutor() {
        return autor;
    }

    public void setAutor(String autor) {
        this.autor = autor;
    }

    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public Boolean getIsInternal() {
        return isInternal;
    }

    public void setIsInternal(Boolean isInternal) {
        this.isInternal = isInternal;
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
        if (!(o instanceof Comentariu)) return false;
        Comentariu that = (Comentariu) o;
        return Objects.equals(comentariuId, that.comentariuId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(comentariuId);
    }

    @Override
    public String toString() {
        return "Comentariu{" +
                "comentariuId=" + comentariuId +
                ", autor='" + autor + '\'' +
                ", createdAt=" + createdAt +
                '}';
    }
}
