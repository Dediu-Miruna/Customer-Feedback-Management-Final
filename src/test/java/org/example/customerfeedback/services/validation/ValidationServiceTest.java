package org.example.customerfeedback.services.validation;

import jakarta.validation.ConstraintViolation;
import org.example.customerfeedback.domain.*;
import org.example.customerfeedback.enums.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

class ValidationServiceTest {

    private ValidationService validationService;

    @BeforeEach
    void setUp() {
        validationService = new ValidationServiceImpl();
    }

    @Test
    void testValidClient() {
        // Given
        Client client = new Client("Ion Popescu", "ion.popescu@email.com", false);
        client.setTelefon("+40721234567");

        // When
        Set<ConstraintViolation<Client>> violations = validationService.validate(client);

        // Then
        assertThat(violations).isEmpty();
        assertThat(validationService.isValid(client)).isTrue();
    }

    @Test
    void testClientWithInvalidEmail() {
        // Given
        Client client = new Client("Ion Popescu", "invalid-email", false);

        // When
        Set<ConstraintViolation<Client>> violations = validationService.validate(client);

        // Then
        assertThat(violations).isNotEmpty();
        assertThat(validationService.isValid(client)).isFalse();
        assertThat(validationService.getValidationErrors(client))
                .contains("email");
    }

    @Test
    void testClientWithMissingName() {
        // Given
        Client client = new Client();
        client.setEmail("test@email.com");

        // When
        Set<ConstraintViolation<Client>> violations = validationService.validate(client);

        // Then
        assertThat(violations).isNotEmpty();
        assertThat(validationService.getValidationErrors(client))
                .contains("nume");
    }

    @Test
    void testValidAgent() {
        // Given
        Agent agent = new Agent("Alexandru Dan", "alex@support.com", true);
        agent.setDepartament("Suport Tehnic");
        agent.setMaxTickets(10);

        // When & Then
        assertThat(validationService.isValid(agent)).isTrue();
    }

    @Test
    void testAgentWithInvalidMaxTickets() {
        // Given
        Agent agent = new Agent("Alexandru Dan", "alex@support.com", true);
        agent.setMaxTickets(100); // Max allowed is 50

        // When
        Set<ConstraintViolation<Agent>> violations = validationService.validate(agent);

        // Then
        assertThat(violations).isNotEmpty();
    }

    @Test
    void testValidFeedback() {
        // Given
        Client client = new Client("Test Client", "test@email.com", false);
        Categorie categorie = new Categorie("Test", Prioritate.MEDIE);
        
        Feedback feedback = new Feedback(
            "Titlu feedback valid", 
            "Descrierea feedback-ului trebuie să fie destul de lungă", 
            FeedbackType.BUG
        );
        feedback.setClient(client);
        feedback.setCategorie(categorie);

        // When & Then
        assertThat(validationService.isValid(feedback)).isTrue();
    }

    @Test
    void testFeedbackWithShortDescription() {
        // Given
        Client client = new Client("Test", "test@email.com", false);
        Categorie categorie = new Categorie("Test", Prioritate.MEDIE);
        
        Feedback feedback = new Feedback("Titlu valid", "Scurt", FeedbackType.BUG);
        feedback.setClient(client);
        feedback.setCategorie(categorie);

        // When
        Set<ConstraintViolation<Feedback>> violations = validationService.validate(feedback);

        // Then
        assertThat(violations).isNotEmpty();
        assertThat(validationService.getValidationErrors(feedback))
                .contains("descriere");
    }

    @Test
    void testValidTicket() {
        // Given
        Client client = new Client("Test", "test@email.com", false);
        Categorie categorie = new Categorie("Test", Prioritate.MEDIE);
        Feedback feedback = new Feedback("Titlu", "Descriere suficient de lunga", FeedbackType.BUG);
        feedback.setClient(client);
        feedback.setCategorie(categorie);

        Ticket ticket = new Ticket(TicketStatus.NOU, Prioritate.MEDIE, feedback);

        // When & Then
        assertThat(validationService.isValid(ticket)).isTrue();
    }
}
