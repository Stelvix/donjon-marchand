package fr.epsi.donjon_marchand.Exception;

// levée quand un objet demandé n'existe pas en base -> 404
public class ObjetNotFoundException extends RuntimeException {
    public ObjetNotFoundException(Long id) {
        super("Objet introuvable : " + id);
    }
}
