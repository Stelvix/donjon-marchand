package fr.epsi.donjon_marchand.dtos;

import java.math.BigDecimal;

public record ObjetDto(
        Long id,
        String nom,
        String description,
        BigDecimal prix,
        Integer quantiteStock
) {
}
