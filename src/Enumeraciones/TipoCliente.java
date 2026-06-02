package Enumeraciones;

public enum TipoCliente {
    NATURAL("Persona Natural"),
    EMPRESA("Empresa");
    
    private final String descripcion;
    
    TipoCliente(String descripcion) {
        this.descripcion = descripcion;
    }
    
    public String getDescripcion() {
        return descripcion;
    }
}
