package InterfazGrafica;

import javax.swing.*;

import Modelo.ActividadBitacora;
import Modelo.OrdenReparacion;
import Modelo.OrdenReparacion.RepuestoUtilizado;
import Modelo.Tecnico;

import java.awt.*;
import java.time.format.DateTimeFormatter;

/**
 * Diálogo para mostrar el detalle completo de una orden.
 */
public class DialogoDetalleOrden extends JDialog {
    
    private OrdenReparacion orden;
    private DateTimeFormatter dtf;
    
    public DialogoDetalleOrden(JFrame parent, OrdenReparacion orden) {
        super(parent, "Detalle Orden #" + orden.getId(), true);
        this.orden = orden;
        this.dtf = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
        
        configurarVentana();
        inicializarComponentes();
        
        pack();
        setLocationRelativeTo(parent);
        setVisible(true);
    }
    
    private void configurarVentana() {
        setSize(600, 500);
        setResizable(true);
    }
    
    private void inicializarComponentes() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        panel.setBackground(Color.WHITE);
        
        // Datos generales
        agregarSeccion(panel, "📋 DATOS GENERALES");
        agregarDato(panel, "Fecha ingreso:", orden.getFechaIngreso().format(dtf));
        agregarDato(panel, "Estado:", orden.getEstado().getDescripcion());
        agregarDato(panel, "Cliente:", orden.getCliente().getNombreCompleto());
        agregarDato(panel, "Equipo:", orden.getEquipo().getMarca() + " " + orden.getEquipo().getModelo());
        agregarDato(panel, "Problema:", orden.getProblemaReportado());
        
        if (orden.getDiagnostico() != null && !orden.getDiagnostico().isEmpty()) {
            agregarDato(panel, "Diagnóstico:", orden.getDiagnostico());
            agregarDato(panel, "Tiempo estimado:", orden.getTiempoEstimado() + " horas");
        }
        
        panel.add(Box.createRigidArea(new Dimension(0, 10)));
        
        // Técnicos
        agregarSeccion(panel, "👨‍🔧 TÉCNICOS ASIGNADOS");
        for (Tecnico t : orden.getTecnicosAsignados()) {
            agregarDato(panel, "•", t.getNombreCompleto());
        }
        
        panel.add(Box.createRigidArea(new Dimension(0, 10)));
        
        // Repuestos
        agregarSeccion(panel, "🔩 REPUESTOS UTILIZADOS");
        for (RepuestoUtilizado ru : orden.getRepuestosUtilizados()) {
            agregarDato(panel, "•", ru.getRepuesto().getNombre() + " x" + ru.getCantidad() + 
                       " = $" + String.format("%,.2f", ru.getSubtotal()));
        }
        
        panel.add(Box.createRigidArea(new Dimension(0, 10)));
        
        // Bitácora
        agregarSeccion(panel, "📝 BITÁCORA");
        for (ActividadBitacora act : orden.getBitacora()) {
            agregarDato(panel, act.getFechaHora().format(dtf), 
                       act.getDescripcion() + " (" + act.getTiempoInvertido() + " hrs)");
        }
        
        JScrollPane scroll = new JScrollPane(panel);
        scroll.setBorder(null);
        setContentPane(scroll);
    }
    
    private void agregarSeccion(JPanel panel, String titulo) {
        JLabel lbl = new JLabel(titulo);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lbl.setForeground(new Color(33, 150, 243));
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(lbl);
        panel.add(Box.createRigidArea(new Dimension(0, 5)));
    }
    
    private void agregarDato(JPanel panel, String etiqueta, String valor) {
        JPanel fila = new JPanel(new FlowLayout(FlowLayout.LEFT));
        fila.setBackground(Color.WHITE);
        fila.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        JLabel lblEtiqueta = new JLabel(etiqueta);
        lblEtiqueta.setFont(new Font("Segoe UI", Font.BOLD, 11));
        lblEtiqueta.setPreferredSize(new Dimension(120, 20));
        
        JLabel lblValor = new JLabel(valor);
        lblValor.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        
        fila.add(lblEtiqueta);
        fila.add(lblValor);
        panel.add(fila);
    }
}