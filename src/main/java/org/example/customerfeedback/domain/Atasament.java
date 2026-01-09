package org.example.customerfeedback.domain;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Reprezintă un fișier atașat la un feedback.
 */
@Entity
@Table(name = "attachments")
public class Atasament {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long atasamentId;

    @NotBlank(message = "Numele fișierului este obligatoriu")
    @Size(max = 255, message = "Numele fișierului nu poate depăși 255 caractere")
    @Column(name = "file_name", nullable = false, length = 255)
    private String numeFisier;

    @Size(max = 100, message = "Tipul MIME nu poate depăși 100 caractere")
    @Column(name = "mime_type", length = 100)
    private String tipMime;

    @Min(value = 0, message = "Dimensiunea nu poate fi negativă")
    @Column(name = "file_size")
    private Long dimensiune;

    @Column(name = "uploaded_at", nullable = false)
    private LocalDateTime uploadedAt;

    @Size(max = 500, message = "Calea fișierului nu poate depăși 500 caractere")
    @Column(name = "file_path", length = 500)
    private String caleFisier;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "feedback_id", nullable = false)
    @NotNull(message = "Feedback-ul este obligatoriu")
    private Feedback feedback;

    // Constructori
    public Atasament() {
        this.uploadedAt = LocalDateTime.now();
    }

    public Atasament(String numeFisier, String tipMime, Long dimensiune) {
        this();
        this.numeFisier = numeFisier;
        this.tipMime = tipMime;
        this.dimensiune = dimensiune;
    }

    // Business Methods

    /**
     * Returnează dimensiunea formatată (KB, MB).
     */
    public String getFormattedSize() {
        if (dimensiune == null) return "N/A";
        if (dimensiune < 1024) return dimensiune + " B";
        if (dimensiune < 1024 * 1024) return String.format("%.2f KB", dimensiune / 1024.0);
        return String.format("%.2f MB", dimensiune / (1024.0 * 1024.0));
    }

    /**
     * Verifică dacă este o imagine.
     */
    public boolean isImage() {
        return tipMime != null && tipMime.startsWith("image/");
    }

    // Getters și Setters
    public Long getAtasamentId() {
        return atasamentId;
    }

    public void setAtasamentId(Long atasamentId) {
        this.atasamentId = atasamentId;
    }

    public String getNumeFisier() {
        return numeFisier;
    }

    public void setNumeFisier(String numeFisier) {
        this.numeFisier = numeFisier;
    }

    public String getTipMime() {
        return tipMime;
    }

    public void setTipMime(String tipMime) {
        this.tipMime = tipMime;
    }

    public Long getDimensiune() {
        return dimensiune;
    }

    public void setDimensiune(Long dimensiune) {
        this.dimensiune = dimensiune;
    }

    public LocalDateTime getUploadedAt() {
        return uploadedAt;
    }

    public void setUploadedAt(LocalDateTime uploadedAt) {
        this.uploadedAt = uploadedAt;
    }

    public String getCaleFisier() {
        return caleFisier;
    }

    public void setCaleFisier(String caleFisier) {
        this.caleFisier = caleFisier;
    }

    public Feedback getFeedback() {
        return feedback;
    }

    public void setFeedback(Feedback feedback) {
        this.feedback = feedback;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Atasament)) return false;
        Atasament atasament = (Atasament) o;
        return Objects.equals(atasamentId, atasament.atasamentId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(atasamentId);
    }

    @Override
    public String toString() {
        return "Atasament{" +
                "atasamentId=" + atasamentId +
                ", numeFisier='" + numeFisier + '\'' +
                ", dimensiune=" + getFormattedSize() +
                '}';
    }
}
