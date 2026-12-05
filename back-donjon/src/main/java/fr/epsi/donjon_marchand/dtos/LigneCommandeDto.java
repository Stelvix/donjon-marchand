package fr.epsi.donjon_marchand.dtos;

import java.math.BigDecimal;

// une ligne de commande renvoyée au front
public class LigneCommandeDto {
    public Long id;
    public Long objetId;
    public String nomObjet;
    public int quantite;
    // prix figé au moment de la commande
    public BigDecimal prixUnitaire;
}
