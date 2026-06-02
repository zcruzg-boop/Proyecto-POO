package Modelo;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import Enumeraciones.EstadoOrden;

/**
 * Clase que representa una orden de reparación en el sistema.
 */
public class OrdenReparacion {
    
    private int id;
    private LocalDateTime fechaIngreso;
    private String problemaReportado;
    private EstadoOrden estado;
    private String diagnostico;
    private double tiempoEstimado; // en horas
    private Cliente cliente;
    private Equipo equipo;
    private List<Tecnico> tecnicosAsignados;
    private List<ActividadBitacora> bitacora;
    private List<RepuestoUtilizado> repuestosUtilizados;
    
    // Constructor
    public OrdenReparacion(int id, LocalDateTime fechaIngreso, 
                          String problemaReportado, Cliente cliente, Equipo equipo) {
        this.id = id;
        this.fechaIngreso = fechaIngreso;
        this.problemaReportado = problemaReportado;
        this.cliente = cliente;
        this.equipo = equipo;
        this.estado = EstadoOrden.RECIBIDO;
        this.tecnicosAsignados = new ArrayList<>();
        this.bitacora = new ArrayList<>();
        this.repuestosUtilizados = new ArrayList<>();
    }
    
    // Getters y setters
    public int getId() {
        return id;
    }
    
    public LocalDateTime getFechaIngreso() {
        return fechaIngreso;
    }
    
    public String getProblemaReportado() {
        return problemaReportado;
    }
    
    public EstadoOrden getEstado() {
        return estado;
    }
    
    public String getDiagnostico() {
        return diagnostico;
    }
    
    public void setDiagnostico(String diagnostico, double tiempoEstimado) {
        this.diagnostico = diagnostico;
        this.tiempoEstimado = tiempoEstimado;
        if (estado == EstadoOrden.RECIBIDO) {
            actualizarEstado(EstadoOrden.EN_DIAGNOSTICO, "Diagnóstico registrado");
        }
    }
    
    public double getTiempoEstimado() {
        return tiempoEstimado;
    }
    
    public Cliente getCliente() {
        return cliente;
    }
    
    public Equipo getEquipo() {
        return equipo;
    }
    
    public List<Tecnico> getTecnicosAsignados() {
        return new ArrayList<>(tecnicosAsignados);
    }
    
    public void asignarTecnico(Tecnico tecnico) {
        if (tecnico != null && !tecnicosAsignados.contains(tecnico)) {
            tecnicosAsignados.add(tecnico);
            tecnico.asignarOrden(this);
            registrarActividad("Técnico " + tecnico.getNombreCompleto() + " asignado", 0);
        }
    }
    
    public List<ActividadBitacora> getBitacora() {
        return new ArrayList<>(bitacora);
    }
    
    public List<RepuestoUtilizado> getRepuestosUtilizados() {
        return new ArrayList<>(repuestosUtilizados);
    }
    
    // Métodos de negocio
    public void actualizarEstado(EstadoOrden nuevoEstado, String motivo) {
        this.estado = nuevoEstado;
        registrarActividad("Estado cambiado a: " + nuevoEstado.getDescripcion() + 
                          " - Motivo: " + motivo, 0);
    }
    
    public void registrarActividad(String descripcion, double tiempoInvertido) {
        ActividadBitacora actividad = new ActividadBitacora(
            LocalDateTime.now(), descripcion, tiempoInvertido, 
            tecnicosAsignados.isEmpty() ? null : tecnicosAsignados.get(0)
        );
        bitacora.add(actividad);
    }
    
    public void usarRepuesto(Repuesto repuesto, int cantidad) {
        if (repuesto.tieneStockSuficiente(cantidad)) {
            repuesto.decrementarStock(cantidad);
            RepuestoUtilizado ru = new RepuestoUtilizado(repuesto, cantidad, repuesto.getPrecioVenta());
            repuestosUtilizados.add(ru);
            registrarActividad("Repuesto usado: " + repuesto.getNombre() + 
                             " x" + cantidad, 0.5);
        } else {
            estado = EstadoOrden.ESPERANDO_REPUESTOS;
            registrarActividad("Falta stock de: " + repuesto.getNombre(), 0);
        }
    }
    
    public double calcularCostoRepuestos() {
        return repuestosUtilizados.stream()
                .mapToDouble(RepuestoUtilizado::getSubtotal)
                .sum();
    }
    
    public boolean estaCompletada() {
        return estado == EstadoOrden.ENTREGADO || estado == EstadoOrden.CANCELADO;
    }
    
    // Inner class para representar el uso de un repuesto
    public class RepuestoUtilizado {
        private Repuesto repuesto;
        private int cantidad;
        private double precioUnitario;
        
        public RepuestoUtilizado(Repuesto repuesto, int cantidad, double precioUnitario) {
            this.repuesto = repuesto;
            this.cantidad = cantidad;
            this.precioUnitario = precioUnitario;
        }
        
        public Repuesto getRepuesto() { return repuesto; }
        public int getCantidad() { return cantidad; }
        public double getPrecioUnitario() { return precioUnitario; }
        public double getSubtotal() { return cantidad * precioUnitario; }
    }
    
    @Override
    public String toString() {
        return String.format("Orden #%d [%s] - %s - Estado: %s", 
                            id, fechaIngreso, equipo.getMarca() + " " + equipo.getModelo(), 
                            estado.getDescripcion());
    }
}
