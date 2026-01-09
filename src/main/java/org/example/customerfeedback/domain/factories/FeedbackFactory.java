package org.example.customerfeedback.domain.factories;

import org.example.customerfeedback.domain.*;
import org.example.customerfeedback.enums.FeedbackType;

/**
 * Factory pentru crearea feedback-urilor cu toate regulile de business respectate.
 */
public class FeedbackFactory {

    /**
     * Creează un feedback complet.
     */
    public static Feedback createFeedback(Client client, Categorie categorie, 
                                          String titlu, String descriere, FeedbackType tip) {
        validateFeedbackCreation(client, categorie, titlu, descriere, tip);

        Feedback feedback = new Feedback(titlu, descriere, tip);
        feedback.setClient(client);
        feedback.setCategorie(categorie);

        client.addFeedback(feedback);

        return feedback;
    }

    /**
     * Creează un feedback cu produs asociat.
     */
    public static Feedback createFeedbackWithProduct(Client client, Categorie categorie, 
                                                      Produs produs, String titlu, 
                                                      String descriere, FeedbackType tip) {
        Feedback feedback = createFeedback(client, categorie, titlu, descriere, tip);
        feedback.setProdus(produs);
        return feedback;
    }

    /**
     * Creează un feedback de tip BUG.
     */
    public static Feedback createBugReport(Client client, Categorie categorie, 
                                           Produs produs, String titlu, String descriere) {
        return createFeedbackWithProduct(client, categorie, produs, titlu, descriere, FeedbackType.BUG);
    }

    /**
     * Creează un feedback de tip RECLAMAȚIE.
     */
    public static Feedback createComplaint(Client client, Categorie categorie, 
                                           String titlu, String descriere) {
        return createFeedback(client, categorie, titlu, descriere, FeedbackType.RECLAMATIE);
    }

    /**
     * Creează un feedback de tip SUGESTIE.
     */
    public static Feedback createSuggestion(Client client, Categorie categorie, 
                                            String titlu, String descriere) {
        return createFeedback(client, categorie, titlu, descriere, FeedbackType.SUGGESTIE);
    }

    /**
     * Creează un atașament pentru un feedback.
     */
    public static Atasament createAtasament(String numeFisier, String tipMime, Long dimensiune) {
        if (numeFisier == null || numeFisier.isBlank()) {
            throw new IllegalArgumentException("Numele fișierului este obligatoriu");
        }
        return new Atasament(numeFisier, tipMime, dimensiune);
    }

    /**
     * Validează parametrii pentru crearea unui feedback.
     */
    private static void validateFeedbackCreation(Client client, Categorie categorie, 
                                                  String titlu, String descriere, FeedbackType tip) {
        if (client == null) {
            throw new IllegalArgumentException("Clientul nu poate fi null");
        }
        if (categorie == null) {
            throw new IllegalArgumentException("Categoria nu poate fi null");
        }
        if (titlu == null || titlu.isBlank()) {
            throw new IllegalArgumentException("Titlul nu poate fi gol");
        }
        if (descriere == null || descriere.isBlank()) {
            throw new IllegalArgumentException("Descrierea nu poate fi goală");
        }
        if (tip == null) {
            throw new IllegalArgumentException("Tipul feedback-ului nu poate fi null");
        }
    }
}
