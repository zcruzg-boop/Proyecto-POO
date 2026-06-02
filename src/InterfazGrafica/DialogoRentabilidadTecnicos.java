package InterfazGrafica;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;

import Modelo.ServicioReportes;
import Modelo.SistemaCompuTech;

import java.awt.*;
import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

/**
 * Diálogo para mostrar reporte de rentabilidad por técnico.
 */
public class DialogoRentabilidadTecnicos extends JDialog {
    
    private SistemaCompuTech sistema;
    private ServicioReportes servicioReportes;
    private NumberFormat formatoMoneda;
    
    private JTable tablaResultados;
    private DefaultTableModel modeloTabla;
    
    private static final Color COLOR_PRIMARIO = new Color(33, 150, 243);
    private static final Color COLOR_EXITO = new Color(76, 175, 80);
    private static final Color COLOR_ADVERTENCIA = new Color(255, 152, 0);
    private static final Color COLOR_ERROR = new Color(244, 67, 54);
    
    @SuppressWarnings("deprecation")
    public DialogoRentabilidadTecnicos(JFrame parent, SistemaCompuTech sistema, 
                                       ServicioReportes servicioReportes) {
        super(parent, "Rentabilidad por Técnico", true);
        this.sistema = sistema;
        this.servicioReportes = servicioReportes;
        this.formatoMoneda = NumberFormat.getCurrencyInstance(new Locale("es", "CO"));
        
        configurarVentana();
        inicializarComponentes();
        generarReporte();
        
        pack();
        setLocationRelativeTo(parent);
        setVisible(true);
    }
    
    private void configurarVentana() {
        setSize(800, 400);
        setResizable(true);
    }
    
    private void inicializarComponentes() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        panel.setBackground(Color.WHITE);
        
        // Título
        JLabel lblTitulo = new JLabel("💰 Rentabilidad por Técnico");
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblTitulo.setForeground(COLOR_PRIMARIO);
        lblTitulo.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));
        panel.add(lblTitulo, BorderLayout.NORTH);
        
        // Tabla
        modeloTabla = new DefaultTableModel(
            new String[]{"Técnico", "Órdenes Totales", "Completadas", "% Éxito", "Ingresos Generados"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
            
            @Override
            public Class<?> getColumnClass(int column) {
                if (column == 4) return Double.class;
                return String.class;
            }
        };
        
        tablaResultados = new JTable(modeloTabla);
        tablaResultados.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tablaResultados.setRowHeight(30);
        tablaResultados.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        tablaResultados.getTableHeader().setBackground(COLOR_PRIMARIO);
        tablaResultados.getTableHeader().setForeground(Color.WHITE);
        tablaResultados.setShowGrid(true);
        tablaResultados.setGridColor(new Color(224, 224, 224));
        
        // Ajustar anchos de columna
        tablaResultados.getColumnModel().getColumn(0).setPreferredWidth(200);
        tablaResultados.getColumnModel().getColumn(1).setPreferredWidth(80);
        tablaResultados.getColumnModel().getColumn(2).setPreferredWidth(80);
        tablaResultados.getColumnModel().getColumn(3).setPreferredWidth(80);
        tablaResultados.getColumnModel().getColumn(4).setPreferredWidth(150);
        
        JScrollPane scrollTabla = new JScrollPane(tablaResultados);
        panel.add(scrollTabla, BorderLayout.CENTER);
        
        // Panel inferior
        JPanel panelInferior = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        panelInferior.setBackground(Color.WHITE);
        
        JButton btnActualizar = new JButton("🔄 Actualizar");
        btnActualizar.setBackground(COLOR_PRIMARIO);
        btnActualizar.setForeground(Color.WHITE);
        btnActualizar.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnActualizar.addActionListener(e -> {
            modeloTabla.setRowCount(0);
            generarReporte();
        });
        
        JButton btnCerrar = new JButton("Cerrar");
        btnCerrar.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        btnCerrar.addActionListener(e -> dispose());
        
        panelInferior.add(btnActualizar);
        panelInferior.add(btnCerrar);
        panel.add(panelInferior, BorderLayout.SOUTH);
        
        setContentPane(panel);
    }
    
    private void generarReporte() {
        try {
            List<ServicioReportes.ReporteRentabilidadTecnico> reportes = 
                servicioReportes.generarReporteRentabilidadPorTecnico(
                    sistema.getOrdenesReparacion(), sistema.getFacturas());
            
            double totalIngresos = 0;
            
            for (ServicioReportes.ReporteRentabilidadTecnico r : reportes) {
                modeloTabla.addRow(new Object[]{
                    r.getTecnico().getNombreCompleto(),
                    r.getTotalOrdenes(),
                    r.getOrdenesCompletadas(),
                    String.format("%.1f%%", r.getPorcentajeCompletadas()),
                    formatoMoneda.format(r.getIngresosGenerados())
                });
                totalIngresos += r.getIngresosGenerados();
            }
            
            // Agregar fila de totales
            if (!reportes.isEmpty()) {
                modeloTabla.addRow(new Object[]{
                    "TOTAL",
                    reportes.stream().mapToInt(ServicioReportes.ReporteRentabilidadTecnico::getTotalOrdenes).sum(),
                    reportes.stream().mapToInt(ServicioReportes.ReporteRentabilidadTecnico::getOrdenesCompletadas).sum(),
                    "",
                    formatoMoneda.format(totalIngresos)
                });
            }
            
            // Colorear filas según rendimiento
            tablaResultados.setDefaultRenderer(Object.class, new javax.swing.table.DefaultTableCellRenderer() {
                @Override
                public Component getTableCellRendererComponent(JTable table, Object value,
                        boolean isSelected, boolean hasFocus, int row, int column) {
                    Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                    
                    if (!isSelected && row < modeloTabla.getRowCount() - 1) {
                        try {
                            String porcentajeStr = (String) table.getValueAt(row, 3);
                            if (porcentajeStr != null && !porcentajeStr.isEmpty()) {
                                double porcentaje = Double.parseDouble(porcentajeStr.replace("%", ""));
                                if (porcentaje >= 80) {
                                    c.setBackground(new Color(232, 245, 233));
                                } else if (porcentaje >= 50) {
                                    c.setBackground(new Color(255, 243, 224));
                                } else {
                                    c.setBackground(new Color(255, 235, 238));
                                }
                            }
                        } catch (Exception e) {
                            c.setBackground(Color.WHITE);
                        }
                    } else if (row == modeloTabla.getRowCount() - 1) {
                        c.setBackground(new Color(224, 224, 224));
                        c.setFont(new Font("Segoe UI", Font.BOLD, 13));
                    }
                    
                    return c;
                }
            });
            
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                "Error al generar el reporte: " + e.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}