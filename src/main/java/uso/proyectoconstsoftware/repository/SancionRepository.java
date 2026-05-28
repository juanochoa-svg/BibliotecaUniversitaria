package uso.proyectoconstsoftware.repository;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import uso.proyectoconstsoftware.model.estados.EstadoSancion;
import uso.proyectoconstsoftware.model.Prestamo;
import uso.proyectoconstsoftware.model.Sancion;
import uso.proyectoconstsoftware.util.ConexionBibliotecaBD;

/**
 * Persistencia de sanciones de biblioteca.
 */
public class SancionRepository {

    /**
     * Guarda el registro indicado en la base de datos.
     *
     * @param sancion sancion usada por la operacion.
     *
     * @return resultado de la operacion.
     */
    public Sancion guardar(Sancion sancion) {
        String sql = """
                INSERT INTO sanciones (id_prestamo, dias_de_sancion, fecha_inicio, fecha_fin, estado)
                VALUES (?, ?, ?, ?, ?)
                """;

        try (Connection conexion = ConexionBibliotecaBD.obtenerConexion()) {
            asegurarTablaSanciones(conexion);

            try (PreparedStatement ps = conexion.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                ps.setInt(1, sancion.getIdPrestamo());
                ps.setInt(2, sancion.getDias());
                ps.setDate(3, Date.valueOf(sancion.getFechaInicio()));
                ps.setDate(4, Date.valueOf(sancion.getFechaFin()));
                ps.setString(5, sancion.getEstado().name());

                if (ps.executeUpdate() == 0) {
                    throw new IllegalStateException("No se inserto la sancion.");
                }

                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) {
                        return new Sancion(
                                rs.getInt(1),
                                sancion.getIdUsuario(),
                                sancion.getIdPrestamo(),
                                sancion.getFechaInicio(),
                                sancion.getDias(),
                                sancion.getMotivo(),
                                sancion.getEstado()
                        );
                    }
                }
            }
        } catch (SQLException e) {
            throw new IllegalStateException("No fue posible guardar la sancion.", e);
        }

        throw new IllegalStateException("La base de biblioteca no regreso el id de la sancion.");
    }

    /**
     * Busca registros que coincidan con el criterio indicado.
     *
     * @param usuarioId valor de usuarioId usado por la operacion.
     *
     * @return lista de resultados encontrados; puede estar vacia.
     */
    public java.util.List<Sancion> buscarSancionesActivasPorUsuario(int usuarioId) {
        String sql = """
                SELECT s.id_sancion, p.usuario_id, s.id_prestamo, s.dias_de_sancion,
                       s.fecha_inicio, s.fecha_fin, s.estado
                FROM sanciones s
                INNER JOIN prestamos p ON p.id = s.id_prestamo
                WHERE p.usuario_id = ?
                  AND s.estado = 'ACTIVA'
                ORDER BY s.fecha_inicio DESC, s.id_sancion DESC
                """;

        java.util.List<Sancion> sanciones = new ArrayList<>();

        try (Connection conexion = ConexionBibliotecaBD.obtenerConexion()) {
            asegurarTablaSanciones(conexion);

            try (PreparedStatement ps = conexion.prepareStatement(sql)) {
                ps.setInt(1, usuarioId);

                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        sanciones.add(crearObjetoSancion(rs));
                    }
                }
            }
        } catch (SQLException e) {
            throw new IllegalStateException("No fue posible consultar las sanciones activas.", e);
        }

        return sanciones;
    }

    /**
     * Construye un objeto a partir de los datos recibidos.
     *
     * @param prestamo prestamo usado por la operacion.
     * @param dias valor de dias usado por la operacion.
     * @param fechaInicio fecha inicial de la sancion.
     *
     * @return resultado de la operacion.
     */
    public static Sancion crearPorRetraso(Prestamo prestamo, int dias, LocalDate fechaInicio) {
        return new Sancion(
                0,
                prestamo.getUsuarioId(),
                prestamo.getIdPrestamo(),
                fechaInicio,
                dias,
                "Retraso en la devolucion del libro",
                EstadoSancion.ACTIVA
        );
    }

    /**
     * Ejecuta la accion asociada a este metodo.
     *
     * @param conexion conexion JDBC activa.
     *
     * @throws SQLException si ocurre una condicion invalida durante la operacion.
     */
    private void asegurarTablaSanciones(Connection conexion) throws SQLException {
        try (Statement statement = conexion.createStatement()) {
            statement.execute("""
                    CREATE TABLE IF NOT EXISTS sanciones (
                        id_sancion SERIAL PRIMARY KEY,
                        id_prestamo INTEGER NOT NULL REFERENCES prestamos(id) ON DELETE CASCADE,
                        dias_de_sancion INTEGER NOT NULL CHECK (dias_de_sancion >= 0),
                        fecha_inicio DATE NOT NULL,
                        fecha_fin DATE NOT NULL,
                        estado VARCHAR(30) NOT NULL CHECK (estado IN ('ACTIVA', 'CUMPLIDA'))
                    )
                    """);
            statement.execute("""
                    CREATE INDEX IF NOT EXISTS idx_sanciones_id_prestamo
                    ON sanciones (id_prestamo)
                    """);
            statement.execute("""
                    CREATE INDEX IF NOT EXISTS idx_sanciones_estado
                    ON sanciones (estado)
                    """);
        }
    }

    /**
     * Construye un objeto a partir de los datos recibidos.
     *
     * @param rs resultado JDBC que contiene los datos a mapear.
     *
     * @return resultado de la operacion.
     *
     * @throws SQLException si ocurre una condicion invalida durante la operacion.
     */
    private Sancion crearObjetoSancion(ResultSet rs) throws SQLException {
        return new Sancion(
                rs.getInt("id_sancion"),
                rs.getInt("usuario_id"),
                rs.getInt("id_prestamo"),
                rs.getDate("fecha_inicio").toLocalDate(),
                rs.getInt("dias_de_sancion"),
                "Retraso en la devolucion del libro",
                EstadoSancion.valueOf(rs.getString("estado"))
        );
    }
}
