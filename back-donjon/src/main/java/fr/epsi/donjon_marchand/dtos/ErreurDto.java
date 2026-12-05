package fr.epsi.donjon_marchand.dtos;

import java.time.OffsetDateTime;

// corps JSON renvoyé quand une erreur se produit
public record ErreurDto(int status, String erreur, String message, OffsetDateTime timestamp) {
    public ErreurDto(int status, String erreur, String message) {
        this(status, erreur, message, OffsetDateTime.now());
    }
}
