package org.example.customerfeedback.services.validation;

import jakarta.validation.ConstraintViolation;
import java.util.Set;

/**
 * Service pentru validarea entităților folosind Bean Validation.
 */
public interface ValidationService {

    /**
     * Validează o entitate și returnează toate violările de constrângeri.
     * @param entity Entitatea de validat
     * @return Set de violări (gol dacă e valid)
     */
    <T> Set<ConstraintViolation<T>> validate(T entity);

    /**
     * Verifică dacă o entitate este validă.
     * @param entity Entitatea de validat
     * @return true dacă e validă, false altfel
     */
    <T> boolean isValid(T entity);

    /**
     * Returnează un string cu toate erorile de validare.
     * @param entity Entitatea de validat
     * @return String formatat cu erori (gol dacă e valid)
     */
    <T> String getValidationErrors(T entity);
}
