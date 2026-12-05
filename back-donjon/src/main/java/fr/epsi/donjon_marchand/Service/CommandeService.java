package fr.epsi.donjon_marchand.Service;

import fr.epsi.donjon_marchand.Exception.CommandeNotFoundException;
import fr.epsi.donjon_marchand.Repository.CommandeRepository;
import fr.epsi.donjon_marchand.dtos.CommandeDtos;
import fr.epsi.donjon_marchand.dtos.CreationCommandeDto;
import fr.epsi.donjon_marchand.dtos.LigneCommandeDto;
import fr.epsi.donjon_marchand.models.Commande;
import fr.epsi.donjon_marchand.models.LigneCommande;
import fr.epsi.donjon_marchand.models.StatutCommande;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class CommandeService {

    private final CommandeRepository commandeRepository;

    public CommandeService(CommandeRepository commandeRepository) {
        this.commandeRepository = commandeRepository;
    }

    // creer une commande
    public CommandeDtos creatCommande(CreationCommandeDto commandeDtos) {
        OffsetDateTime DateActuelle = OffsetDateTime.now();
        Commande Newcommande = new Commande();

        verifierPrix(commandeDtos.prix);
        Newcommande.setStatut(StatutCommande.EN_ATTENTE);
        Newcommande.setPrix(commandeDtos.prix != null ? commandeDtos.prix : BigDecimal.ZERO);
        Newcommande.setDate_creation(DateActuelle);
        Commande savedCommande = commandeRepository.save(Newcommande);

        CommandeDtos res = new CommandeDtos();
        res.id = savedCommande.getId_Commande();
        res.dateCreation = savedCommande.getDate_creation();
        res.statut = savedCommande.getStatut();
        res.prix = savedCommande.getPrix();
        return res;
    }

    // récupérer une commande par son ID
    public CommandeDtos getCommandeById(Long id) {
        Commande commande = commandeRepository.findById(id)
                .orElseThrow(() -> new CommandeNotFoundException(id));

        CommandeDtos res = new CommandeDtos();
        res.id = commande.getId_Commande();
        res.dateCreation = commande.getDate_creation();
        res.statut = commande.getStatut();
        res.prix = commande.getPrix();
        return res;
    }

    // Get all commandes
    public List<CommandeDtos> getAllCommandes() {
        List<Commande> commandes = commandeRepository.findAll();
        return commandes.stream().map(commande -> {
            CommandeDtos res = new CommandeDtos();
            res.id = commande.getId_Commande();
            res.dateCreation = commande.getDate_creation();
            res.statut = commande.getStatut();
            res.prix = commande.getPrix();
            return res;
        }).collect(Collectors.toList());
    }

    // Update une commande
    public CommandeDtos updateCommande(Long id, CommandeDtos commandeDtos) {
        Commande commande = commandeRepository.findById(id)
                .orElseThrow(() -> new CommandeNotFoundException(id));

        // statut et prix sont obligatoires en base
        if (commandeDtos.statut == null) {
            throw new IllegalArgumentException("Le statut est obligatoire");
        }
        if (commandeDtos.prix == null) {
            throw new IllegalArgumentException("Le prix est obligatoire");
        }
        verifierPrix(commandeDtos.prix);

        commande.setStatut(commandeDtos.statut);
        commande.setPrix(commandeDtos.prix);
        Commande updatedCommande = commandeRepository.save(commande);
        CommandeDtos res = new CommandeDtos();
        res.id = updatedCommande.getId_Commande();
        res.dateCreation = updatedCommande.getDate_creation();
        res.statut = updatedCommande.getStatut();
        res.prix = updatedCommande.getPrix();
        return res;
    }

    // un prix ne peut pas être négatif
    private void verifierPrix(BigDecimal prix) {
        if (prix != null && prix.signum() < 0) {
            throw new IllegalArgumentException("Le prix ne peut pas être négatif");
        }
    }
}
