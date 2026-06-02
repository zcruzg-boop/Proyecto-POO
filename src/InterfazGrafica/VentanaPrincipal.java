package InterfazGrafica;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;

import Enumeraciones.EspecialidadTecnico;
import Enumeraciones.EstadoOrden;
import Enumeraciones.RolUsuario;
import Modelo.Cliente;
import Modelo.Equipo;
import Modelo.Factura;
import Modelo.OrdenReparacion;
import Modelo.Repuesto;
import Modelo.ServicioBusqueda;
import Modelo.ServicioReportes;
import Modelo.SistemaCompuTech;
import Modelo.SistemaLogs;
import Modelo.SistemaNotificaciones;
import Modelo.Tecnico;
import Modelo.UsuarioSistema;
import SQL.ConexionDB;

import java.awt.*;
import java.awt.event.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Ventana principal del sistema CompuTech con interfaz gráfica Swing.
 */
public class VentanaPrincipal extends JFrame {
    
    private SistemaCompuTech sistema;
    private UsuarioSistema usuarioActual;
    private SistemaLogs sistemaLogs;
    private SistemaNotificaciones sistemaNotificaciones;
    private ServicioBusqueda servicioBusqueda;
    private ServicioReportes servicioReportes;
    private DateTimeFormatter dateFormatter;
    
    // Componentes de la interfaz
    private JPanel panelPrincipal;
    private JLabel lblUsuario;
    private JLabel lblRol;
    private JTabbedPane tabbedPane;
    private JTextArea areaLog;
    
    // Tablas
    private JTable tablaClientes;
    private JTable tablaEquipos;
    private JTable tablaTecnicos;
    private JTable tablaRepuestos;
    private JTable tablaOrdenes;
    private JTable tablaFacturas;
    
    private DefaultTableModel modeloTablaClientes;
    private DefaultTableModel modeloTablaEquipos;
    private DefaultTableModel modeloTablaTecnicos;
    private DefaultTableModel modeloTablaRepuestos;
    private DefaultTableModel modeloTablaOrdenes;
    private DefaultTableModel modeloTablaFacturas;
    
    // Colores de la aplicación
    private static final Color COLOR_PRIMARIO = new Color(33, 150, 243);    // Azul
    private static final Color COLOR_SECUNDARIO = new Color(255, 87, 34);   // Naranja
    private static final Color COLOR_FONDO = new Color(245, 245, 245);      // Gris claro
    private static final Color COLOR_EXITO = new Color(76, 175, 80);        // Verde
    private static final Color COLOR_ERROR = new Color(244, 67, 54);        // Rojo
    private static final Color COLOR_TEXTO = new Color(33, 33, 33);         // Casi negro
    
    public VentanaPrincipal(SistemaCompuTech sistema, UsuarioSistema usuario) {
        this.sistema = sistema;
        this.usuarioActual = usuario;
        this.sistemaLogs = SistemaLogs.getInstancia();
        this.sistemaNotificaciones = SistemaNotificaciones.getInstancia();
        this.servicioBusqueda = ServicioBusqueda.getInstancia();
        this.servicioReportes = ServicioReportes.getInstancia();
        this.dateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
        
        configurarVentana();
        inicializarComponentes();
        crearPanelSuperior();
        crearTabbedPane();
        crearBarraEstado();
        cargarDatosIniciales();
        
        setVisible(true);
    }
    
