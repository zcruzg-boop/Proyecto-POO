package Repository;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

import Modelo.Cliente;
import Modelo.Factura;
import Modelo.OrdenReparacion;
import SQL.ConexionDB;

public class FacturaRepository {
    
    private ConexionDB conexionDB;
    private ClienteRepository clienteRepo;
    private OrdenReparacionRepository ordenRepo;
    
    public FacturaRepository() {
        this.conexionDB = ConexionDB.getInstancia();
        this.clienteRepo = new ClienteRepository();
        this.ordenRepo = new OrdenReparacionRepository();
    }
    
    /**
     * Guarda una nueva factura.
     */
    public int guardar(Factura factura) {
        String sql = "INSERT INTO facturas (fecha, orden_id, cliente_cedula, subtotal, iva, total, " +
                    "forma_pago, valor_mano_obra, horas_mano_obra) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        
        try (PreparedStatement ps = conexionDB.getConexion().prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setTimestamp(1, Timestamp.valueOf(factura.getFecha()));
            ps.setInt(2, factura.getOrdenReparacion().getId());
            ps.setString(3, factura.getCliente().getCedula());
            ps.setDouble(4, factura.calcularSubtotal());
            ps.setDouble(5, factura.calcularIVA());
            ps.setDouble(6, factura.calcularTotal());
            ps.setString(7, factura.getFormaPago().name());
            ps.setDouble(8, factura.getValorManoObra());
            ps.setDouble(9, factura.getHorasManoObra());
            
            ps.executeUpdate();
            
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    System.out.println("✅ Factura #" + rs.getInt(1) + " guardada en MySQL.");
                    return rs.getInt(1);
                }
            }
        } catch (SQLException e) {
            System.err.println("❌ Error al guardar factura: " + e.getMessage());
        }
        
        return -1;
    }
    
    /**
     * Obtiene todas las facturas.
     */
    public List<Factura> obtenerTodos() {
        List<Factura> facturas = new ArrayList<>();
        String sql = "SELECT * FROM facturas ORDER BY fecha DESC";
        
        try (Statement stmt = conexionDB.getConexion().createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                facturas.add(construirFactura(rs));
            }
        } catch (SQLException e) {
            System.err.println("❌ Error al obtener facturas: " + e.getMessage());
        }
        
        return facturas;
    }
    
    /**
     * Busca factura por ID.
     */
    public Factura buscarPorId(int id) {
        String sql = "SELECT * FROM facturas WHERE id = ?";
        
        try (PreparedStatement ps = conexionDB.getConexion().prepareStatement(sql)) {
            ps.setInt(1, id);
            
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return construirFactura(rs);
                }
            }
        } catch (SQLException e) {
            System.err.println("❌ Error al buscar factura: " + e.getMessage());
        }
        
        return null;
    }
    
    /**
     * Obtiene facturas por cliente.
     */
    public List<Factura> obtenerPorCliente(String cedulaCliente) {
        List<Factura> facturas = new ArrayList<>();
        String sql = "SELECT * FROM facturas WHERE cliente_cedula = ?";
        
        try (PreparedStatement ps = conexionDB.getConexion().prepareStatement(sql)) {
            ps.setString(1, cedulaCliente);
            
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    facturas.add(construirFactura(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("❌ Error al obtener facturas del cliente: " + e.getMessage());
        }
        
        return facturas;
    }
    
    private Factura construirFactura(ResultSet rs) throws SQLException {
        Cliente cliente = clienteRepo.buscarPorCedula(rs.getString("cliente_cedula"));
        OrdenReparacion orden = ordenRepo.buscarPorId(rs.getInt("orden_id"));
        
        Factura factura = new Factura(
            rs.getInt("id"),
            rs.getTimestamp("fecha").toLocalDateTime(),
            cliente,
            orden.getEquipo(),
            orden,
            rs.getDouble("valor_mano_obra"),
            rs.getDouble("horas_mano_obra"),
            Enumeraciones.FormaPago.valueOf(rs.getString("forma_pago"))
        );
        
        // Agregar repuestos utilizados
        for (OrdenReparacion.RepuestoUtilizado ru : orden.getRepuestosUtilizados()) {
            factura.agregarRepuesto(ru.getRepuesto(), ru.getCantidad(), ru.getPrecioUnitario());
        }
        
        return factura;
    }
}