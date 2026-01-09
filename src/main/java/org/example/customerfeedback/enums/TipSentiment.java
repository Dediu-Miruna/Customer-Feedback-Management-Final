package org.example.customerfeedback.enums;

/**
 * Tipurile de sentiment detectate în feedback.
 */
public enum TipSentiment {
    POZITIV("Pozitiv", 1),
    NEUTRU("Neutru", 0),
    NEGATIV("Negativ", -1);

    private final String displayName;
    private final int valoare;

    TipSentiment(String displayName, int valoare) {
        this.displayName = displayName;
        this.valoare = valoare;
    }

    public String getDisplayName() {
        return displayName;
    }

    public int getValoare() {
        return valoare;
    }

    /**
     * Determină tipul de sentiment bazat pe scor (0-100).
     */
    public static TipSentiment fromScore(int score) {
        if (score >= 60) return POZITIV;
        if (score >= 40) return NEUTRU;
        return NEGATIV;
    }
}
