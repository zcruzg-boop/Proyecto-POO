package Modelo;

import Enumeraciones.RolUsuario;

/**
 * Clase que representa un usuario del sistema con autenticación.
 */
public class UsuarioSistema {
    
    private String username;
    private String password;
    private RolUsuario rol;
    private Persona persona;
    
    public UsuarioSistema(String username, String password, RolUsuario rol, Persona persona) {
        this.username = username;
        this.password = password;
        this.rol = rol;
        this.persona = persona;
    }
    
    // Getters
    public String getUsername() {
        return username;
    }
    
    public RolUsuario getRol() {
        return rol;
    }
    
    public Persona getPersona() {
        return persona;
    }
    
    // Método de autenticación
    public boolean autenticar(String password) {
        return this.password.equals(password);
    }
    
    public void cambiarPassword(String oldPassword, String newPassword) {
        if (autenticar(oldPassword) && newPassword != null && !newPassword.trim().isEmpty()) {
            this.password = newPassword;
        }
    }
    
    @Override
    public String toString() {
        return String.format("Usuario [%s, Rol: %s]", username, rol.getDescripcion());
    }

    public String getPassword() {
        return password;
    }
}
