package Modelo;


import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

import Enumeraciones.EstadoOrden;

/**
 * Servicio para generación de reportes y estadísticas del sistema.
 */
public class ServicioReportes {
    
    private static ServicioReportes instancia;
    
    private ServicioReportes() {}
    
    public static ServicioReportes getInstancia() {
        if (instancia == null) {
            instancia = new ServicioReportes();
        }
        return instancia;
    }
    
    /**
     * Genera reporte de reparaciones por período.
     */
    public ReporteReparaciones generarReporteReparaciones(List<OrdenReparacion> ordenes, 
                                                          LocalDateTime inicio, 
                                                          LocalDateTime fin) {
        List<OrdenReparacion> ordenesFiltradas = ordenes.stream()
            .filter(o -> !o.getFechaIngreso().isBefore(inicio) && !o.getFechaIngreso().isAfter(fin))
            .collect(Collectors.toList());
        
        Map<EstadoOrden, Long> porEstado = ordenesFiltradas.stream()
            .collect(Collectors.groupingBy(OrdenReparacion::getEstado, Collectors.counting()));
        
        double promedioTiempo = ordenesFiltradas.stream()
            .filter(o -> o.getTiempoEstimado() > 0)
            .mapToDouble(OrdenReparacion::getTiempoEstimado)
            .average()
            .orElse(0.0);
        
        return new ReporteReparaciones(ordenesFiltradas.size(), porEstado, promedioTiempo, 
                                       inicio, fin);
    }
    
    /**
     * Genera reporte de rentabilidad por técnico.
     */
    
 
public List<ReporteRentabilidadTecnico> generarReporteRentabilidadPorTecnico(
        List<OrdenReparacion> ordenes, List<Factura> facturas) {
    
    Map<Tecnico, List<OrdenReparacion>> ordenesPorTecnico = new HashMap<>();
    
    // Agrupar órdenes por técnico
    for (OrdenReparacion orden : ordenes) {
        for (Tecnico tecnico : orden.getTecnicosAsignados()) {
            ordenesPorTecnico
                .computeIfAbsent(tecnico, k -> new ArrayList<>())
                .add(orden);
        }
    }
    
    List<ReporteRentabilidadTecnico> reportes = new ArrayList<>();
    
    // Recorrer el mapa de técnicos y sus órdenes
    for (Map.Entry<Tecnico, List<OrdenReparacion>> entry : ordenesPorTecnico.entrySet()) {
        Tecnico tecnico = entry.getKey(); 
        List<OrdenReparacion> ordenesTecnico = entry.getValue();
        
        // Contar órdenes completadas
        int completadas = (int) ordenesTecnico.stream()
            .filter(o -> o.getEstado() == EstadoOrden.ENTREGADO)
            .count();
        
        // Calcular ingresos generados por este técnico
        double ingresosGenerados = facturas.stream()
            .filter(f -> ordenesTecnico.contains(f.getOrdenReparacion())) 
            .mapToDouble(Factura::calcularTotal)
            .sum();
        
        // Agregar al reporte
        reportes.add(new ReporteRentabilidadTecnico(
            tecnico, ordenesTecnico.size(), completadas, ingresosGenerados));
    }
    
    return reportes;
}
    
    /**
     * Genera reporte de repuestos más utilizados.
     */
    public List<ReporteUsoRepuesto> generarReporteRepuestosMasUsados(
            List<OrdenReparacion> ordenes, LocalDateTime inicio, LocalDateTime fin) {
        
        Map<Repuesto, Integer> usoRepuestos = new HashMap<>();
        
        for (OrdenReparacion orden : ordenes) {
            if (!orden.getFechaIngreso().isBefore(inicio) && !orden.getFechaIngreso().isAfter(fin)) {
                for (OrdenReparacion.RepuestoUtilizado ru : orden.getRepuestosUtilizados()) {
                    usoRepuestos.merge(ru.getRepuesto(), ru.getCantidad(), Integer::sum);
                }
            }
        }
        
        return usoRepuestos.entrySet().stream()
            .map(entry -> new ReporteUsoRepuesto(entry.getKey(), entry.getValue()))
            .sorted((a, b) -> Integer.compare(b.getCantidadTotal(), a.getCantidadTotal()))
            .collect(Collectors.toList());
    }
    
