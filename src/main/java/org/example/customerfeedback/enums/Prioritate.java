package org.example.customerfeedback.enums;

/**
 * Nivelurile de prioritate pentru ticket-uri.
 * 
 * SCAZUTA - Prioritate scăzută, poate aștepta
 * MEDIE - Prioritate medie, rezolvare normală
 * RIDICATA - Prioritate ridicată, necesită atenție
 * CRITICA - Prioritate critică, rezolvare imediată
 */
public enum Prioritate {
    SCAZUTA("Scăzută", 1, 72),
    MEDIE("Medie", 2, 48),
    RIDICATA("Ridicată", 3, 24),
    CRITICA("Critică", 4, 4);

    private final String displayName;
    private final int nivel;
    private final int timpRezolvareOre; // SLA implicit în ore

    Prioritate(String displayName, int nivel, int timpRezolvareOre) {
        this.displayName = displayName;
        this.nivel = nivel;
        this.timpRezolvareOre = timpRezolvareOre;
    }

    public String getDisplayName() {
        return displayName;
    }

    public int getNivel() {
        return nivel;
    }

    public int getTimpRezolvareOre() {
        return timpRezolvareOre;
    }

    /**
     * Verifică dacă această prioritate este mai mare decât alta.
     */
    public boolean isHigherThan(Prioritate other) {
        return this.nivel > other.nivel;
    }

    /**
     * Verifică dacă necesită escaladare automată.
     */
    public boolean requiresEscalation() {
        return this == CRITICA || this == RIDICATA;
    }
}
