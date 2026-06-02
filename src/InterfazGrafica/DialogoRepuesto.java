package InterfazGrafica;

import javax.swing.*;

import Enumeraciones.CategoriaRepuesto;
import Modelo.Repuesto;
import Modelo.SistemaCompuTech;

import java.awt.*;

/**
 * Diálogo para crear repuestos.
 */
public class DialogoRepuesto extends JDialog {
    
    private SistemaCompuTech sistema;
    private Repuesto repuesto;
    private boolean guardado = false;
    
    private JTextField txtCodigo, txtNombre, txtDescripcion, txtMarca;
    private JTextField txtProveedor, txtPrecioCompra, txtPrecioVenta;
    private JTextField txtStock, txtStockMinimo, txtUbicacion;
    private JComboBox<String> cmbCategoria;
    
    private static final Color COLOR_PRIMARIO = new Color(33, 150, 243);
    
    public DialogoRepuesto(JFrame parent, SistemaCompuTech sistema, Repuesto repuesto) {
        super(parent, "Nuevo Repuesto", true);
        this.sistema = sistema;
        this.repuesto = repuesto;
        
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
        JPanel panel = new JPanel(new GridLayout(0, 2, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        panel.setBackground(Color.WHITE);
        
        // Código
        panel.add(crearLabel("Código *"));
        txtCodigo = crearTextField();
        panel.add(txtCodigo);
        
        // Nombre
        panel.add(crearLabel("Nombre *"));
        txtNombre = crearTextField();
        panel.add(txtNombre);
        
        // Descripción
        panel.add(crearLabel("Descripción"));
        txtDescripcion = crearTextField();
        panel.add(txtDescripcion);
        
        // Categoría
        panel.add(crearLabel("Categoría *"));
        cmbCategoria = new JComboBox<>();
        cmbCategoria.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        for (CategoriaRepuesto cat : CategoriaRepuesto.values()) {
            cmbCategoria.addItem(cat.getDescripcion());
        }
        panel.add(cmbCategoria);
        
        // Marca
        panel.add(crearLabel("Marca"));
        txtMarca = crearTextField();
        panel.add(txtMarca);
        
        // Proveedor
        panel.add(crearLabel("Proveedor"));
        txtProveedor = crearTextField();
        panel.add(txtProveedor);
        
        // Precio compra
        panel.add(crearLabel("Precio compra *"));
        txtPrecioCompra = crearTextField();
        panel.add(txtPrecioCompra);
        
        // Precio venta
        panel.add(crearLabel("Precio venta *"));
        txtPrecioVenta = crearTextField();
        panel.add(txtPrecioVenta);
        
        // Stock
        panel.add(crearLabel("Stock inicial *"));
        txtStock = crearTextField();
        panel.add(txtStock);
        
        // Stock mínimo
        panel.add(crearLabel("Stock mínimo *"));
        txtStockMinimo = crearTextField();
        panel.add(txtStockMinimo);
        
        // Ubicación
        panel.add(crearLabel("Ubicación"));
        txtUbicacion = crearTextField();
        panel.add(txtUbicacion);
        
        // Panel de botones
        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        panelBotones.setBackground(Color.WHITE);
        
        JButton btnGuardar = new JButton("💾 Guardar");
        btnGuardar.setBackground(COLOR_PRIMARIO);
        btnGuardar.setForeground(Color.WHITE);
        btnGuardar.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnGuardar.addActionListener(e -> guardarRepuesto());
        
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
    
    private void guardarRepuesto() {
        try {
            String codigo = txtCodigo.getText().trim();
            String nombre = txtNombre.getText().trim();
            
            if (codigo.isEmpty() || nombre.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Código y nombre son obligatorios.");
                return;
            }
            
            if (sistema.getRepuestoRepo().buscarPorCodigo(codigo) != null) {
                JOptionPane.showMessageDialog(this, "Ya existe un repuesto con ese código.");
                return;
            }
            
            CategoriaRepuesto categoria = CategoriaRepuesto.values()[cmbCategoria.getSelectedIndex()];
            double precioCompra = Double.parseDouble(txtPrecioCompra.getText().trim());
            double precioVenta = Double.parseDouble(txtPrecioVenta.getText().trim());
            int stock = Integer.parseInt(txtStock.getText().trim());
            int stockMinimo = Integer.parseInt(txtStockMinimo.getText().trim());
            
            Repuesto nuevo = new Repuesto(codigo, nombre, txtDescripcion.getText().trim(),
                                         categoria, txtMarca.getText().trim(),
                                         txtProveedor.getText().trim(), precioCompra, precioVenta,
                                         stock, stockMinimo, txtUbicacion.getText().trim());
            
            if (sistema.getRepuestoRepo().guardar(nuevo)) {
                guardado = true;
                dispose();
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Verifique los valores numéricos.");
        }
    }
    
    public boolean isGuardado() {
        return guardado;
    }
}