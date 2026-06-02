package Modelo;


import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Sistema de logs para auditoría de operaciones críticas.
 * Implementa el patrón Singleton.
 */
public class SistemaLogs {
    
    private static SistemaLogs instancia;
    private String archivoLog;
    private DateTimeFormatter dtf;
    
    private SistemaLogs() {
        this.archivoLog = "computech_auditoria.log";
        this.dtf = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    }
    
    public static SistemaLogs getInstancia() {
        if (instancia == null) {
            instancia = new SistemaLogs();
        }
        return instancia;
    }
    
    /**
     * Registra una operación en el log de auditoría.
     */
    public void registrarOperacion(String usuario, String operacion, String detalles) {
        String logEntry = String.format("[%s] USUARIO: %s | OPERACIÓN: %s | DETALLES: %s",
                                       LocalDateTime.now().format(dtf),
                                       usuario,
                                       operacion,
                                       detalles);
        
        // Escribir en archivo
        try (PrintWriter pw = new PrintWriter(new FileWriter(archivoLog, true))) {
            pw.println(logEntry);
        } catch (IOException e) {
            System.err.println("Error al escribir en archivo de log: " + e.getMessage());
        }
        
        // También mostrar en consola si es desarrollo
        System.out.println("[LOG] " + logEntry);
    }
    
    /**
     * Registra un error en el log.
     */
    public void registrarError(String usuario, String operacion, String error) {
        String logEntry = String.format("[%s] ERROR - USUARIO: %s | OPERACIÓN: %s | ERROR: %s",
                                       LocalDateTime.now().format(dtf),
                                       usuario,
                                       operacion,
                                       error);
        
        try (PrintWriter pw = new PrintWriter(new FileWriter(archivoLog, true))) {
            pw.println(logEntry);
        } catch (IOException e) {
            System.err.println("Error al escribir en archivo de log: " + e.getMessage());
        }
        
        System.err.println("[ERROR] " + logEntry);
    }
    
    /**
     * Registra una transacción de inventario.
     */
    public void registrarTransaccionInventario(String usuario, String codigoRepuesto, 
                                               String tipo, int cantidad, 
                                               int stockAnterior, int stockNuevo) {
        String detalles = String.format("Repuesto: %s | Tipo: %s | Cantidad: %d | Stock: %d -> %d",
                                       codigoRepuesto, tipo, cantidad, stockAnterior, stockNuevo);
        registrarOperacion(usuario, "TRANSACCIÓN INVENTARIO", detalles);
    }
}