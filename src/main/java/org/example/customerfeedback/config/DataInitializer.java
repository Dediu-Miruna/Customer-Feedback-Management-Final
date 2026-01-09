package org.example.customerfeedback.config;

import org.example.customerfeedback.domain.*;
import org.example.customerfeedback.domain.factories.TicketFactory;
import org.example.customerfeedback.enums.*;
import org.example.customerfeedback.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

/**
 * Inițializează baza de date cu date de test la pornirea aplicației.
 */
@Component
public class DataInitializer implements CommandLineRunner {

    private final CategorieRepository categorieRepository;
    private final ProdusRepository produsRepository;
    private final ClientRepository clientRepository;
    private final AgentRepository agentRepository;
    private final FeedbackRepository feedbackRepository;
    private final TicketRepository ticketRepository;

    public DataInitializer(CategorieRepository categorieRepository,
                           ProdusRepository produsRepository,
                           ClientRepository clientRepository,
                           AgentRepository agentRepository,
                           FeedbackRepository feedbackRepository,
                           TicketRepository ticketRepository) {
        this.categorieRepository = categorieRepository;
        this.produsRepository = produsRepository;
        this.clientRepository = clientRepository;
        this.agentRepository = agentRepository;
        this.feedbackRepository = feedbackRepository;
        this.ticketRepository = ticketRepository;
    }

