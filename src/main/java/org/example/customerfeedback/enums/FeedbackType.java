package org.example.customerfeedback.enums;

/**
 * Tipurile de feedback pe care le poate trimite un client.
 */
public enum FeedbackType {
    BUG("Bug", true, Prioritate.RIDICATA),
    SUGGESTIE("Sugestie", false, Prioritate.SCAZUTA),
    RECLAMATIE("Reclamație", true, Prioritate.RIDICATA),
    LAUDA("Laudă", false, Prioritate.SCAZUTA),
    INTREBARE("Întrebare", true, Prioritate.MEDIE);

    private final String displayName;
    private final boolean requiresTicket;
    private final Prioritate prioritateImplicita;

    FeedbackType(String displayName, boolean requiresTicket, Prioritate prioritateImplicita) {
        this.displayName = displayName;
        this.requiresTicket = requiresTicket;
        this.prioritateImplicita = prioritateImplicita;
    }

    public String getDisplayName() {
        return displayName;
    }

    /**
     * Verifică dacă acest tip de feedback necesită creare automată de ticket.
     */
    public boolean requiresTicket() {
        return requiresTicket;
    }

    /**
     * Returnează prioritatea implicită pentru acest tip de feedback.
     */
    public Prioritate getPrioritateImplicita() {
        return prioritateImplicita;
    }

    /**
     * Verifică dacă este feedback negativ.
     */
    public boolean isNegative() {
        return this == BUG || this == RECLAMATIE;
    }

    /**
     * Verifică dacă este feedback pozitiv.
     */
    public boolean isPositive() {
        return this == LAUDA;
    }
}
