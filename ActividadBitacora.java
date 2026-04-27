
import java.time.LocalDateTime;

/**
 * Clase que representa una entrada en la bitácora de reparación.
 */
public class ActividadBitacora {
    
    private LocalDateTime fechaHora;
    private String descripcion;
    private double tiempoInvertido; // en horas
    private Tecnico tecnicoResponsable;
    
    public ActividadBitacora(LocalDateTime fechaHora, String descripcion, 
                            double tiempoInvertido, Tecnico tecnicoResponsable) {
        this.fechaHora = fechaHora;
        this.descripcion = descripcion;
        this.tiempoInvertido = tiempoInvertido;
        this.tecnicoResponsable = tecnicoResponsable;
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
    
    @Override
    public String toString() {
        return String.format("[%s] %s - %s (%.1f hrs)", 
                            fechaHora, descripcion, 
                            tecnicoResponsable != null ? tecnicoResponsable.getNombreCompleto() : "Sistema",
                            tiempoInvertido);
    }
}