    /**
     * Genera estadísticas generales del taller.
     */
    public EstadisticasTaller generarEstadisticasTaller(List<OrdenReparacion> ordenes,
                                                        List<Repuesto> repuestos,
                                                        List<Cliente> clientes) {
        int totalOrdenes = ordenes.size();
        int ordenesActivas = (int) ordenes.stream()
            .filter(o -> o.getEstado() != EstadoOrden.ENTREGADO && o.getEstado() != EstadoOrden.CANCELADO)
            .count();
        int ordenesEntregadas = (int) ordenes.stream()
            .filter(o -> o.getEstado() == EstadoOrden.ENTREGADO)
            .count();
        int repuestosBajoStock = (int) repuestos.stream()
            .filter(Repuesto::tieneStockBajo)
            .count();
        
        double valorInventario = repuestos.stream()
            .mapToDouble(r -> r.getStockActual() * r.getPrecioCompra())
            .sum();
        
        return new EstadisticasTaller(totalOrdenes, ordenesActivas, ordenesEntregadas,
                                      clientes.size(), repuestosBajoStock, valorInventario);
    }
    
    // Clases internas para reportes
    
    public class ReporteReparaciones {
        private int totalOrdenes;
        private Map<EstadoOrden, Long> porEstado;
        private double tiempoPromedioEstimado;
        private LocalDateTime fechaInicio;
        private LocalDateTime fechaFin;
        
        public ReporteReparaciones(int totalOrdenes, Map<EstadoOrden, Long> porEstado,
                                   double tiempoPromedioEstimado, LocalDateTime fechaInicio,
                                   LocalDateTime fechaFin) {
            this.totalOrdenes = totalOrdenes;
            this.porEstado = porEstado;
            this.tiempoPromedioEstimado = tiempoPromedioEstimado;
            this.fechaInicio = fechaInicio;
            this.fechaFin = fechaFin;
        }
        
        public int getTotalOrdenes() { return totalOrdenes; }
        public Map<EstadoOrden, Long> getPorEstado() { return porEstado; }
        public double getTiempoPromedioEstimado() { return tiempoPromedioEstimado; }
        public LocalDateTime getFechaInicio() { return fechaInicio; }
        public LocalDateTime getFechaFin() { return fechaFin; }
    }
    
    public class ReporteRentabilidadTecnico {
        private Tecnico tecnico;
        private int totalOrdenes;
        private int ordenesCompletadas;
        private double ingresosGenerados;
        
        public ReporteRentabilidadTecnico(Tecnico tecnico, int totalOrdenes, 
                                         int ordenesCompletadas, double ingresosGenerados) {
            this.tecnico = tecnico;
            this.totalOrdenes = totalOrdenes;
            this.ordenesCompletadas = ordenesCompletadas;
            this.ingresosGenerados = ingresosGenerados;
        }
        
        public Tecnico getTecnico() { return tecnico; }
        public int getTotalOrdenes() { return totalOrdenes; }
        public int getOrdenesCompletadas() { return ordenesCompletadas; }
        public double getIngresosGenerados() { return ingresosGenerados; }
        public double getPorcentajeCompletadas() { 
            return totalOrdenes > 0 ? (ordenesCompletadas * 100.0 / totalOrdenes) : 0; 
        }
    }
    
    public class ReporteUsoRepuesto {
        private Repuesto repuesto;
        private int cantidadTotal;
        
        public ReporteUsoRepuesto(Repuesto repuesto, int cantidadTotal) {
            this.repuesto = repuesto;
            this.cantidadTotal = cantidadTotal;
        }
        
        public Repuesto getRepuesto() { return repuesto; }
        public int getCantidadTotal() { return cantidadTotal; }
        public double getCostoTotal() { return cantidadTotal * repuesto.getPrecioCompra(); }
        public double getIngresoTotal() { return cantidadTotal * repuesto.getPrecioVenta(); }
        public double getGananciaTotal() { return getIngresoTotal() - getCostoTotal(); }
    }
    
    public class EstadisticasTaller {
        private int totalOrdenes;
        private int ordenesActivas;
        private int ordenesEntregadas;
        private int totalClientes;
        private int repuestosBajoStock;
        private double valorInventario;
        
        public EstadisticasTaller(int totalOrdenes, int ordenesActivas, int ordenesEntregadas,
                                 int totalClientes, int repuestosBajoStock, double valorInventario) {
            this.totalOrdenes = totalOrdenes;
            this.ordenesActivas = ordenesActivas;
            this.ordenesEntregadas = ordenesEntregadas;
            this.totalClientes = totalClientes;
            this.repuestosBajoStock = repuestosBajoStock;
            this.valorInventario = valorInventario;
        }
        
        public int getTotalOrdenes() { return totalOrdenes; }
        public int getOrdenesActivas() { return ordenesActivas; }
        public int getOrdenesEntregadas() { return ordenesEntregadas; }
        public int getTotalClientes() { return totalClientes; }
        public int getRepuestosBajoStock() { return repuestosBajoStock; }
        public double getValorInventario() { return valorInventario; }
    }
}