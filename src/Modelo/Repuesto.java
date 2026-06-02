package Modelo;

import java.util.Objects;

import Enumeraciones.CategoriaRepuesto;

/**
 * Clase que representa un repuesto en el inventario del taller.
 */
public class Repuesto {
    
    private String codigo;
    private String nombre;
    private String descripcion;
    private CategoriaRepuesto categoria;
    private String marca;
    private String proveedor;
    private double precioCompra;
    private double precioVenta;
    private int stockActual;
    private int stockMinimo;
    private String ubicacionBodega;
    
    // Constructor
    public Repuesto(String codigo, String nombre, String descripcion, 
                    CategoriaRepuesto categoria, String marca, String proveedor,
                    double precioCompra, double precioVenta, int stockActual, 
                    int stockMinimo, String ubicacionBodega) {
        this.codigo = codigo;
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.categoria = categoria;
        this.marca = marca;
        this.proveedor = proveedor;
        this.precioCompra = precioCompra;
        this.precioVenta = precioVenta;
        this.stockActual = stockActual;
        this.stockMinimo = stockMinimo;
        this.ubicacionBodega = ubicacionBodega;
    }
    
    // Getters
    public String getCodigo() {
        return codigo;
    }
    
    public String getNombre() {
        return nombre;
    }
    
    public void setNombre(String nombre) {
        this.nombre = nombre;
    }
    
    public String getDescripcion() {
        return descripcion;
    }
    
    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }
    
    public CategoriaRepuesto getCategoria() {
        return categoria;
    }
    
    public void setCategoria(CategoriaRepuesto categoria) {
        this.categoria = categoria;
    }
    
    public String getMarca() {
        return marca;
    }
    
    public void setMarca(String marca) {
        this.marca = marca;
    }
    
    public String getProveedor() {
        return proveedor;
    }
    
    public void setProveedor(String proveedor) {
        this.proveedor = proveedor;
    }
    
    public double getPrecioCompra() {
        return precioCompra;
    }
    
    public void setPrecioCompra(double precioCompra) {
        this.precioCompra = precioCompra;
    }
    
    public double getPrecioVenta() {
        return precioVenta;
    }
    
    public void setPrecioVenta(double precioVenta) {
        this.precioVenta = precioVenta;
    }
    
    public int getStockActual() {
        return stockActual;
    }
    
    public int getStockMinimo() {
        return stockMinimo;
    }
    
    public void setStockMinimo(int stockMinimo) {
        this.stockMinimo = stockMinimo;
    }
    
    public String getUbicacionBodega() {
        return ubicacionBodega;
    }
    
    public void setUbicacionBodega(String ubicacionBodega) {
        this.ubicacionBodega = ubicacionBodega;
    }
    
    // Métodos de negocio
    public boolean tieneStockBajo() {
        return stockActual <= stockMinimo;
    }
    
    public boolean tieneStockSuficiente(int cantidad) {
        return stockActual >= cantidad;
    }
    
    public void incrementarStock(int cantidad) {
        if (cantidad > 0) {
            this.stockActual += cantidad;
        }
    }
    
    public void decrementarStock(int cantidad) {
        if (cantidad > 0 && stockActual >= cantidad) {
            this.stockActual -= cantidad;
        }
    }
    
    public double calcularMargenGanancia() {
        return precioVenta - precioCompra;
    }
    
    public double calcularPorcentajeGanancia() {
        if (precioCompra > 0) {
            return ((precioVenta - precioCompra) / precioCompra) * 100;
        }
        return 0;
    }
    
    // Método para validar los datos del repuesto
    public boolean validarDatos() {
        if (codigo == null || codigo.trim().isEmpty()) {
            return false;
        }
        
        if (nombre == null || nombre.trim().isEmpty()) {
            return false;
        }
        
        if (precioCompra <= 0 || precioVenta <= 0) {
            return false;
        }
        
        if (precioVenta < precioCompra) {
            return false;
        }
        
        if (stockMinimo < 0) {
            return false;
        }
        
        return true;
    }
    
    @Override
    public String toString() {
        return String.format("Repuesto [%s - %s, Stock: %d, Precio: $%.2f]", 
                            codigo, nombre, stockActual, precioVenta);
    }
    
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Repuesto repuesto = (Repuesto) obj;
        return codigo.equals(repuesto.codigo);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(codigo);
    }
}
