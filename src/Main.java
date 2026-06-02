import java.time.LocalDateTime;
import java.util.List;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

import Enumeraciones.CategoriaRepuesto;
import Enumeraciones.EspecialidadTecnico;
import Enumeraciones.EstadoOrden;
import Enumeraciones.RolUsuario;
import Enumeraciones.TipoCliente;
import Enumeraciones.TipoEquipo;
import InterfazGrafica.VentanaLogin;
import Modelo.Cliente;
import Modelo.Equipo;
import Modelo.OrdenReparacion;
import Modelo.Repuesto;
import Modelo.ServicioReportes;
import Modelo.SistemaCompuTech;
import Modelo.SistemaLogs;
import Modelo.Tecnico;
import Modelo.UsuarioSistema;
import SQL.ConexionDB;

public class Main {
    
    // Servicios del sistema


    private static SistemaCompuTech sistema;
    private static SistemaLogs sistemaLogs;
    private static ServicioReportes servicioReportes;
    
    // Configuración
    private static boolean modoDesarrollo = true;
    private static boolean datosPruebaCargados = false;
    
    /**
     * Punto de entrada principal del sistema.
     */
    public static void main(String[] args) {
        
        // ============ 1. CONFIGURAR INTERFAZ GRÁFICA ============
        configurarLookAndFeel();
        
        // ============ 2. MOSTRAR BANNER DE INICIO ============
        mostrarBannerConsola();
        
        // ============ 3. INICIALIZAR SERVICIOS ============
        inicializarServicios();
        
        // ============ 4. VERIFICAR CONEXIÓN A BASE DE DATOS ============
        if (!verificarConexionBD()) {
            mostrarErrorConexion();
            return;
        }
        
        // ============ 5. INICIALIZAR SISTEMA ============
        sistema = SistemaCompuTech.getInstancia();
        
        // ============ 6. VERIFICAR DATOS INICIALES ============
        verificarDatosIniciales();
        
        // ============ 7. MOSTRAR RESUMEN EN CONSOLA ============
        mostrarResumenConsola();
        
        // ============ 8. AGREGAR HOOK DE CIERRE ============
        agregarHookCierre();
        
        // ============ 9. LANZAR INTERFAZ GRÁFICA ============
        lanzarInterfazGrafica();
    }
    
