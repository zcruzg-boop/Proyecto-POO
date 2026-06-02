package InterfazGrafica;

import javax.swing.*;

import Enumeraciones.EstadoOrden;
import Enumeraciones.FormaPago;
import Modelo.Factura;
import Modelo.OrdenReparacion;
import Modelo.OrdenReparacion.RepuestoUtilizado;
import Modelo.SistemaCompuTech;

import java.awt.*;
import java.awt.event.*;
import java.time.LocalDateTime;

/**
 * Diálogo para generar facturas.
 */
public class DialogoFactura extends JDialog {
    
    private SistemaCompuTech sistema;
    private OrdenReparacion orden;
    private boolean guardado = false;
    
    private JTextField txtValorHora, txtHoras;
    private JComboBox<String> cmbFormaPago;
    private JLabel lblSubtotal, lblIVA, lblTotal;
    
    private static final Color COLOR_PRIMARIO = new Color(33, 150, 243);
    
    public DialogoFactura(JFrame parent, SistemaCompuTech sistema, OrdenReparacion orden) {
        super(parent, "Generar Factura - Orden #" + orden.getId(), true);
        this.sistema = sistema;
        this.orden = orden;
        
        if (orden.getEstado() != EstadoOrden.LISTO_PARA_ENTREGAR && 
            orden.getEstado() != EstadoOrden.ENTREGADO) {
            JOptionPane.showMessageDialog(parent, "Solo se pueden facturar órdenes listas o entregadas.");
            dispose();
            return;
        }
        
        configurarVentana();
        inicializarComponentes();
        calcularTotales();
        
        pack();
        setLocationRelativeTo(parent);
        setVisible(true);
    }
    
    private void configurarVentana() {
        setSize(450, 450);
        setResizable(false);
    }
    
