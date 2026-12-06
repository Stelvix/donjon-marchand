package fr.epsi.donjon_marchand.Exception;

public class ObjetNotFoundException extends RuntimeException {
    public ObjetNotFoundException(Long id) {
        super("Objet introuvable : " + id);
    }
}
