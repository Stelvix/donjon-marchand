package fr.epsi.donjon_marchand.Controller;

import fr.epsi.donjon_marchand.Service.CommandeService;
import fr.epsi.donjon_marchand.dtos.CommandeDtos;
import fr.epsi.donjon_marchand.dtos.CreationCommandeDto;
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
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CommandeDtos createCommande(@RequestBody CreationCommandeDto commandeDtos) {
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

    // Mise à jour d'une commande
    @PutMapping("/{id}")
    public CommandeDtos updateCommande(@PathVariable Long id, @RequestBody CommandeDtos commandeDtos) {
        return commandeService.updateCommande(id, commandeDtos);
    }
}
