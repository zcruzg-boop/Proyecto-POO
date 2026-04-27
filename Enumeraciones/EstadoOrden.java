package Enumeraciones;


public enum EstadoOrden {
    RECIBIDO("Recibido"),
    EN_DIAGNOSTICO("En Diagnóstico"),
    EN_REPARACION("En Reparación"),
    ESPERANDO_REPUESTOS("Esperando Repuestos"),
    LISTO_PARA_ENTREGAR("Listo para Entregar"),
    ENTREGADO("Entregado"),
    CANCELADO("Cancelado");
    
    private final String descripcion;
    
    EstadoOrden(String descripcion) {
        this.descripcion = descripcion;
    }
    
    public String getDescripcion() {
        return descripcion;
    }
}

