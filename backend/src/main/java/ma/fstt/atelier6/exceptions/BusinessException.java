package ma.fstt.atelier6.exceptions;

/** Erreur fonctionnelle (doublon, regle metier violee...). */
public class BusinessException extends RuntimeException {
    public BusinessException(String message) {
        super(message);
    }
}
