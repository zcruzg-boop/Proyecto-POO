package InterfazGrafica;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;

import Enumeraciones.EstadoOrden;
import Modelo.ServicioReportes;
import Modelo.SistemaCompuTech;

import java.awt.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Diálogo para mostrar reporte de reparaciones por período.
 */
public class DialogoReporteReparaciones extends JDialog {
    
    private SistemaCompuTech sistema;
    private ServicioReportes servicioReportes;
    private DateTimeFormatter dateFormatter;
    
    private JTextField txtFechaInicio;
    private JTextField txtFechaFin;
    private JTable tablaResultados;
    private DefaultTableModel modeloTabla;
    private JLabel lblTotal;
    
    private static final Color COLOR_PRIMARIO = new Color(33, 150, 243);
    
    public DialogoReporteReparaciones(JFrame parent, SistemaCompuTech sistema, 
                                      ServicioReportes servicioReportes) {
        super(parent, "Reporte de Reparaciones por Período", true);
        this.sistema = sistema;
        this.servicioReportes = servicioReportes;
        this.dateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        
        configurarVentana();
        inicializarComponentes();
        
        pack();
        setLocationRelativeTo(parent);
        setVisible(true);
    }
    
    private void configurarVentana() {
        setSize(700, 500);
        setResizable(true);
    }
    
    private void inicializarComponentes() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        panel.setBackground(Color.WHITE);
        
        // Panel superior con filtros
        JPanel panelFiltros = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 10));
        panelFiltros.setBackground(Color.WHITE);
        panelFiltros.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(COLOR_PRIMARIO), "Filtros",
            javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION,
            javax.swing.border.TitledBorder.DEFAULT_POSITION,
            new Font("Segoe UI", Font.BOLD, 12), COLOR_PRIMARIO));
        
        panelFiltros.add(new JLabel("Fecha inicio (dd/MM/yyyy):"));
        txtFechaInicio = new JTextField(10);
        txtFechaInicio.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        txtFechaInicio.setText(LocalDate.now().minusMonths(1).format(dateFormatter));
        panelFiltros.add(txtFechaInicio);
        
        panelFiltros.add(new JLabel("Fecha fin (dd/MM/yyyy):"));
        txtFechaFin = new JTextField(10);
        txtFechaFin.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        txtFechaFin.setText(LocalDate.now().format(dateFormatter));
        panelFiltros.add(txtFechaFin);
        
        JButton btnGenerar = new JButton("📊 Generar Reporte");
        btnGenerar.setBackground(COLOR_PRIMARIO);
        btnGenerar.setForeground(Color.WHITE);
        btnGenerar.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnGenerar.setFocusPainted(false);
        btnGenerar.setBorder(BorderFactory.createEmptyBorder(8, 15, 8, 15));
        btnGenerar.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnGenerar.addActionListener(e -> generarReporte());
        panelFiltros.add(btnGenerar);
        
        panel.add(panelFiltros, BorderLayout.NORTH);
        
        // Tabla de resultados
        modeloTabla = new DefaultTableModel(
            new String[]{"Estado", "Cantidad", "Porcentaje"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        
        tablaResultados = new JTable(modeloTabla);
        tablaResultados.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tablaResultados.setRowHeight(30);
        tablaResultados.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        tablaResultados.getTableHeader().setBackground(COLOR_PRIMARIO);
        tablaResultados.getTableHeader().setForeground(Color.WHITE);
        tablaResultados.setShowGrid(true);
        tablaResultados.setGridColor(new Color(224, 224, 224));
        
        JScrollPane scrollTabla = new JScrollPane(tablaResultados);
        panel.add(scrollTabla, BorderLayout.CENTER);
        
        // Panel inferior con totales
        JPanel panelInferior = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        panelInferior.setBackground(Color.WHITE);
        
        lblTotal = new JLabel("Total de órdenes: 0");
        lblTotal.setFont(new Font("Segoe UI", Font.BOLD, 14));
        panelInferior.add(lblTotal);
        
        JButton btnCerrar = new JButton("Cerrar");
        btnCerrar.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        btnCerrar.addActionListener(e -> dispose());
        panelInferior.add(btnCerrar);
        
        panel.add(panelInferior, BorderLayout.SOUTH);
        
        setContentPane(panel);
    }
    
    private void generarReporte() {
        try {
            LocalDateTime inicio = LocalDate.parse(txtFechaInicio.getText().trim(), dateFormatter)
                .atStartOfDay();
            LocalDateTime fin = LocalDate.parse(txtFechaFin.getText().trim(), dateFormatter)
                .atTime(23, 59, 59);
            
            ServicioReportes.ReporteReparaciones reporte = servicioReportes.generarReporteReparaciones(
                sistema.getOrdenesReparacion(), inicio, fin);
            
            // Limpiar tabla
            modeloTabla.setRowCount(0);
            
            // Llenar tabla con resultados
            int total = reporte.getTotalOrdenes();
            for (EstadoOrden estado : EstadoOrden.values()) {
                long cantidad = reporte.getPorEstado().getOrDefault(estado, 0L);
                if (cantidad > 0 || estado == EstadoOrden.RECIBIDO) {
                    double porcentaje = total > 0 ? (cantidad * 100.0 / total) : 0;
                    modeloTabla.addRow(new Object[]{
                        estado.getDescripcion(),
                        cantidad,
                        String.format("%.1f%%", porcentaje)
                    });
                }
            }
            
            lblTotal.setText("Total de órdenes: " + total);
            
            // Colorear filas según estado
            tablaResultados.setDefaultRenderer(Object.class, new javax.swing.table.DefaultTableCellRenderer() {
                @Override
                public Component getTableCellRendererComponent(JTable table, Object value,
                        boolean isSelected, boolean hasFocus, int row, int column) {
                    Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                    
                    if (!isSelected) {
                        String estado = (String) table.getValueAt(row, 0);
                        if (estado.contains("Entregado")) {
                            c.setBackground(new Color(232, 245, 233));
                        } else if (estado.contains("Cancelado")) {
                            c.setBackground(new Color(255, 235, 238));
                        } else {
                            c.setBackground(Color.WHITE);
                        }
                    }
                    return c;
                }
            });
            
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, 
                "Error al generar el reporte.\nVerifique las fechas (formato: dd/MM/yyyy).\n\n" + e.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}