package InterfazGrafica;
import javax.swing.*;

import Modelo.Cliente;
import Modelo.Equipo;
import Modelo.OrdenReparacion;
import Modelo.SistemaCompuTech;

import java.awt.*;
import java.time.LocalDateTime;

/**
 * Diálogo para crear órdenes de reparación.
 */
public class DialogoOrden extends JDialog {
    
    private SistemaCompuTech sistema;
    private boolean guardado = false;
    
    private JComboBox<String> cmbCliente;
    private JComboBox<String> cmbEquipo;
    private JTextArea txtProblema;
    
    private static final Color COLOR_PRIMARIO = new Color(33, 150, 243);
    
    public DialogoOrden(JFrame parent, SistemaCompuTech sistema) {
        super(parent, "Nueva Orden de Reparación", true);
        this.sistema = sistema;
        
        configurarVentana();
        inicializarComponentes();
        
        pack();
        setLocationRelativeTo(parent);
        setVisible(true);
    }
    
    private void configurarVentana() {
        setSize(500, 400);
        setResizable(false);
    }
    
    private void inicializarComponentes() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        panel.setBackground(Color.WHITE);
        
        // Cliente
        JPanel panelCliente = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panelCliente.setBackground(Color.WHITE);
        panelCliente.add(new JLabel("Cliente:"));
        cmbCliente = new JComboBox<>();
        cmbCliente.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        cmbCliente.setPreferredSize(new Dimension(300, 30));
        for (Cliente c : sistema.getClientes()) {
            cmbCliente.addItem(c.getCedula() + " - " + c.getNombreCompleto());
        }
        cmbCliente.addActionListener(e -> cargarEquiposCliente());
        panelCliente.add(cmbCliente);
        panel.add(panelCliente);
        
        // Equipo
        JPanel panelEquipo = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panelEquipo.setBackground(Color.WHITE);
        panelEquipo.add(new JLabel("Equipo:  "));
        cmbEquipo = new JComboBox<>();
        cmbEquipo.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        cmbEquipo.setPreferredSize(new Dimension(300, 30));
        panelEquipo.add(cmbEquipo);
        panel.add(panelEquipo);
        
        cargarEquiposCliente();
        
        // Problema
        panel.add(Box.createRigidArea(new Dimension(0, 10)));
        JLabel lblProblema = new JLabel("Problema reportado:");
        lblProblema.setFont(new Font("Segoe UI", Font.BOLD, 12));
        panel.add(lblProblema);
        
        txtProblema = new JTextArea(5, 30);
        txtProblema.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        txtProblema.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200)));
        txtProblema.setLineWrap(true);
        txtProblema.setWrapStyleWord(true);
        JScrollPane scrollProblema = new JScrollPane(txtProblema);
        panel.add(scrollProblema);
        
        // Botones
        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        panelBotones.setBackground(Color.WHITE);
        
        JButton btnGuardar = new JButton("📋 Crear Orden");
        btnGuardar.setBackground(COLOR_PRIMARIO);
        btnGuardar.setForeground(Color.WHITE);
        btnGuardar.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnGuardar.addActionListener(e -> guardarOrden());
        
        JButton btnCancelar = new JButton("Cancelar");
        btnCancelar.addActionListener(e -> dispose());
        
        panelBotones.add(btnGuardar);
        panelBotones.add(btnCancelar);
        panel.add(panelBotones);
        
        setContentPane(panel);
    }
    
    private void cargarEquiposCliente() {
        cmbEquipo.removeAllItems();
        String clienteStr = (String) cmbCliente.getSelectedItem();
        if (clienteStr != null) {
            String cedula = clienteStr.split(" - ")[0];
            for (Equipo e : sistema.getEquipoRepo().obtenerPorCliente(cedula)) {
                cmbEquipo.addItem(e.getId() + " - " + e.getMarca() + " " + e.getModelo());
            }
        }
    }
    
    private void guardarOrden() {
        String problema = txtProblema.getText().trim();
        if (problema.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Describa el problema reportado.");
            return;
        }
        
        if (cmbEquipo.getSelectedItem() == null) {
            JOptionPane.showMessageDialog(this, "Seleccione un equipo.");
            return;
        }
        
        String clienteStr = (String) cmbCliente.getSelectedItem();
        String cedula = clienteStr.split(" - ")[0];
        Cliente cliente = sistema.getClienteRepo().buscarPorCedula(cedula);
        
        String equipoStr = (String) cmbEquipo.getSelectedItem();
        String idEquipo = equipoStr.split(" - ")[0];
        Equipo equipo = sistema.getEquipos().stream()
            .filter(e -> e.getId().equals(idEquipo))
            .findFirst().orElse(null);
        
        if (cliente != null && equipo != null) {
            OrdenReparacion orden = new OrdenReparacion(0, LocalDateTime.now(), problema, cliente, equipo);
            int id = sistema.getOrdenRepo().guardar(orden);
            if (id > 0) {
                guardado = true;
                dispose();
            }
        }
    }
    
    public boolean isGuardado() {
        return guardado;
    }
}