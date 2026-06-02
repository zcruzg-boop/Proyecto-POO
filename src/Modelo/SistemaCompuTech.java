package Modelo;

import java.util.List;

import Repository.ClienteRepository;
import Repository.EquipoRepository;
import Repository.FacturaRepository;
import Repository.OrdenReparacionRepository;
import Repository.RepuestoRepository;
import Repository.TecnicoRepository;
import Repository.UsuarioRepository;



/**
 * Clase fachada del sistema que centraliza el acceso a los repositorios.
 * Implementa el patrón Singleton.
 */
public class SistemaCompuTech {
    
    private static SistemaCompuTech instancia;
    
    // Repositorios
    private ClienteRepository clienteRepo;
    private TecnicoRepository tecnicoRepo;
    private EquipoRepository equipoRepo;
    private RepuestoRepository repuestoRepo;
    private OrdenReparacionRepository ordenRepo;
    private FacturaRepository facturaRepo;
    private UsuarioRepository usuarioRepo;
    
    // Listas en memoria (se cargan desde BD al iniciar)
    private List<Cliente> clientes;
    private List<Tecnico> tecnicos;
    private List<Equipo> equipos;
    private List<Repuesto> repuestos;
    private List<OrdenReparacion> ordenesReparacion;
    private List<Factura> facturas;
    private List<UsuarioSistema> usuarios;
    
    private SistemaCompuTech() {
        this.clienteRepo = new ClienteRepository();
        this.tecnicoRepo = new TecnicoRepository();
        this.equipoRepo = new EquipoRepository();
        this.repuestoRepo = new RepuestoRepository();
        this.ordenRepo = new OrdenReparacionRepository();
        this.facturaRepo = new FacturaRepository();
        this.usuarioRepo = new UsuarioRepository();
        
        // Cargar datos desde la base de datos
        cargarDesdeBaseDeDatos();
    }
    
    public static SistemaCompuTech getInstancia() {
        if (instancia == null) {
            instancia = new SistemaCompuTech();
        }
        return instancia;
    }
    
    /**
     * Carga todos los datos desde la base de datos a las listas en memoria.
     */
    public void cargarDesdeBaseDeDatos() {
        System.out.println("\n📂 Cargando datos desde MySQL...");
        
        this.clientes = clienteRepo.obtenerTodos();
        System.out.println("   👥 Clientes cargados: " + clientes.size());
        
        this.tecnicos = tecnicoRepo.obtenerTodos();
        System.out.println("   🔧 Técnicos cargados: " + tecnicos.size());
        
        this.equipos = equipoRepo.obtenerTodos();
        System.out.println("   💻 Equipos cargados: " + equipos.size());
        
        this.repuestos = repuestoRepo.obtenerTodos();
        System.out.println("   📦 Repuestos cargados: " + repuestos.size());
        
        this.ordenesReparacion = ordenRepo.obtenerTodos();
        System.out.println("   📋 Órdenes cargadas: " + ordenesReparacion.size());
        
        this.facturas = facturaRepo.obtenerTodos();
        System.out.println("   💰 Facturas cargadas: " + facturas.size());
        
        this.usuarios = usuarioRepo.obtenerTodos();
        System.out.println("   👤 Usuarios cargados: " + usuarios.size());
        
        System.out.println("✅ Datos cargados exitosamente.\n");
    }
    
    /**
     * Recarga todos los datos desde la base de datos.
     */
    public void refrescarDatos() {
        cargarDesdeBaseDeDatos();
    }
    
    // ============ GETTERS DE LISTAS ============
    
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
    
    // ============ GETTERS DE REPOSITORIOS ============
    
    public ClienteRepository getClienteRepo() {
        return clienteRepo;
    }
    
    public TecnicoRepository getTecnicoRepo() {
        return tecnicoRepo;
    }
    
    public EquipoRepository getEquipoRepo() {
        return equipoRepo;
    }
    
    public RepuestoRepository getRepuestoRepo() {
        return repuestoRepo;
    }
    
    public OrdenReparacionRepository getOrdenRepo() {
        return ordenRepo;
    }
    
    public FacturaRepository getFacturaRepo() {
        return facturaRepo;
    }
    
    public UsuarioRepository getUsuarioRepo() {
        return usuarioRepo;
    }
    
    // ============ SETTERS PARA LISTAS ============
    
    public void setClientes(List<Cliente> clientes) {
        this.clientes = clientes;
    }
    
    public void setTecnicos(List<Tecnico> tecnicos) {
        this.tecnicos = tecnicos;
    }
    
    public void setEquipos(List<Equipo> equipos) {
        this.equipos = equipos;
    }
    
    public void setRepuestos(List<Repuesto> repuestos) {
        this.repuestos = repuestos;
    }
    
    public void setOrdenesReparacion(List<OrdenReparacion> ordenesReparacion) {
        this.ordenesReparacion = ordenesReparacion;
    }
    
    public void setFacturas(List<Factura> facturas) {
        this.facturas = facturas;
    }
}