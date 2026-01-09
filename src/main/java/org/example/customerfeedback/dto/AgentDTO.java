package org.example.customerfeedback.dto;

import jakarta.validation.constraints.*;
import java.time.LocalDate;

public class AgentDTO {

    private Long agentId;

    @NotBlank(message = "Numele este obligatoriu")
    @Size(min = 2, max = 100, message = "Numele trebuie să aibă între 2 și 100 caractere")
    private String nume;

    @NotBlank(message = "Email-ul este obligatoriu")
    @Email(message = "Email-ul trebuie să fie valid")
    private String email;

    @Size(max = 100, message = "Departamentul nu poate depăși 100 caractere")
    private String departament;

    @PastOrPresent(message = "Data angajării trebuie să fie în trecut sau prezent")
    private LocalDate dataAngajare;

    private boolean activ;
    
    private Integer maxTickets;
    
    private Integer activeTicketsCount;
    
    private Double rataRezolvare;

    // Constructori
    public AgentDTO() {}

    public AgentDTO(Long agentId, String nume, String email, boolean activ) {
        this.agentId = agentId;
        this.nume = nume;
        this.email = email;
        this.activ = activ;
    }

    // Getters și Setters
    public Long getAgentId() { return agentId; }
    public void setAgentId(Long agentId) { this.agentId = agentId; }

    public String getNume() { return nume; }
    public void setNume(String nume) { this.nume = nume; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getDepartament() { return departament; }
    public void setDepartament(String departament) { this.departament = departament; }

    public LocalDate getDataAngajare() { return dataAngajare; }
    public void setDataAngajare(LocalDate dataAngajare) { this.dataAngajare = dataAngajare; }

    public boolean isActiv() { return activ; }
    public void setActiv(boolean activ) { this.activ = activ; }

    public Integer getMaxTickets() { return maxTickets; }
    public void setMaxTickets(Integer maxTickets) { this.maxTickets = maxTickets; }

    public Integer getActiveTicketsCount() { return activeTicketsCount; }
    public void setActiveTicketsCount(Integer activeTicketsCount) { this.activeTicketsCount = activeTicketsCount; }

    public Double getRataRezolvare() { return rataRezolvare; }
    public void setRataRezolvare(Double rataRezolvare) { this.rataRezolvare = rataRezolvare; }
}
