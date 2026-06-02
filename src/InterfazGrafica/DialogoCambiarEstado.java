package InterfazGrafica;

import javax.swing.*;

import Enumeraciones.EstadoOrden;
import Modelo.OrdenReparacion;
import Modelo.SistemaCompuTech;
import Modelo.SistemaNotificaciones;

import java.awt.*;

/**
 * Diálogo para cambiar el estado de una orden.
 */
public class DialogoCambiarEstado extends JDialog {
    
    private SistemaCompuTech sistema;
    private OrdenReparacion orden;
    private boolean guardado = false;
    
    private JComboBox<String> cmbEstado;
    
    private static final Color COLOR_PRIMARIO = new Color(33, 150, 243);
    
    public DialogoCambiarEstado(JFrame parent, SistemaCompuTech sistema, OrdenReparacion orden) {
        super(parent, "Cambiar Estado - Orden #" + orden.getId(), true);
        this.sistema = sistema;
        this.orden = orden;
        
        configurarVentana();
        inicializarComponentes();
        
        pack();
        setLocationRelativeTo(parent);
        setVisible(true);
    }
    
    private void configurarVentana() {
        setSize(400, 200);
        setResizable(false);
    }
    
    private void inicializarComponentes() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));
        panel.setBackground(Color.WHITE);
        
        JLabel lblActual = new JLabel("Estado actual: " + orden.getEstado().getDescripcion());
        lblActual.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblActual.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(lblActual);
        panel.add(Box.createRigidArea(new Dimension(0, 15)));
        
        JLabel lblNuevo = new JLabel("Nuevo estado:");
        lblNuevo.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        panel.add(lblNuevo);
        
        cmbEstado = new JComboBox<>();
        cmbEstado.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        cmbEstado.setMaximumSize(new Dimension(300, 30));
        for (EstadoOrden estado : EstadoOrden.values()) {
            cmbEstado.addItem(estado.getDescripcion());
        }
        cmbEstado.setSelectedItem(orden.getEstado().getDescripcion());
        panel.add(cmbEstado);
        
        panel.add(Box.createRigidArea(new Dimension(0, 15)));
        
        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        panelBotones.setBackground(Color.WHITE);
        
        JButton btnGuardar = new JButton("🔄 Actualizar Estado");
        btnGuardar.setBackground(COLOR_PRIMARIO);
        btnGuardar.setForeground(Color.WHITE);
        btnGuardar.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnGuardar.addActionListener(e -> actualizarEstado());
        
        JButton btnCancelar = new JButton("Cancelar");
        btnCancelar.addActionListener(e -> dispose());
        
        panelBotones.add(btnGuardar);
        panelBotones.add(btnCancelar);
        panel.add(panelBotones);
        
        setContentPane(panel);
    }
    
    private void actualizarEstado() {
        int index = cmbEstado.getSelectedIndex();
        EstadoOrden nuevoEstado = EstadoOrden.values()[index];
        EstadoOrden estadoAnterior = orden.getEstado();
        
        if (sistema.getOrdenRepo().actualizarEstado(orden.getId(), nuevoEstado)) {
            SistemaNotificaciones.getInstancia().notificarCambioEstado(orden, estadoAnterior);
            guardado = true;
            dispose();
        }
    }
    
    public boolean isGuardado() {
        return guardado;
    }
}