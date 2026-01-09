package org.example.customerfeedback.enums;

/**
 * Statusurile posibile ale unui ticket.
 * 
 * NOU - Ticket nou creat
 * TRIAT - Ticket clasificat și prioritizat
 * IN_LUCRU - Ticket în curs de rezolvare
 * IN_ASTEPTARE_CLIENT - Se așteaptă răspuns de la client
 * ESCALADAT - Ticket escaladat la nivel superior
 * REZOLVAT - Ticket rezolvat
 * INCHIS - Ticket închis definitiv
 * REDESCHIS - Ticket redeschis după închidere
 */
public enum TicketStatus {
    NOU("Nou"),
    TRIAT("Triat"),
    IN_LUCRU("În lucru"),
    IN_ASTEPTARE_CLIENT("În așteptare client"),
    ESCALADAT("Escaladat"),
    REZOLVAT("Rezolvat"),
    INCHIS("Închis"),
    REDESCHIS("Redeschis");

    private final String displayName;

    TicketStatus(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    /**
     * Verifică dacă ticket-ul este într-un status activ (necesită atenție).
     */
    public boolean isActiveStatus() {
        return this == NOU || this == TRIAT || this == IN_LUCRU || 
               this == IN_ASTEPTARE_CLIENT || this == ESCALADAT || this == REDESCHIS;
    }

    /**
     * Verifică dacă ticket-ul este într-un status terminal.
     */
    public boolean isTerminalStatus() {
        return this == REZOLVAT || this == INCHIS;
    }

    /**
     * Verifică dacă ticket-ul necesită acțiune imediată.
     */
    public boolean requiresAction() {
        return this == NOU || this == ESCALADAT || this == REDESCHIS;
    }
}
