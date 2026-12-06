package fr.epsi.donjon_marchand.dtos;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

// Règles vérifiées par @Valid dans ObjetController (création et modification)
public record ObjetDto(
        // pas de règle : l'id est ignoré à la création, il vient de l'URL à la modification
        Long id,

        @NotBlank(message = "le nom est obligatoire")
        @Size(max = 100, message = "le nom ne doit pas dépasser 100 caractères")
        String nom,

        @Size(max = 500, message = "la description ne doit pas dépasser 500 caractères")
        String description,

        @NotNull(message = "le prix est obligatoire")
        @PositiveOrZero(message = "le prix ne peut pas être négatif")
        BigDecimal prix,

        @NotNull(message = "la quantité en stock est obligatoire")
        @PositiveOrZero(message = "la quantité en stock ne peut pas être négative")
        Integer quantiteStock
) {
}
