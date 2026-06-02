package InterfazGrafica;

import javax.swing.*;

import Enumeraciones.EspecialidadTecnico;
import Modelo.SistemaCompuTech;
import Modelo.Tecnico;

import java.awt.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Diálogo para crear técnicos.
 */
public class DialogoTecnico extends JDialog {
    
    private SistemaCompuTech sistema;
    private Tecnico tecnico;
    private boolean guardado = false;
    
    private JTextField txtCedula, txtNombre, txtTelefono, txtDireccion, txtEmail, txtHorario;
    private List<JCheckBox> checkEspecialidades;
    
    private static final Color COLOR_PRIMARIO = new Color(33, 150, 243);
    
    public DialogoTecnico(JFrame parent, SistemaCompuTech sistema, Tecnico tecnico) {
        super(parent, "Nuevo Técnico", true);
        this.sistema = sistema;
        this.tecnico = tecnico;
        this.checkEspecialidades = new ArrayList<>();
        
        configurarVentana();
        inicializarComponentes();
        
        pack();
        setLocationRelativeTo(parent);
        setVisible(true);
    }
    
    private void configurarVentana() {
        setSize(500, 550);
        setResizable(false);
    }
    
    private void inicializarComponentes() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        panel.setBackground(Color.WHITE);
        
        // Panel de datos personales
        JPanel panelDatos = new JPanel(new GridLayout(0, 2, 10, 10));
        panelDatos.setBackground(Color.WHITE);
        panelDatos.setMaximumSize(new Dimension(400, 250));
        
        panelDatos.add(crearLabel("Cédula *"));
        txtCedula = crearTextField();
        panelDatos.add(txtCedula);
        
        panelDatos.add(crearLabel("Nombre completo *"));
        txtNombre = crearTextField();
        panelDatos.add(txtNombre);
        
        panelDatos.add(crearLabel("Teléfono *"));
        txtTelefono = crearTextField();
        panelDatos.add(txtTelefono);
        
        panelDatos.add(crearLabel("Dirección"));
        txtDireccion = crearTextField();
        panelDatos.add(txtDireccion);
        
        panelDatos.add(crearLabel("Email *"));
        txtEmail = crearTextField();
        panelDatos.add(txtEmail);
        
        panelDatos.add(crearLabel("Horario de trabajo"));
        txtHorario = crearTextField();
        txtHorario.setText("L-V 8:00-18:00");
        panelDatos.add(txtHorario);
        
        panel.add(panelDatos);
        panel.add(Box.createRigidArea(new Dimension(0, 15)));
        
        // Panel de especialidades
        JLabel lblEspecialidades = new JLabel("Especialidades (seleccione al menos una):");
        lblEspecialidades.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblEspecialidades.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(lblEspecialidades);
        panel.add(Box.createRigidArea(new Dimension(0, 5)));
        
        JPanel panelEspecialidades = new JPanel(new GridLayout(0, 2, 10, 5));
        panelEspecialidades.setBackground(Color.WHITE);
        panelEspecialidades.setMaximumSize(new Dimension(400, 150));
        
        for (EspecialidadTecnico esp : EspecialidadTecnico.values()) {
            JCheckBox check = new JCheckBox(esp.getDescripcion());
            check.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            check.setBackground(Color.WHITE);
            checkEspecialidades.add(check);
            panelEspecialidades.add(check);
        }
        
        panel.add(panelEspecialidades);
        panel.add(Box.createRigidArea(new Dimension(0, 15)));
        
        // Panel de botones
        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        panelBotones.setBackground(Color.WHITE);
        
        JButton btnGuardar = new JButton("💾 Guardar");
        btnGuardar.setBackground(COLOR_PRIMARIO);
        btnGuardar.setForeground(Color.WHITE);
        btnGuardar.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnGuardar.addActionListener(e -> guardarTecnico());
        
        JButton btnCancelar = new JButton("❌ Cancelar");
        btnCancelar.setBackground(new Color(158, 158, 158));
        btnCancelar.setForeground(Color.WHITE);
        btnCancelar.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnCancelar.addActionListener(e -> dispose());
        
        panelBotones.add(btnGuardar);
        panelBotones.add(btnCancelar);
        
        panel.add(panelBotones);
        
        JScrollPane scroll = new JScrollPane(panel);
        scroll.setBorder(null);
        setContentPane(scroll);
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
    
    private void guardarTecnico() {
        String cedula = txtCedula.getText().trim();
        String nombre = txtNombre.getText().trim();
        String telefono = txtTelefono.getText().trim();
        String direccion = txtDireccion.getText().trim();
        String email = txtEmail.getText().trim();
        String horario = txtHorario.getText().trim();
        
        if (cedula.isEmpty() || nombre.isEmpty() || email.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Los campos con * son obligatorios.");
            return;
        }
        
        boolean algunaSeleccionada = checkEspecialidades.stream().anyMatch(JCheckBox::isSelected);
        if (!algunaSeleccionada) {
            JOptionPane.showMessageDialog(this, "Seleccione al menos una especialidad.");
            return;
        }
        
        Tecnico nuevo = new Tecnico(cedula, nombre, telefono, direccion, email, 
                                    LocalDateTime.now(), horario);
        
        for (int i = 0; i < EspecialidadTecnico.values().length; i++) {
            if (checkEspecialidades.get(i).isSelected()) {
                nuevo.agregarEspecialidad(EspecialidadTecnico.values()[i]);
            }
        }
        
        if (sistema.getTecnicoRepo().guardar(nuevo)) {
            guardado = true;
            dispose();
        }
    }
    
    public boolean isGuardado() {
        return guardado;
    }
}