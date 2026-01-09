package org.example.customerfeedback.domain;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import org.example.customerfeedback.enums.Prioritate;

import java.util.Objects;

/**
 * Reprezintă o categorie de feedback.
 * 
 * Date stocate: nume, descriere, prioritate implicită
 */
@Entity
@Table(name = "categories")
public class Categorie {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long categorieId;

    @NotBlank(message = "Numele categoriei este obligatoriu")
    @Size(min = 2, max = 100, message = "Numele trebuie să aibă între 2 și 100 caractere")
    @Column(nullable = false, length = 100)
    private String nume;

    @Size(max = 500, message = "Descrierea nu poate depăși 500 caractere")
    @Column(length = 500)
    private String descriere;

    @NotNull(message = "Prioritatea implicită este obligatorie")
    @Enumerated(EnumType.STRING)
    @Column(name = "prioritate_implicita", nullable = false, length = 20)
    private Prioritate prioritateImplicita;

    @Column(nullable = false)
    private Boolean activ = true;

    // Constructori
    public Categorie() {
        this.activ = true;
        this.prioritateImplicita = Prioritate.MEDIE;
    }

    public Categorie(String nume, Prioritate prioritateImplicita) {
        this();
        this.nume = nume;
        this.prioritateImplicita = prioritateImplicita;
    }

    // Getters și Setters
    public Long getCategorieId() {
        return categorieId;
    }

    public void setCategorieId(Long categorieId) {
        this.categorieId = categorieId;
    }

    public String getNume() {
        return nume;
    }

    public void setNume(String nume) {
        this.nume = nume;
    }

    public String getDescriere() {
        return descriere;
    }

    public void setDescriere(String descriere) {
        this.descriere = descriere;
    }

    public Prioritate getPrioritateImplicita() {
        return prioritateImplicita;
    }

    public void setPrioritateImplicita(Prioritate prioritateImplicita) {
        this.prioritateImplicita = prioritateImplicita;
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
        if (!(o instanceof Categorie)) return false;
        Categorie categorie = (Categorie) o;
        return Objects.equals(categorieId, categorie.categorieId) &&
                Objects.equals(nume, categorie.nume);
    }

    @Override
    public int hashCode() {
        return Objects.hash(categorieId, nume);
    }

    @Override
    public String toString() {
        return "Categorie{" +
                "categorieId=" + categorieId +
                ", nume='" + nume + '\'' +
                ", prioritateImplicita=" + prioritateImplicita +
                '}';
    }
}
