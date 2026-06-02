package Modelo;


import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import Enumeraciones.EstadoOrden;

/**
 * Servicio de búsqueda avanzada para el sistema.
 */
public class ServicioBusqueda {
    
    private static ServicioBusqueda instancia;
    
    private ServicioBusqueda() {}
    
    public static ServicioBusqueda getInstancia() {
        if (instancia == null) {
            instancia = new ServicioBusqueda();
        }
        return instancia;
    }
    
    /**
     * Busca clientes por diferentes criterios.
     */
    public List<Cliente> buscarClientes(List<Cliente> clientes, String criterio, String valor) {
        if (valor == null || valor.trim().isEmpty()) {
            return new ArrayList<>(clientes);
        }
        
        String valorLower = valor.toLowerCase();
        
        switch (criterio.toLowerCase()) {
            case "nombre":
                return clientes.stream()
                    .filter(c -> c.getNombreCompleto().toLowerCase().contains(valorLower))
                    .collect(Collectors.toList());
            case "cedula":
                return clientes.stream()
                    .filter(c -> c.getCedula().contains(valor))
                    .collect(Collectors.toList());
            case "telefono":
                return clientes.stream()
                    .filter(c -> c.getTelefono().contains(valor))
                    .collect(Collectors.toList());
            case "email":
                return clientes.stream()
                    .filter(c -> c.getEmail().toLowerCase().contains(valorLower))
                    .collect(Collectors.toList());
            default:
                return new ArrayList<>(clientes);
        }
    }
    
    /**
     * Busca equipos por diferentes criterios.
     */
    public List<Equipo> buscarEquipos(List<Equipo> equipos, String criterio, String valor) {
        if (valor == null || valor.trim().isEmpty()) {
            return new ArrayList<>(equipos);
        }
        
        String valorLower = valor.toLowerCase();
        
        switch (criterio.toLowerCase()) {
            case "marca":
                return equipos.stream()
                    .filter(e -> e.getMarca().toLowerCase().contains(valorLower))
                    .collect(Collectors.toList());
            case "modelo":
                return equipos.stream()
                    .filter(e -> e.getModelo().toLowerCase().contains(valorLower))
                    .collect(Collectors.toList());
            case "serie":
                return equipos.stream()
                    .filter(e -> e.getNumeroSerie().contains(valor))
                    .collect(Collectors.toList());
            case "propietario":
                return equipos.stream()
                    .filter(e -> e.getPropietario().getNombreCompleto().toLowerCase().contains(valorLower))
                    .collect(Collectors.toList());
            default:
                return new ArrayList<>(equipos);
        }
    }
    
    /**
     * Busca órdenes de reparación por diferentes criterios.
     */
    public List<OrdenReparacion> buscarOrdenes(List<OrdenReparacion> ordenes, 
                                                String criterio, String valor) {
        if (valor == null || valor.trim().isEmpty()) {
            return new ArrayList<>(ordenes);
        }
        
        String valorLower = valor.toLowerCase();
        
        switch (criterio.toLowerCase()) {
            case "id":
                try {
                    int id = Integer.parseInt(valor);
                    return ordenes.stream()
                        .filter(o -> o.getId() == id)
                        .collect(Collectors.toList());
                } catch (NumberFormatException e) {
                    return new ArrayList<>();
                }
            case "cliente":
                return ordenes.stream()
                    .filter(o -> o.getCliente().getNombreCompleto().toLowerCase().contains(valorLower))
                    .collect(Collectors.toList());
            case "equipo":
                return ordenes.stream()
                    .filter(o -> (o.getEquipo().getMarca() + " " + o.getEquipo().getModelo())
                               .toLowerCase().contains(valorLower))
                    .collect(Collectors.toList());
            case "estado":
                try {
                    EstadoOrden estado = EstadoOrden.valueOf(valor.toUpperCase());
                    return ordenes.stream()
                        .filter(o -> o.getEstado() == estado)
                        .collect(Collectors.toList());
                } catch (IllegalArgumentException e) {
                    return ordenes.stream()
                        .filter(o -> o.getEstado().getDescripcion().toLowerCase().contains(valorLower))
                        .collect(Collectors.toList());
                }
            default:
                return new ArrayList<>(ordenes);
        }
    }
    
    /**
     * Busca repuestos por diferentes criterios.
     */
    public List<Repuesto> buscarRepuestos(List<Repuesto> repuestos, String criterio, String valor) {
        if (valor == null || valor.trim().isEmpty()) {
            return new ArrayList<>(repuestos);
        }
        
        String valorLower = valor.toLowerCase();
        
        switch (criterio.toLowerCase()) {
            case "codigo":
                return repuestos.stream()
                    .filter(r -> r.getCodigo().toLowerCase().contains(valorLower))
                    .collect(Collectors.toList());
            case "nombre":
                return repuestos.stream()
                    .filter(r -> r.getNombre().toLowerCase().contains(valorLower))
                    .collect(Collectors.toList());
            case "categoria":
                return repuestos.stream()
                    .filter(r -> r.getCategoria().getDescripcion().toLowerCase().contains(valorLower))
                    .collect(Collectors.toList());
            case "proveedor":
                return repuestos.stream()
                    .filter(r -> r.getProveedor().toLowerCase().contains(valorLower))
                    .collect(Collectors.toList());
            default:
                return new ArrayList<>(repuestos);
        }
    }
}