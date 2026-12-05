package fr.epsi.donjon_marchand.dtos;

import fr.epsi.donjon_marchand.models.StatutCommande;
import jakarta.validation.constraints.NotNull;

// corps de la requête pour changer le statut d'une commande : seul le statut est modifiable
public record ModificationStatutDto(
        @NotNull(message = "le statut est obligatoire")
        StatutCommande statut
) {}
