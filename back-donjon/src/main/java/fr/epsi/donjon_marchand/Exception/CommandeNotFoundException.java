package fr.epsi.donjon_marchand.Exception;

// levée quand une commande n'existe pas en base -> 404
public class CommandeNotFoundException extends RuntimeException {
    public CommandeNotFoundException(Long id) {
        super("Commande introuvable : " + id);
    }
}
