package org.example.customerfeedback.domain;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;

import java.time.LocalDate;
import java.util.Objects;

/**
 * Reprezintă un produs despre care se poate oferi feedback.
 */
@Entity
@Table(name = "products")
public class Produs {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long produsId;

    @NotBlank(message = "Numele produsului este obligatoriu")
    @Size(min = 2, max = 150, message = "Numele trebuie să aibă între 2 și 150 caractere")
    @Column(nullable = false, length = 150)
    private String nume;

    @Size(max = 50, message = "Versiunea nu poate depăși 50 caractere")
    @Column(length = 50)
    private String versiune;

    @Column(name = "data_lansare")
    private LocalDate dataLansare;

    @Size(max = 500, message = "Descrierea nu poate depăși 500 caractere")
    @Column(length = 500)
    private String descriere;

    @Column(nullable = false)
    private Boolean activ = true;

    // Constructori
    public Produs() {
        this.activ = true;
    }

    public Produs(String nume, String versiune, LocalDate dataLansare) {
        this();
        this.nume = nume;
        this.versiune = versiune;
        this.dataLansare = dataLansare;
    }

    // Business Methods

    /**
     * Returnează identificatorul complet al produsului (nume + versiune).
     */
    public String getFullIdentifier() {
        if (versiune != null && !versiune.isBlank()) {
            return nume + " v" + versiune;
        }
        return nume;
    }

    // Getters și Setters
    public Long getProdusId() {
        return produsId;
    }

    public void setProdusId(Long produsId) {
        this.produsId = produsId;
    }

    public String getNume() {
        return nume;
    }

    public void setNume(String nume) {
        this.nume = nume;
    }

    public String getVersiune() {
        return versiune;
    }

    public void setVersiune(String versiune) {
        this.versiune = versiune;
    }

    public LocalDate getDataLansare() {
        return dataLansare;
    }

    public void setDataLansare(LocalDate dataLansare) {
        this.dataLansare = dataLansare;
    }

    public String getDescriere() {
        return descriere;
    }

    public void setDescriere(String descriere) {
        this.descriere = descriere;
    }

    public Boolean getActiv() {
        return activ;
    }

    public void setActiv(Boolean activ) {
        this.activ = activ;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Produs)) return false;
        Produs produs = (Produs) o;
        return Objects.equals(produsId, produs.produsId) &&
                Objects.equals(nume, produs.nume);
    }

    @Override
    public int hashCode() {
        return Objects.hash(produsId, nume);
    }

    @Override
    public String toString() {
        return "Produs{" +
                "produsId=" + produsId +
                ", nume='" + nume + '\'' +
                ", versiune='" + versiune + '\'' +
                '}';
    }
}
