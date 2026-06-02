package InterfazGrafica;


import javax.swing.*;
import javax.swing.table.DefaultTableModel;

import Modelo.Cliente;
import Modelo.OrdenReparacion;
import java.awt.*;
import java.time.format.DateTimeFormatter;

/**
 * Diálogo para mostrar el historial de reparaciones de un cliente.
 */
public class DialogoHistorialCliente extends JDialog {
    
    public DialogoHistorialCliente(JFrame parent, Cliente cliente) {
        super(parent, "Historial de " + cliente.getNombreCompleto(), true);
        
        configurarVentana();
        inicializarComponentes(cliente);
        
        pack();
        setLocationRelativeTo(parent);
        setVisible(true);
    }
    
    private void configurarVentana() {
        setSize(700, 400);
        setResizable(true);
    }
    
    private void inicializarComponentes(Cliente cliente) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        JLabel lblTitulo = new JLabel("Historial de reparaciones: " + cliente.getNombreCompleto());
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 14));
        panel.add(lblTitulo, BorderLayout.NORTH);
        
        String[] columnas = {"ID", "Fecha", "Equipo", "Problema", "Estado"};
        DefaultTableModel modelo = new DefaultTableModel(columnas, 0);
        JTable tabla = new JTable(modelo);
        tabla.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        tabla.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 11));
        
        DateTimeFormatter dtf = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        
        for (OrdenReparacion orden : cliente.getHistorialReparaciones()) {
            modelo.addRow(new Object[]{
                orden.getId(),
                orden.getFechaIngreso().format(dtf),
                orden.getEquipo().getMarca() + " " + orden.getEquipo().getModelo(),
                orden.getProblemaReportado(),
                orden.getEstado().getDescripcion()
            });
        }
        
        JScrollPane scroll = new JScrollPane(tabla);
        panel.add(scroll, BorderLayout.CENTER);
        
        if (cliente.getHistorialReparaciones().isEmpty()) {
            panel.add(new JLabel("No hay reparaciones registradas.", SwingConstants.CENTER), 
                     BorderLayout.CENTER);
        }
        
        setContentPane(panel);
    }
}