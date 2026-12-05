package fr.epsi.donjon_marchand.dtos;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

// les contraintes sont vérifiées par @Valid dans ObjetController, avant d'appeler le service
public record ObjetDto(
        Long id,

        @NotBlank(message = "le nom est obligatoire")
        String nom,

        String description,

        @NotNull(message = "le prix est obligatoire")
        @DecimalMin(value = "0", message = "le prix ne peut pas être négatif")
        BigDecimal prix,

        @NotNull(message = "la quantité en stock est obligatoire")
        @Min(value = 0, message = "la quantité en stock ne peut pas être négative")
        Integer quantiteStock
) {
}
