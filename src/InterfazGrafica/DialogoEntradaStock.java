package InterfazGrafica;

import javax.swing.*;

import Modelo.Repuesto;
import Modelo.SistemaCompuTech;

import java.awt.*;

/**
 * Diálogo para registrar entrada de stock.
 */
public class DialogoEntradaStock extends JDialog {
    
    private SistemaCompuTech sistema;
    private Repuesto repuesto;
    private boolean guardado = false;
    
    private JLabel lblRepuesto, lblStockActual;
    private JTextField txtCantidad;
    
    private static final Color COLOR_PRIMARIO = new Color(33, 150, 243);
    
    public DialogoEntradaStock(JFrame parent, SistemaCompuTech sistema, Repuesto repuesto) {
        super(parent, "Entrada de Stock", true);
        this.sistema = sistema;
        this.repuesto = repuesto;
        
        configurarVentana();
        inicializarComponentes();
        
        pack();
        setLocationRelativeTo(parent);
        setVisible(true);
    }
    
    private void configurarVentana() {
        setSize(350, 250);
        setResizable(false);
    }
    
    private void inicializarComponentes() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));
        panel.setBackground(Color.WHITE);
        
        lblRepuesto = new JLabel("Repuesto: " + repuesto.getNombre());
        lblRepuesto.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblRepuesto.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        lblStockActual = new JLabel("Stock actual: " + repuesto.getStockActual());
        lblStockActual.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblStockActual.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        JPanel panelCantidad = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panelCantidad.setBackground(Color.WHITE);
        panelCantidad.add(new JLabel("Cantidad a ingresar:"));
        txtCantidad = new JTextField(10);
        txtCantidad.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        panelCantidad.add(txtCantidad);
        panelCantidad.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        panelBotones.setBackground(Color.WHITE);
        
        JButton btnGuardar = new JButton("📥 Registrar Entrada");
        btnGuardar.setBackground(COLOR_PRIMARIO);
        btnGuardar.setForeground(Color.WHITE);
        btnGuardar.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnGuardar.addActionListener(e -> guardarEntrada());
        
        JButton btnCancelar = new JButton("Cancelar");
        btnCancelar.addActionListener(e -> dispose());
        
        panelBotones.add(btnGuardar);
        panelBotones.add(btnCancelar);
        
        panel.add(lblRepuesto);
        panel.add(Box.createRigidArea(new Dimension(0, 10)));
        panel.add(lblStockActual);
        panel.add(Box.createRigidArea(new Dimension(0, 15)));
        panel.add(panelCantidad);
        panel.add(Box.createRigidArea(new Dimension(0, 15)));
        panel.add(panelBotones);
        
        setContentPane(panel);
    }
    
    private void guardarEntrada() {
        try {
            int cantidad = Integer.parseInt(txtCantidad.getText().trim());
            if (cantidad <= 0) {
                JOptionPane.showMessageDialog(this, "La cantidad debe ser mayor a 0.");
                return;
            }
            
            if (sistema.getRepuestoRepo().incrementarStock(repuesto.getCodigo(), cantidad)) {
                guardado = true;
                dispose();
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Ingrese una cantidad válida.");
        }
    }
    
    public boolean isGuardado() {
        return guardado;
    }
}