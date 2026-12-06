package fr.epsi.donjon_marchand.Service;

import fr.epsi.donjon_marchand.Exception.CommandeNotFoundException;
import fr.epsi.donjon_marchand.Exception.ObjetNotFoundException;
import fr.epsi.donjon_marchand.Repository.CommandeRepository;
import fr.epsi.donjon_marchand.Repository.ObjetRepository;
import fr.epsi.donjon_marchand.dtos.CommandeDtos;
import fr.epsi.donjon_marchand.dtos.CreationCommandeDto;
import fr.epsi.donjon_marchand.dtos.LigneCommandeDto;
import fr.epsi.donjon_marchand.models.Commande;
import fr.epsi.donjon_marchand.models.LigneCommande;
import fr.epsi.donjon_marchand.models.Objet;
import fr.epsi.donjon_marchand.models.StatutCommande;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Service
public class CommandeService {

    private final CommandeRepository commandeRepository;
    private final ObjetRepository objetRepository;

    public CommandeService(CommandeRepository commandeRepository, ObjetRepository objetRepository) {
        this.commandeRepository = commandeRepository;
        this.objetRepository = objetRepository;
    }

    @Transactional
    public CommandeDtos creatCommande(CreationCommandeDto dto) {
        Commande commande = new Commande();
        commande.setStatut(StatutCommande.EN_ATTENTE);

        List<LigneCommande> lignes = new ArrayList<>();
        BigDecimal total = BigDecimal.ZERO;

        for (CreationCommandeDto.LigneCreation ligneDto : dto.lignes()) {
            Objet objet = objetRepository.findById(ligneDto.objetId())
                    .orElseThrow(() -> new ObjetNotFoundException(ligneDto.objetId()));
            if (objet.getPrix() == null) {
                throw new IllegalArgumentException("L'objet " + objet.getId() + " n'a pas de prix");
            }

            LigneCommande ligne = new LigneCommande();
            ligne.setCommande(commande);
            ligne.setObjet(objet);
            ligne.setQuantite(ligneDto.quantite());
            ligne.setPrixUnitaire(objet.getPrix());
            lignes.add(ligne);

            total = total.add(objet.getPrix().multiply(BigDecimal.valueOf(ligneDto.quantite())));
        }

        commande.setLigneCommandes(lignes);
        commande.setPrix(total);

        Commande savedCommande = commandeRepository.save(commande);
        return versDto(savedCommande);
    }

    @Transactional(readOnly = true)
    public CommandeDtos getCommandeById(Long id) {
        Commande commande = commandeRepository.findById(id)
                .orElseThrow(() -> new CommandeNotFoundException(id));
        return versDto(commande);
    }

    @Transactional(readOnly = true)
    public List<CommandeDtos> getAllCommandes() {
        return commandeRepository.findAll().stream()
                .map(this::versDto)
                .toList();
    }

    @Transactional
    public CommandeDtos modifierStatut(Long id, StatutCommande nouveauStatut) {
        Commande commande = commandeRepository.findById(id)
                .orElseThrow(() -> new CommandeNotFoundException(id));

        commande.setStatut(nouveauStatut);

        Commande updatedCommande = commandeRepository.save(commande);
        return versDto(updatedCommande);
    }

    private CommandeDtos versDto(Commande commande) {
        CommandeDtos res = new CommandeDtos();
        res.id = commande.getId_Commande();
        res.dateCreation = commande.getDate_creation();
        res.statut = commande.getStatut();
        res.prix = commande.getPrix();

        List<LigneCommandeDto> lignes = new ArrayList<>();
        if (commande.getLigneCommandes() != null) {
            for (LigneCommande ligne : commande.getLigneCommandes()) {
                LigneCommandeDto ligneDto = new LigneCommandeDto();
                ligneDto.id = ligne.getId();
                ligneDto.objetId = ligne.getObjet().getId();
                ligneDto.nomObjet = ligne.getObjet().getNom();
                ligneDto.quantite = ligne.getQuantite();
                ligneDto.prixUnitaire = ligne.getPrixUnitaire();
                lignes.add(ligneDto);
            }
        }
        res.lignes = lignes;
        return res;
    }
}
