package Modelo;


import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Clase que representa una entrada en la bitácora de reparación.
 * Implementa Comparable para ordenamiento cronológico.
 */
public class ActividadBitacora implements Comparable<ActividadBitacora> {
    
    private LocalDateTime fechaHora;
    private String descripcion;
    private double tiempoInvertido; // en horas
    private Tecnico tecnicoResponsable;
    private String observaciones;
    
    public ActividadBitacora(LocalDateTime fechaHora, String descripcion, 
                            double tiempoInvertido, Tecnico tecnicoResponsable) {
        this.fechaHora = fechaHora;
        this.descripcion = descripcion;
        this.tiempoInvertido = tiempoInvertido;
        this.tecnicoResponsable = tecnicoResponsable;
        this.observaciones = "";
    }
    
    public ActividadBitacora(LocalDateTime fechaHora, String descripcion, 
                            double tiempoInvertido, Tecnico tecnicoResponsable, 
                            String observaciones) {
        this(fechaHora, descripcion, tiempoInvertido, tecnicoResponsable);
        this.observaciones = observaciones;
    }
    
    // Getters
    public LocalDateTime getFechaHora() {
        return fechaHora;
    }
    
    public String getDescripcion() {
        return descripcion;
    }
    
    public double getTiempoInvertido() {
        return tiempoInvertido;
    }
    
    public Tecnico getTecnicoResponsable() {
        return tecnicoResponsable;
    }
    
    public String getObservaciones() {
        return observaciones;
    }
    
    public void setObservaciones(String observaciones) {
        this.observaciones = observaciones;
    }
    
    @Override
    public int compareTo(ActividadBitacora otra) {
        return this.fechaHora.compareTo(otra.fechaHora);
    }
    
    @Override
    public String toString() {
        DateTimeFormatter dtf = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
        return String.format("[%s] %s - %s (%.1f hrs)%s", 
                            fechaHora.format(dtf),
                            descripcion, 
                            tecnicoResponsable != null ? tecnicoResponsable.getNombreCompleto() : "Sistema",
                            tiempoInvertido,
                            observaciones.isEmpty() ? "" : " - " + observaciones);
    }
}