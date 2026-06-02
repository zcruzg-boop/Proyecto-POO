package Repository;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

import Enumeraciones.TipoCliente;
import Modelo.Cliente;
import SQL.ConexionDB;

public class ClienteRepository {
    
    private ConexionDB conexionDB;
    
    public ClienteRepository() {
        this.conexionDB = ConexionDB.getInstancia();
    }
    
    /**
     * Guarda un nuevo cliente en la base de datos.
     */
    public boolean guardar(Cliente cliente) {
        String sqlPersona = "INSERT INTO personas (cedula, nombre_completo, telefono, direccion, email, tipo_persona) " +
                           "VALUES (?, ?, ?, ?, ?, 'CLIENTE')";
        String sqlCliente = "INSERT INTO clientes (cedula, tipo_cliente) VALUES (?, ?)";
        
        Connection conn = conexionDB.getConexion();
        
        try {
            conn.setAutoCommit(false);
            
            try (PreparedStatement psPersona = conn.prepareStatement(sqlPersona)) {
                psPersona.setString(1, cliente.getCedula());
                psPersona.setString(2, cliente.getNombreCompleto());
                psPersona.setString(3, cliente.getTelefono());
                psPersona.setString(4, cliente.getDireccion());
                psPersona.setString(5, cliente.getEmail());
                psPersona.executeUpdate();
            }
            
            try (PreparedStatement psCliente = conn.prepareStatement(sqlCliente)) {
                psCliente.setString(1, cliente.getCedula());
                psCliente.setString(2, cliente.getTipoCliente().name());
                psCliente.executeUpdate();
            }
            
            conn.commit();
            System.out.println("✅ Cliente guardado en MySQL: " + cliente.getNombreCompleto());
            return true;
            
        } catch (SQLException e) {
            try { conn.rollback(); } catch (SQLException ex) {}
            System.err.println("❌ Error al guardar cliente: " + e.getMessage());
            return false;
        } finally {
            try { conn.setAutoCommit(true); } catch (SQLException e) {}
        }
    }
    
    /**
     * Obtiene todos los clientes.
     */
    public List<Cliente> obtenerTodos() {
        List<Cliente> clientes = new ArrayList<>();
        String sql = "SELECT p.*, c.tipo_cliente FROM personas p " +
                    "INNER JOIN clientes c ON p.cedula = c.cedula " +
                    "WHERE p.tipo_persona = 'CLIENTE'";
        
        try (Statement stmt = conexionDB.getConexion().createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                Cliente cliente = new Cliente(
                    rs.getString("cedula"),
                    rs.getString("nombre_completo"),
                    rs.getString("telefono"),
                    rs.getString("direccion"),
                    rs.getString("email"),
                    TipoCliente.valueOf(rs.getString("tipo_cliente")),
                    rs.getTimestamp("fecha_registro").toLocalDateTime()
                );
                clientes.add(cliente);
            }
        } catch (SQLException e) {
            System.err.println("❌ Error al obtener clientes: " + e.getMessage());
        }
        
        return clientes;
    }
    
    /**
     * Busca un cliente por cédula.
     */
    public Cliente buscarPorCedula(String cedula) {
        String sql = "SELECT p.*, c.tipo_cliente FROM personas p " +
                    "INNER JOIN clientes c ON p.cedula = c.cedula " +
                    "WHERE p.cedula = ?";
        
        try (PreparedStatement ps = conexionDB.getConexion().prepareStatement(sql)) {
            ps.setString(1, cedula);
            
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Cliente(
                        rs.getString("cedula"),
                        rs.getString("nombre_completo"),
                        rs.getString("telefono"),
                        rs.getString("direccion"),
                        rs.getString("email"),
                        TipoCliente.valueOf(rs.getString("tipo_cliente")),
                        rs.getTimestamp("fecha_registro").toLocalDateTime()
                    );
                }
            }
        } catch (SQLException e) {
            System.err.println("❌ Error al buscar cliente: " + e.getMessage());
        }
        
        return null;
    }
    
    /**
     * Busca clientes por nombre (búsqueda parcial).
     */
    public List<Cliente> buscarPorNombre(String nombre) {
        List<Cliente> clientes = new ArrayList<>();
        String sql = "SELECT p.*, c.tipo_cliente FROM personas p " +
                    "INNER JOIN clientes c ON p.cedula = c.cedula " +
                    "WHERE p.nombre_completo LIKE ?";
        
        try (PreparedStatement ps = conexionDB.getConexion().prepareStatement(sql)) {
            ps.setString(1, "%" + nombre + "%");
            
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Cliente cliente = new Cliente(
                        rs.getString("cedula"),
                        rs.getString("nombre_completo"),
                        rs.getString("telefono"),
                        rs.getString("direccion"),
                        rs.getString("email"),
                        TipoCliente.valueOf(rs.getString("tipo_cliente")),
                        rs.getTimestamp("fecha_registro").toLocalDateTime()
                    );
                    clientes.add(cliente);
                }
            }
        } catch (SQLException e) {
            System.err.println("❌ Error al buscar clientes: " + e.getMessage());
        }
        
        return clientes;
    }
    
    /**
     * Actualiza un cliente existente.
     */
    public boolean actualizar(Cliente cliente) {
        String sql = "UPDATE personas SET nombre_completo = ?, telefono = ?, " +
                    "direccion = ?, email = ? WHERE cedula = ?";
        String sqlCliente = "UPDATE clientes SET tipo_cliente = ? WHERE cedula = ?";
        
        Connection conn = conexionDB.getConexion();
        
        try {
            conn.setAutoCommit(false);
            
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, cliente.getNombreCompleto());
                ps.setString(2, cliente.getTelefono());
                ps.setString(3, cliente.getDireccion());
                ps.setString(4, cliente.getEmail());
                ps.setString(5, cliente.getCedula());
                ps.executeUpdate();
            }
            
            try (PreparedStatement psCliente = conn.prepareStatement(sqlCliente)) {
                psCliente.setString(1, cliente.getTipoCliente().name());
                psCliente.setString(2, cliente.getCedula());
                psCliente.executeUpdate();
            }
            
            conn.commit();
            System.out.println("✅ Cliente actualizado en MySQL.");
            return true;
            
        } catch (SQLException e) {
            try { conn.rollback(); } catch (SQLException ex) {}
            System.err.println("❌ Error al actualizar cliente: " + e.getMessage());
            return false;
        } finally {
            try { conn.setAutoCommit(true); } catch (SQLException e) {}
        }
    }
    
    /**
     * Elimina un cliente por cédula.
     */
    public boolean eliminar(String cedula) {
        String sql = "DELETE FROM personas WHERE cedula = ?";
        
        try (PreparedStatement ps = conexionDB.getConexion().prepareStatement(sql)) {
            ps.setString(1, cedula);
            int filasAfectadas = ps.executeUpdate();
            
            if (filasAfectadas > 0) {
                System.out.println("✅ Cliente eliminado de MySQL.");
                return true;
            }
        } catch (SQLException e) {
            System.err.println("❌ Error al eliminar cliente: " + e.getMessage());
        }
        
        return false;
    }
    
    /**
     * Cuenta el total de clientes.
     */
    public int contarClientes() {
        String sql = "SELECT COUNT(*) FROM clientes";
        
        try (Statement stmt = conexionDB.getConexion().createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            System.err.println("❌ Error al contar clientes: " + e.getMessage());
        }
        
        return 0;
    }
}