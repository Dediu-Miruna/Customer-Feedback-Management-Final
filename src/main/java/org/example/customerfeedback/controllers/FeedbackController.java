package org.example.customerfeedback.controllers;

import jakarta.validation.Valid;
import org.example.customerfeedback.dto.FeedbackDTO;
import org.example.customerfeedback.enums.FeedbackType;
import org.example.customerfeedback.services.FeedbackService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/feedbacks")
public class FeedbackController {

    private final FeedbackService feedbackService;

    public FeedbackController(FeedbackService feedbackService) {
        this.feedbackService = feedbackService;
    }

    @PostMapping
    public ResponseEntity<FeedbackDTO> adaugaFeedback(@Valid @RequestBody FeedbackDTO dto) {
        FeedbackDTO created = feedbackService.adaugaFeedback(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @GetMapping("/{id}")
    public ResponseEntity<FeedbackDTO> getFeedback(@PathVariable Long id) {
        return ResponseEntity.ok(feedbackService.getFeedback(id));
    }

    @GetMapping
    public ResponseEntity<List<FeedbackDTO>> getToate() {
        return ResponseEntity.ok(feedbackService.getToateFeedback());
    }

    @GetMapping("/client/{clientId}")
    public ResponseEntity<List<FeedbackDTO>> getFeedbackByClient(@PathVariable Long clientId) {
        return ResponseEntity.ok(feedbackService.getFeedbackByClient(clientId));
    }

    @GetMapping("/tip/{tip}")
    public ResponseEntity<List<FeedbackDTO>> getFeedbackByTip(@PathVariable FeedbackType tip) {
        return ResponseEntity.ok(feedbackService.getFeedbackByTip(tip));
    }

    @GetMapping("/categorie/{categorieId}")
    public ResponseEntity<List<FeedbackDTO>> getFeedbackByCategorie(@PathVariable Long categorieId) {
        return ResponseEntity.ok(feedbackService.getFeedbackByCategorie(categorieId));
    }

    @GetMapping("/perioada")
    public ResponseEntity<List<FeedbackDTO>> getFeedbackByPeriod(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime start,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime end) {
        return ResponseEntity.ok(feedbackService.getFeedbackByPeriod(start, end));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> stergeFeedback(@PathVariable Long id) {
        feedbackService.stergeFeedback(id);
        return ResponseEntity.noContent().build();
    }
}
