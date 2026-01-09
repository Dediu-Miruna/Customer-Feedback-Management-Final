package org.example.customerfeedback.domain;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import org.example.customerfeedback.enums.TipSentiment;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Rezultatul analizei de sentiment pentru un feedback.
 */
@Entity
@Table(name = "sentiment_analysis")
public class RezultatAnalizaSentiment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long rezultatId;

    @Min(value = 0, message = "Scorul sentiment trebuie să fie minim 0")
    @Max(value = 100, message = "Scorul sentiment trebuie să fie maxim 100")
    @Column(name = "sentiment_score")
    private Integer scorSentiment;

    @Enumerated(EnumType.STRING)
    @Column(name = "dominant_emotion", length = 20)
    private TipSentiment emotieDominanta;

    @Size(max = 500, message = "Topics nu poate depăși 500 caractere")
    @Column(length = 500)
    private String topics;

    @Column(name = "confidence_score")
    private Double confidenceScore;

    @Column(name = "analyzed_at", nullable = false)
    private LocalDateTime analyzedAt;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "feedback_id", nullable = false)
    @NotNull(message = "Feedback-ul este obligatoriu")
    private Feedback feedback;

    // Constructori
    public RezultatAnalizaSentiment() {
        this.analyzedAt = LocalDateTime.now();
    }

    public RezultatAnalizaSentiment(Integer scorSentiment, TipSentiment emotieDominanta, String topics) {
        this();
        this.scorSentiment = scorSentiment;
        this.emotieDominanta = emotieDominanta;
        this.topics = topics;
    }

    // Business Methods

    /**
     * Determină tipul de sentiment bazat pe scor.
     */
    public TipSentiment determineSentiment() {
        if (scorSentiment == null) return TipSentiment.NEUTRU;
        return TipSentiment.fromScore(scorSentiment);
    }

    /**
     * Verifică dacă analiza este de încredere (confidence > 70%).
     */
    public boolean isReliable() {
        return confidenceScore != null && confidenceScore >= 0.7;
    }

    // Getters și Setters
    public Long getRezultatId() {
        return rezultatId;
    }

    public void setRezultatId(Long rezultatId) {
        this.rezultatId = rezultatId;
    }

    public Integer getScorSentiment() {
        return scorSentiment;
    }

    public void setScorSentiment(Integer scorSentiment) {
        this.scorSentiment = scorSentiment;
        this.emotieDominanta = TipSentiment.fromScore(scorSentiment);
    }

    public TipSentiment getEmotieDominanta() {
        return emotieDominanta;
    }

    public void setEmotieDominanta(TipSentiment emotieDominanta) {
        this.emotieDominanta = emotieDominanta;
    }

    public String getTopics() {
        return topics;
    }

    public void setTopics(String topics) {
        this.topics = topics;
    }

    public Double getConfidenceScore() {
        return confidenceScore;
    }

    public void setConfidenceScore(Double confidenceScore) {
        this.confidenceScore = confidenceScore;
    }

    public LocalDateTime getAnalyzedAt() {
        return analyzedAt;
    }

    public void setAnalyzedAt(LocalDateTime analyzedAt) {
        this.analyzedAt = analyzedAt;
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
        if (!(o instanceof RezultatAnalizaSentiment)) return false;
        RezultatAnalizaSentiment that = (RezultatAnalizaSentiment) o;
        return Objects.equals(rezultatId, that.rezultatId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(rezultatId);
    }

    @Override
    public String toString() {
        return "RezultatAnalizaSentiment{" +
                "rezultatId=" + rezultatId +
                ", scorSentiment=" + scorSentiment +
                ", emotieDominanta=" + emotieDominanta +
                '}';
    }
}
