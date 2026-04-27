package uso.proyectoconstsoftware.util;

import java.sql.Connection;
import java.sql.SQLException;

/**
 * Punto de acceso a la base de datos institucional de universidad.
 */
public final class ConexionUniversidadBD {
    private ConexionUniversidadBD() {
    }

    public static Connection obtenerConexion() throws SQLException {
        return ConexionBD.obtenerConexion(
                "db.universidad.url",
                "DB_UNIVERSIDAD_URL",
                "db.universidad.usuario",
                "DB_UNIVERSIDAD_USUARIO",
                "db.universidad.password",
                "DB_UNIVERSIDAD_PASSWORD",
                "jdbc:postgresql://localhost:5432/universidad"
        );
    }
}
