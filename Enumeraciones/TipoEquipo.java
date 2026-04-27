package Enumeraciones;

public enum TipoEquipo {
    COMPUTADOR_PORTATIL("Computador Portátil"),
    COMPUTADOR_ESCRITORIO("Computador de Escritorio"),
    IMPRESORA("Impresora"),
    SERVIDOR("Servidor"),
    TABLET("Tablet"),
    OTRO("Otro");
    
    private final String descripcion;
    
    TipoEquipo(String descripcion) {
        this.descripcion = descripcion;
    }
    
    public String getDescripcion() {
        return descripcion;
    }
}
