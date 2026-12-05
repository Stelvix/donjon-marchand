package fr.epsi.donjon_marchand.models;

import jakarta.persistence.*;

import java.math.BigDecimal;

@Entity
@Table(name = "LigneCommande")
public class LigneCommande {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    public Objet objet;

    @ManyToOne
    public Commande commande;

    @Column(name = "quantite")
    public int quantite;

    // prix de l'objet copié au moment de la commande : il ne bouge plus
    // même si le marchand change ensuite le prix de l'objet au catalogue
    @Column(name = "prix_unitaire", nullable = false)
    private BigDecimal prixUnitaire;

    public BigDecimal getPrixUnitaire() {
        return prixUnitaire;
    }

    public void setPrixUnitaire(BigDecimal prixUnitaire) {
        this.prixUnitaire = prixUnitaire;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Objet getObjet() {
        return objet;
    }

    public void setObjet(Objet objet) {
        this.objet = objet;
    }

    public Commande getCommande() {
        return commande;
    }

    public void setCommande(Commande commande) {
        this.commande = commande;
    }

    public int getQuantite() {
        return quantite;
    }

    public void setQuantite(int quantite) {
        this.quantite = quantite;
    }
}
