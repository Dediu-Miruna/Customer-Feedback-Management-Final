package org.example.customerfeedback.repository;

import org.example.customerfeedback.domain.Ticket;
import org.example.customerfeedback.enums.Prioritate;
import org.example.customerfeedback.enums.TicketStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface TicketRepository extends JpaRepository<Ticket, Long> {
    
    List<Ticket> findByStatus(TicketStatus status);
    
    List<Ticket> findByPrioritate(Prioritate prioritate);
    
    List<Ticket> findByAtribuitLuiAgentId(Long agentId);
    
    List<Ticket> findByFeedbackFeedbackId(Long feedbackId);
    
    List<Ticket> findByCreatedAtBetween(LocalDateTime start, LocalDateTime end);
    
    @Query("SELECT t FROM Ticket t WHERE t.status IN :statuses")
    List<Ticket> findByStatusIn(@Param("statuses") List<TicketStatus> statuses);
    
    @Query("SELECT t FROM Ticket t WHERE t.atribuitLui IS NULL AND t.status = :status")
    List<Ticket> findUnassignedByStatus(@Param("status") TicketStatus status);
    
    @Query("SELECT COUNT(t) FROM Ticket t WHERE t.atribuitLui.agentId = :agentId AND t.status IN :activeStatuses")
    Long countActiveByAgent(@Param("agentId") Long agentId, @Param("activeStatuses") List<TicketStatus> activeStatuses);
}