    /**
     * Configura el Look and Feel del sistema.
     */
    private static void configurarLookAndFeel() {
    try {
        UIManager.setLookAndFeel("javax.swing.plaf.nimbus.NimbusLookAndFeel");

        
    } catch (Exception e) {
        try {
            // Fallback: usar el cross-platform (Metal)
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }
    
    if (modoDesarrollo) {
        System.out.println("✅ Look and Feel: " + UIManager.getLookAndFeel().getName());
    }
}
    
    /**
     * Muestra el banner de inicio en consola.
     */
    private static void mostrarBannerConsola() {
        System.out.println("\n");
        System.out.println("╔══════════════════════════════════════════════════════════════╗");
        System.out.println("║                                                              ║");
        System.out.println("║        🖥️  SISTEMA DE GESTIÓN - COMPUTECH REPAIR             ║");
        System.out.println("║        Taller Especializado en Computadores                  ║");
        System.out.println("║                                                              ║");
        System.out.println("║        Versión 2.0 - Interfaz Gráfica Swing                  ║");
        System.out.println("║        Base de Datos: MySQL                                  ║");
        System.out.println("║        Proyecto Universitario - POO                          ║");
        System.out.println("║                                                              ║");
        System.out.println("╚══════════════════════════════════════════════════════════════╝");
        System.out.println();
    }
    
    /**
     * Inicializa los servicios del sistema.
     */
    private static void inicializarServicios() {
        sistemaLogs = SistemaLogs.getInstancia();
        servicioReportes = ServicioReportes.getInstancia();
        
        sistemaLogs.registrarOperacion("SISTEMA", "INICIALIZACION", "Iniciando servicios");
        
        if (modoDesarrollo) {
            System.out.println("🔄 Inicializando servicios...");
            System.out.println("   ✅ Sistema de Logs");
            System.out.println("   ✅ Servicio de Reportes");
            System.out.println("   ✅ Sistema de Notificaciones");
        }
    }
    
    /**
     * Verifica la conexión a la base de datos.
     * @return true si la conexión es exitosa
     */
    private static boolean verificarConexionBD() {
        System.out.print("🔌 Verificando conexión a MySQL... ");
        
        try {
            ConexionDB conexion = ConexionDB.getInstancia();
            if (conexion.getConexion() != null && !conexion.getConexion().isClosed()) {
                System.out.println("✅ Conectado");
                return true;
            }
        } catch (Exception e) {
            System.err.println("❌ Falló");
            System.err.println("   Error: " + e.getMessage());
        }
        
        return false;
    }
    
    /**
     * Muestra error de conexión y sale del sistema.
     */
    private static void mostrarErrorConexion() {
        System.err.println("\n❌ ERROR CRÍTICO: No se pudo conectar a la base de datos.");
        System.err.println("   Verifique que MySQL esté corriendo y las credenciales sean correctas.");
        System.err.println("   El sistema no puede iniciar sin conexión a la base de datos.");
        
        // Mostrar también en ventana gráfica
        SwingUtilities.invokeLater(() -> {
            JOptionPane.showMessageDialog(null,
                "No se pudo conectar a la base de datos MySQL.\n" +
                "Verifique que el servidor MySQL esté corriendo.\n\n" +
                "El sistema se cerrará.",
                "Error de Conexión",
                JOptionPane.ERROR_MESSAGE);
            System.exit(1);
        });
    }
    
    /**
     * Verifica si hay datos en la BD o carga datos de prueba.
     */
    private static void verificarDatosIniciales() {
        int totalClientes = sistema.getClienteRepo().contarClientes();
        int totalUsuarios = sistema.getUsuarios().size();
        
        System.out.println("\n📊 Estado de la base de datos:");
        System.out.println("   Clientes: " + totalClientes);
        System.out.println("   Usuarios: " + totalUsuarios);
        
        if (totalClientes == 0 && totalUsuarios == 0) {
            System.out.println("\n📦 Base de datos vacía. Cargando datos de prueba...");
            cargarDatosPrueba();
            datosPruebaCargados = true;
        } else {
            System.out.println("✅ Datos existentes encontrados. Cargando desde MySQL...");
        }
    }
    
    /**
     * Muestra resumen del sistema en consola.
     */
    private static void mostrarResumenConsola() {
        System.out.println("\n📋 RESUMEN DEL SISTEMA:");
        System.out.println("┌────────────────────────────────────────────┐");
        System.out.printf("│ Clientes registrados:    %-18d │%n", sistema.getClientes().size());
        System.out.printf("│ Técnicos registrados:    %-18d │%n", sistema.getTecnicos().size());
        System.out.printf("│ Equipos registrados:     %-18d │%n", sistema.getEquipos().size());
        System.out.printf("│ Repuestos en inventario: %-18d │%n", sistema.getRepuestos().size());
        System.out.printf("│ Órdenes de reparación:   %-18d │%n", sistema.getOrdenesReparacion().size());
        System.out.printf("│ Facturas generadas:      %-18d │%n", sistema.getFacturas().size());
        System.out.println("└────────────────────────────────────────────┘");
        
        // Mostrar órdenes activas
        long ordenesActivas = sistema.getOrdenesReparacion().stream()
            .filter(o -> o.getEstado() != EstadoOrden.ENTREGADO && o.getEstado() != EstadoOrden.CANCELADO)
            .count();
        System.out.println("🔄 Órdenes activas: " + ordenesActivas);
        
        // Mostrar alertas de stock
        List<Repuesto> stockBajo = sistema.getRepuestoRepo().obtenerStockBajo();
        if (!stockBajo.isEmpty()) {
            System.out.println("⚠️  Repuestos con stock bajo: " + stockBajo.size());
        }
        
        System.out.println("\n🔐 Usuarios disponibles:");
        for (UsuarioSistema u : sistema.getUsuarios()) {
            System.out.printf("   • %s (%s)%n", u.getUsername(), u.getRol().getDescripcion());
        }
        System.out.println();
    }
    
    /**
     * Agrega un hook para ejecutar código al cerrar el sistema.
     */
    private static void agregarHookCierre() {
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            System.out.println("\n🛑 Cerrando sistema CompuTech...");
            sistemaLogs.registrarOperacion("SISTEMA", "CIERRE", "Sistema cerrado correctamente");
            ConexionDB.getInstancia().cerrarConexion();
            System.out.println("✅ Conexión a BD cerrada.");
            System.out.println("👋 ¡Hasta luego!\n");
        }));
    }
    
    /**
     * Lanza la interfaz gráfica en el hilo de eventos de Swing.
     */
    private static void lanzarInterfazGrafica() {
        System.out.println("🚀 Iniciando interfaz gráfica...\n");
        
        SwingUtilities.invokeLater(() -> {
            try {
                VentanaLogin ventanaLogin = new VentanaLogin(sistema);
                ventanaLogin.setVisible(true);
                
                sistemaLogs.registrarOperacion("SISTEMA", "GUI_INICIADA", 
                    "Interfaz gráfica iniciada correctamente");
                
            } catch (Exception e) {
                System.err.println("❌ Error al iniciar la interfaz gráfica: " + e.getMessage());
                e.printStackTrace();
                
                SwingUtilities.invokeLater(() -> {
                    JOptionPane.showMessageDialog(null,
                        "Error al iniciar la interfaz gráfica:\n" + e.getMessage(),
                        "Error Fatal",
                        JOptionPane.ERROR_MESSAGE);
                    System.exit(1);
                });
            }
        });
    }
    
    /**
     * Carga datos de prueba en la base de datos.
     */
    private static void cargarDatosPrueba() {
        System.out.println("🔄 Generando datos de prueba...");
        
        try {
            // ============ TÉCNICOS ============
            System.out.print("   Creando técnicos... ");
            
            Tecnico t1 = new Tecnico("123456789", "Carlos Martínez", "3101234567", 
                                    "Calle 100 #15-20", "carlos@computech.com", 
                                    LocalDateTime.now().minusMonths(6), "L-V 8:00-18:00");
            t1.agregarEspecialidad(EspecialidadTecnico.HARDWARE);
            t1.agregarEspecialidad(EspecialidadTecnico.REDES);
            sistema.getTecnicoRepo().guardar(t1);
            
            Tecnico t2 = new Tecnico("987654321", "Ana Rodríguez", "3209876543", 
                                    "Carrera 50 #80-10", "ana@computech.com", 
                                    LocalDateTime.now().minusYears(1), "L-V 8:00-18:00");
            t2.agregarEspecialidad(EspecialidadTecnico.SOFTWARE);
            t2.agregarEspecialidad(EspecialidadTecnico.RECUPERACION_DATOS);
            sistema.getTecnicoRepo().guardar(t2);
            
            Tecnico t3 = new Tecnico("456123789", "Luis García", "3154561237", 
                                    "Calle 80 #20-30", "luis@computech.com", 
                                    LocalDateTime.now().minusMonths(3), "L-S 10:00-20:00");
            t3.agregarEspecialidad(EspecialidadTecnico.HARDWARE);
            t3.agregarEspecialidad(EspecialidadTecnico.IMPRESORAS);
            sistema.getTecnicoRepo().guardar(t3);
            
            System.out.println("✅ 3 técnicos");
            
            // ============ CLIENTES ============
            System.out.print("   Creando clientes... ");
            
            Cliente c1 = new Cliente("456789123", "María González", "3154567890", 
                                    "Avenida 30 #45-67", "maria@gmail.com", TipoCliente.NATURAL);
            Cliente c2 = new Cliente("789123456", "Empresa TechCorp S.A.", "3007894561", 
                                    "Calle 100 #10-20", "info@techcorp.com", TipoCliente.EMPRESA);
            Cliente c3 = new Cliente("321654987", "Pedro Ramírez", "3113216549", 
                                    "Carrera 7 #123-45", "pedro@hotmail.com", TipoCliente.NATURAL);
            Cliente c4 = new Cliente("654987321", "Laura Fernández", "3226549873", 
                                    "Diagonal 45 #20-15", "laura@gmail.com", TipoCliente.NATURAL);
            
            sistema.getClienteRepo().guardar(c1);
            sistema.getClienteRepo().guardar(c2);
            sistema.getClienteRepo().guardar(c3);
            sistema.getClienteRepo().guardar(c4);
            
            System.out.println("✅ 4 clientes");
            
            // ============ EQUIPOS ============
            System.out.print("   Creando equipos... ");
            
            Equipo e1 = new Equipo("EQ001", TipoEquipo.COMPUTADOR_PORTATIL, "Dell", 
                                  "Inspiron 15", "SN123456", "Intel i5, 8GB RAM, 256GB SSD", c1);
            Equipo e2 = new Equipo("EQ002", TipoEquipo.COMPUTADOR_ESCRITORIO, "HP", 
                                  "EliteDesk 800", "SN789012", "Intel i7, 16GB RAM, 512GB SSD", c2);
            Equipo e3 = new Equipo("EQ003", TipoEquipo.IMPRESORA, "Epson", 
                                  "L3150", "SN345678", "Multifuncional tinta continua", c1);
            Equipo e4 = new Equipo("EQ004", TipoEquipo.COMPUTADOR_PORTATIL, "Lenovo", 
                                  "ThinkPad X1", "SN901234", "Intel i7, 16GB RAM", c3);
            Equipo e5 = new Equipo("EQ005", TipoEquipo.COMPUTADOR_ESCRITORIO, "ASUS", 
                                  "ROG Strix", "SN567890", "AMD Ryzen 7, 32GB RAM", c4);
            
            sistema.getEquipoRepo().guardar(e1);
            sistema.getEquipoRepo().guardar(e2);
            sistema.getEquipoRepo().guardar(e3);
            sistema.getEquipoRepo().guardar(e4);
            sistema.getEquipoRepo().guardar(e5);
            
            System.out.println("✅ 5 equipos");
            
            // ============ REPUESTOS ============
            System.out.print("   Creando repuestos... ");
            
            Repuesto r1 = new Repuesto("R001", "Disco SSD 240GB", "SSD Kingston A400", 
                                      CategoriaRepuesto.DISCO_DURO, "Kingston", "TechProveedor", 
                                      120000, 180000, 10, 3, "A-1");
            Repuesto r2 = new Repuesto("R002", "Memoria RAM 8GB", "DDR4 Corsair 3200MHz", 
                                      CategoriaRepuesto.MEMORIA_RAM, "Corsair", "TechProveedor", 
                                      80000, 120000, 15, 5, "A-2");
            Repuesto r3 = new Repuesto("R003", "Fuente Poder 500W", "EVGA 500W 80+", 
                                      CategoriaRepuesto.FUENTE_PODER, "EVGA", "ElectroParts", 
                                      90000, 135000, 2, 3, "B-1");
            Repuesto r4 = new Repuesto("R004", "Pasta Térmica", "Arctic MX-4 4g", 
                                      CategoriaRepuesto.OTRO, "Arctic", "ElectroParts", 
                                      15000, 25000, 20, 10, "C-1");
            
            sistema.getRepuestoRepo().guardar(r1);
            sistema.getRepuestoRepo().guardar(r2);
            sistema.getRepuestoRepo().guardar(r3);
            sistema.getRepuestoRepo().guardar(r4);
            
            System.out.println("✅ 4 repuestos");
            
            // ============ ÓRDENES ============
            System.out.print("   Creando órdenes... ");
            
            OrdenReparacion o1 = new OrdenReparacion(0, LocalDateTime.now().minusDays(3), 
                                                    "No enciende, pantalla negra", c1, e1);
            int id1 = sistema.getOrdenRepo().guardar(o1);
            sistema.getOrdenRepo().asignarTecnico(id1, t1.getCedula());
            sistema.getOrdenRepo().actualizarDiagnostico(id1, "Fallo en tarjeta madre", 6.0);
            sistema.getOrdenRepo().actualizarEstado(id1, EstadoOrden.EN_REPARACION);
            sistema.getOrdenRepo().registrarUsoRepuesto(id1, "R004", 1, 25000);
            sistema.getRepuestoRepo().decrementarStock("R004", 1);
            
            OrdenReparacion o2 = new OrdenReparacion(0, LocalDateTime.now().minusDays(1), 
                                                    "Equipo muy lento", c2, e2);
            int id2 = sistema.getOrdenRepo().guardar(o2);
            sistema.getOrdenRepo().asignarTecnico(id2, t2.getCedula());
            sistema.getOrdenRepo().actualizarEstado(id2, EstadoOrden.EN_DIAGNOSTICO);
            
            System.out.println("✅ 2 órdenes");
            
            // ============ USUARIOS ============
            System.out.print("   Creando usuarios... ");
            
            UsuarioSistema admin = new UsuarioSistema("admin", "admin123", RolUsuario.ADMINISTRADOR, null);
            UsuarioSistema recep = new UsuarioSistema("recepcion", "recep123", RolUsuario.RECEPCIONISTA, null);
            UsuarioSistema tec = new UsuarioSistema("tecnico1", "taller123", RolUsuario.TECNICO, t1);
            
            sistema.getUsuarioRepo().guardar(admin);
            sistema.getUsuarioRepo().guardar(recep);
            sistema.getUsuarioRepo().guardar(tec);
            
            System.out.println("✅ 3 usuarios");
            
            // Recargar datos
            sistema.refrescarDatos();
            
            System.out.println("\n✅ Datos de prueba cargados exitosamente en MySQL.");
            System.out.println("   Los datos persistirán entre ejecuciones.\n");
            
            sistemaLogs.registrarOperacion("SISTEMA", "CARGA_DATOS", "Datos de prueba cargados");
            
        } catch (Exception e) {
            System.err.println("❌ Error al cargar datos de prueba: " + e.getMessage());
            e.printStackTrace();
        }
    }
}