package uso.proyectoconstsoftware.util;

import java.sql.Connection;
import java.sql.SQLException;

/**
 * Punto de acceso a la base de datos de biblioteca.
 */
public final class ConexionBibliotecaBD {
    private ConexionBibliotecaBD() {
    }

    public static Connection obtenerConexion() throws SQLException {
        return ConexionBD.obtenerConexion();
    }
}
