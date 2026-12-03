package fr.epsi.donjon_marchand.dtos;

import java.math.BigDecimal;

// corps de la requête pour créer une commande : seul le prix est fourni par le client
public class CreationCommandeDto {
    public BigDecimal prix;
}
