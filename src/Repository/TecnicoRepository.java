package Repository;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

import Enumeraciones.EspecialidadTecnico;
import Modelo.Tecnico;
import SQL.ConexionDB;



public class TecnicoRepository {
    
    private ConexionDB conexionDB;
    
    public TecnicoRepository() {
        this.conexionDB = ConexionDB.getInstancia();
    }
    
    /**
     * Guarda un nuevo técnico en la base de datos.
     */
    public boolean guardar(Tecnico tecnico) {
        String sqlPersona = "INSERT INTO personas (cedula, nombre_completo, telefono, direccion, email, tipo_persona) " +
                           "VALUES (?, ?, ?, ?, ?, 'TECNICO')";
        String sqlTecnico = "INSERT INTO tecnicos (cedula, fecha_ingreso, horario_trabajo) VALUES (?, ?, ?)";
        String sqlEspecialidad = "INSERT INTO tecnico_especialidades (tecnico_cedula, especialidad_id) " +
                                "SELECT ?, id FROM especialidades WHERE nombre = ?";
        
        Connection conn = conexionDB.getConexion();
        
        try {
            conn.setAutoCommit(false);
            
            try (PreparedStatement psPersona = conn.prepareStatement(sqlPersona)) {
                psPersona.setString(1, tecnico.getCedula());
                psPersona.setString(2, tecnico.getNombreCompleto());
                psPersona.setString(3, tecnico.getTelefono());
                psPersona.setString(4, tecnico.getDireccion());
                psPersona.setString(5, tecnico.getEmail());
                psPersona.executeUpdate();
            }
            
            try (PreparedStatement psTecnico = conn.prepareStatement(sqlTecnico)) {
                psTecnico.setString(1, tecnico.getCedula());
                psTecnico.setDate(2, Date.valueOf(tecnico.getFechaIngreso().toLocalDate()));
                psTecnico.setString(3, tecnico.getHorarioTrabajo());
                psTecnico.executeUpdate();
            }
            
            // Insertar especialidades
            for (EspecialidadTecnico esp : tecnico.getEspecialidades()) {
                try (PreparedStatement psEsp = conn.prepareStatement(sqlEspecialidad)) {
                    psEsp.setString(1, tecnico.getCedula());
                    psEsp.setString(2, esp.name());
                    psEsp.executeUpdate();
                }
            }
            
            conn.commit();
            System.out.println("✅ Técnico guardado en MySQL: " + tecnico.getNombreCompleto());
            return true;
            
        } catch (SQLException e) {
            try { conn.rollback(); } catch (SQLException ex) {}
            System.err.println("❌ Error al guardar técnico: " + e.getMessage());
            return false;
        } finally {
            try { conn.setAutoCommit(true); } catch (SQLException e) {}
        }
    
    }
    
    /**
     * Obtiene todos los técnicos con sus especialidades.
     */
    public List<Tecnico> obtenerTodos() {
        List<Tecnico> tecnicos = new ArrayList<>();
        String sql = "SELECT p.*, t.fecha_ingreso, t.horario_trabajo FROM personas p " +
                    "INNER JOIN tecnicos t ON p.cedula = t.cedula " +
                    "WHERE p.tipo_persona = 'TECNICO'";
        
        try (Statement stmt = conexionDB.getConexion().createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                Tecnico tecnico = new Tecnico(
                    rs.getString("cedula"),
                    rs.getString("nombre_completo"),
                    rs.getString("telefono"),
                    rs.getString("direccion"),
                    rs.getString("email"),
                    rs.getTimestamp("fecha_registro").toLocalDateTime(),
                    rs.getDate("fecha_ingreso").toLocalDate().atStartOfDay(),
                    rs.getString("horario_trabajo")
                );
                
                // Cargar especialidades
                cargarEspecialidades(tecnico);
                
                tecnicos.add(tecnico);
            }
        } catch (SQLException e) {
            System.err.println("❌ Error al obtener técnicos: " + e.getMessage());
        }
        
