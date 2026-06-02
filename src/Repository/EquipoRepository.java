package Repository;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

import Enumeraciones.TipoEquipo;
import Modelo.Cliente;
import Modelo.Equipo;
import SQL.ConexionDB;

public class EquipoRepository {
    
    private ConexionDB conexionDB;
    private ClienteRepository clienteRepo;
    
    public EquipoRepository() {
        this.conexionDB = ConexionDB.getInstancia();
        this.clienteRepo = new ClienteRepository();
    }
    
    /**
     * Guarda un nuevo equipo.
     */
    public boolean guardar(Equipo equipo) {
        String sql = "INSERT INTO equipos (id, tipo, marca, modelo, numero_serie, " +
                    "especificaciones, fecha_ingreso, cliente_cedula) " +
                    "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        
        try (PreparedStatement ps = conexionDB.getConexion().prepareStatement(sql)) {
            ps.setString(1, equipo.getId());
            ps.setString(2, equipo.getTipo().name());
            ps.setString(3, equipo.getMarca());
            ps.setString(4, equipo.getModelo());
            ps.setString(5, equipo.getNumeroSerie());
            ps.setString(6, equipo.getEspecificaciones());
            ps.setTimestamp(7, Timestamp.valueOf(equipo.getFechaIngreso()));
            ps.setString(8, equipo.getPropietario().getCedula());
            
            ps.executeUpdate();
            System.out.println("✅ Equipo guardado en MySQL: " + equipo.getMarca() + " " + equipo.getModelo());
            return true;
        } catch (SQLException e) {
            System.err.println("❌ Error al guardar equipo: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Obtiene todos los equipos.
     */
    public List<Equipo> obtenerTodos() {
        List<Equipo> equipos = new ArrayList<>();
        String sql = "SELECT * FROM equipos";
        
        try (Statement stmt = conexionDB.getConexion().createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                Cliente propietario = clienteRepo.buscarPorCedula(rs.getString("cliente_cedula"));
                
                Equipo equipo = new Equipo(
                    rs.getString("id"),
                    TipoEquipo.valueOf(rs.getString("tipo")),
                    rs.getString("marca"),
                    rs.getString("modelo"),
                    rs.getString("numero_serie"),
                    rs.getString("especificaciones"),
                    propietario,
                    rs.getTimestamp("fecha_ingreso").toLocalDateTime()
                );
                equipos.add(equipo);
            }
        } catch (SQLException e) {
            System.err.println("❌ Error al obtener equipos: " + e.getMessage());
        }
        
        return equipos;
    }
    
    /**
     * Obtiene equipos por cliente.
     */
    public List<Equipo> obtenerPorCliente(String cedulaCliente) {
        List<Equipo> equipos = new ArrayList<>();
        String sql = "SELECT * FROM equipos WHERE cliente_cedula = ?";
        
        try (PreparedStatement ps = conexionDB.getConexion().prepareStatement(sql)) {
            ps.setString(1, cedulaCliente);
            
            try (ResultSet rs = ps.executeQuery()) {
                Cliente propietario = clienteRepo.buscarPorCedula(cedulaCliente);
                
                while (rs.next()) {
                    Equipo equipo = new Equipo(
                        rs.getString("id"),
                        TipoEquipo.valueOf(rs.getString("tipo")),
                        rs.getString("marca"),
                        rs.getString("modelo"),
                        rs.getString("numero_serie"),
                        rs.getString("especificaciones"),
                        propietario,
                        rs.getTimestamp("fecha_ingreso").toLocalDateTime()
                    );
                    equipos.add(equipo);
                }
            }
        } catch (SQLException e) {
            System.err.println("❌ Error al obtener equipos del cliente: " + e.getMessage());
        }
        
        return equipos;
    }
    
    /**
     * Busca equipo por número de serie.
     */
    public Equipo buscarPorSerie(String numeroSerie) {
        String sql = "SELECT * FROM equipos WHERE numero_serie = ?";
        
        try (PreparedStatement ps = conexionDB.getConexion().prepareStatement(sql)) {
            ps.setString(1, numeroSerie);
            
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Cliente propietario = clienteRepo.buscarPorCedula(rs.getString("cliente_cedula"));
                    
                    return new Equipo(
                        rs.getString("id"),
                        TipoEquipo.valueOf(rs.getString("tipo")),
                        rs.getString("marca"),
                        rs.getString("modelo"),
                        rs.getString("numero_serie"),
                        rs.getString("especificaciones"),
                        propietario,
                        rs.getTimestamp("fecha_ingreso").toLocalDateTime()
                    );
                }
            }
        } catch (SQLException e) {
            System.err.println("❌ Error al buscar equipo: " + e.getMessage());
        }
        
        return null;
    }
    
    /**
     * Actualiza un equipo.
     */
    public boolean actualizar(Equipo equipo) {
        String sql = "UPDATE equipos SET tipo = ?, marca = ?, modelo = ?, " +
                    "especificaciones = ?, cliente_cedula = ? WHERE id = ?";
        
        try (PreparedStatement ps = conexionDB.getConexion().prepareStatement(sql)) {
            ps.setString(1, equipo.getTipo().name());
            ps.setString(2, equipo.getMarca());
            ps.setString(3, equipo.getModelo());
            ps.setString(4, equipo.getEspecificaciones());
            ps.setString(5, equipo.getPropietario().getCedula());
            ps.setString(6, equipo.getId());
            
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("❌ Error al actualizar equipo: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Elimina un equipo.
     */
    public boolean eliminar(String id) {
        String sql = "DELETE FROM equipos WHERE id = ?";
        
        try (PreparedStatement ps = conexionDB.getConexion().prepareStatement(sql)) {
            ps.setString(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("❌ Error al eliminar equipo: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Genera el siguiente ID de equipo.
     */
    public String generarSiguienteId() {
        String sql = "SELECT COUNT(*) FROM equipos";
        
        try (Statement stmt = conexionDB.getConexion().createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) {
                return "EQ" + String.format("%03d", rs.getInt(1) + 1);
            }
        } catch (SQLException e) {
            System.err.println("❌ Error al generar ID: " + e.getMessage());
        }
        
        return "EQ001";
    }
}