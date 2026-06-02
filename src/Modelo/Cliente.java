package Modelo;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import Enumeraciones.TipoCliente;

/**
 * Clase que representa un cliente del taller.
 * Hereda de Persona y añade atributos específicos.
 */
public class Cliente extends Persona {
    
    private TipoCliente tipoCliente;
    private List<Equipo> equipos;
    private List<OrdenReparacion> historialReparaciones;
    
    // Constructor
    public Cliente(String cedula, String nombreCompleto, String telefono, 
                   String direccion, String email, TipoCliente tipoCliente) {
        super(cedula, nombreCompleto, telefono, direccion, email);
        this.tipoCliente = tipoCliente;
        this.equipos = new ArrayList<>();
        this.historialReparaciones = new ArrayList<>();
    }
    
    // Constructor sobrecargado con fecha de registro
    public Cliente(String cedula, String nombreCompleto, String telefono, 
                   String direccion, String email, TipoCliente tipoCliente, 
                   LocalDateTime fechaRegistro) {
        super(cedula, nombreCompleto, telefono, direccion, email, fechaRegistro);
        this.tipoCliente = tipoCliente;
        this.equipos = new ArrayList<>();
        this.historialReparaciones = new ArrayList<>();
    }
    
    // Getters y setters
    public TipoCliente getTipoCliente() {
        return tipoCliente;
    }
    
    public void setTipoCliente(TipoCliente tipoCliente) {
        this.tipoCliente = tipoCliente;
    }
    
    public List<Equipo> getEquipos() {
        return new ArrayList<>(equipos); // Retorna una copia para mantener encapsulamiento
    }
    
    public void agregarEquipo(Equipo equipo) {
        if (equipo != null && !equipos.contains(equipo)) {
            equipos.add(equipo);
        }
    }
    
    public void eliminarEquipo(Equipo equipo) {
        equipos.remove(equipo);
    }
    
    public List<OrdenReparacion> getHistorialReparaciones() {
        return new ArrayList<>(historialReparaciones);
    }
    
    public void agregarReparacion(OrdenReparacion orden) {
        if (orden != null && !historialReparaciones.contains(orden)) {
            historialReparaciones.add(orden);
        }
    }
    
    @Override
    public boolean validarDatos() {
        // Validar cédula única
        if (cedula == null || cedula.trim().isEmpty()) {
            return false;
        }
        
        // Validar nombre
        if (nombreCompleto == null || nombreCompleto.trim().isEmpty()) {
            return false;
        }
        
        // Validar email
        if (!validarEmail(email)) {
            return false;
        }
        
        // Validar teléfono
        if (!validarTelefono(telefono)) {
            return false;
        }
        
        return true;
    }
    
    @Override
    public String toString() {
        return String.format("Cliente [%s, tipo=%s, equipos=%d]", 
                            super.toString(), tipoCliente.getDescripcion(), equipos.size());
    }
}
