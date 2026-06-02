package Modelo;



import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

import Enumeraciones.EstadoOrden;



/**
 * Sistema de notificaciones para clientes.
 * Simula el envío de correos/SMS.
 */
public class SistemaNotificaciones {
    
    private static SistemaNotificaciones instancia;
    private List<Notificacion> notificacionesEnviadas;
    
    private SistemaNotificaciones() {
        this.notificacionesEnviadas = new ArrayList<>();
    }
    
    public static SistemaNotificaciones getInstancia() {
        if (instancia == null) {
            instancia = new SistemaNotificaciones();
        }
        return instancia;
    }
    
    /**
     * Envía notificación de cambio de estado al cliente.
     */
    public void notificarCambioEstado(OrdenReparacion orden, EstadoOrden estadoAnterior) {
        Cliente cliente = orden.getCliente();
        
        String asunto = "Actualización de su reparación - CompuTech";
        String mensaje = String.format(
            "Estimado/a %s,\n\n" +
            "Su orden de reparación #%d ha cambiado de estado:\n" +
            "Equipo: %s %s\n" +
            "Estado anterior: %s\n" +
            "Nuevo estado: %s\n\n" +
            "Fecha de actualización: %s\n\n" +
            "Para más información, contáctenos o visite nuestro portal.\n\n" +
            "Atentamente,\nEquipo CompuTech",
            cliente.getNombreCompleto(),
            orden.getId(),
            orden.getEquipo().getMarca(),
            orden.getEquipo().getModelo(),
            estadoAnterior.getDescripcion(),
            orden.getEstado().getDescripcion(),
            LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"))
        );
        
        // Simular envío de correo
        enviarCorreo(cliente.getEmail(), asunto, mensaje);
        
        // Simular envío de SMS si tiene teléfono
        if (cliente.getTelefono() != null && !cliente.getTelefono().isEmpty()) {
            enviarSMS(cliente.getTelefono(), 
                     "CompuTech: Su orden #" + orden.getId() + 
                     " ahora está: " + orden.getEstado().getDescripcion());
        }
        
        // Registrar notificación
        Notificacion notificacion = new Notificacion(
            cliente, asunto, mensaje, "EMAIL", LocalDateTime.now()
        );
        notificacionesEnviadas.add(notificacion);
    }
    
    /**
     * Envía notificación cuando la reparación está lista.
     */
    public void notificarReparacionLista(OrdenReparacion orden) {
        Cliente cliente = orden.getCliente();
        
        String asunto = "¡Su equipo está listo! - CompuTech";
        String mensaje = String.format(
            "Estimado/a %s,\n\n" +
            "Nos complace informarle que su equipo %s %s ya está listo para ser recogido.\n" +
            "Orden #%d\n\n" +
            "Por favor, acérquese a nuestras instalaciones para recoger su equipo.\n" +
            "Horario de atención: Lunes a Viernes 8:00 AM - 6:00 PM\n\n" +
            "Recuerde traer su documento de identidad y el comprobante de la orden.\n\n" +
            "Atentamente,\nEquipo CompuTech",
            cliente.getNombreCompleto(),
            orden.getEquipo().getMarca(),
            orden.getEquipo().getModelo(),
            orden.getId()
        );
        
        enviarCorreo(cliente.getEmail(), asunto, mensaje);
        
        Notificacion notificacion = new Notificacion(
            cliente, asunto, mensaje, "EMAIL", LocalDateTime.now()
        );
        notificacionesEnviadas.add(notificacion);
    }
    
    /**
     * Simula el envío de un correo electrónico.
     */
    private void enviarCorreo(String destinatario, String asunto, String mensaje) {
        System.out.println("\n📧 SIMULACIÓN DE ENVÍO DE CORREO");
        System.out.println("Para: " + destinatario);
        System.out.println("Asunto: " + asunto);
        System.out.println("Mensaje:\n" + mensaje);
        System.out.println("✅ Correo enviado (simulación)\n");
    }
    
    /**
     * Simula el envío de un SMS.
     */
    private void enviarSMS(String numero, String mensaje) {
        System.out.println("📱 SIMULACIÓN DE ENVÍO DE SMS");
        System.out.println("Para: " + numero);
        System.out.println("Mensaje: " + mensaje);
        System.out.println("✅ SMS enviado (simulación)\n");
    }
    
    /**
     * Obtiene el historial de notificaciones enviadas a un cliente.
     */
    public List<Notificacion> getNotificacionesCliente(Cliente cliente) {
        List<Notificacion> notificacionesCliente = new ArrayList<>();
        for (Notificacion n : notificacionesEnviadas) {
            if (n.getCliente().getCedula().equals(cliente.getCedula())) {
                notificacionesCliente.add(n);
            }
        }
        return notificacionesCliente;
    }
    
    /**
     * Clase interna para representar una notificación.
     */
    public class Notificacion {
        private Cliente cliente;
        private String asunto;
        private String mensaje;
        private String tipo; // EMAIL, SMS
        private LocalDateTime fechaEnvio;
        
        public Notificacion(Cliente cliente, String asunto, String mensaje, 
                           String tipo, LocalDateTime fechaEnvio) {
            this.cliente = cliente;
            this.asunto = asunto;
            this.mensaje = mensaje;
            this.tipo = tipo;
            this.fechaEnvio = fechaEnvio;
        }
        
        public Cliente getCliente() { return cliente; }
        public String getAsunto() { return asunto; }
        public String getMensaje() { return mensaje; }
        public String getTipo() { return tipo; }
        public LocalDateTime getFechaEnvio() { return fechaEnvio; }
    }
}