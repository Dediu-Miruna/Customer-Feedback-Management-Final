package org.example.customerfeedback.dto;

import jakarta.validation.constraints.*;
import org.example.customerfeedback.enums.FeedbackType;

import java.time.LocalDateTime;

public class FeedbackDTO {

    private Long feedbackId;

    @NotBlank(message = "Titlul este obligatoriu")
    @Size(min = 5, max = 200, message = "Titlul trebuie să aibă între 5 și 200 caractere")
    private String titlu;

    @NotBlank(message = "Descrierea este obligatorie")
    @Size(min = 10, max = 2000, message = "Descrierea trebuie să aibă între 10 și 2000 caractere")
    private String descriere;

    @Size(max = 100, message = "Sursa nu poate depăși 100 caractere")
    private String source;

    private LocalDateTime createdAt;
    
    private LocalDateTime updatedAt;

    @NotNull(message = "Tipul feedback-ului este obligatoriu")
    private FeedbackType tip;

    @Min(value = 0, message = "Scorul sentiment trebuie să fie minim 0")
    @Max(value = 100, message = "Scorul sentiment trebuie să fie maxim 100")
    private Integer sentimentScore;

    @NotNull(message = "ID-ul clientului este obligatoriu")
    private Long clientId;
    
    private String clientNume;

    @NotNull(message = "ID-ul categoriei este obligatoriu")
    private Long categorieId;
    
    private String categorieNume;

    private Long produsId;
    
    private String produsNume;
    
    private Integer ticketsCount;
    
    private Boolean hasActiveTickets;

    // Constructori
    public FeedbackDTO() {}

    // Getters și Setters
    public Long getFeedbackId() { return feedbackId; }
    public void setFeedbackId(Long feedbackId) { this.feedbackId = feedbackId; }

    public String getTitlu() { return titlu; }
    public void setTitlu(String titlu) { this.titlu = titlu; }

    public String getDescriere() { return descriere; }
    public void setDescriere(String descriere) { this.descriere = descriere; }

    public String getSource() { return source; }
    public void setSource(String source) { this.source = source; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }

    public FeedbackType getTip() { return tip; }
    public void setTip(FeedbackType tip) { this.tip = tip; }

    public Integer getSentimentScore() { return sentimentScore; }
    public void setSentimentScore(Integer sentimentScore) { this.sentimentScore = sentimentScore; }

    public Long getClientId() { return clientId; }
    public void setClientId(Long clientId) { this.clientId = clientId; }

    public String getClientNume() { return clientNume; }
    public void setClientNume(String clientNume) { this.clientNume = clientNume; }

    public Long getCategorieId() { return categorieId; }
    public void setCategorieId(Long categorieId) { this.categorieId = categorieId; }

    public String getCategorieNume() { return categorieNume; }
    public void setCategorieNume(String categorieNume) { this.categorieNume = categorieNume; }

    public Long getProdusId() { return produsId; }
    public void setProdusId(Long produsId) { this.produsId = produsId; }

    public String getProdusNume() { return produsNume; }
    public void setProdusNume(String produsNume) { this.produsNume = produsNume; }

    public Integer getTicketsCount() { return ticketsCount; }
    public void setTicketsCount(Integer ticketsCount) { this.ticketsCount = ticketsCount; }

    public Boolean getHasActiveTickets() { return hasActiveTickets; }
    public void setHasActiveTickets(Boolean hasActiveTickets) { this.hasActiveTickets = hasActiveTickets; }
}