    private void configurarVentana() {
        setTitle("CompuTech Repair - Sistema de Gestión v1.0");
        setSize(1200, 800);
        setMinimumSize(new Dimension(1000, 700));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        
        // Cerrar conexión a BD al salir
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                ConexionDB.getInstancia().cerrarConexion();
                sistemaLogs.registrarOperacion(usuarioActual.getUsername(), 
                                               "CIERRE_SESION", "Aplicación cerrada");
            }
        });
        
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    private void inicializarComponentes() {
        panelPrincipal = new JPanel(new BorderLayout());
        setContentPane(panelPrincipal);
        
        // Modelos de tabla
        modeloTablaClientes = new DefaultTableModel(
            new String[]{"Cédula", "Nombre", "Teléfono", "Email", "Tipo"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        
        modeloTablaEquipos = new DefaultTableModel(
            new String[]{"ID", "Tipo", "Marca", "Modelo", "Serie", "Propietario"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        
        modeloTablaTecnicos = new DefaultTableModel(
            new String[]{"Cédula", "Nombre", "Teléfono", "Especialidades", "Horario"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        
        modeloTablaRepuestos = new DefaultTableModel(
            new String[]{"Código", "Nombre", "Categoría", "Stock", "Mínimo", "Precio Venta", "Estado"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        
        modeloTablaOrdenes = new DefaultTableModel(
            new String[]{"ID", "Fecha", "Cliente", "Equipo", "Estado", "Técnico"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        
        modeloTablaFacturas = new DefaultTableModel(
            new String[]{"ID", "Fecha", "Cliente", "Total", "Forma Pago"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        
        tablaClientes = new JTable(modeloTablaClientes);
        tablaEquipos = new JTable(modeloTablaEquipos);
        tablaTecnicos = new JTable(modeloTablaTecnicos);
        tablaRepuestos = new JTable(modeloTablaRepuestos);
        tablaOrdenes = new JTable(modeloTablaOrdenes);
        tablaFacturas = new JTable(modeloTablaFacturas);
        
        configurarTablas();
    }
    
    private void configurarTablas() {
        JTable[] tablas = {tablaClientes, tablaEquipos, tablaTecnicos, 
                          tablaRepuestos, tablaOrdenes, tablaFacturas};
        
        for (JTable tabla : tablas) {
            tabla.setRowHeight(25);
            tabla.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
            tabla.getTableHeader().setBackground(COLOR_PRIMARIO);
            tabla.getTableHeader().setForeground(Color.WHITE);
            tabla.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            tabla.setSelectionBackground(new Color(187, 222, 251));
            tabla.setSelectionForeground(COLOR_TEXTO);
            tabla.setShowGrid(true);
            tabla.setGridColor(new Color(224, 224, 224));
            
            // Sorter para ordenar columnas
            TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<>(
                (DefaultTableModel) tabla.getModel());
            tabla.setRowSorter(sorter);
        }
    }
    
    private void crearPanelSuperior() {
        JPanel panelSuperior = new JPanel(new BorderLayout());
        panelSuperior.setBackground(COLOR_PRIMARIO);
        panelSuperior.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        
        // Logo y título
        JPanel panelTitulo = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panelTitulo.setBackground(COLOR_PRIMARIO);
        
        JLabel lblTitulo = new JLabel("CompuTech Repair");
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 24));
        lblTitulo.setForeground(Color.WHITE);
        panelTitulo.add(lblTitulo);
        
        // Información del usuario
        JPanel panelUsuario = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        panelUsuario.setBackground(COLOR_PRIMARIO);
        
        JPanel panelInfoUsuario = new JPanel(new GridLayout(2, 1, 5, 2));
        panelInfoUsuario.setBackground(COLOR_PRIMARIO);
        
        lblUsuario = new JLabel("👤 " + usuarioActual.getUsername());
        lblUsuario.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblUsuario.setForeground(Color.WHITE);
        
        lblRol = new JLabel("🔑 " + usuarioActual.getRol().getDescripcion());
        lblRol.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblRol.setForeground(new Color(224, 224, 224));
        
        panelInfoUsuario.add(lblUsuario);
        panelInfoUsuario.add(lblRol);
        panelUsuario.add(panelInfoUsuario);
        
        // Botón cerrar sesión
        JButton btnCerrarSesion = crearBoton("🚪 Cerrar Sesión", COLOR_SECUNDARIO);
        btnCerrarSesion.addActionListener(e -> cerrarSesion());
        panelUsuario.add(btnCerrarSesion);
        
        panelSuperior.add(panelTitulo, BorderLayout.WEST);
        panelSuperior.add(panelUsuario, BorderLayout.EAST);
        
        panelPrincipal.add(panelSuperior, BorderLayout.NORTH);
    }
    
    private void crearTabbedPane() {
        tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("Segoe UI", Font.BOLD, 13));
        tabbedPane.setBackground(Color.WHITE);
        tabbedPane.setForeground(COLOR_PRIMARIO);
        
        // Pestañas según el rol
        crearPestanaClientes();
        crearPestanaEquipos();
        
        if (usuarioActual.getRol() == RolUsuario.ADMINISTRADOR) {
            crearPestanaTecnicos();
            crearPestanaRepuestos();
            crearPestanaOrdenes();
            crearPestanaFacturas();
            crearPestanaReportes();
        } else if (usuarioActual.getRol() == RolUsuario.TECNICO) {
            crearPestanaRepuestos();
            crearPestanaOrdenes();
        } else if (usuarioActual.getRol() == RolUsuario.RECEPCIONISTA) {
            crearPestanaRepuestos();
            crearPestanaOrdenes();
            crearPestanaFacturas();
        }
        
        JScrollPane scrollTabbed = new JScrollPane(tabbedPane);
        panelPrincipal.add(scrollTabbed, BorderLayout.CENTER);
    }
    
    private void crearPestanaClientes() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        
        // Panel de botones
        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        panelBotones.setBackground(Color.WHITE);
        
        JButton btnNuevo = crearBoton("➕ Nuevo Cliente", COLOR_EXITO);
        JButton btnEditar = crearBoton("✏️ Editar", COLOR_PRIMARIO);
        JButton btnEliminar = crearBoton("🗑️ Eliminar", COLOR_ERROR);
        JButton btnActualizar = crearBoton("🔄 Actualizar", new Color(255, 193, 7));
        
        btnNuevo.addActionListener(e -> mostrarDialogoCliente(null));
        btnEditar.addActionListener(e -> editarClienteSeleccionado());
        btnEliminar.addActionListener(e -> eliminarClienteSeleccionado());
        btnActualizar.addActionListener(e -> cargarTablaClientes());
        
        JTextField txtBuscar = new JTextField(20);
        txtBuscar.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        txtBuscar.putClientProperty("JTextField.placeholderText", "Buscar cliente...");
        txtBuscar.addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                filtrarTablaClientes(txtBuscar.getText());
            }
        });
        
        panelBotones.add(btnNuevo);
        panelBotones.add(btnEditar);
        panelBotones.add(btnEliminar);
        panelBotones.add(btnActualizar);
        panelBotones.add(new JLabel("  │  "));
        panelBotones.add(new JLabel("🔍"));
        panelBotones.add(txtBuscar);
        
        panel.add(panelBotones, BorderLayout.NORTH);
        
        // Tabla
        JScrollPane scrollTabla = new JScrollPane(tablaClientes);
        scrollTabla.setBorder(BorderFactory.createEmptyBorder());
        panel.add(scrollTabla, BorderLayout.CENTER);
        
        tabbedPane.addTab("👥 Clientes", panel);
    }
    
    private void crearPestanaEquipos() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        
        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        panelBotones.setBackground(Color.WHITE);
        
        JButton btnNuevo = crearBoton("➕ Nuevo Equipo", COLOR_EXITO);
        JButton btnActualizar = crearBoton("🔄 Actualizar", new Color(255, 193, 7));
        
        btnNuevo.addActionListener(e -> mostrarDialogoEquipo(null));
        btnActualizar.addActionListener(e -> cargarTablaEquipos());
        
        panelBotones.add(btnNuevo);
        panelBotones.add(btnActualizar);
        
        panel.add(panelBotones, BorderLayout.NORTH);
        
        JScrollPane scrollTabla = new JScrollPane(tablaEquipos);
        panel.add(scrollTabla, BorderLayout.CENTER);
        
        tabbedPane.addTab("💻 Equipos", panel);
    }
    
    private void crearPestanaTecnicos() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        
        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        panelBotones.setBackground(Color.WHITE);
        
        JButton btnNuevo = crearBoton("➕ Nuevo Técnico", COLOR_EXITO);
        JButton btnActualizar = crearBoton("🔄 Actualizar", new Color(255, 193, 7));
        
        btnNuevo.addActionListener(e -> mostrarDialogoTecnico(null));
        btnActualizar.addActionListener(e -> cargarTablaTecnicos());
        
        panelBotones.add(btnNuevo);
        panelBotones.add(btnActualizar);
        
        panel.add(panelBotones, BorderLayout.NORTH);
        
        JScrollPane scrollTabla = new JScrollPane(tablaTecnicos);
        panel.add(scrollTabla, BorderLayout.CENTER);
        
        tabbedPane.addTab("🔧 Técnicos", panel);
    }
    
    private void crearPestanaRepuestos() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        
        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        panelBotones.setBackground(Color.WHITE);
        
        JButton btnNuevo = crearBoton("➕ Nuevo Repuesto", COLOR_EXITO);
        JButton btnEntrada = crearBoton("📥 Entrada Stock", COLOR_PRIMARIO);
        JButton btnActualizar = crearBoton("🔄 Actualizar", new Color(255, 193, 7));
        
        btnNuevo.addActionListener(e -> mostrarDialogoRepuesto(null));
        btnEntrada.addActionListener(e -> mostrarDialogoEntradaStock());
        btnActualizar.addActionListener(e -> cargarTablaRepuestos());
        
        // Mostrar alertas de stock bajo
        List<Repuesto> stockBajo = sistema.getRepuestoRepo().obtenerStockBajo();
        if (!stockBajo.isEmpty()) {
            JButton btnAlertas = crearBoton("⚠️ Stock Bajo (" + stockBajo.size() + ")", COLOR_ERROR);
            btnAlertas.addActionListener(e -> mostrarAlertasStock());
            panelBotones.add(btnAlertas);
        }
        
        panelBotones.add(btnNuevo);
        panelBotones.add(btnEntrada);
        panelBotones.add(btnActualizar);
        
        panel.add(panelBotones, BorderLayout.NORTH);
        
        JScrollPane scrollTabla = new JScrollPane(tablaRepuestos);
        panel.add(scrollTabla, BorderLayout.CENTER);
        
        tabbedPane.addTab("📦 Repuestos", panel);
    }
    
    private void crearPestanaOrdenes() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        
        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        panelBotones.setBackground(Color.WHITE);
        
        JButton btnNueva = crearBoton("➕ Nueva Orden", COLOR_EXITO);
        JButton btnCambiarEstado = crearBoton("🔄 Cambiar Estado", COLOR_PRIMARIO);
        JButton btnDetalle = crearBoton("📋 Ver Detalle", new Color(0, 150, 136));
        JButton btnActualizar = crearBoton("🔄 Actualizar", new Color(255, 193, 7));
        
        btnNueva.addActionListener(e -> mostrarDialogoOrden());
        btnCambiarEstado.addActionListener(e -> cambiarEstadoOrden());
        btnDetalle.addActionListener(e -> verDetalleOrden());
        btnActualizar.addActionListener(e -> cargarTablaOrdenes());
        
        // Filtro por estado
        JComboBox<String> cmbFiltroEstado = new JComboBox<>();
        cmbFiltroEstado.addItem("Todos");
        for (EstadoOrden estado : EstadoOrden.values()) {
            cmbFiltroEstado.addItem(estado.getDescripcion());
        }
        cmbFiltroEstado.addActionListener(e -> filtrarOrdenesPorEstado(
            (String) cmbFiltroEstado.getSelectedItem()));
        
        panelBotones.add(btnNueva);
        panelBotones.add(btnCambiarEstado);
        panelBotones.add(btnDetalle);
        panelBotones.add(btnActualizar);
        panelBotones.add(new JLabel("  │  "));
        panelBotones.add(new JLabel("Filtro:"));
        panelBotones.add(cmbFiltroEstado);
        
        panel.add(panelBotones, BorderLayout.NORTH);
        
        JScrollPane scrollTabla = new JScrollPane(tablaOrdenes);
        panel.add(scrollTabla, BorderLayout.CENTER);
        
        tabbedPane.addTab("📋 Órdenes", panel);
    }
    
    private void crearPestanaFacturas() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        
        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        panelBotones.setBackground(Color.WHITE);
        
        JButton btnGenerar = crearBoton("💰 Generar Factura", COLOR_EXITO);
        JButton btnActualizar = crearBoton("🔄 Actualizar", new Color(255, 193, 7));
        
        btnGenerar.addActionListener(e -> mostrarDialogoFactura());
        btnActualizar.addActionListener(e -> cargarTablaFacturas());
        
        panelBotones.add(btnGenerar);
        panelBotones.add(btnActualizar);
        
        panel.add(panelBotones, BorderLayout.NORTH);
        
        JScrollPane scrollTabla = new JScrollPane(tablaFacturas);
        panel.add(scrollTabla, BorderLayout.CENTER);
        
        tabbedPane.addTab("💰 Facturas", panel);
    }
    
    private void crearPestanaReportes() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        
        JPanel panelBotones = new JPanel(new GridLayout(3, 2, 10, 10));
        panelBotones.setBorder(BorderFactory.createEmptyBorder(30, 50, 30, 50));
        panelBotones.setBackground(Color.WHITE);
        
        JButton btnEstadisticas = crearBotonGrande("📊 Estadísticas Generales");
        JButton btnReparaciones = crearBotonGrande("📋 Reparaciones por Período");
        JButton btnRentabilidad = crearBotonGrande("💰 Rentabilidad por Técnico");
        JButton btnRepuestos = crearBotonGrande("🔩 Repuestos Más Utilizados");
        JButton btnHistorial = crearBotonGrande("📝 Historial por Cliente");
        JButton btnRefrescar = crearBotonGrande("🔄 Refrescar Datos");
        
        btnEstadisticas.addActionListener(e -> mostrarEstadisticas());
        btnReparaciones.addActionListener(e -> mostrarReporteReparaciones());
        btnRentabilidad.addActionListener(e -> mostrarRentabilidadTecnicos());
        btnRepuestos.addActionListener(e -> mostrarRepuestosMasUsados());
        btnHistorial.addActionListener(e -> mostrarHistorialCliente());
        btnRefrescar.addActionListener(e -> {
            sistema.refrescarDatos();
            cargarDatosIniciales();
            JOptionPane.showMessageDialog(this, "Datos refrescados desde MySQL.");
        });
        
        panelBotones.add(btnEstadisticas);
        panelBotones.add(btnReparaciones);
        panelBotones.add(btnRentabilidad);
        panelBotones.add(btnRepuestos);
        panelBotones.add(btnHistorial);
        panelBotones.add(btnRefrescar);
        
        panel.add(panelBotones, BorderLayout.CENTER);
        
        tabbedPane.addTab("📊 Reportes", panel);
    }
    
    private void crearBarraEstado() {
        JPanel barraEstado = new JPanel(new BorderLayout());
        barraEstado.setBackground(new Color(224, 224, 224));
        barraEstado.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
        
        JLabel lblEstado = new JLabel("✅ Sistema conectado a MySQL | " + 
                                     sistema.getClientes().size() + " clientes | " +
                                     sistema.getOrdenesReparacion().size() + " órdenes");
        lblEstado.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        
        JLabel lblHora = new JLabel(LocalDateTime.now().format(dateFormatter));
        lblHora.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        
        barraEstado.add(lblEstado, BorderLayout.WEST);
        barraEstado.add(lblHora, BorderLayout.EAST);
        
        panelPrincipal.add(barraEstado, BorderLayout.SOUTH);
    }
    
    // ============ CARGAR DATOS EN TABLAS ============
    
    private void cargarDatosIniciales() {
        cargarTablaClientes();
        cargarTablaEquipos();
        cargarTablaTecnicos();
        cargarTablaRepuestos();
        cargarTablaOrdenes();
        cargarTablaFacturas();
    }
    
    private void cargarTablaClientes() {
        modeloTablaClientes.setRowCount(0);
        for (Cliente c : sistema.getClientes()) {
            modeloTablaClientes.addRow(new Object[]{
                c.getCedula(),
                c.getNombreCompleto(),
                c.getTelefono(),
                c.getEmail(),
                c.getTipoCliente().getDescripcion()
            });
        }
    }
    
    private void cargarTablaEquipos() {
        modeloTablaEquipos.setRowCount(0);
        for (Equipo e : sistema.getEquipos()) {
            modeloTablaEquipos.addRow(new Object[]{
                e.getId(),
                e.getTipo().getDescripcion(),
                e.getMarca(),
                e.getModelo(),
                e.getNumeroSerie(),
                e.getPropietario().getNombreCompleto()
            });
        }
    }
    
    private void cargarTablaTecnicos() {
        modeloTablaTecnicos.setRowCount(0);
        for (Tecnico t : sistema.getTecnicos()) {
            String especialidades = t.getEspecialidades().stream()
                .map(EspecialidadTecnico::getDescripcion)
                .collect(Collectors.joining(", "));
            
            modeloTablaTecnicos.addRow(new Object[]{
                t.getCedula(),
                t.getNombreCompleto(),
                t.getTelefono(),
                especialidades,
                t.getHorarioTrabajo()
            });
        }
    }
    
    private void cargarTablaRepuestos() {
        modeloTablaRepuestos.setRowCount(0);
        for (Repuesto r : sistema.getRepuestos()) {
            String estado = r.tieneStockBajo() ? "⚠️ BAJO" : "✅ OK";
            modeloTablaRepuestos.addRow(new Object[]{
                r.getCodigo(),
                r.getNombre(),
                r.getCategoria().getDescripcion(),
                r.getStockActual(),
                r.getStockMinimo(),
                String.format("$%,.2f", r.getPrecioVenta()),
                estado
            });
        }
    }
    
    private void cargarTablaOrdenes() {
        modeloTablaOrdenes.setRowCount(0);
        for (OrdenReparacion o : sistema.getOrdenesReparacion()) {
            String tecnicos = o.getTecnicosAsignados().stream()
                .map(Tecnico::getNombreCompleto)
                .collect(Collectors.joining(", "));
            if (tecnicos.isEmpty()) tecnicos = "No asignado";
            
            modeloTablaOrdenes.addRow(new Object[]{
                o.getId(),
                o.getFechaIngreso().format(dateFormatter),
                o.getCliente().getNombreCompleto(),
                o.getEquipo().getMarca() + " " + o.getEquipo().getModelo(),
                o.getEstado().getDescripcion(),
                tecnicos
            });
        }
    }
    
    private void cargarTablaFacturas() {
        modeloTablaFacturas.setRowCount(0);
        for (Factura f : sistema.getFacturas()) {
            modeloTablaFacturas.addRow(new Object[]{
                f.getId(),
                f.getFecha().format(dateFormatter),
                f.getCliente().getNombreCompleto(),
                String.format("$%,.2f", f.calcularTotal()),
                f.getFormaPago().getDescripcion()
            });
        }
    }
    
    // ============ FILTROS ============
    
    private void filtrarTablaClientes(String texto) {
        TableRowSorter<DefaultTableModel> sorter = 
            (TableRowSorter<DefaultTableModel>) tablaClientes.getRowSorter();
        if (texto.isEmpty()) {
            sorter.setRowFilter(null);
        } else {
            sorter.setRowFilter(RowFilter.regexFilter("(?i)" + texto));
        }
    }
    
    private void filtrarOrdenesPorEstado(String estado) {
        TableRowSorter<DefaultTableModel> sorter = 
            (TableRowSorter<DefaultTableModel>) tablaOrdenes.getRowSorter();
        if (estado.equals("Todos")) {
            sorter.setRowFilter(null);
        } else {
            sorter.setRowFilter(RowFilter.regexFilter(estado, 4));
        }
    }
    
    // ============ DIÁLOGOS ============
    
    private void mostrarDialogoCliente(Cliente clienteExistente) {
        DialogoCliente dialogo = new DialogoCliente(this, sistema, clienteExistente);
        if (dialogo.isGuardado()) {
            sistema.refrescarDatos();
            cargarTablaClientes();
        }
    }
    
    private void mostrarDialogoEquipo(Equipo equipoExistente) {
        DialogoEquipo dialogo = new DialogoEquipo(this, sistema, equipoExistente);
        if (dialogo.isGuardado()) {
            sistema.refrescarDatos();
            cargarTablaEquipos();
        }
    }
    
    private void mostrarDialogoTecnico(Tecnico tecnicoExistente) {
        DialogoTecnico dialogo = new DialogoTecnico(this, sistema, tecnicoExistente);
        if (dialogo.isGuardado()) {
            sistema.refrescarDatos();
            cargarTablaTecnicos();
        }
    }
    
    private void mostrarDialogoRepuesto(Repuesto repuestoExistente) {
        DialogoRepuesto dialogo = new DialogoRepuesto(this, sistema, repuestoExistente);
        if (dialogo.isGuardado()) {
            sistema.refrescarDatos();
            cargarTablaRepuestos();
        }
    }
    
    private void mostrarDialogoEntradaStock() {
        int fila = tablaRepuestos.getSelectedRow();
        if (fila == -1) {
            JOptionPane.showMessageDialog(this, "Seleccione un repuesto primero.");
            return;
        }
        
        int filaReal = tablaRepuestos.convertRowIndexToModel(fila);
        String codigo = (String) modeloTablaRepuestos.getValueAt(filaReal, 0);
        Repuesto repuesto = sistema.getRepuestoRepo().buscarPorCodigo(codigo);
        
        if (repuesto != null) {
            DialogoEntradaStock dialogo = new DialogoEntradaStock(this, sistema, repuesto);
            if (dialogo.isGuardado()) {
                sistema.refrescarDatos();
                cargarTablaRepuestos();
            }
        }
    }
    
    private void mostrarDialogoOrden() {
        DialogoOrden dialogo = new DialogoOrden(this, sistema);
        if (dialogo.isGuardado()) {
            sistema.refrescarDatos();
            cargarTablaOrdenes();
        }
    }
    
    private void mostrarDialogoFactura() {
        int fila = tablaOrdenes.getSelectedRow();
        if (fila == -1) {
            JOptionPane.showMessageDialog(this, "Seleccione una orden completada primero.");
            return;
        }
        
        int filaReal = tablaOrdenes.convertRowIndexToModel(fila);
        int idOrden = (int) modeloTablaOrdenes.getValueAt(filaReal, 0);
        OrdenReparacion orden = sistema.getOrdenRepo().buscarPorId(idOrden);
        
        if (orden != null) {
            DialogoFactura dialogo = new DialogoFactura(this, sistema, orden);
            if (dialogo.isGuardado()) {
                sistema.refrescarDatos();
                cargarTablaFacturas();
            }
        }
    }
    
    private void editarClienteSeleccionado() {
        int fila = tablaClientes.getSelectedRow();
        if (fila == -1) {
            JOptionPane.showMessageDialog(this, "Seleccione un cliente para editar.");
            return;
        }
        
        int filaReal = tablaClientes.convertRowIndexToModel(fila);
        String cedula = (String) modeloTablaClientes.getValueAt(filaReal, 0);
        Cliente cliente = sistema.getClienteRepo().buscarPorCedula(cedula);
        
        if (cliente != null) {
            mostrarDialogoCliente(cliente);
        }
    }
    
    private void eliminarClienteSeleccionado() {
        int fila = tablaClientes.getSelectedRow();
        if (fila == -1) {
            JOptionPane.showMessageDialog(this, "Seleccione un cliente para eliminar.");
            return;
        }
        
        int filaReal = tablaClientes.convertRowIndexToModel(fila);
        String cedula = (String) modeloTablaClientes.getValueAt(filaReal, 0);
        String nombre = (String) modeloTablaClientes.getValueAt(filaReal, 1);
        
        int confirmacion = JOptionPane.showConfirmDialog(this,
            "¿Está seguro de eliminar a " + nombre + "?",
            "Confirmar eliminación",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE);
        
        if (confirmacion == JOptionPane.YES_OPTION) {
            if (sistema.getClienteRepo().eliminar(cedula)) {
                sistema.refrescarDatos();
                cargarTablaClientes();
                JOptionPane.showMessageDialog(this, "Cliente eliminado exitosamente.");
            }
        }
    }
    
    private void cambiarEstadoOrden() {
        int fila = tablaOrdenes.getSelectedRow();
        if (fila == -1) {
            JOptionPane.showMessageDialog(this, "Seleccione una orden.");
            return;
        }
        
        int filaReal = tablaOrdenes.convertRowIndexToModel(fila);
        int idOrden = (int) modeloTablaOrdenes.getValueAt(filaReal, 0);
        OrdenReparacion orden = sistema.getOrdenRepo().buscarPorId(idOrden);
        
        if (orden != null) {
            DialogoCambiarEstado dialogo = new DialogoCambiarEstado(this, sistema, orden);
            if (dialogo.isGuardado()) {
                sistema.refrescarDatos();
                cargarTablaOrdenes();
            }
        }
    }
    
    private void verDetalleOrden() {
        int fila = tablaOrdenes.getSelectedRow();
        if (fila == -1) {
            JOptionPane.showMessageDialog(this, "Seleccione una orden.");
            return;
        }
        
        int filaReal = tablaOrdenes.convertRowIndexToModel(fila);
        int idOrden = (int) modeloTablaOrdenes.getValueAt(filaReal, 0);
        OrdenReparacion orden = sistema.getOrdenRepo().buscarPorId(idOrden);
        
        if (orden != null) {
            new DialogoDetalleOrden(this, orden);
        }
    }
    
    // ============ REPORTES ============
    
    private void mostrarEstadisticas() {
        ServicioReportes.EstadisticasTaller stats = servicioReportes.generarEstadisticasTaller(
            sistema.getOrdenesReparacion(), sistema.getRepuestos(), sistema.getClientes());
        
        String mensaje = String.format(
            "📊 ESTADÍSTICAS GENERALES\n\n" +
            "Total órdenes: %d\n" +
            "Órdenes activas: %d\n" +
            "Órdenes entregadas: %d\n" +
            "Total clientes: %d\n" +
            "Repuestos bajo stock: %d\n" +
            "Valor inventario: $%,.2f",
            stats.getTotalOrdenes(),
            stats.getOrdenesActivas(),
            stats.getOrdenesEntregadas(),
            stats.getTotalClientes(),
            stats.getRepuestosBajoStock(),
            stats.getValorInventario()
        );
        
        JOptionPane.showMessageDialog(this, mensaje, "Estadísticas", JOptionPane.INFORMATION_MESSAGE);
    }
    
    private void mostrarReporteReparaciones() {
        new DialogoReporteReparaciones(this, sistema, servicioReportes);
    }
    
    private void mostrarRentabilidadTecnicos() {
        new DialogoRentabilidadTecnicos(this, sistema, servicioReportes);
    }
    
    private void mostrarRepuestosMasUsados() {
        new DialogoRepuestosMasUsados(this, sistema, servicioReportes);
    }
    
    private void mostrarHistorialCliente() {
        String cedula = JOptionPane.showInputDialog(this, "Ingrese la cédula del cliente:");
        if (cedula != null && !cedula.trim().isEmpty()) {
            Cliente cliente = sistema.getClienteRepo().buscarPorCedula(cedula.trim());
            if (cliente != null) {
                new DialogoHistorialCliente(this, cliente);
            } else {
                JOptionPane.showMessageDialog(this, "Cliente no encontrado.");
            }
        }
    }
    
    private void mostrarAlertasStock() {
        List<Repuesto> stockBajo = sistema.getRepuestoRepo().obtenerStockBajo();
        StringBuilder mensaje = new StringBuilder("⚠️ REPUESTOS CON STOCK BAJO:\n\n");
        
        for (Repuesto r : stockBajo) {
            mensaje.append(String.format("• %s - %s | Stock: %d (Mín: %d)\n",
                r.getCodigo(), r.getNombre(), r.getStockActual(), r.getStockMinimo()));
        }
        
        JOptionPane.showMessageDialog(this, mensaje.toString(), 
            "Alertas de Stock", JOptionPane.WARNING_MESSAGE);
    }
    
    // ============ UTILIDADES ============
    
    private JButton crearBoton(String texto, Color color) {
        JButton boton = new JButton(texto);
        boton.setBackground(color);
        boton.setForeground(Color.WHITE);
        boton.setFont(new Font("Segoe UI", Font.BOLD, 12));
        boton.setFocusPainted(false);
        boton.setBorder(BorderFactory.createEmptyBorder(8, 15, 8, 15));
        boton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        boton.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                boton.setBackground(color.darker());
            }
            @Override
            public void mouseExited(MouseEvent e) {
                boton.setBackground(color);
            }
        });
        
        return boton;
    }
    
    private JButton crearBotonGrande(String texto) {
        JButton boton = new JButton(texto);
        boton.setBackground(COLOR_PRIMARIO);
        boton.setForeground(Color.WHITE);
        boton.setFont(new Font("Segoe UI", Font.BOLD, 14));
        boton.setFocusPainted(false);
        boton.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));
        boton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        boton.setPreferredSize(new Dimension(250, 60));
        
        boton.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                boton.setBackground(COLOR_PRIMARIO.darker());
            }
            @Override
            public void mouseExited(MouseEvent e) {
                boton.setBackground(COLOR_PRIMARIO);
            }
        });
        
        return boton;
    }
    
    private void cerrarSesion() {
        int confirmacion = JOptionPane.showConfirmDialog(this,
            "¿Está seguro de cerrar sesión?",
            "Cerrar Sesión",
            JOptionPane.YES_NO_OPTION);
        
        if (confirmacion == JOptionPane.YES_OPTION) {
            sistemaLogs.registrarOperacion(usuarioActual.getUsername(), "CIERRE_SESION", "Sesión cerrada");
            dispose();
            new VentanaLogin(sistema).setVisible(true);
        }
    }
}