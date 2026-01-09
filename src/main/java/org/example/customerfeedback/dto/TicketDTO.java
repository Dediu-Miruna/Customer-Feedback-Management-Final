package org.example.customerfeedback.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.validation.constraints.*;
import org.example.customerfeedback.enums.Prioritate;
import org.example.customerfeedback.enums.TicketStatus;

import java.time.LocalDateTime;
import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class TicketDTO {

    private Long ticketId;

    @NotNull(message = "Statusul este obligatoriu")
    private TicketStatus status;

    @NotNull(message = "Prioritatea este obligatorie")
    private Prioritate prioritate;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private LocalDateTime resolvedAt;
    private LocalDateTime closedAt;

    @Size(max = 1000, message = "Notele nu pot depăși 1000 caractere")
    private String note;

    private Long agentId;
    private String agentNume;

    @NotNull(message = "ID-ul feedback-ului este obligatoriu")
    private Long feedbackId;
    private String feedbackTitlu;

    // Informații calculate
    private Long elapsedHours;
    private Boolean isOverdue;
    private Double slaProgressPercentage;
    private Long resolutionTimeHours;

    // Liste asociate
    private List<ComentariuDTO> comentarii;
    private List<StatusIstoricDTO> istorice;

    // Constructori
    public TicketDTO() {}

    // Getters și Setters
    public Long getTicketId() { return ticketId; }
    public void setTicketId(Long ticketId) { this.ticketId = ticketId; }

    public TicketStatus getStatus() { return status; }
    public void setStatus(TicketStatus status) { this.status = status; }

    public Prioritate getPrioritate() { return prioritate; }
    public void setPrioritate(Prioritate prioritate) { this.prioritate = prioritate; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }

    public LocalDateTime getResolvedAt() { return resolvedAt; }
    public void setResolvedAt(LocalDateTime resolvedAt) { this.resolvedAt = resolvedAt; }

    public LocalDateTime getClosedAt() { return closedAt; }
    public void setClosedAt(LocalDateTime closedAt) { this.closedAt = closedAt; }

    public String getNote() { return note; }
    public void setNote(String note) { this.note = note; }

    public Long getAgentId() { return agentId; }
    public void setAgentId(Long agentId) { this.agentId = agentId; }

    public String getAgentNume() { return agentNume; }
    public void setAgentNume(String agentNume) { this.agentNume = agentNume; }

    public Long getFeedbackId() { return feedbackId; }
    public void setFeedbackId(Long feedbackId) { this.feedbackId = feedbackId; }

    public String getFeedbackTitlu() { return feedbackTitlu; }
    public void setFeedbackTitlu(String feedbackTitlu) { this.feedbackTitlu = feedbackTitlu; }

    public Long getElapsedHours() { return elapsedHours; }
    public void setElapsedHours(Long elapsedHours) { this.elapsedHours = elapsedHours; }

    public Boolean getIsOverdue() { return isOverdue; }
    public void setIsOverdue(Boolean isOverdue) { this.isOverdue = isOverdue; }

    public Double getSlaProgressPercentage() { return slaProgressPercentage; }
    public void setSlaProgressPercentage(Double slaProgressPercentage) { this.slaProgressPercentage = slaProgressPercentage; }

    public Long getResolutionTimeHours() { return resolutionTimeHours; }
    public void setResolutionTimeHours(Long resolutionTimeHours) { this.resolutionTimeHours = resolutionTimeHours; }

    public List<ComentariuDTO> getComentarii() { return comentarii; }
    public void setComentarii(List<ComentariuDTO> comentarii) { this.comentarii = comentarii; }

    public List<StatusIstoricDTO> getIstorice() { return istorice; }
    public void setIstorice(List<StatusIstoricDTO> istorice) { this.istorice = istorice; }
}
