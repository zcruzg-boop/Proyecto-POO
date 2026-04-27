package Enumeraciones;

public enum EspecialidadTecnico {
    HARDWARE("Hardware"),
    SOFTWARE("Software"),
    REDES("Redes"),
    IMPRESORAS("Impresoras"),
    RECUPERACION_DATOS("Recuperación de Datos");
    
    private final String descripcion;
    
    EspecialidadTecnico(String descripcion) {
        this.descripcion = descripcion;
    }
    
    public String getDescripcion() {
        return descripcion;
    }
}
