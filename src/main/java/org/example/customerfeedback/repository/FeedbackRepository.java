package org.example.customerfeedback.repository;

import org.example.customerfeedback.domain.Feedback;
import org.example.customerfeedback.enums.FeedbackType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface FeedbackRepository extends JpaRepository<Feedback, Long> {
    
    List<Feedback> findByClientClientId(Long clientId);
    
    List<Feedback> findByTip(FeedbackType tip);
    
    List<Feedback> findByCategorieCategorieId(Long categorieId);
    
    List<Feedback> findByProdusProdusId(Long produsId);
    
    List<Feedback> findByCreatedAtBetween(LocalDateTime start, LocalDateTime end);
    
    List<Feedback> findBySentimentScoreGreaterThanEqual(Integer score);
    
    List<Feedback> findBySentimentScoreLessThan(Integer score);
}
