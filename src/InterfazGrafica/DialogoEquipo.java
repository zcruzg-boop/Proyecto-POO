package InterfazGrafica;

import javax.swing.*;

import Enumeraciones.TipoEquipo;
import Modelo.Cliente;
import Modelo.Equipo;
import Modelo.SistemaCompuTech;

import java.awt.*;

/**
 * Diálogo para crear equipos.
 */
public class DialogoEquipo extends JDialog {
    
    private SistemaCompuTech sistema;
    private Equipo equipo;
    private boolean guardado = false;
    
    private JComboBox<String> cmbCliente;
    private JComboBox<String> cmbTipo;
    private JTextField txtMarca, txtModelo, txtSerie, txtEspecificaciones;
    
    private static final Color COLOR_PRIMARIO = new Color(33, 150, 243);
    
    public DialogoEquipo(JFrame parent, SistemaCompuTech sistema, Equipo equipo) {
        super(parent, "Nuevo Equipo", true);
        this.sistema = sistema;
        this.equipo = equipo;
        
        configurarVentana();
        inicializarComponentes();
        
        pack();
        setLocationRelativeTo(parent);
        setVisible(true);
    }
    
    private void configurarVentana() {
        setSize(450, 450);
        setResizable(false);
    }
    
    private void inicializarComponentes() {
        inicializarComponentesSimple();
    }
    
    private void inicializarComponentesSimple() {
        JPanel panel = new JPanel(new GridLayout(0, 2, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        panel.setBackground(Color.WHITE);
        
        // Cliente
        panel.add(crearLabel("Cliente *"));
        cmbCliente = new JComboBox<>();
        cmbCliente.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        for (Cliente c : sistema.getClientes()) {
            cmbCliente.addItem(c.getCedula() + " - " + c.getNombreCompleto());
        }
        panel.add(cmbCliente);
        
        // Tipo
        panel.add(crearLabel("Tipo *"));
        cmbTipo = new JComboBox<>();
        cmbTipo.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        for (TipoEquipo tipo : TipoEquipo.values()) {
            cmbTipo.addItem(tipo.getDescripcion());
        }
        panel.add(cmbTipo);
        
        // Marca
        panel.add(crearLabel("Marca *"));
        txtMarca = crearTextField();
        panel.add(txtMarca);
        
        // Modelo
        panel.add(crearLabel("Modelo *"));
        txtModelo = crearTextField();
        panel.add(txtModelo);
        
        // Número de serie
        panel.add(crearLabel("Número de serie *"));
        txtSerie = crearTextField();
        panel.add(txtSerie);
        
        // Especificaciones
        panel.add(crearLabel("Especificaciones"));
        txtEspecificaciones = crearTextField();
        panel.add(txtEspecificaciones);
        
        // Panel de botones
        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        panelBotones.setBackground(Color.WHITE);
        
        JButton btnGuardar = new JButton("💾 Guardar");
        btnGuardar.setBackground(COLOR_PRIMARIO);
        btnGuardar.setForeground(Color.WHITE);
        btnGuardar.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnGuardar.addActionListener(e -> guardarEquipo());
        
        JButton btnCancelar = new JButton("❌ Cancelar");
        btnCancelar.setBackground(new Color(158, 158, 158));
        btnCancelar.setForeground(Color.WHITE);
        btnCancelar.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnCancelar.addActionListener(e -> dispose());
        
        panelBotones.add(btnGuardar);
        panelBotones.add(btnCancelar);
        
        JPanel panelCompleto = new JPanel(new BorderLayout());
        panelCompleto.add(panel, BorderLayout.CENTER);
        panelCompleto.add(panelBotones, BorderLayout.SOUTH);
        
        setContentPane(panelCompleto);
    }
    
    private JLabel crearLabel(String texto) {
        JLabel label = new JLabel(texto);
        label.setFont(new Font("Segoe UI", Font.BOLD, 12));
        return label;
    }
    
    private JTextField crearTextField() {
        JTextField campo = new JTextField(15);
        campo.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        campo.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200)),
            BorderFactory.createEmptyBorder(5, 8, 5, 8)));
        return campo;
    }
    
    private void agregarCampoConTextField(JPanel panel, GridBagConstraints gbc, 
                                          int fila, String texto, boolean obligatorio) {
        JLabel label = new JLabel(texto + (obligatorio ? " *" : ""));
        label.setFont(new Font("Segoe UI", Font.BOLD, 12));
        gbc.gridx = 0; gbc.gridy = fila;
        panel.add(label, gbc);
        
        JTextField campo = new JTextField(15);
        campo.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        campo.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200)),
            BorderFactory.createEmptyBorder(5, 8, 5, 8)));
        gbc.gridx = 1; gbc.gridy = fila;
        panel.add(campo, gbc);
    }
    
    private void guardarEquipo() {
        String clienteStr = (String) cmbCliente.getSelectedItem();
        String cedulaCliente = clienteStr.split(" - ")[0];
        Cliente propietario = sistema.getClienteRepo().buscarPorCedula(cedulaCliente);
        
        String tipoStr = (String) cmbTipo.getSelectedItem();
        TipoEquipo tipo = null;
        for (TipoEquipo t : TipoEquipo.values()) {
            if (t.getDescripcion().equals(tipoStr)) {
                tipo = t;
                break;
            }
        }
        
        String marca = txtMarca.getText().trim();
        String modelo = txtModelo.getText().trim();
        String serie = txtSerie.getText().trim();
        String especificaciones = txtEspecificaciones.getText().trim();
        
        if (marca.isEmpty() || modelo.isEmpty() || serie.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Los campos con * son obligatorios.");
            return;
        }
        
        if (sistema.getEquipoRepo().buscarPorSerie(serie) != null) {
            JOptionPane.showMessageDialog(this, "Ya existe un equipo con ese número de serie.");
            return;
        }
        
        String id = sistema.getEquipoRepo().generarSiguienteId();
        Equipo nuevo = new Equipo(id, tipo, marca, modelo, serie, especificaciones, propietario);
        
        if (sistema.getEquipoRepo().guardar(nuevo)) {
            guardado = true;
            dispose();
        }
    }
    
    public boolean isGuardado() {
        return guardado;
    }
}