package org.example.customerfeedback.domain;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Reprezintă un client care poate trimite feedback.
 * 
 * Date stocate: nume, email, telefon, status anonim, locale
 * 
 * Funcții cheie:
 * - getFullName() - returnează numele complet sau "Anonim"
 * - getTotalFeedbackCount() - numărul total de feedback-uri
 * 
 * Relații: Un client poate avea multiple feedback-uri
 */
@Entity
@Table(name = "clients")
public class Client {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long clientId;

    @NotBlank(message = "Numele este obligatoriu")
    @Size(min = 2, max = 100, message = "Numele trebuie să aibă între 2 și 100 caractere")
    @Column(nullable = false, length = 100)
    private String nume;

    @Email(message = "Email-ul trebuie să fie valid")
    @Column(length = 100)
    private String email;

    @Pattern(regexp = "^\\+?[0-9]{10,15}$", message = "Numărul de telefon trebuie să fie valid")
    @Column(length = 20)
    private String telefon;

    @Column(nullable = false)
    private boolean anonim = false;

    @Size(max = 10, message = "Locale-ul nu poate depăși 10 caractere")
    @Column(length = 10)
    private String locale;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(nullable = false)
    private Boolean activ = true;

    @OneToMany(
            mappedBy = "client",
            cascade = CascadeType.ALL,
            orphanRemoval = true,
            fetch = FetchType.LAZY
    )
    private List<Feedback> feedbackList = new ArrayList<>();

    // Constructori
    public Client() {
        this.createdAt = LocalDateTime.now();
        this.activ = true;
    }

    public Client(String nume, String email, boolean anonim) {
        this();
        this.nume = nume;
        this.email = email;
        this.anonim = anonim;
    }

    // Business Methods

    /**
     * Returnează numele afișat - "Anonim" dacă clientul e anonim.
     */
    public String getDisplayName() {
        return anonim ? "Anonim" : nume;
    }

    /**
     * Returnează numărul total de feedback-uri ale clientului.
     */
    public int getTotalFeedbackCount() {
        return feedbackList != null ? feedbackList.size() : 0;
    }

    /**
     * Adaugă un feedback la lista clientului.
     */
    public void addFeedback(Feedback feedback) {
        feedbackList.add(feedback);
        feedback.setClient(this);
    }

    /**
     * Elimină un feedback din lista clientului.
     */
    public void removeFeedback(Feedback feedback) {
        feedbackList.remove(feedback);
        feedback.setClient(null);
    }

    // Getters și Setters
    public Long getClientId() {
        return clientId;
    }

    public void setClientId(Long clientId) {
        this.clientId = clientId;
    }

    public String getNume() {
        return nume;
    }

    public void setNume(String nume) {
        this.nume = nume;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getTelefon() {
        return telefon;
    }

    public void setTelefon(String telefon) {
        this.telefon = telefon;
    }

    public boolean isAnonim() {
        return anonim;
    }

    public void setAnonim(boolean anonim) {
        this.anonim = anonim;
    }

    public String getLocale() {
        return locale;
    }

    public void setLocale(String locale) {
        this.locale = locale;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public Boolean getActiv() {
        return activ;
    }

    public void setActiv(Boolean activ) {
        this.activ = activ;
    }

    public List<Feedback> getFeedbackList() {
        return feedbackList;
    }

    public void setFeedbackList(List<Feedback> feedbackList) {
        this.feedbackList = feedbackList;
    }

    // equals, hashCode și toString
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Client)) return false;
        Client client = (Client) o;
        return Objects.equals(email, client.email);
    }

    @Override
    public int hashCode() {
        return Objects.hash(email);
    }

    @Override
    public String toString() {
        return "Client{" +
                "clientId=" + clientId +
                ", nume='" + getDisplayName() + '\'' +
                ", email='" + email + '\'' +
                ", activ=" + activ +
                ", feedbackCount=" + getTotalFeedbackCount() +
                '}';
    }
}
