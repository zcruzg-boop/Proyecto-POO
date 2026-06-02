package InterfazGrafica;

import javax.swing.*;

import Modelo.SistemaCompuTech;
import Modelo.SistemaLogs;
import Modelo.UsuarioSistema;
import SQL.ConexionDB;

import java.awt.*;
import java.awt.event.*;

/**
 * Ventana de inicio de sesión del sistema CompuTech.
 */
public class VentanaLogin extends JFrame {
    
    private SistemaCompuTech sistema;
    private SistemaLogs sistemaLogs;
    
    private JTextField txtUsuario;
    private JPasswordField txtPassword;
    private JButton btnIngresar;
    private JLabel lblMensaje;
    private int intentos = 3;
    
    private static final Color COLOR_PRIMARIO = new Color(33, 150, 243);
    private static final Color COLOR_FONDO = new Color(245, 245, 245);
    
    public VentanaLogin(SistemaCompuTech sistema) {
        this.sistema = sistema;
        this.sistemaLogs = SistemaLogs.getInstancia();
        
        configurarVentana();
        inicializarComponentes();
        
        setVisible(true);
    }
    
    private void configurarVentana() {
        setTitle("CompuTech Repair - Inicio de Sesión");
        setSize(450, 400);
        setResizable(false);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                ConexionDB.getInstancia().cerrarConexion();
            }
        });
    }
    
    private void inicializarComponentes() {
        JPanel panelPrincipal = new JPanel();
        panelPrincipal.setLayout(new BoxLayout(panelPrincipal, BoxLayout.Y_AXIS));
        panelPrincipal.setBackground(Color.WHITE);
        panelPrincipal.setBorder(BorderFactory.createEmptyBorder(30, 40, 30, 40));
        
        // Logo
        JPanel panelLogo = new JPanel();
        panelLogo.setBackground(Color.WHITE);
        JLabel lblLogo = new JLabel("🔧");
        lblLogo.setFont(new Font("Segoe UI", Font.PLAIN, 60));
        panelLogo.add(lblLogo);
        
        // Título
        JPanel panelTitulo = new JPanel();
        panelTitulo.setBackground(Color.WHITE);
        JLabel lblTitulo = new JLabel("CompuTech Repair");
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 28));
        lblTitulo.setForeground(COLOR_PRIMARIO);
        panelTitulo.add(lblTitulo);
        
        JLabel lblSubtitulo = new JLabel("Sistema de Gestión de Taller");
        lblSubtitulo.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        lblSubtitulo.setForeground(new Color(117, 117, 117));
        lblSubtitulo.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        // Panel de login
        JPanel panelLogin = new JPanel(new GridBagLayout());
        panelLogin.setBackground(Color.WHITE);
        panelLogin.setBorder(BorderFactory.createEmptyBorder(20, 0, 20, 0));
        panelLogin.setMaximumSize(new Dimension(350, 150));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 5, 5, 5);
        
        JLabel lblUser = new JLabel("Usuario:");
        lblUser.setFont(new Font("Segoe UI", Font.BOLD, 13));
        gbc.gridx = 0; gbc.gridy = 0;
        panelLogin.add(lblUser, gbc);
        
        txtUsuario = new JTextField(15);
        txtUsuario.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        txtUsuario.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200)),
            BorderFactory.createEmptyBorder(8, 10, 8, 10)));
        gbc.gridx = 1; gbc.gridy = 0;
        panelLogin.add(txtUsuario, gbc);
        
        JLabel lblPass = new JLabel("Contraseña:");
        lblPass.setFont(new Font("Segoe UI", Font.BOLD, 13));
        gbc.gridx = 0; gbc.gridy = 1;
        panelLogin.add(lblPass, gbc);
        
        txtPassword = new JPasswordField(15);
        txtPassword.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        txtPassword.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200)),
            BorderFactory.createEmptyBorder(8, 10, 8, 10)));
        txtPassword.addActionListener(e -> iniciarSesion());
        gbc.gridx = 1; gbc.gridy = 1;
        panelLogin.add(txtPassword, gbc);
        
        // Botón ingresar
        btnIngresar = new JButton("🔐 Iniciar Sesión");
        btnIngresar.setBackground(COLOR_PRIMARIO);
        btnIngresar.setForeground(Color.WHITE);
        btnIngresar.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnIngresar.setFocusPainted(false);
        btnIngresar.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        btnIngresar.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnIngresar.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnIngresar.addActionListener(e -> iniciarSesion());
        
        // Mensaje de error
        lblMensaje = new JLabel("");
        lblMensaje.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblMensaje.setForeground(Color.RED);
        lblMensaje.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        // Agregar componentes al panel principal
        panelPrincipal.add(panelLogo);
        panelPrincipal.add(Box.createRigidArea(new Dimension(0, 10)));
        panelPrincipal.add(panelTitulo);
        panelPrincipal.add(lblSubtitulo);
        panelPrincipal.add(Box.createRigidArea(new Dimension(0, 20)));
        panelPrincipal.add(panelLogin);
        panelPrincipal.add(Box.createRigidArea(new Dimension(0, 10)));
        panelPrincipal.add(btnIngresar);
        panelPrincipal.add(Box.createRigidArea(new Dimension(0, 10)));
        panelPrincipal.add(lblMensaje);
        
        // Créditos
        JLabel lblCreditos = new JLabel("© 2024 CompuTech - Proyecto Universitario POO");
        lblCreditos.setFont(new Font("Segoe UI", Font.ITALIC, 10));
        lblCreditos.setForeground(new Color(158, 158, 158));
        lblCreditos.setAlignmentX(Component.CENTER_ALIGNMENT);
        panelPrincipal.add(Box.createRigidArea(new Dimension(0, 20)));
        panelPrincipal.add(lblCreditos);
        
        setContentPane(panelPrincipal);
    }
    
    private void iniciarSesion() {
        String username = txtUsuario.getText().trim();
        String password = new String(txtPassword.getPassword());
        
        if (username.isEmpty() || password.isEmpty()) {
            lblMensaje.setText("⚠️ Usuario y contraseña son obligatorios.");
            return;
        }
        
        try {
            UsuarioSistema usuario = sistema.getUsuarios().stream()
                .filter(u -> u.getUsername().equals(username) && u.autenticar(password))
                .findFirst()
                .orElse(null);
            
            if (usuario != null) {
                sistemaLogs.registrarOperacion(username, "INICIO_SESION", "Inicio de sesión exitoso");
                lblMensaje.setText("");
                dispose();
                new VentanaPrincipal(sistema, usuario);
            } else {
                intentos--;
                if (intentos > 0) {
                    lblMensaje.setText("❌ Usuario o contraseña incorrectos. Intentos: " + intentos);
                } else {
                    JOptionPane.showMessageDialog(this, 
                        "Número máximo de intentos alcanzado.", 
                        "Acceso Denegado", JOptionPane.ERROR_MESSAGE);
                    dispose();
                    ConexionDB.getInstancia().cerrarConexion();
                    System.exit(0);
                }
            }
        } catch (Exception e) {
            lblMensaje.setText("❌ Error: " + e.getMessage());
        }
    }
}