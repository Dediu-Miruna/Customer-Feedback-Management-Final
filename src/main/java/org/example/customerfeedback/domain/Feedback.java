package org.example.customerfeedback.domain;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import org.example.customerfeedback.enums.FeedbackType;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Reprezintă un feedback trimis de un client.
 * 
 * Date stocate: titlu, descriere, sursă, tip, scor sentiment
 * 
 * Funcții cheie:
 * - hasActiveTickets() - verifică dacă are ticket-uri active
 * - getTicketsCount() - numărul de ticket-uri asociate
 * 
 * Relații: 
 * - Aparține unui Client, Categorie și Produs
 * - Poate avea multiple Ticket-uri și Atașamente
 * - Poate avea o analiză de sentiment
 */
@Entity
@Table(name = "feedbacks")
public class Feedback {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long feedbackId;

    @NotBlank(message = "Titlul este obligatoriu")
    @Size(min = 5, max = 200, message = "Titlul trebuie să aibă între 5 și 200 caractere")
    @Column(nullable = false, length = 200)
    private String titlu;

    @NotBlank(message = "Descrierea este obligatorie")
    @Size(min = 10, max = 2000, message = "Descrierea trebuie să aibă între 10 și 2000 caractere")
    @Column(nullable = false, length = 2000)
    private String descriere;

    @Size(max = 100, message = "Sursa nu poate depăși 100 caractere")
    @Column(length = 100)
    private String source;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @NotNull(message = "Tipul feedback-ului este obligatoriu")
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private FeedbackType tip;

    @Min(value = 0, message = "Scorul sentiment trebuie să fie minim 0")
    @Max(value = 100, message = "Scorul sentiment trebuie să fie maxim 100")
    @Column(name = "sentiment_score")
    private Integer sentimentScore;

    // Relații
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "client_id", nullable = false)
    @NotNull(message = "Clientul este obligatoriu")
    private Client client;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "categorie_id", nullable = false)
    @NotNull(message = "Categoria este obligatorie")
    private Categorie categorie;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "produs_id")
    private Produs produs;

    @OneToMany(
            mappedBy = "feedback",
            cascade = CascadeType.ALL,
            orphanRemoval = true,
            fetch = FetchType.LAZY
    )
    private List<Atasament> atasamente = new ArrayList<>();

    @OneToMany(
            mappedBy = "feedback",
            cascade = CascadeType.ALL,
            orphanRemoval = true,
            fetch = FetchType.LAZY
    )
    private List<Ticket> tickets = new ArrayList<>();

    @OneToOne(mappedBy = "feedback", cascade = CascadeType.ALL, orphanRemoval = true)
    private RezultatAnalizaSentiment rezultatAnaliza;

    // Constructori
    public Feedback() {
        this.createdAt = LocalDateTime.now();
    }

    public Feedback(String titlu, String descriere, FeedbackType tip) {
        this();
        this.titlu = titlu;
        this.descriere = descriere;
        this.tip = tip;
    }

    // Business Methods

    /**
     * Verifică dacă feedback-ul are ticket-uri active.
     */
    public boolean hasActiveTickets() {
        if (tickets == null || tickets.isEmpty()) return false;
        return tickets.stream()
                .anyMatch(t -> t.getStatus() != null && t.getStatus().isActiveStatus());
    }

    /**
     * Returnează numărul de ticket-uri asociate.
     */
    public int getTicketsCount() {
        return tickets != null ? tickets.size() : 0;
    }

    /**
     * Verifică dacă necesită creare de ticket (bazat pe tip).
     */
    public boolean needsTicket() {
        return tip != null && tip.requiresTicket() && !hasActiveTickets();
    }

    /**
     * Adaugă un atașament.
     */
    public void addAtasament(Atasament atasament) {
        atasamente.add(atasament);
        atasament.setFeedback(this);
    }

    /**
     * Elimină un atașament.
     */
    public void removeAtasament(Atasament atasament) {
        atasamente.remove(atasament);
        atasament.setFeedback(null);
    }

    /**
     * Adaugă un ticket.
     */
    public void addTicket(Ticket ticket) {
        tickets.add(ticket);
        ticket.setFeedback(this);
        updateLastModified();
    }

    /**
     * Elimină un ticket.
     */
    public void removeTicket(Ticket ticket) {
        tickets.remove(ticket);
        ticket.setFeedback(null);
        updateLastModified();
    }

    /**
     * Setează rezultatul analizei de sentiment.
     */
    public void setRezultatAnaliza(RezultatAnalizaSentiment rezultat) {
        this.rezultatAnaliza = rezultat;
        if (rezultat != null) {
            rezultat.setFeedback(this);
            if (rezultat.getScorSentiment() != null) {
                this.sentimentScore = rezultat.getScorSentiment();
            }
        }
        updateLastModified();
    }

    /**
     * Actualizează timestamp-ul ultimei modificări.
     */
    public void updateLastModified() {
        this.updatedAt = LocalDateTime.now();
    }

    // Getters și Setters
    public Long getFeedbackId() {
        return feedbackId;
    }

    public void setFeedbackId(Long feedbackId) {
        this.feedbackId = feedbackId;
    }

    public String getTitlu() {
        return titlu;
    }

    public void setTitlu(String titlu) {
        this.titlu = titlu;
        updateLastModified();
    }

    public String getDescriere() {
        return descriere;
    }

    public void setDescriere(String descriere) {
        this.descriere = descriere;
        updateLastModified();
    }

    public String getSource() {
        return source;
    }

    public void setSource(String source) {
        this.source = source;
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

    public FeedbackType getTip() {
        return tip;
    }

    public void setTip(FeedbackType tip) {
        this.tip = tip;
        updateLastModified();
    }

    public Integer getSentimentScore() {
        return sentimentScore;
    }

    public void setSentimentScore(Integer sentimentScore) {
        this.sentimentScore = sentimentScore;
    }

    public Client getClient() {
        return client;
    }

    public void setClient(Client client) {
        this.client = client;
    }

    public Categorie getCategorie() {
        return categorie;
    }

    public void setCategorie(Categorie categorie) {
        this.categorie = categorie;
    }

    public Produs getProdus() {
        return produs;
    }

    public void setProdus(Produs produs) {
        this.produs = produs;
    }

    public List<Atasament> getAtasamente() {
        return atasamente;
    }

    public void setAtasamente(List<Atasament> atasamente) {
        this.atasamente = atasamente;
    }

    public List<Ticket> getTickets() {
        return tickets;
    }

    public void setTickets(List<Ticket> tickets) {
        this.tickets = tickets;
    }

    public RezultatAnalizaSentiment getRezultatAnaliza() {
        return rezultatAnaliza;
    }

    // equals, hashCode și toString
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Feedback)) return false;
        Feedback feedback = (Feedback) o;
        return Objects.equals(feedbackId, feedback.feedbackId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(feedbackId);
    }

    @Override
    public String toString() {
        return "Feedback{" +
                "feedbackId=" + feedbackId +
                ", titlu='" + titlu + '\'' +
                ", tip=" + tip +
                ", sentimentScore=" + sentimentScore +
                ", ticketsCount=" + getTicketsCount() +
                '}';
    }
}
