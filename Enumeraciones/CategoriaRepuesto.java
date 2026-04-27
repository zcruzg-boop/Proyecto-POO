package Enumeraciones;

public enum CategoriaRepuesto {
    DISCO_DURO("Disco Duro"),
    MEMORIA_RAM("Memoria RAM"),
    FUENTE_PODER("Fuente de Poder"),
    TARJETA_MADRE("Tarjeta Madre"),
    PROCESADOR("Procesador"),
    TARJETA_VIDEO("Tarjeta de Video"),
    PANTALLA("Pantalla"),
    TECLADO("Teclado"),
    BATERIA("Batería"),
    CABLE_CONECTOR("Cable/Conector"),
    VENTILADOR("Ventilador"),
    OTRO("Otro");
    
    private final String descripcion;
    
    CategoriaRepuesto(String descripcion) {
        this.descripcion = descripcion;
    }
    
    public String getDescripcion() {
        return descripcion;
    }
}
