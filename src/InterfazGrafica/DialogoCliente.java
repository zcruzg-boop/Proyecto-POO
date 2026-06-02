package InterfazGrafica;

import javax.swing.*;

import Enumeraciones.TipoCliente;
import Modelo.Cliente;
import Modelo.SistemaCompuTech;

import java.awt.*;

/**
 * Diálogo para crear/editar clientes.
 */
public class DialogoCliente extends JDialog {
    
    private SistemaCompuTech sistema;
    private Cliente cliente;
    private boolean guardado = false;
    
    private JTextField txtCedula, txtNombre, txtTelefono, txtDireccion, txtEmail;
    private JComboBox<String> cmbTipo;
    
    private static final Color COLOR_PRIMARIO = new Color(33, 150, 243);
    
    public DialogoCliente(JFrame parent, SistemaCompuTech sistema, Cliente cliente) {
        super(parent, cliente == null ? "Nuevo Cliente" : "Editar Cliente", true);
        this.sistema = sistema;
        this.cliente = cliente;
        
        configurarVentana();
        inicializarComponentes();
        
        if (cliente != null) {
            cargarDatosCliente();
        }
        
        pack();
        setLocationRelativeTo(parent);
        setVisible(true);
    }
    
    private void configurarVentana() {
        setSize(450, 400);
        setResizable(false);
        setLocationRelativeTo(getParent());
    }
    
    private void inicializarComponentes() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        panel.setBackground(Color.WHITE);
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 5, 5, 5);
        
        // Cédula
        agregarCampo(panel, gbc, 0, "Cédula/NIT:", true);
        txtCedula = new JTextField(15);
        if (cliente != null) txtCedula.setEditable(false);
        agregarTextField(panel, gbc, 0, txtCedula);
        
        // Nombre
        agregarCampo(panel, gbc, 1, "Nombre completo:", true);
        txtNombre = new JTextField(15);
        agregarTextField(panel, gbc, 1, txtNombre);
        
        // Teléfono
        agregarCampo(panel, gbc, 2, "Teléfono:", true);
        txtTelefono = new JTextField(15);
        agregarTextField(panel, gbc, 2, txtTelefono);
        
        // Dirección
        agregarCampo(panel, gbc, 3, "Dirección:", false);
        txtDireccion = new JTextField(15);
        agregarTextField(panel, gbc, 3, txtDireccion);
        
        // Email
        agregarCampo(panel, gbc, 4, "Email:", true);
        txtEmail = new JTextField(15);
        agregarTextField(panel, gbc, 4, txtEmail);
        
        // Tipo de cliente
        agregarCampo(panel, gbc, 5, "Tipo:", true);
        cmbTipo = new JComboBox<>(new String[]{"Persona Natural", "Empresa"});
        cmbTipo.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        agregarComponente(panel, gbc, 5, cmbTipo);
        
        // Panel de botones
        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        panelBotones.setBackground(Color.WHITE);
        
        JButton btnGuardar = new JButton("💾 Guardar");
        btnGuardar.setBackground(COLOR_PRIMARIO);
        btnGuardar.setForeground(Color.WHITE);
        btnGuardar.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnGuardar.addActionListener(e -> guardarCliente());
        
        JButton btnCancelar = new JButton("❌ Cancelar");
        btnCancelar.setBackground(new Color(158, 158, 158));
        btnCancelar.setForeground(Color.WHITE);
        btnCancelar.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnCancelar.addActionListener(e -> dispose());
        
        panelBotones.add(btnGuardar);
        panelBotones.add(btnCancelar);
        
        gbc.gridx = 0; gbc.gridy = 6;
        gbc.gridwidth = 2;
        panel.add(panelBotones, gbc);
        
        setContentPane(panel);
    }
    
    private void agregarCampo(JPanel panel, GridBagConstraints gbc, int fila, String texto, boolean obligatorio) {
        JLabel label = new JLabel(texto + (obligatorio ? " *" : ""));
        label.setFont(new Font("Segoe UI", Font.BOLD, 12));
        gbc.gridx = 0; gbc.gridy = fila;
        gbc.gridwidth = 1;
        panel.add(label, gbc);
    }
    
    private void agregarTextField(JPanel panel, GridBagConstraints gbc, int fila, JTextField campo) {
        campo.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        campo.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200)),
            BorderFactory.createEmptyBorder(5, 8, 5, 8)));
        agregarComponente(panel, gbc, fila, campo);
    }
    
    private void agregarComponente(JPanel panel, GridBagConstraints gbc, int fila, JComponent comp) {
        gbc.gridx = 1; gbc.gridy = fila;
        gbc.gridwidth = 1;
        panel.add(comp, gbc);
    }
    
    private void cargarDatosCliente() {
        txtCedula.setText(cliente.getCedula());
        txtNombre.setText(cliente.getNombreCompleto());
        txtTelefono.setText(cliente.getTelefono());
        txtDireccion.setText(cliente.getDireccion());
        txtEmail.setText(cliente.getEmail());
        cmbTipo.setSelectedItem(cliente.getTipoCliente().getDescripcion());
    }
    
    private void guardarCliente() {
        String cedula = txtCedula.getText().trim();
        String nombre = txtNombre.getText().trim();
        String telefono = txtTelefono.getText().trim();
        String direccion = txtDireccion.getText().trim();
        String email = txtEmail.getText().trim();
        TipoCliente tipo = cmbTipo.getSelectedIndex() == 1 ? TipoCliente.EMPRESA : TipoCliente.NATURAL;
        
        if (cedula.isEmpty() || nombre.isEmpty() || email.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Los campos marcados con * son obligatorios.");
            return;
        }
        
        try {
            if (cliente == null) {
                // Nuevo cliente
                if (sistema.getClienteRepo().buscarPorCedula(cedula) != null) {
                    JOptionPane.showMessageDialog(this, "Ya existe un cliente con esa cédula.");
                    return;
                }
                
                Cliente nuevo = new Cliente(cedula, nombre, telefono, direccion, email, tipo);
                if (!nuevo.validarDatos()) {
                    JOptionPane.showMessageDialog(this, "Datos del cliente no válidos.");
                    return;
                }
                
                if (sistema.getClienteRepo().guardar(nuevo)) {
                    guardado = true;
                    dispose();
                }
            } else {
                // Actualizar cliente
                cliente.setNombreCompleto(nombre);
                cliente.setTelefono(telefono);
                cliente.setDireccion(direccion);
                cliente.setEmail(email);
                
                if (sistema.getClienteRepo().actualizar(cliente)) {
                    guardado = true;
                    dispose();
                }
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
        }
    }
    
    public boolean isGuardado() {
        return guardado;
    }
}