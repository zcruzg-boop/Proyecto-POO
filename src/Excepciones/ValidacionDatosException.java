package Excepciones;

import java.util.List;

/**
 * Excepción lanzada cuando hay problemas de validación de datos.
 */
public class ValidacionDatosException extends RuntimeException {
    
    public ValidacionDatosException(String mensaje) {
        super(mensaje);
    }
    
    public ValidacionDatosException(List<String> errores) {
        super("Errores de validación: " + String.join("; ", errores));
    }
}