package uso.proyectoconstsoftware.util;

import java.sql.Connection;
import java.sql.SQLException;

/**
 * Punto de acceso a la base de datos institucional de universidad.
 */
public final class ConexionUniversidadBD {
    /**
     * Crea una instancia de ConexionUniversidadBD con los datos proporcionados.
     */
    private ConexionUniversidadBD() {
    }

    /**
     * Obtiene el dato solicitado.
     *
     * @return resultado de la operacion.
     *
     * @throws SQLException si ocurre una condicion invalida durante la operacion.
     */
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
