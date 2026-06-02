package Repository;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

import Enumeraciones.CategoriaRepuesto;
import Modelo.Repuesto;
import SQL.ConexionDB;



public class RepuestoRepository {
    
    private ConexionDB conexionDB;
    
    public RepuestoRepository() {
        this.conexionDB = ConexionDB.getInstancia();
    }
    
    /**
     * Guarda un nuevo repuesto.
     */
    public boolean guardar(Repuesto repuesto) {
        String sql = "INSERT INTO repuestos (codigo, nombre, descripcion, categoria, " +
                    "marca, proveedor, precio_compra, precio_venta, stock_actual, " +
                    "stock_minimo, ubicacion_bodega) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        
        try (PreparedStatement ps = conexionDB.getConexion().prepareStatement(sql)) {
            ps.setString(1, repuesto.getCodigo());
            ps.setString(2, repuesto.getNombre());
            ps.setString(3, repuesto.getDescripcion());
            ps.setString(4, repuesto.getCategoria().name());
            ps.setString(5, repuesto.getMarca());
            ps.setString(6, repuesto.getProveedor());
            ps.setDouble(7, repuesto.getPrecioCompra());
            ps.setDouble(8, repuesto.getPrecioVenta());
            ps.setInt(9, repuesto.getStockActual());
            ps.setInt(10, repuesto.getStockMinimo());
            ps.setString(11, repuesto.getUbicacionBodega());
            
            ps.executeUpdate();
            System.out.println("✅ Repuesto guardado en MySQL: " + repuesto.getNombre());
            return true;
        } catch (SQLException e) {
            System.err.println("❌ Error al guardar repuesto: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Obtiene todos los repuestos.
     */
    public List<Repuesto> obtenerTodos() {
        List<Repuesto> repuestos = new ArrayList<>();
        String sql = "SELECT * FROM repuestos";
        
        try (Statement stmt = conexionDB.getConexion().createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                Repuesto repuesto = new Repuesto(
                    rs.getString("codigo"),
                    rs.getString("nombre"),
                    rs.getString("descripcion"),
                    CategoriaRepuesto.valueOf(rs.getString("categoria")),
                    rs.getString("marca"),
                    rs.getString("proveedor"),
                    rs.getDouble("precio_compra"),
                    rs.getDouble("precio_venta"),
                    rs.getInt("stock_actual"),
                    rs.getInt("stock_minimo"),
                    rs.getString("ubicacion_bodega")
                );
                repuestos.add(repuesto);
            }
        } catch (SQLException e) {
            System.err.println("❌ Error al obtener repuestos: " + e.getMessage());
        }
        
        return repuestos;
    }
    
    /**
     * Obtiene repuestos con stock bajo.
     */
    public List<Repuesto> obtenerStockBajo() {
        List<Repuesto> repuestos = new ArrayList<>();
        String sql = "SELECT * FROM repuestos WHERE stock_actual <= stock_minimo";
        
        try (Statement stmt = conexionDB.getConexion().createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                Repuesto repuesto = new Repuesto(
                    rs.getString("codigo"),
                    rs.getString("nombre"),
                    rs.getString("descripcion"),
                    CategoriaRepuesto.valueOf(rs.getString("categoria")),
                    rs.getString("marca"),
                    rs.getString("proveedor"),
                    rs.getDouble("precio_compra"),
                    rs.getDouble("precio_venta"),
                    rs.getInt("stock_actual"),
                    rs.getInt("stock_minimo"),
                    rs.getString("ubicacion_bodega")
                );
                repuestos.add(repuesto);
            }
        } catch (SQLException e) {
            System.err.println("❌ Error al obtener stock bajo: " + e.getMessage());
        }
        
        return repuestos;
    }
    
    /**
     * Busca repuesto por código.
     */
    public Repuesto buscarPorCodigo(String codigo) {
        String sql = "SELECT * FROM repuestos WHERE codigo = ?";
        
        try (PreparedStatement ps = conexionDB.getConexion().prepareStatement(sql)) {
            ps.setString(1, codigo);
            
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Repuesto(
                        rs.getString("codigo"),
                        rs.getString("nombre"),
                        rs.getString("descripcion"),
                        CategoriaRepuesto.valueOf(rs.getString("categoria")),
                        rs.getString("marca"),
                        rs.getString("proveedor"),
                        rs.getDouble("precio_compra"),
                        rs.getDouble("precio_venta"),
                        rs.getInt("stock_actual"),
                        rs.getInt("stock_minimo"),
                        rs.getString("ubicacion_bodega")
                    );
                }
            }
        } catch (SQLException e) {
            System.err.println("❌ Error al buscar repuesto: " + e.getMessage());
        }
        
        return null;
    }
    
    /**
     * Actualiza el stock de un repuesto.
     */
    public boolean actualizarStock(String codigo, int nuevaCantidad) {
        String sql = "UPDATE repuestos SET stock_actual = ? WHERE codigo = ?";
        
        try (PreparedStatement ps = conexionDB.getConexion().prepareStatement(sql)) {
            ps.setInt(1, nuevaCantidad);
            ps.setString(2, codigo);
            
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("❌ Error al actualizar stock: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Incrementa el stock de un repuesto.
     */
    public boolean incrementarStock(String codigo, int cantidad) {
        String sql = "UPDATE repuestos SET stock_actual = stock_actual + ? WHERE codigo = ?";
        
        try (PreparedStatement ps = conexionDB.getConexion().prepareStatement(sql)) {
            ps.setInt(1, cantidad);
            ps.setString(2, codigo);
            
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("❌ Error al incrementar stock: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Decrementa el stock de un repuesto.
     */
    public boolean decrementarStock(String codigo, int cantidad) {
        String sql = "UPDATE repuestos SET stock_actual = stock_actual - ? " +
                    "WHERE codigo = ? AND stock_actual >= ?";
        
        try (PreparedStatement ps = conexionDB.getConexion().prepareStatement(sql)) {
            ps.setInt(1, cantidad);
            ps.setString(2, codigo);
            ps.setInt(3, cantidad);
            
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("❌ Error al decrementar stock: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Actualiza un repuesto completo.
     */
    public boolean actualizar(Repuesto repuesto) {
        String sql = "UPDATE repuestos SET nombre = ?, descripcion = ?, categoria = ?, " +
                    "marca = ?, proveedor = ?, precio_compra = ?, precio_venta = ?, " +
                    "stock_minimo = ?, ubicacion_bodega = ? WHERE codigo = ?";
        
        try (PreparedStatement ps = conexionDB.getConexion().prepareStatement(sql)) {
            ps.setString(1, repuesto.getNombre());
            ps.setString(2, repuesto.getDescripcion());
            ps.setString(3, repuesto.getCategoria().name());
            ps.setString(4, repuesto.getMarca());
            ps.setString(5, repuesto.getProveedor());
            ps.setDouble(6, repuesto.getPrecioCompra());
            ps.setDouble(7, repuesto.getPrecioVenta());
            ps.setInt(8, repuesto.getStockMinimo());
            ps.setString(9, repuesto.getUbicacionBodega());
            ps.setString(10, repuesto.getCodigo());
            
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("❌ Error al actualizar repuesto: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Elimina un repuesto.
     */
    public boolean eliminar(String codigo) {
        String sql = "DELETE FROM repuestos WHERE codigo = ?";
        
        try (PreparedStatement ps = conexionDB.getConexion().prepareStatement(sql)) {
            ps.setString(1, codigo);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("❌ Error al eliminar repuesto: " + e.getMessage());
            return false;
        }
    }
}