package Excepciones;

/**
 * Excepción lanzada cuando no se encuentra una entidad en el sistema.
 */
public class EntidadNoEncontradaException extends RuntimeException {
    
    public EntidadNoEncontradaException(String entidad, String criterio, String valor) {
        super(String.format("%s no encontrado con %s: %s", entidad, criterio, valor));
    }
    
    public EntidadNoEncontradaException(String mensaje) {
        super(mensaje);
    }
}




