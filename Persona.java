

import java.time.LocalDateTime;

/**
 * Clase abstracta que representa una persona en el sistema.
 * Aplica el principio de abstracción y herencia.
 */
public abstract class Persona {
    
    protected String cedula;
    protected String nombreCompleto;
    protected String telefono;
    protected String direccion;
    protected String email;
    protected LocalDateTime fechaRegistro;
    
    // Constructor
    public Persona(String cedula, String nombreCompleto, String telefono, 
                   String direccion, String email) {
        this.cedula = cedula;
        this.nombreCompleto = nombreCompleto;
        this.telefono = telefono;
        this.direccion = direccion;
        this.email = email;
        this.fechaRegistro = LocalDateTime.now();
    }
    
    // Constructor sobrecargado para recuperación de datos
    public Persona(String cedula, String nombreCompleto, String telefono, 
                   String direccion, String email, LocalDateTime fechaRegistro) {
        this(cedula, nombreCompleto, telefono, direccion, email);
        this.fechaRegistro = fechaRegistro;
    }
    
    // Métodos getters y setters
    public String getCedula() {
        return cedula;
    }
    
    public void setCedula(String cedula) {
        this.cedula = cedula;
    }
    
    public String getNombreCompleto() {
        return nombreCompleto;
    }
    
    public void setNombreCompleto(String nombreCompleto) {
        this.nombreCompleto = nombreCompleto;
    }
    
    public String getTelefono() {
        return telefono;
    }
    
    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }
    
    public String getDireccion() {
        return direccion;
    }
    
    public void setDireccion(String direccion) {
        this.direccion = direccion;
    }
    
    public String getEmail() {
        return email;
    }
    
    public void setEmail(String email) {
        this.email = email;
    }
    
    public LocalDateTime getFechaRegistro() {
        return fechaRegistro;
    }
    
    // Métodos abstractos
    public abstract boolean validarDatos();
    
    // Método para validar formato de email
    protected boolean validarEmail(String email) {
        String regex = "^[A-Za-z0-9+_.-]+@(.+)$";
        return email != null && email.matches(regex);
    }
    
    // Método para validar formato de teléfono
    protected boolean validarTelefono(String telefono) {
        String regex = "^[+]?[0-9]{10,15}$";
        return telefono != null && telefono.matches(regex);
    }
    
    @Override
    public String toString() {
        return String.format("Persona [cédula=%s, nombre=%s, teléfono=%s, email=%s]", 
                            cedula, nombreCompleto, telefono, email);
    }
}