    private void inicializarComponentes() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));
        panel.setBackground(Color.WHITE);
        
        // Información de la orden
        JLabel lblOrden = new JLabel("Orden #" + orden.getId() + " - " + orden.getEquipo().getMarca());
        lblOrden.setFont(new Font("Segoe UI", Font.BOLD, 14));
        panel.add(lblOrden);
        
        JLabel lblCliente = new JLabel("Cliente: " + orden.getCliente().getNombreCompleto());
        lblCliente.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        panel.add(lblCliente);
        panel.add(Box.createRigidArea(new Dimension(0, 15)));
        
        // Repuestos utilizados
        JLabel lblRepuestos = new JLabel("Repuestos utilizados:");
        lblRepuestos.setFont(new Font("Segoe UI", Font.BOLD, 12));
        panel.add(lblRepuestos);
        
        double costoRepuestos = 0;
        for (RepuestoUtilizado ru : orden.getRepuestosUtilizados()) {
            JLabel lbl = new JLabel("  • " + ru.getRepuesto().getNombre() + " x" + ru.getCantidad() + 
                                   " = $" + String.format("%,.2f", ru.getSubtotal()));
            lbl.setFont(new Font("Segoe UI", Font.PLAIN, 11));
            panel.add(lbl);
            costoRepuestos += ru.getSubtotal();
        }
        
        if (orden.getRepuestosUtilizados().isEmpty()) {
            panel.add(new JLabel("  No se usaron repuestos."));
        }
        
        JLabel lblCostoRep = new JLabel("Costo total repuestos: $" + String.format("%,.2f", costoRepuestos));
        lblCostoRep.setFont(new Font("Segoe UI", Font.BOLD, 12));
        panel.add(lblCostoRep);
        panel.add(Box.createRigidArea(new Dimension(0, 15)));
        
        // Mano de obra
        JPanel panelManoObra = new JPanel(new GridLayout(2, 2, 5, 5));
        panelManoObra.setBackground(Color.WHITE);
        panelManoObra.setMaximumSize(new Dimension(350, 60));
        
        panelManoObra.add(new JLabel("Valor hora: $"));
        txtValorHora = new JTextField("50000");
        txtValorHora.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        txtValorHora.addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) { calcularTotales(); }
        });
        panelManoObra.add(txtValorHora);
        
        panelManoObra.add(new JLabel("Horas trabajadas:"));
        txtHoras = new JTextField(String.valueOf(orden.getTiempoEstimado()));
        txtHoras.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        txtHoras.addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) { calcularTotales(); }
        });
        panelManoObra.add(txtHoras);
        
        panel.add(panelManoObra);
        panel.add(Box.createRigidArea(new Dimension(0, 10)));
        
        // Forma de pago
        JPanel panelPago = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panelPago.setBackground(Color.WHITE);
        panelPago.add(new JLabel("Forma de pago:"));
        cmbFormaPago = new JComboBox<>();
        cmbFormaPago.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        for (FormaPago fp : FormaPago.values()) {
            cmbFormaPago.addItem(fp.getDescripcion());
        }
        panelPago.add(cmbFormaPago);
        panel.add(panelPago);
        panel.add(Box.createRigidArea(new Dimension(0, 15)));
        
        // Totales
        lblSubtotal = new JLabel("Subtotal: $0.00");
        lblSubtotal.setFont(new Font("Segoe UI", Font.BOLD, 13));
        panel.add(lblSubtotal);
        
        lblIVA = new JLabel("IVA (19%): $0.00");
        lblIVA.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        panel.add(lblIVA);
        
        lblTotal = new JLabel("TOTAL: $0.00");
        lblTotal.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblTotal.setForeground(COLOR_PRIMARIO);
        panel.add(lblTotal);
        panel.add(Box.createRigidArea(new Dimension(0, 15)));
        
        // Botones
        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        panelBotones.setBackground(Color.WHITE);
        
        JButton btnGuardar = new JButton("💰 Generar Factura");
        btnGuardar.setBackground(new Color(76, 175, 80));
        btnGuardar.setForeground(Color.WHITE);
        btnGuardar.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnGuardar.addActionListener(e -> guardarFactura());
        
        JButton btnCancelar = new JButton("Cancelar");
        btnCancelar.addActionListener(e -> dispose());
        
        panelBotones.add(btnGuardar);
        panelBotones.add(btnCancelar);
        panel.add(panelBotones);
        
        setContentPane(panel);
    }
    
    private void calcularTotales() {
        try {
            double costoRepuestos = orden.calcularCostoRepuestos();
            double valorHora = Double.parseDouble(txtValorHora.getText().trim());
            double horas = Double.parseDouble(txtHoras.getText().trim());
            
            double subtotal = costoRepuestos + (valorHora * horas);
            double iva = subtotal * 0.19;
            double total = subtotal + iva;
            
            lblSubtotal.setText(String.format("Subtotal: $%,.2f", subtotal));
            lblIVA.setText(String.format("IVA (19%%): $%,.2f", iva));
            lblTotal.setText(String.format("TOTAL: $%,.2f", total));
        } catch (NumberFormatException e) {
            // Ignorar si los campos están vacíos
        }
    }
    
    private void guardarFactura() {
        try {
            double valorHora = Double.parseDouble(txtValorHora.getText().trim());
            double horas = Double.parseDouble(txtHoras.getText().trim());
            FormaPago formaPago = FormaPago.values()[cmbFormaPago.getSelectedIndex()];
            
            Factura factura = new Factura(0, LocalDateTime.now(), orden.getCliente(),
                                         orden.getEquipo(), orden, valorHora, horas, formaPago);
            
            for (RepuestoUtilizado ru : orden.getRepuestosUtilizados()) {
                factura.agregarRepuesto(ru.getRepuesto(), ru.getCantidad(), ru.getPrecioUnitario());
            }
            
            int id = sistema.getFacturaRepo().guardar(factura);
            if (id > 0) {
                JOptionPane.showMessageDialog(this, 
                    String.format("✅ Factura #%d generada exitosamente.\nTotal: $%,.2f", id, factura.calcularTotal()));
                guardado = true;
                dispose();
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Verifique los valores ingresados.");
        }
    }
    
    public boolean isGuardado() {
        return guardado;
    }
}