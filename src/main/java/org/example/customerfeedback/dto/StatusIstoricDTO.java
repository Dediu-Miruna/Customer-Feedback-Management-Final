package org.example.customerfeedback.dto;

import org.example.customerfeedback.enums.TicketStatus;

import java.time.LocalDateTime;

public class StatusIstoricDTO {

    private Long istoricId;
    private TicketStatus vechiulStatus;
    private TicketStatus noulStatus;
    private String modificatDe;
    private LocalDateTime modificatLa;
    private String motiv;

    // Constructori
    public StatusIstoricDTO() {}

    public StatusIstoricDTO(Long istoricId, TicketStatus vechiulStatus, TicketStatus noulStatus,
                            String modificatDe, LocalDateTime modificatLa) {
        this.istoricId = istoricId;
        this.vechiulStatus = vechiulStatus;
        this.noulStatus = noulStatus;
        this.modificatDe = modificatDe;
        this.modificatLa = modificatLa;
    }

    // Getters și Setters
    public Long getIstoricId() { return istoricId; }
    public void setIstoricId(Long istoricId) { this.istoricId = istoricId; }

    public TicketStatus getVechiulStatus() { return vechiulStatus; }
    public void setVechiulStatus(TicketStatus vechiulStatus) { this.vechiulStatus = vechiulStatus; }

    public TicketStatus getNoulStatus() { return noulStatus; }
    public void setNoulStatus(TicketStatus noulStatus) { this.noulStatus = noulStatus; }

    public String getModificatDe() { return modificatDe; }
    public void setModificatDe(String modificatDe) { this.modificatDe = modificatDe; }

    public LocalDateTime getModificatLa() { return modificatLa; }
    public void setModificatLa(LocalDateTime modificatLa) { this.modificatLa = modificatLa; }

    public String getMotiv() { return motiv; }
    public void setMotiv(String motiv) { this.motiv = motiv; }
}
