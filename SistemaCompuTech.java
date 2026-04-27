

import java.util.ArrayList;
import java.util.List;

public class SistemaCompuTech {
    
    private static SistemaCompuTech instancia;
    private List<Cliente> clientes;
    private List<Tecnico> tecnicos;
    private List<Equipo> equipos;
    private List<Repuesto> repuestos;
    private List<OrdenReparacion> ordenesReparacion;
    private List<Factura> facturas;
    private List<UsuarioSistema> usuarios;
    
    private SistemaCompuTech() {
        this.clientes = new ArrayList<>();
        this.tecnicos = new ArrayList<>();
        this.equipos = new ArrayList<>();
        this.repuestos = new ArrayList<>();
        this.ordenesReparacion = new ArrayList<>();
        this.facturas = new ArrayList<>();
        this.usuarios = new ArrayList<>();
    }
    
    public static SistemaCompuTech getInstancia() {
        if (instancia == null) {
            instancia = new SistemaCompuTech();
        }
        return instancia;
    }
    
    // Getters para acceder a las listas
    public List<Cliente> getClientes() {
        return clientes;
    }
    
    public List<Tecnico> getTecnicos() {
        return tecnicos;
    }
    
    public List<Equipo> getEquipos() {
        return equipos;
    }
    
    public List<Repuesto> getRepuestos() {
        return repuestos;
    }
    
    public List<OrdenReparacion> getOrdenesReparacion() {
        return ordenesReparacion;
    }
    
    public List<Factura> getFacturas() {
        return facturas;
    }
    
    public List<UsuarioSistema> getUsuarios() {
        return usuarios;
    }
}