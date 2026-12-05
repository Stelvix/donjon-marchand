package fr.epsi.donjon_marchand.Controller;

import fr.epsi.donjon_marchand.Exception.CommandeNotFoundException;
import fr.epsi.donjon_marchand.Exception.ObjetNotFoundException;
import fr.epsi.donjon_marchand.Service.CommandeService;
import fr.epsi.donjon_marchand.dtos.CommandeDtos;
import fr.epsi.donjon_marchand.dtos.CreationCommandeDto;
import fr.epsi.donjon_marchand.dtos.ErreurDto;
import fr.epsi.donjon_marchand.dtos.ModificationStatutDto;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/commandes")
public class CommandeController {

    private static final Logger log = LoggerFactory.getLogger(CommandeController.class);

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

    // commande inexistante -> 404
    @ExceptionHandler(CommandeNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ErreurDto commandeIntrouvable(CommandeNotFoundException e) {
        return new ErreurDto(404, "Not Found", e.getMessage());
    }

    // objet de la commande inexistant -> 404
    @ExceptionHandler(ObjetNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ErreurDto objetIntrouvable(ObjetNotFoundException e) {
        return new ErreurDto(404, "Not Found", e.getMessage());
    }

    // contraintes @Valid non respectées -> 400, avec la liste des champs en erreur
    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ErreurDto validationEchouee(MethodArgumentNotValidException e) {
        String message = e.getBindingResult().getFieldErrors().stream()
                .map(erreur -> erreur.getField() + " : " + erreur.getDefaultMessage())
                .collect(Collectors.joining(", "));
        return new ErreurDto(400, "Bad Request", message);
    }

    // données invalides (prix négatif, champ obligatoire manquant...)
    @ExceptionHandler(IllegalArgumentException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ErreurDto donneesInvalides(IllegalArgumentException e) {
        return new ErreurDto(400, "Bad Request", e.getMessage());
    }

    // JSON mal formé ou valeur impossible -> 400
    @ExceptionHandler(HttpMessageNotReadableException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ErreurDto jsonInvalide(HttpMessageNotReadableException e) {
        return new ErreurDto(400, "Bad Request", "Corps de la requête invalide");
    }

    // id dans l'URL qui n'est pas un nombre (ex : /api/commandes/abc) -> 400
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ErreurDto parametreInvalide(MethodArgumentTypeMismatchException e) {
        return new ErreurDto(400, "Bad Request", "Paramètre invalide : " + e.getName());
    }

    // toute autre erreur imprévue -> 500, sans exposer les détails techniques
    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public ErreurDto erreurInterne(Exception e) {
        log.error("Erreur inattendue", e);
        return new ErreurDto(500, "Internal Server Error", "Une erreur interne est survenue");
    }
}
