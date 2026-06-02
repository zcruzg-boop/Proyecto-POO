package Repository;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

import Enumeraciones.RolUsuario;
import Modelo.UsuarioSistema;
import SQL.ConexionDB;



public class UsuarioRepository {
    
    private ConexionDB conexionDB;
    
    public UsuarioRepository() {
        this.conexionDB = ConexionDB.getInstancia();
    }
    
    /**
     * Guarda un nuevo usuario.
     */
    public boolean guardar(UsuarioSistema usuario) {
        String sql = "INSERT INTO usuarios (username, password_hash, rol, persona_cedula) " +
                    "VALUES (?, ?, ?, ?)";
        
        try (PreparedStatement ps = conexionDB.getConexion().prepareStatement(sql)) {
            ps.setString(1, usuario.getUsername());
            ps.setString(2, usuario.getPassword());
            ps.setString(3, usuario.getRol().name());
            ps.setString(4, usuario.getPersona() != null ? usuario.getPersona().getCedula() : null);
            
            ps.executeUpdate();
            System.out.println("✅ Usuario guardado en MySQL: " + usuario.getUsername());
            return true;
        } catch (SQLException e) {
            System.err.println("❌ Error al guardar usuario: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Obtiene todos los usuarios.
     */
    public List<UsuarioSistema> obtenerTodos() {
        List<UsuarioSistema> usuarios = new ArrayList<>();
        String sql = "SELECT * FROM usuarios WHERE activo = true";
        
        try (Statement stmt = conexionDB.getConexion().createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                UsuarioSistema usuario = new UsuarioSistema(
                    rs.getString("username"),
                    rs.getString("password_hash"),
                    RolUsuario.valueOf(rs.getString("rol")),
                    null // La persona se podría cargar si se necesita
                );
                usuarios.add(usuario);
            }
        } catch (SQLException e) {
            System.err.println("❌ Error al obtener usuarios: " + e.getMessage());
        }
        
        return usuarios;
    }
    
    /**
     * Busca usuario por username para autenticación.
     */
    public UsuarioSistema buscarPorUsername(String username) {
        String sql = "SELECT * FROM usuarios WHERE username = ? AND activo = true";
        
        try (PreparedStatement ps = conexionDB.getConexion().prepareStatement(sql)) {
            ps.setString(1, username);
            
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new UsuarioSistema(
                        rs.getString("username"),
                        rs.getString("password_hash"),
                        RolUsuario.valueOf(rs.getString("rol")),
                        null
                    );
                }
            }
        } catch (SQLException e) {
            System.err.println("❌ Error al buscar usuario: " + e.getMessage());
        }
        
        return null;
    }
    
    /**
     * Actualiza la contraseña de un usuario.
     */
    public boolean actualizarPassword(String username, String nuevaPassword) {
        String sql = "UPDATE usuarios SET password_hash = ? WHERE username = ?";
        
        try (PreparedStatement ps = conexionDB.getConexion().prepareStatement(sql)) {
            ps.setString(1, nuevaPassword);
            ps.setString(2, username);
            
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("❌ Error al actualizar contraseña: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Desactiva un usuario (eliminación lógica).
     */
    public boolean desactivar(String username) {
        String sql = "UPDATE usuarios SET activo = false WHERE username = ?";
        
        try (PreparedStatement ps = conexionDB.getConexion().prepareStatement(sql)) {
            ps.setString(1, username);
            
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("❌ Error al desactivar usuario: " + e.getMessage());
            return false;
        }
    }
}