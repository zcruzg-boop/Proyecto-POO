package Modelo;


import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import Enumeraciones.EspecialidadTecnico;

/**
 * Clase que representa un técnico del taller.
 * Hereda de Persona y añade atributos específicos.
 */
public class Tecnico extends Persona {
    
    private List<EspecialidadTecnico> especialidades;
    private LocalDateTime fechaIngreso;
    private String horarioTrabajo;
    private List<OrdenReparacion> ordenesAsignadas;
    
    // Constructor
    public Tecnico(String cedula, String nombreCompleto, String telefono, 
                   String direccion, String email, LocalDateTime fechaIngreso, 
                   String horarioTrabajo) {
        super(cedula, nombreCompleto, telefono, direccion, email);
        this.fechaIngreso = fechaIngreso;
        this.horarioTrabajo = horarioTrabajo;
        this.especialidades = new ArrayList<>();
        this.ordenesAsignadas = new ArrayList<>();
    }
    
    // Constructor sobrecargado
    public Tecnico(String cedula, String nombreCompleto, String telefono, 
                   String direccion, String email, LocalDateTime fechaRegistro,
                   LocalDateTime fechaIngreso, String horarioTrabajo) {
        super(cedula, nombreCompleto, telefono, direccion, email, fechaRegistro);
        this.fechaIngreso = fechaIngreso;
        this.horarioTrabajo = horarioTrabajo;
        this.especialidades = new ArrayList<>();
        this.ordenesAsignadas = new ArrayList<>();
    }
    
    // Getters y setters
    public List<EspecialidadTecnico> getEspecialidades() {
        return new ArrayList<>(especialidades);
    }
    
    public void agregarEspecialidad(EspecialidadTecnico especialidad) {
        if (especialidad != null && !especialidades.contains(especialidad)) {
            especialidades.add(especialidad);
        }
    }
    
    public void eliminarEspecialidad(EspecialidadTecnico especialidad) {
        especialidades.remove(especialidad);
    }
    
    public LocalDateTime getFechaIngreso() {
        return fechaIngreso;
    }
    
    public void setFechaIngreso(LocalDateTime fechaIngreso) {
        this.fechaIngreso = fechaIngreso;
    }
    
    public String getHorarioTrabajo() {
        return horarioTrabajo;
    }
    
    public void setHorarioTrabajo(String horarioTrabajo) {
        this.horarioTrabajo = horarioTrabajo;
    }
    
    public List<OrdenReparacion> getOrdenesAsignadas() {
        return new ArrayList<>(ordenesAsignadas);
    }
    
    public void asignarOrden(OrdenReparacion orden) {
        if (orden != null && !ordenesAsignadas.contains(orden)) {
            ordenesAsignadas.add(orden);
        }
    }
    
    public void completarOrden(OrdenReparacion orden) {
        ordenesAsignadas.remove(orden);
    }
    
    @Override
    public boolean validarDatos() {
        if (cedula == null || cedula.trim().isEmpty()) {
            return false;
        }
        
        if (nombreCompleto == null || nombreCompleto.trim().isEmpty()) {
            return false;
        }
        
        if (!validarEmail(email)) {
            return false;
        }
        
        if (!validarTelefono(telefono)) {
            return false;
        }
        
        if (fechaIngreso == null) {
            return false;
        }
        
        if (especialidades.isEmpty()) {
            return false;
        }
        
        return true;
    }
    
    @Override
    public String toString() {
        return String.format("Técnico [%s, especialidades=%s, ingreso=%s]", 
                            super.toString(), especialidades.size(), fechaIngreso);
    }
}
