
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import Enumeraciones.TipoEquipo;

/**
 * Clase que representa un equipo informático registrado en el taller.
 */
public class Equipo {
    
    private String id;
    private TipoEquipo tipo;
    private String marca;
    private String modelo;
    private String numeroSerie;
    private String especificaciones; // Procesador, RAM, Disco, etc.
    private LocalDateTime fechaIngreso;
    private Cliente propietario;
    private List<OrdenReparacion> historialReparaciones;
    
    // Constructor
    public Equipo(String id, TipoEquipo tipo, String marca, String modelo, 
                  String numeroSerie, String especificaciones, Cliente propietario) {
        this.id = id;
        this.tipo = tipo;
        this.marca = marca;
        this.modelo = modelo;
        this.numeroSerie = numeroSerie;
        this.especificaciones = especificaciones;
        this.propietario = propietario;
        this.fechaIngreso = LocalDateTime.now();
        this.historialReparaciones = new ArrayList<>();
    }
    
    // Constructor sobrecargado con fecha de ingreso
    public Equipo(String id, TipoEquipo tipo, String marca, String modelo, 
                  String numeroSerie, String especificaciones, Cliente propietario,
                  LocalDateTime fechaIngreso) {
        this(id, tipo, marca, modelo, numeroSerie, especificaciones, propietario);
        this.fechaIngreso = fechaIngreso;
    }
    
    // Getters
    public String getId() {
        return id;
    }
    
    public TipoEquipo getTipo() {
        return tipo;
    }
    
    public void setTipo(TipoEquipo tipo) {
        this.tipo = tipo;
    }
    
    public String getMarca() {
        return marca;
    }
    
    public void setMarca(String marca) {
        this.marca = marca;
    }
    
    public String getModelo() {
        return modelo;
    }
    
    public void setModelo(String modelo) {
        this.modelo = modelo;
    }
    
    public String getNumeroSerie() {
        return numeroSerie;
    }
    
    public String getEspecificaciones() {
        return especificaciones;
    }
    
    public void setEspecificaciones(String especificaciones) {
        this.especificaciones = especificaciones;
    }
    
    public LocalDateTime getFechaIngreso() {
        return fechaIngreso;
    }
    
    public Cliente getPropietario() {
        return propietario;
    }
    
    public void setPropietario(Cliente propietario) {
        this.propietario = propietario;
    }
    
    public ArrayList<OrdenReparacion> getHistorialReparaciones() {
        return new ArrayList<>(historialReparaciones);
    }
    
    public void agregarReparacion(OrdenReparacion orden) {
        if (orden != null && !historialReparaciones.contains(orden)) {
            historialReparaciones.add(orden);
        }
    }
    
    // Método para validar los datos del equipo
    public boolean validarDatos() {
        if (numeroSerie == null || numeroSerie.trim().isEmpty()) {
            System.out.println("Error: El número de serie es obligatorio.");
            return false;
        }
        
        if (marca == null || marca.trim().isEmpty()) {
            System.out.println("Error: La marca es obligatoria.");
            return false;
        }
        
        if (modelo == null || modelo.trim().isEmpty()) {
            System.out.println("Error: El modelo es obligatorio.");
            return false;
        }
        
        if (propietario == null) {
            System.out.println("Error: El equipo debe tener un propietario.");
            return false;
        }
        
        return true;
    }
    
    @Override
    public String toString() {
        return String.format("Equipo [%s %s %s, Serie: %s, Propietario: %s]", 
                            tipo.getDescripcion(), marca, modelo, numeroSerie, 
                            propietario.getNombreCompleto());
    }
    
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Equipo equipo = (Equipo) obj;
        return numeroSerie.equals(equipo.numeroSerie);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(numeroSerie);
    }
}
