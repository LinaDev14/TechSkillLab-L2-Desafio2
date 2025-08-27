package co.com.techskill.lab2.library.domain.exception;

/**
 * Excepción personalizada que se lanza cuando una petición RETURN
 * fue enviada hace más de 3 días.
 */
public class LatePetitionException extends RuntimeException {
    
    public LatePetitionException(String message) {
        super(message);
    }
    
    public LatePetitionException(String message, Throwable cause) {
        super(message, cause);
    }
}
