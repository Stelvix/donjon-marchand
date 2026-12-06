package fr.epsi.donjon_marchand.Exception;

import fr.epsi.donjon_marchand.dtos.ErreurDto;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.util.stream.Collectors;

// Gestionnaire d'erreurs commun pour les controleurs (Commande et Objet)
@RestControllerAdvice
public class GestionnaireErreurs {

    private static final Logger log = LoggerFactory.getLogger(GestionnaireErreurs.class);

    // commande inexistante
    @ExceptionHandler(CommandeNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ErreurDto commandeIntrouvable(CommandeNotFoundException e) {
        return new ErreurDto(404, "Not Found", e.getMessage());
    }

    // objet inexistant
    @ExceptionHandler(ObjetNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ErreurDto objetIntrouvable(ObjetNotFoundException e) {
        return new ErreurDto(404, "Not Found", e.getMessage());
    }

    // @Valid non respecté
    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ErreurDto validationEchouee(MethodArgumentNotValidException e) {
        String message = e.getBindingResult().getFieldErrors().stream()
                .map(erreur -> erreur.getField() + " : " + erreur.getDefaultMessage())
                .collect(Collectors.joining(", "));
        return new ErreurDto(400, "Bad Request", message);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ErreurDto donneesInvalides(IllegalArgumentException e) {
        return new ErreurDto(400, "Bad Request", e.getMessage());
    }

    // JSON mal formé
    @ExceptionHandler(HttpMessageNotReadableException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ErreurDto jsonInvalide(HttpMessageNotReadableException e) {
        return new ErreurDto(400, "Bad Request", "Corps de la requête invalide");
    }

    // id pas un nombre
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ErreurDto parametreInvalide(MethodArgumentTypeMismatchException e) {
        return new ErreurDto(400, "Bad Request", "Paramètre invalide : " + e.getName());
    }

    // route inconnue
    @ExceptionHandler(NoResourceFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ErreurDto routeIntrouvable(NoResourceFoundException e) {
        return new ErreurDto(404, "Not Found", "Route introuvable");
    }

    // méthode HTTP non prévue -> 405
    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    @ResponseStatus(HttpStatus.METHOD_NOT_ALLOWED)
    public ErreurDto methodeNonAutorisee(HttpRequestMethodNotSupportedException e) {
        return new ErreurDto(405, "Method Not Allowed", "Méthode " + e.getMethod() + " non autorisée");
    }

    // On ne doit pas supprimer un objet déjà commander
    @ExceptionHandler(DataIntegrityViolationException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public ErreurDto conflitBase(DataIntegrityViolationException e) {
        return new ErreurDto(409, "Conflict", "Action impossible : cet élément est utilisé ailleurs (ex : objet présent dans une commande)");
    }

    // toute autre erreur -> 500, sans détails techniques
    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public ErreurDto erreurInterne(Exception e) {
        log.error("Erreur inattendue", e);
        return new ErreurDto(500, "Internal Server Error", "Une erreur interne est survenue");
    }
}
