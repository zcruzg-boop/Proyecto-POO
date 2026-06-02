
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import Enumeraciones.FormaPago;

/**
 * Clase que representa una factura generada por una reparación.
 */
public class Factura {
    
    private int id;
    private LocalDateTime fecha;
    private double ivaPorcentaje;
    private FormaPago formaPago;
    private Cliente cliente;
    private Equipo equipo;
    private OrdenReparacion ordenReparacion;
    private double valorManoObra;
    private double horasManoObra;
    private List<DetalleFactura> detalles;
    
    public Factura(int id, LocalDateTime fecha, Cliente cliente, Equipo equipo,
                   OrdenReparacion ordenReparacion, double valorManoObra, 
                   double horasManoObra, FormaPago formaPago) {
        this.id = id;
        this.fecha = fecha;
        this.cliente = cliente;
        this.equipo = equipo;
        this.ordenReparacion = ordenReparacion;
        this.valorManoObra = valorManoObra;
        this.horasManoObra = horasManoObra;
        this.formaPago = formaPago;
        this.ivaPorcentaje = 19.0; // IVA por defecto en Colombia
        this.detalles = new ArrayList<>();
        
        // Agregar detalle de mano de obra
        detalles.add(new DetalleFactura("Mano de obra", horasManoObra, valorManoObra));
    }
    
    public void agregarRepuesto(Repuesto repuesto, int cantidad, double precioUnitario) {
        detalles.add(new DetalleFactura(repuesto.getNombre(), cantidad, precioUnitario));
    }
    
    public double calcularSubtotal() {
        return detalles.stream()
                      .mapToDouble(DetalleFactura::getSubtotal)
                      .sum();
    }
    
    public double calcularIVA() {
        return calcularSubtotal() * (ivaPorcentaje / 100);
    }
    
    public double calcularTotal() {
        return calcularSubtotal() + calcularIVA();
    }
    public OrdenReparacion getOrdenReparacion() { 
        return ordenReparacion; 
    }
    // Getters
    public int getId() { return id; }
    public LocalDateTime getFecha() { return fecha; }
    public Cliente getCliente() { return cliente; }
    public double getHorasManoObra() { return horasManoObra; }
    public double getValorManoObra() { return valorManoObra; }
    public FormaPago getFormaPago() { return formaPago; }
    public List<DetalleFactura> getDetalles() { return new ArrayList<>(detalles); }
    
    // Inner class para detalles de factura
    public class DetalleFactura {
        private String descripcion;
        private double cantidad;
        private double precioUnitario;
        
        public DetalleFactura(String descripcion, double cantidad, double precioUnitario) {
            this.descripcion = descripcion;
            this.cantidad = cantidad;
            this.precioUnitario = precioUnitario;
        }
        
        public String getDescripcion() { return descripcion; }
        public double getCantidad() { return cantidad; }
        public double getPrecioUnitario() { return precioUnitario; }
        public double getSubtotal() { return cantidad * precioUnitario; }
    }
    
    @Override
    public String toString() {
        return String.format("Factura #%d - Fecha: %s - Cliente: %s - Total: $%.2f", 
                            id, fecha, cliente.getNombreCompleto(), calcularTotal());
    }
}
