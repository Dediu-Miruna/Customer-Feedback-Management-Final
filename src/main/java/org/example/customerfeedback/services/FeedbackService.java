package org.example.customerfeedback.services;

import org.example.customerfeedback.domain.*;
import org.example.customerfeedback.domain.factories.FeedbackFactory;
import org.example.customerfeedback.domain.factories.TicketFactory;
import org.example.customerfeedback.dto.FeedbackDTO;
import org.example.customerfeedback.dto.EntityMapper;
import org.example.customerfeedback.enums.FeedbackType;
import org.example.customerfeedback.repository.*;
import org.example.customerfeedback.services.validation.ValidationService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class FeedbackService {

    private final FeedbackRepository feedbackRepository;
    private final ClientRepository clientRepository;
    private final ProdusRepository produsRepository;
    private final CategorieRepository categorieRepository;
    private final TicketRepository ticketRepository;
    private final EntityMapper mapper;
    private final ValidationService validationService;

    public FeedbackService(FeedbackRepository feedbackRepository,
                           ClientRepository clientRepository,
                           ProdusRepository produsRepository,
                           CategorieRepository categorieRepository,
                           TicketRepository ticketRepository,
                           EntityMapper mapper,
                           ValidationService validationService) {
        this.feedbackRepository = feedbackRepository;
        this.clientRepository = clientRepository;
        this.produsRepository = produsRepository;
        this.categorieRepository = categorieRepository;
        this.ticketRepository = ticketRepository;
        this.mapper = mapper;
        this.validationService = validationService;
    }

    public FeedbackDTO adaugaFeedback(FeedbackDTO dto) {
        Client client = clientRepository.findById(dto.getClientId())
                .orElseThrow(() -> new RuntimeException("Clientul nu există: " + dto.getClientId()));

        Categorie categorie = categorieRepository.findById(dto.getCategorieId())
                .orElseThrow(() -> new RuntimeException("Categoria nu există: " + dto.getCategorieId()));

        Produs produs = null;
        if (dto.getProdusId() != null) {
            produs = produsRepository.findById(dto.getProdusId())
                    .orElseThrow(() -> new RuntimeException("Produsul nu există: " + dto.getProdusId()));
        }

        // Folosim Factory pentru creare
        Feedback feedback;
        if (produs != null) {
            feedback = FeedbackFactory.createFeedbackWithProduct(
                    client, categorie, produs, dto.getTitlu(), dto.getDescriere(), dto.getTip()
            );
        } else {
            feedback = FeedbackFactory.createFeedback(
                    client, categorie, dto.getTitlu(), dto.getDescriere(), dto.getTip()
            );
        }
        
        feedback.setSource(dto.getSource());

        if (!validationService.isValid(feedback)) {
            throw new IllegalArgumentException(validationService.getValidationErrors(feedback));
        }

        Feedback saved = feedbackRepository.save(feedback);

        // Creare automată ticket dacă tipul necesită
        if (feedback.needsTicket()) {
            Ticket ticket = TicketFactory.createTicketFromFeedback(saved);
            ticketRepository.save(ticket);
        }

        return mapper.toDTO(saved);
    }

    @Transactional(readOnly = true)
    public FeedbackDTO getFeedback(Long id) {
        return feedbackRepository.findById(id)
                .map(mapper::toDTO)
                .orElseThrow(() -> new RuntimeException("Feedback-ul nu există: " + id));
    }

    @Transactional(readOnly = true)
    public List<FeedbackDTO> getToateFeedback() {
        return feedbackRepository.findAll().stream()
                .map(mapper::toDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<FeedbackDTO> getFeedbackByClient(Long clientId) {
        return feedbackRepository.findByClientClientId(clientId).stream()
                .map(mapper::toDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<FeedbackDTO> getFeedbackByTip(FeedbackType tip) {
        return feedbackRepository.findByTip(tip).stream()
                .map(mapper::toDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<FeedbackDTO> getFeedbackByCategorie(Long categorieId) {
        return feedbackRepository.findByCategorieCategorieId(categorieId).stream()
                .map(mapper::toDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<FeedbackDTO> getFeedbackByPeriod(LocalDateTime start, LocalDateTime end) {
        return feedbackRepository.findByCreatedAtBetween(start, end).stream()
                .map(mapper::toDTO)
                .collect(Collectors.toList());
    }

    public void stergeFeedback(Long id) {
        if (!feedbackRepository.existsById(id)) {
            throw new RuntimeException("Feedback-ul nu există: " + id);
        }
        feedbackRepository.deleteById(id);
    }
}
