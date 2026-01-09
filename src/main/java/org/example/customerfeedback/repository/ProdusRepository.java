package org.example.customerfeedback.repository;

import org.example.customerfeedback.domain.Produs;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProdusRepository extends JpaRepository<Produs, Long> {
    
    Optional<Produs> findByNume(String nume);
    
    List<Produs> findByActivTrue();
    
    List<Produs> findByNumeContainingIgnoreCase(String nume);
}
