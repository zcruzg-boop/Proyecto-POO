package Enumeraciones;

public enum RolUsuario {
    ADMINISTRADOR("Administrador"),
    TECNICO("Técnico"),
    RECEPCIONISTA("Recepcionista");
    
    private final String descripcion;
    
    RolUsuario(String descripcion) {
        this.descripcion = descripcion;
    }
    
    public String getDescripcion() {
        return descripcion;
    }
}
