package fr.epsi.donjon_marchand.dtos;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;

// corps de la requête pour créer une commande : le client envoie seulement
// les objets voulus et leur quantité, le prix est calculé par le back
public record CreationCommandeDto(
        @NotEmpty(message = "une commande doit contenir au moins une ligne")
        List<@Valid LigneCreation> lignes
) {

    // une ligne de la commande : quel objet, combien
    public record LigneCreation(
            @NotNull(message = "l'objet est obligatoire")
            Long objetId,

            @Min(value = 1, message = "la quantité doit être d'au moins 1")
            int quantite
    ) {}
}
