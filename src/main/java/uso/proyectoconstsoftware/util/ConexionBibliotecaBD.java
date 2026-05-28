package uso.proyectoconstsoftware.util;

import java.sql.Connection;
import java.sql.SQLException;

/**
 * Punto de acceso a la base de datos de biblioteca.
 */
public final class ConexionBibliotecaBD {
    /**
     * Crea una instancia de ConexionBibliotecaBD con los datos proporcionados.
     */
    private ConexionBibliotecaBD() {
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
                "db.biblioteca.url",
                "DB_BIBLIOTECA_URL",
                "db.biblioteca.usuario",
                "DB_BIBLIOTECA_USUARIO",
                "db.biblioteca.password",
                "DB_BIBLIOTECA_PASSWORD",
                "jdbc:postgresql://localhost:5432/libros"
        );
    }
}
