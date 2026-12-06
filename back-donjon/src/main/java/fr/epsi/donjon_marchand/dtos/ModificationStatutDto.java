package fr.epsi.donjon_marchand.dtos;

import fr.epsi.donjon_marchand.models.StatutCommande;
import jakarta.validation.constraints.NotNull;

public record ModificationStatutDto(
        @NotNull(message = "le statut est obligatoire")
        StatutCommande statut
) {}