        return tecnicos;
    }
    
    /**
     * Busca un técnico por cédula.
     */
    public Tecnico buscarPorCedula(String cedula) {
        String sql = "SELECT p.*, t.fecha_ingreso, t.horario_trabajo FROM personas p " +
                    "INNER JOIN tecnicos t ON p.cedula = t.cedula " +
                    "WHERE p.cedula = ?";
        
        try (PreparedStatement ps = conexionDB.getConexion().prepareStatement(sql)) {
            ps.setString(1, cedula);
            
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Tecnico tecnico = new Tecnico(
                        rs.getString("cedula"),
                        rs.getString("nombre_completo"),
                        rs.getString("telefono"),
                        rs.getString("direccion"),
                        rs.getString("email"),
                        rs.getTimestamp("fecha_registro").toLocalDateTime(),
                        rs.getDate("fecha_ingreso").toLocalDate().atStartOfDay(),
                        rs.getString("horario_trabajo")
                    );
                    
                    cargarEspecialidades(tecnico);
                    return tecnico;
                }
            }
        } catch (SQLException e) {
            System.err.println("❌ Error al buscar técnico: " + e.getMessage());
        }
        
        return null;
    }
    
    /**
     * Actualiza un técnico.
     */
    public boolean actualizar(Tecnico tecnico) {
        String sqlPersona = "UPDATE personas SET nombre_completo = ?, telefono = ?, " +
                           "direccion = ?, email = ? WHERE cedula = ?";
        String sqlTecnico = "UPDATE tecnicos SET horario_trabajo = ? WHERE cedula = ?";
        String sqlDeleteEsp = "DELETE FROM tecnico_especialidades WHERE tecnico_cedula = ?";
        String sqlInsertEsp = "INSERT INTO tecnico_especialidades (tecnico_cedula, especialidad_id) " +
                             "SELECT ?, id FROM especialidades WHERE nombre = ?";
        
        Connection conn = conexionDB.getConexion();
        
        try {
            conn.setAutoCommit(false);
            
            try (PreparedStatement ps = conn.prepareStatement(sqlPersona)) {
                ps.setString(1, tecnico.getNombreCompleto());
                ps.setString(2, tecnico.getTelefono());
                ps.setString(3, tecnico.getDireccion());
                ps.setString(4, tecnico.getEmail());
                ps.setString(5, tecnico.getCedula());
                ps.executeUpdate();
            }
            
            try (PreparedStatement ps = conn.prepareStatement(sqlTecnico)) {
                ps.setString(1, tecnico.getHorarioTrabajo());
                ps.setString(2, tecnico.getCedula());
                ps.executeUpdate();
            }
            
            // Actualizar especialidades
            try (PreparedStatement ps = conn.prepareStatement(sqlDeleteEsp)) {
                ps.setString(1, tecnico.getCedula());
                ps.executeUpdate();
            }
            
            for (EspecialidadTecnico esp : tecnico.getEspecialidades()) {
                try (PreparedStatement ps = conn.prepareStatement(sqlInsertEsp)) {
                    ps.setString(1, tecnico.getCedula());
                    ps.setString(2, esp.name());
                    ps.executeUpdate();
                }
            }
            
            conn.commit();
            return true;
            
        } catch (SQLException e) {
            try { conn.rollback(); } catch (SQLException ex) {}
            return false;
        } finally {
            try { conn.setAutoCommit(true); } catch (SQLException e) {}
        }
    }
    
    /**
     * Elimina un técnico.
     */
    public boolean eliminar(String cedula) {
        String sql = "DELETE FROM personas WHERE cedula = ?";
        
        try (PreparedStatement ps = conexionDB.getConexion().prepareStatement(sql)) {
            ps.setString(1, cedula);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("❌ Error al eliminar técnico: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Carga las especialidades de un técnico.
     */
    private void cargarEspecialidades(Tecnico tecnico) {
        String sql = "SELECT e.nombre FROM especialidades e " +
                    "INNER JOIN tecnico_especialidades te ON e.id = te.especialidad_id " +
                    "WHERE te.tecnico_cedula = ?";
        
        try (PreparedStatement ps = conexionDB.getConexion().prepareStatement(sql)) {
            ps.setString(1, tecnico.getCedula());
            
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    EspecialidadTecnico esp = EspecialidadTecnico.desdeDescripcion(rs.getString("nombre"));
                }
            }
        } catch (SQLException e) {
            System.err.println("❌ Error al cargar especialidades: " + e.getMessage());
        }
    }
}