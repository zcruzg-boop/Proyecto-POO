package Repository;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

import Enumeraciones.EstadoOrden;
import Modelo.Cliente;
import Modelo.Equipo;
import Modelo.OrdenReparacion;
import Modelo.Repuesto;
import Modelo.Tecnico;
import SQL.ConexionDB;



public class OrdenReparacionRepository {
    
    private ConexionDB conexionDB;
    private ClienteRepository clienteRepo;
    private EquipoRepository equipoRepo;
    private TecnicoRepository tecnicoRepo;
    private RepuestoRepository repuestoRepo;
    
    public OrdenReparacionRepository() {
        this.conexionDB = ConexionDB.getInstancia();
        this.clienteRepo = new ClienteRepository();
        this.equipoRepo = new EquipoRepository();
        this.tecnicoRepo = new TecnicoRepository();
        this.repuestoRepo = new RepuestoRepository();
    }
    
    /**
     * Guarda una nueva orden de reparación.
     */
    public int guardar(OrdenReparacion orden) {
        String sql = "INSERT INTO ordenes_reparacion (fecha_ingreso, problema_reportado, " +
                    "estado, diagnostico, tiempo_estimado, cliente_cedula, equipo_id) " +
                    "VALUES (?, ?, ?, ?, ?, ?, ?)";
        
        try (PreparedStatement ps = conexionDB.getConexion().prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setTimestamp(1, Timestamp.valueOf(orden.getFechaIngreso()));
            ps.setString(2, orden.getProblemaReportado());
            ps.setString(3, orden.getEstado().name());
            ps.setString(4, orden.getDiagnostico());
            ps.setDouble(5, orden.getTiempoEstimado());
            ps.setString(6, orden.getCliente().getCedula());
            ps.setString(7, orden.getEquipo().getId());
            
            ps.executeUpdate();
            
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    int id = rs.getInt(1);
                    System.out.println("✅ Orden #" + id + " guardada en MySQL.");
                    return id;
                }
            }
        } catch (SQLException e) {
            System.err.println("❌ Error al guardar orden: " + e.getMessage());
        }
        
        return -1;
    }
    
    /**
     * Obtiene todas las órdenes.
     */
    public List<OrdenReparacion> obtenerTodos() {
        List<OrdenReparacion> ordenes = new ArrayList<>();
        String sql = "SELECT * FROM ordenes_reparacion ORDER BY fecha_ingreso DESC";
        
        try (Statement stmt = conexionDB.getConexion().createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                ordenes.add(construirOrden(rs));
            }
        } catch (SQLException e) {
            System.err.println("❌ Error al obtener órdenes: " + e.getMessage());
        }
        
        return ordenes;
    }
    
    /**
     * Obtiene órdenes por estado.
     */
    public List<OrdenReparacion> obtenerPorEstado(EstadoOrden estado) {
        List<OrdenReparacion> ordenes = new ArrayList<>();
        String sql = "SELECT * FROM ordenes_reparacion WHERE estado = ?";
        
        try (PreparedStatement ps = conexionDB.getConexion().prepareStatement(sql)) {
            ps.setString(1, estado.name());
            
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ordenes.add(construirOrden(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("❌ Error al obtener órdenes por estado: " + e.getMessage());
        }
        
        return ordenes;
    }
    
    /**
     * Obtiene órdenes por cliente.
     */
    public List<OrdenReparacion> obtenerPorCliente(String cedulaCliente) {
        List<OrdenReparacion> ordenes = new ArrayList<>();
        String sql = "SELECT * FROM ordenes_reparacion WHERE cliente_cedula = ?";
        
        try (PreparedStatement ps = conexionDB.getConexion().prepareStatement(sql)) {
            ps.setString(1, cedulaCliente);
            
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ordenes.add(construirOrden(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("❌ Error al obtener órdenes del cliente: " + e.getMessage());
        }
        
        return ordenes;
    }
    
    /**
     * Obtiene órdenes asignadas a un técnico.
     */
    public List<OrdenReparacion> obtenerPorTecnico(String cedulaTecnico) {
        List<OrdenReparacion> ordenes = new ArrayList<>();
        String sql = "SELECT o.* FROM ordenes_reparacion o " +
                    "INNER JOIN orden_tecnicos ot ON o.id = ot.orden_id " +
                    "WHERE ot.tecnico_cedula = ?";
        
        try (PreparedStatement ps = conexionDB.getConexion().prepareStatement(sql)) {
            ps.setString(1, cedulaTecnico);
            
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ordenes.add(construirOrden(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("❌ Error al obtener órdenes del técnico: " + e.getMessage());
        }
        
        return ordenes;
    }
    
    /**
     * Busca orden por ID.
     */
    public OrdenReparacion buscarPorId(int id) {
        String sql = "SELECT * FROM ordenes_reparacion WHERE id = ?";
        
        try (PreparedStatement ps = conexionDB.getConexion().prepareStatement(sql)) {
            ps.setInt(1, id);
            
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return construirOrden(rs);
                }
            }
        } catch (SQLException e) {
            System.err.println("❌ Error al buscar orden: " + e.getMessage());
        }
        
        return null;
    }
    
    /**
     * Actualiza el estado de una orden.
     */
    public boolean actualizarEstado(int id, EstadoOrden nuevoEstado) {
        String sql = "UPDATE ordenes_reparacion SET estado = ? WHERE id = ?";
        
        try (PreparedStatement ps = conexionDB.getConexion().prepareStatement(sql)) {
            ps.setString(1, nuevoEstado.name());
            ps.setInt(2, id);
            
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("❌ Error al actualizar estado: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Actualiza el diagnóstico de una orden.
     */
    public boolean actualizarDiagnostico(int id, String diagnostico, double tiempoEstimado) {
        String sql = "UPDATE ordenes_reparacion SET diagnostico = ?, tiempo_estimado = ?, " +
                    "estado = 'EN_DIAGNOSTICO' WHERE id = ? AND estado = 'RECIBIDO'";
        
        try (PreparedStatement ps = conexionDB.getConexion().prepareStatement(sql)) {
            ps.setString(1, diagnostico);
            ps.setDouble(2, tiempoEstimado);
            ps.setInt(3, id);
            
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("❌ Error al actualizar diagnóstico: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Asigna un técnico a una orden.
     */
    public boolean asignarTecnico(int ordenId, String cedulaTecnico) {
        String sql = "INSERT IGNORE INTO orden_tecnicos (orden_id, tecnico_cedula) VALUES (?, ?)";
        
        try (PreparedStatement ps = conexionDB.getConexion().prepareStatement(sql)) {
            ps.setInt(1, ordenId);
            ps.setString(2, cedulaTecnico);
            
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("❌ Error al asignar técnico: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Registra uso de repuesto en una orden.
     */
    public boolean registrarUsoRepuesto(int ordenId, String codigoRepuesto, int cantidad, double precioUnitario) {
        String sql = "INSERT INTO orden_repuestos (orden_id, repuesto_codigo, cantidad, precio_unitario) " +
                    "VALUES (?, ?, ?, ?)";
        
        try (PreparedStatement ps = conexionDB.getConexion().prepareStatement(sql)) {
            ps.setInt(1, ordenId);
            ps.setString(2, codigoRepuesto);
            ps.setInt(3, cantidad);
            ps.setDouble(4, precioUnitario);
            
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("❌ Error al registrar uso de repuesto: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Registra una actividad en la bitácora.
     */
    public boolean registrarActividadBitacora(int ordenId, String descripcion, 
                                              double tiempoInvertido, String cedulaTecnico) {
        String sql = "INSERT INTO bitacora (orden_id, descripcion, tiempo_invertido, tecnico_cedula) " +
                    "VALUES (?, ?, ?, ?)";
        
        try (PreparedStatement ps = conexionDB.getConexion().prepareStatement(sql)) {
            ps.setInt(1, ordenId);
            ps.setString(2, descripcion);
            ps.setDouble(3, tiempoInvertido);
            ps.setString(4, cedulaTecnico);
            
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("❌ Error al registrar bitácora: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Construye un objeto OrdenReparacion desde ResultSet.
     */
    private OrdenReparacion construirOrden(ResultSet rs) throws SQLException {
        Cliente cliente = clienteRepo.buscarPorCedula(rs.getString("cliente_cedula"));
        Equipo equipo = equipoRepo.buscarPorSerie(
            equipoRepo.obtenerTodos().stream()
                .filter(e -> {
                    try {
                        return e.getId().equals(rs.getString("equipo_id"));
                    } catch (SQLException e1) {
                        // TODO Auto-generated catch block
                        e1.printStackTrace();
                    }
                    return false;
                })
                .findFirst().map(Equipo::getNumeroSerie).orElse("")
        );
        
        OrdenReparacion orden = new OrdenReparacion(
            rs.getInt("id"),
            rs.getTimestamp("fecha_ingreso").toLocalDateTime(),
            rs.getString("problema_reportado"),
            cliente,
            equipo
        );
        
        // Establecer diagnóstico
        String diagnostico = rs.getString("diagnostico");
        if (diagnostico != null) {
            orden.setDiagnostico(diagnostico, rs.getDouble("tiempo_estimado"));
        }
        
        // Actualizar estado
        orden.actualizarEstado(EstadoOrden.valueOf(rs.getString("estado")), "Cargado de BD");
        
        // Cargar técnicos asignados
        cargarTecnicosAsignados(orden);
        
        // Cargar repuestos utilizados
        cargarRepuestosUtilizados(orden);
        
        // Cargar bitácora
        cargarBitacora(orden);
        
        return orden;
    }
    
    private void cargarTecnicosAsignados(OrdenReparacion orden) {
        String sql = "SELECT tecnico_cedula FROM orden_tecnicos WHERE orden_id = ?";
        
        try (PreparedStatement ps = conexionDB.getConexion().prepareStatement(sql)) {
            ps.setInt(1, orden.getId());
            
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Tecnico tecnico = tecnicoRepo.buscarPorCedula(rs.getString("tecnico_cedula"));
                    if (tecnico != null) {
                        orden.asignarTecnico(tecnico);
                    }
                }
            }
        } catch (SQLException e) {
            System.err.println("❌ Error al cargar técnicos: " + e.getMessage());
        }
    }
    
    private void cargarRepuestosUtilizados(OrdenReparacion orden) {
        String sql = "SELECT * FROM orden_repuestos WHERE orden_id = ?";
        
        try (PreparedStatement ps = conexionDB.getConexion().prepareStatement(sql)) {
            ps.setInt(1, orden.getId());
            
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Repuesto repuesto = repuestoRepo.buscarPorCodigo(rs.getString("repuesto_codigo"));
                    if (repuesto != null) {
                        orden.usarRepuesto(repuesto, rs.getInt("cantidad"));
                    }
                }
            }
        } catch (SQLException e) {
            System.err.println("❌ Error al cargar repuestos: " + e.getMessage());
        }
    }
    
    private void cargarBitacora(OrdenReparacion orden) {
        String sql = "SELECT * FROM bitacora WHERE orden_id = ? ORDER BY fecha_hora";
        
        try (PreparedStatement ps = conexionDB.getConexion().prepareStatement(sql)) {
            ps.setInt(1, orden.getId());
            
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Tecnico tecnico = null;
                    String cedulaTecnico = rs.getString("tecnico_cedula");
                    if (cedulaTecnico != null) {
                        tecnico = tecnicoRepo.buscarPorCedula(cedulaTecnico);
                    }
                    
                    orden.registrarActividad(
                        rs.getString("descripcion"),
                        rs.getDouble("tiempo_invertido")
                    );
                }
            }
        } catch (SQLException e) {
            System.err.println("❌ Error al cargar bitácora: " + e.getMessage());
        }
    }
}