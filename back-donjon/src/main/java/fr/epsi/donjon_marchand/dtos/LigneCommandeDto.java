package fr.epsi.donjon_marchand.dtos;

import java.math.BigDecimal;

public class LigneCommandeDto {
    public Long id;
    public Long objetId;
    public String nomObjet;
    public int quantite;
    public BigDecimal prixUnitaire;
}
