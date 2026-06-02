package SQL;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class Conexion {
    // Datos de acceso al MySQL interno del Codespace
    private static final String URL = "jdbc:mysql://127.0.0.1:3306/computech_reparaciones";
    private static final String USUARIO = "admin";
    private static final String CONTRASENA = "12345";

    public static Connection obtenerConexion() {
        Connection conexion = null;
        try {
            // Cargar el driver que subimos previamente (.jar)
            Class.forName("com.mysql.cj.jdbc.Driver");
            conexion = DriverManager.getConnection(URL, USUARIO, CONTRASENA);
            System.out.println("[OK] Conexión exitosa a computech_reparaciones");
        } catch (ClassNotFoundException e) {
            System.out.println("[ERROR] No se encontró el conector de MySQL: " + e.getMessage());
        } catch (SQLException e) {
            System.out.println("[ERROR] Error al conectar a la base de datos: " + e.getMessage());
        }
        return conexion;
    }
}
 
    

