package org.example.customerfeedback.repository;

import org.example.customerfeedback.domain.Comentariu;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ComentariuRepository extends JpaRepository<Comentariu, Long> {
    
    List<Comentariu> findByTicketTicketIdOrderByCreatedAtDesc(Long ticketId);
    
    List<Comentariu> findByAutor(String autor);
    
    List<Comentariu> findByIsInternalFalse();
}
