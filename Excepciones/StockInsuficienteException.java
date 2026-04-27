package Excepciones;

/**
 * Excepción lanzada cuando no hay stock suficiente de un repuesto.
 */
public class StockInsuficienteException extends RuntimeException {
    
    public StockInsuficienteException(String codigoRepuesto, int stockActual, int cantidadRequerida) {
        super(String.format("Stock insuficiente para repuesto %s. Stock actual: %d, Requerido: %d", 
                           codigoRepuesto, stockActual, cantidadRequerida));
    }
}

