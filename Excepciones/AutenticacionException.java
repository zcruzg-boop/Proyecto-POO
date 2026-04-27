package Excepciones;

/**
 * Excepción lanzada cuando hay problemas de autenticación.
 */
public class AutenticacionException extends RuntimeException {
    
    public AutenticacionException(String mensaje) {
        super(mensaje);
    }
}
