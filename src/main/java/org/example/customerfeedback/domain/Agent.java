package org.example.customerfeedback.domain;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Reprezintă un agent de suport care gestionează ticket-uri.
 * 
 * Date stocate: nume, email, departament, data angajării, status activ
 * 
 * Funcții cheie:
 * - getActiveTicketsCount() - numărul de ticket-uri active
 * - canTakeMoreTickets() - verifică dacă poate prelua mai multe ticket-uri
 * 
 * Relații: Un agent poate avea multiple ticket-uri atribuite
 */
@Entity
@Table(name = "agents")
public class Agent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long agentId;

    @NotBlank(message = "Numele este obligatoriu")
    @Size(min = 2, max = 100, message = "Numele trebuie să aibă între 2 și 100 caractere")
    @Column(nullable = false, length = 100)
    private String nume;

    @NotBlank(message = "Email-ul este obligatoriu")
    @Email(message = "Email-ul trebuie să fie valid")
    @Column(nullable = false, unique = true, length = 100)
    private String email;

    @Size(max = 100, message = "Departamentul nu poate depăși 100 caractere")
    @Column(length = 100)
    private String departament;

    @PastOrPresent(message = "Data angajării trebuie să fie în trecut sau prezent")
    @Column(name = "data_angajare")
    private LocalDate dataAngajare;

    @Column(nullable = false)
    private boolean activ = true;

    @Min(value = 1, message = "Capacitatea maximă trebuie să fie cel puțin 1")
    @Max(value = 50, message = "Capacitatea maximă nu poate depăși 50")
    @Column(name = "max_tickets", nullable = false)
    private Integer maxTickets = 10;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @OneToMany(
            mappedBy = "atribuitLui",
            cascade = CascadeType.ALL,
            orphanRemoval = true,
            fetch = FetchType.LAZY
    )
    private List<Ticket> tichete = new ArrayList<>();

    // Constructori
    public Agent() {
        this.createdAt = LocalDateTime.now();
        this.activ = true;
        this.maxTickets = 10;
    }

    public Agent(String nume, String email, boolean activ) {
        this();
        this.nume = nume;
        this.email = email;
        this.activ = activ;
    }

    public Agent(String nume, String email, String departament, LocalDate dataAngajare) {
        this();
        this.nume = nume;
        this.email = email;
        this.departament = departament;
        this.dataAngajare = dataAngajare;
    }

    // Business Methods

    /**
     * Returnează numărul de ticket-uri active ale agentului.
     */
    public int getActiveTicketsCount() {
        if (tichete == null) return 0;
        return (int) tichete.stream()
                .filter(t -> t.getStatus() != null && t.getStatus().isActiveStatus())
                .count();
    }

    /**
     * Verifică dacă agentul poate prelua mai multe ticket-uri.
     */
    public boolean canTakeMoreTickets() {
        return activ && getActiveTicketsCount() < maxTickets;
    }

    /**
     * Adaugă un ticket la agent.
     */
    public void adaugaTicket(Ticket ticket) {
        if (!canTakeMoreTickets()) {
            throw new IllegalStateException("Agentul a atins capacitatea maximă de ticket-uri");
        }
        tichete.add(ticket);
        ticket.setAtribuitLui(this);
    }

    /**
     * Elimină un ticket de la agent.
     */
    public void stergeTicket(Ticket ticket) {
        tichete.remove(ticket);
        ticket.setAtribuitLui(null);
    }

    /**
     * Calculează rata de rezolvare a agentului.
     */
    public double getRataRezolvare() {
        if (tichete == null || tichete.isEmpty()) return 0.0;
        long rezolvate = tichete.stream()
                .filter(t -> t.getStatus() != null && t.getStatus().isTerminalStatus())
                .count();
        return (rezolvate * 100.0) / tichete.size();
    }

    // Getters și Setters
    public Long getAgentId() {
        return agentId;
    }

    public void setAgentId(Long agentId) {
        this.agentId = agentId;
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

    public String getDepartament() {
        return departament;
    }

    public void setDepartament(String departament) {
        this.departament = departament;
    }

    public LocalDate getDataAngajare() {
        return dataAngajare;
    }

    public void setDataAngajare(LocalDate dataAngajare) {
        this.dataAngajare = dataAngajare;
    }

    public boolean isActiv() {
        return activ;
    }

    public void setActiv(boolean activ) {
        this.activ = activ;
    }

    public Integer getMaxTickets() {
        return maxTickets;
    }

    public void setMaxTickets(Integer maxTickets) {
        this.maxTickets = maxTickets;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public List<Ticket> getTichete() {
        return tichete;
    }

    public void setTichete(List<Ticket> tichete) {
        this.tichete = tichete;
    }

    // equals, hashCode și toString
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Agent)) return false;
        Agent agent = (Agent) o;
        return Objects.equals(email, agent.email);
    }

    @Override
    public int hashCode() {
        return Objects.hash(email);
    }

    @Override
    public String toString() {
        return "Agent{" +
                "agentId=" + agentId +
                ", nume='" + nume + '\'' +
                ", email='" + email + '\'' +
                ", departament='" + departament + '\'' +
                ", activ=" + activ +
                ", activeTickets=" + getActiveTicketsCount() +
                '}';
    }
}
