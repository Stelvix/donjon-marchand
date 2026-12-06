package fr.epsi.donjon_marchand.Controller;

import fr.epsi.donjon_marchand.Service.CommandeService;
import fr.epsi.donjon_marchand.dtos.CommandeDtos;
import fr.epsi.donjon_marchand.dtos.CreationCommandeDto;
import fr.epsi.donjon_marchand.dtos.ModificationStatutDto;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/commandes")
public class CommandeController {

    private final CommandeService commandeService;

    public CommandeController(CommandeService commandeService) {
        this.commandeService = commandeService;
    }

    // créer une commande
    // @Valid : vérifie les contraintes du DTO avant d'appeler le service
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CommandeDtos createCommande(@Valid @RequestBody CreationCommandeDto commandeDtos) {
        return commandeService.creatCommande(commandeDtos);
    }

    // récupérer une commande par son ID
    @GetMapping("/{id}")
    public CommandeDtos getCommandeById(@PathVariable Long id) {
        return commandeService.getCommandeById(id);
    }

    // récupérer toutes les commandes
    @GetMapping
    public List<CommandeDtos> getAllCommandes() {
        return commandeService.getAllCommandes();
    }

    // changer le statut d'une commande
    // on ne modifie qu'une partie de la commande, son statut
    @PatchMapping("/{id}/statut")
    public CommandeDtos modifierStatut(@PathVariable Long id, @Valid @RequestBody ModificationStatutDto dto) {
        return commandeService.modifierStatut(id, dto.statut());
    }
}
