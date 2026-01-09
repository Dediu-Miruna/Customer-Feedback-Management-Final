package org.example.customerfeedback.dto;

import jakarta.validation.constraints.*;
import java.time.LocalDateTime;

public class ComentariuDTO {

    private Long comentariuId;

    @NotBlank(message = "Autorul este obligatoriu")
    @Size(max = 100, message = "Numele autorului nu poate depăși 100 caractere")
    private String autor;

    @NotBlank(message = "Textul comentariului este obligatoriu")
    @Size(min = 1, max = 2000, message = "Comentariul trebuie să aibă între 1 și 2000 caractere")
    private String text;

    private LocalDateTime createdAt;
    
    private Boolean isInternal;

    // Constructori
    public ComentariuDTO() {}

    public ComentariuDTO(Long comentariuId, String autor, String text, LocalDateTime createdAt) {
        this.comentariuId = comentariuId;
        this.autor = autor;
        this.text = text;
        this.createdAt = createdAt;
    }

    public ComentariuDTO(Long comentariuId, String autor, String text, 
                         LocalDateTime createdAt, Boolean isInternal) {
        this(comentariuId, autor, text, createdAt);
        this.isInternal = isInternal;
    }

    // Getters și Setters
    public Long getComentariuId() { return comentariuId; }
    public void setComentariuId(Long comentariuId) { this.comentariuId = comentariuId; }

    public String getAutor() { return autor; }
    public void setAutor(String autor) { this.autor = autor; }

    public String getText() { return text; }
    public void setText(String text) { this.text = text; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public Boolean getIsInternal() { return isInternal; }
    public void setIsInternal(Boolean isInternal) { this.isInternal = isInternal; }
}
