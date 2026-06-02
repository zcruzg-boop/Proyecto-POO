package InterfazGrafica;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;

import Modelo.ServicioReportes;
import Modelo.SistemaCompuTech;

import java.awt.*;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

/**
 * Diálogo para mostrar reporte de repuestos más utilizados.
 */
public class DialogoRepuestosMasUsados extends JDialog {
    
    private SistemaCompuTech sistema;
    private ServicioReportes servicioReportes;
    private DateTimeFormatter dateFormatter;
    private NumberFormat formatoMoneda;
    
    private JTextField txtFechaInicio;
    private JTextField txtFechaFin;
    private JTable tablaResultados;
    private DefaultTableModel modeloTabla;
    private JLabel lblTotalRepuestos;
    private JLabel lblGananciaTotal;
    
    private static final Color COLOR_PRIMARIO = new Color(33, 150, 243);
    private static final Color COLOR_EXITO = new Color(76, 175, 80);
    
    @SuppressWarnings("deprecation")
    public DialogoRepuestosMasUsados(JFrame parent, SistemaCompuTech sistema, 
                                     ServicioReportes servicioReportes) {
        super(parent, "Repuestos Más Utilizados", true);
        this.sistema = sistema;
        this.servicioReportes = servicioReportes;
        this.dateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        this.formatoMoneda = NumberFormat.getCurrencyInstance(new Locale("es", "CO"));
        
        configurarVentana();
        inicializarComponentes();
        
        pack();
        setLocationRelativeTo(parent);
        setVisible(true);
    }
    
    private void configurarVentana() {
        setSize(800, 500);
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
            BorderFactory.createLineBorder(COLOR_PRIMARIO), "Período de análisis",
            javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION,
            javax.swing.border.TitledBorder.DEFAULT_POSITION,
            new Font("Segoe UI", Font.BOLD, 12), COLOR_PRIMARIO));
        
        panelFiltros.add(new JLabel("Desde:"));
        txtFechaInicio = new JTextField(10);
        txtFechaInicio.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        txtFechaInicio.setText(LocalDate.now().minusMonths(3).format(dateFormatter));
        panelFiltros.add(txtFechaInicio);
        
        panelFiltros.add(new JLabel("Hasta:"));
        txtFechaFin = new JTextField(10);
        txtFechaFin.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        txtFechaFin.setText(LocalDate.now().format(dateFormatter));
        panelFiltros.add(txtFechaFin);
        
        JButton btnGenerar = new JButton("🔩 Generar Reporte");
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
            new String[]{"Repuesto", "Cantidad Usada", "Costo Total", "Ingreso Total", "Ganancia"}, 0) {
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
        
        // Ajustar anchos
        tablaResultados.getColumnModel().getColumn(0).setPreferredWidth(250);
        tablaResultados.getColumnModel().getColumn(1).setPreferredWidth(100);
        tablaResultados.getColumnModel().getColumn(2).setPreferredWidth(120);
        tablaResultados.getColumnModel().getColumn(3).setPreferredWidth(120);
        tablaResultados.getColumnModel().getColumn(4).setPreferredWidth(120);
        
        JScrollPane scrollTabla = new JScrollPane(tablaResultados);
        panel.add(scrollTabla, BorderLayout.CENTER);
        
        // Panel inferior con resumen
        JPanel panelInferior = new JPanel(new BorderLayout());
        panelInferior.setBackground(Color.WHITE);
        
        JPanel panelResumen = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 5));
        panelResumen.setBackground(Color.WHITE);
        
        lblTotalRepuestos = new JLabel("Total repuestos diferentes: 0");
        lblTotalRepuestos.setFont(new Font("Segoe UI", Font.BOLD, 13));
        
        lblGananciaTotal = new JLabel("Ganancia total: $0");
        lblGananciaTotal.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblGananciaTotal.setForeground(COLOR_EXITO);
        
        panelResumen.add(lblTotalRepuestos);
        panelResumen.add(lblGananciaTotal);
        panelInferior.add(panelResumen, BorderLayout.WEST);
        
        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        panelBotones.setBackground(Color.WHITE);
        
        JButton btnCerrar = new JButton("Cerrar");
        btnCerrar.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        btnCerrar.addActionListener(e -> dispose());
        panelBotones.add(btnCerrar);
        panelInferior.add(panelBotones, BorderLayout.EAST);
        
        panel.add(panelInferior, BorderLayout.SOUTH);
        
        setContentPane(panel);
    }
    
    private void generarReporte() {
        try {
            LocalDateTime inicio = LocalDate.parse(txtFechaInicio.getText().trim(), dateFormatter)
                .atStartOfDay();
            LocalDateTime fin = LocalDate.parse(txtFechaFin.getText().trim(), dateFormatter)
                .atTime(23, 59, 59);
            
            List<ServicioReportes.ReporteUsoRepuesto> reportes = 
                servicioReportes.generarReporteRepuestosMasUsados(
                    sistema.getOrdenesReparacion(), inicio, fin);
            
            // Limpiar tabla
            modeloTabla.setRowCount(0);
            
            double gananciaTotal = 0;
            int totalRepuestos = reportes.size();
            
            for (ServicioReportes.ReporteUsoRepuesto r : reportes) {
                modeloTabla.addRow(new Object[]{
                    r.getRepuesto().getNombre() + " (" + r.getRepuesto().getCodigo() + ")",
                    r.getCantidadTotal(),
                    formatoMoneda.format(r.getCostoTotal()),
                    formatoMoneda.format(r.getIngresoTotal()),
                    formatoMoneda.format(r.getGananciaTotal())
                });
                gananciaTotal += r.getGananciaTotal();
            }
            
            lblTotalRepuestos.setText("Total repuestos diferentes: " + totalRepuestos);
            lblGananciaTotal.setText("Ganancia total: " + formatoMoneda.format(gananciaTotal));
            
            // Colorear filas según ganancia
            tablaResultados.setDefaultRenderer(Object.class, new javax.swing.table.DefaultTableCellRenderer() {
                @Override
                public Component getTableCellRendererComponent(JTable table, Object value,
                        boolean isSelected, boolean hasFocus, int row, int column) {
                    Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                    
                    if (!isSelected && row < modeloTabla.getRowCount()) {
                        try {
                            String gananciaStr = (String) table.getValueAt(row, 4);
                            if (gananciaStr != null) {
                                // Extraer valor numérico del formato de moneda
                                String numeroStr = gananciaStr.replaceAll("[^0-9.,]", "").replace(".", "");
                                double ganancia = Double.parseDouble(numeroStr.replace(",", "."));
                                
                                if (ganancia > 100000) {
                                    c.setBackground(new Color(232, 245, 233));
                                } else if (ganancia > 50000) {
                                    c.setBackground(new Color(255, 243, 224));
                                } else {
                                    c.setBackground(Color.WHITE);
                                }
                            }
                        } catch (Exception e) {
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