    @Override
    public void run(String... args) {
        // Verifică dacă baza de date este deja populată
        if (categorieRepository.count() > 0) {
            System.out.println(" Baza de date este deja populată. Se omite inițializarea.");
            return;
        }

        System.out.println("🚀 Inițializare date de test...");

        // === CATEGORII ===
        Categorie catTehnic = new Categorie("Tehnic", Prioritate.RIDICATA);
        catTehnic.setDescriere("Probleme tehnice și bug-uri");
        categorieRepository.save(catTehnic);

        Categorie catFacturare = new Categorie("Facturare", Prioritate.MEDIE);
        catFacturare.setDescriere("Probleme legate de facturare");
        categorieRepository.save(catFacturare);

        Categorie catGeneral = new Categorie("General", Prioritate.SCAZUTA);
        catGeneral.setDescriere("Întrebări generale");
        categorieRepository.save(catGeneral);

        Categorie catSugestii = new Categorie("Sugestii", Prioritate.SCAZUTA);
        catSugestii.setDescriere("Sugestii de îmbunătățire");
        categorieRepository.save(catSugestii);

        System.out.println("✅ Categorii create: 4");

        // === PRODUSE ===
        Produs prodCRM = new Produs("CRM Pro", "2.5.0", LocalDate.of(2024, 1, 15));
        prodCRM.setDescriere("Sistem CRM pentru companii");
        produsRepository.save(prodCRM);

        Produs prodERP = new Produs("ERP Suite", "1.0.0", LocalDate.of(2024, 3, 1));
        prodERP.setDescriere("Suite ERP integrat");
        produsRepository.save(prodERP);

        Produs prodMobile = new Produs("Mobile App", "3.2.1", LocalDate.of(2024, 2, 20));
        prodMobile.setDescriere("Aplicație mobilă");
        produsRepository.save(prodMobile);

        System.out.println(" Produse create: 3");

        // === CLIENȚI ===
        Client client1 = new Client("Ion Popescu", "ion.popescu@email.com", false);
        client1.setTelefon("+40721234567");
        clientRepository.save(client1);

        Client client2 = new Client("Maria Ionescu", "maria.ionescu@email.com", false);
        client2.setTelefon("+40722345678");
        clientRepository.save(client2);

        Client client3 = new Client("Andrei Vasilescu", "andrei.v@email.com", false);
        client3.setTelefon("+40723456789");
        clientRepository.save(client3);

        System.out.println(" Clienți creați: 3");

        // === AGENȚI ===
        Agent agent1 = new Agent("Alexandru Dan", "alex.dan@support.com", true);
        agent1.setDepartament("Suport Tehnic");
        agent1.setDataAngajare(LocalDate.of(2023, 1, 15));
        agent1.setMaxTickets(10);
        agentRepository.save(agent1);

        Agent agent2 = new Agent("Elena Mihai", "elena.mihai@support.com", true);
        agent2.setDepartament("Suport General");
        agent2.setDataAngajare(LocalDate.of(2023, 6, 1));
        agent2.setMaxTickets(15);
        agentRepository.save(agent2);

        Agent agent3 = new Agent("Andrei Popa", "andrei.popa@support.com", true);
        agent3.setDepartament("Suport Tehnic");
        agent3.setDataAngajare(LocalDate.of(2024, 1, 10));
        agent3.setMaxTickets(8);
        agentRepository.save(agent3);

        System.out.println("✅ Agenți creați: 3");

        // === FEEDBACK-URI ===
        
        // Feedback 1 - BUG (necesită ticket automat)
        Feedback fb1 = new Feedback(
            "Aplicația se blochează la export",
            "Când deschid modulul de rapoarte și încerc să export în PDF, aplicația se închide forțat. " +
            "Am încercat să reinstalez dar problema persistă. Versiunea: 2.5.0",
            FeedbackType.BUG
        );
        fb1.setClient(client1);
        fb1.setCategorie(catTehnic);
        fb1.setProdus(prodCRM);
        fb1.setSource("web");
        fb1.setSentimentScore(25);
        feedbackRepository.save(fb1);

        // Feedback 2 - SUGESTIE
        Feedback fb2 = new Feedback(
            "Sugestie: Export în Excel",
            "Ar fi foarte util să existe opțiunea de export în format Excel pentru toate rapoartele din sistem. " +
            "Momentan trebuie să copiem manual datele.",
            FeedbackType.SUGGESTIE
        );
        fb2.setClient(client2);
        fb2.setCategorie(catSugestii);
        fb2.setProdus(prodCRM);
        fb2.setSource("email");
        fb2.setSentimentScore(70);
        feedbackRepository.save(fb2);

        // Feedback 3 - RECLAMAȚIE
        Feedback fb3 = new Feedback(
            "Problemă cu factura",
            "Nu am primit factura pe luna trecută, deși plata a fost procesată cu succes. " +
            "Am verificat și în spam dar nu am găsit nimic. Vă rog să verificați.",
            FeedbackType.RECLAMATIE
        );
        fb3.setClient(client1);
        fb3.setCategorie(catFacturare);
        fb3.setSource("telefon");
        fb3.setSentimentScore(30);
        feedbackRepository.save(fb3);

        // Feedback 4 - LAUDĂ
        Feedback fb4 = new Feedback(
            "Aplicație excelentă!",
            "Sunt foarte mulțumit de serviciile voastre! Aplicația mobilă merge perfect și " +
            "suportul tehnic a răspuns foarte rapid la întrebările mele. Felicitări echipei!",
            FeedbackType.LAUDA
        );
        fb4.setClient(client2);
        fb4.setCategorie(catGeneral);
        fb4.setProdus(prodMobile);
        fb4.setSource("web");
        fb4.setSentimentScore(95);
        feedbackRepository.save(fb4);

        // Feedback 5 - ÎNTREBARE
        Feedback fb5 = new Feedback(
            "Întrebare despre integrare API",
            "Cum pot integra sistemul CRM cu platforma noastră de email marketing? " +
            "Există documentație pentru API-ul de integrare?",
            FeedbackType.INTREBARE
        );
        fb5.setClient(client3);
        fb5.setCategorie(catTehnic);
        fb5.setProdus(prodCRM);
        fb5.setSource("chat");
        fb5.setSentimentScore(60);
        feedbackRepository.save(fb5);

        // Feedback 6 - BUG
        Feedback fb6 = new Feedback(
            "Eroare la sincronizare date",
            "Datele din aplicația mobilă nu se sincronizează corect cu versiunea web. " +
            "Am pierdut câteva înregistrări importante.",
            FeedbackType.BUG
        );
        fb6.setClient(client3);
        fb6.setCategorie(catTehnic);
        fb6.setProdus(prodMobile);
        fb6.setSource("email");
        fb6.setSentimentScore(20);
        feedbackRepository.save(fb6);

        System.out.println("✅ Feedback-uri create: 6");

        // === TICKETE ===
        
        // Ticket 1 - NOU (din feedback bug)
        Ticket ticket1 = TicketFactory.createTicketFromFeedback(fb1);
        ticketRepository.save(ticket1);

        // Ticket 2 - TRIAT (din reclamație)
        Ticket ticket2 = TicketFactory.createTicket(fb3, Prioritate.MEDIE);
        ticket2.changeStatus(TicketStatus.TRIAT, "System");
        ticketRepository.save(ticket2);

        // Ticket 3 - IN_LUCRU (atribuit unui agent)
        Ticket ticket3 = TicketFactory.createTicket(fb5, Prioritate.SCAZUTA);
        ticket3.changeStatus(TicketStatus.TRIAT, "System");
        ticket3.setAtribuitLui(agent1);
        ticket3.changeStatus(TicketStatus.IN_LUCRU, "System");
        ticketRepository.save(ticket3);

        // Ticket 4 - din bug sincronizare
        Ticket ticket4 = TicketFactory.createTicketFromFeedback(fb6);
        ticketRepository.save(ticket4);

        System.out.println("✅ Tickete create: 4");

        System.out.println(" Inițializarea datelor de test s-a finalizat cu succes!");
        System.out.println(" Statistici:");
        System.out.println("   - Categorii: " + categorieRepository.count());
        System.out.println("   - Produse: " + produsRepository.count());
        System.out.println("   - Clienți: " + clientRepository.count());
        System.out.println("   - Agenți: " + agentRepository.count());
        System.out.println("   - Feedback-uri: " + feedbackRepository.count());
        System.out.println("   - Tickete: " + ticketRepository.count());
    }
}
