package uso.proyectoconstsoftware.repository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import uso.proyectoconstsoftware.model.UsuarioBiblioteca;
import uso.proyectoconstsoftware.util.ConexionBibliotecaBD;

/**
 * Persistencia de usuarios ya registrados en biblioteca.
 */
public class UsuarioRepository {

    /**
     * Guarda el registro indicado en la base de datos.
     *
     * @param usuario usuario usado por la operacion.
     *
     * @return resultado de la operacion.
     */
    public UsuarioBiblioteca guardar(UsuarioBiblioteca usuario) {
        String sql = """
                INSERT INTO usuarios_biblioteca (estudiante_id_universidad, matricula)
                VALUES (?, ?)
                """;

        try (Connection conexion = ConexionBibliotecaBD.obtenerConexion()) {
            asegurarTablaUsuarios(conexion);

            try (PreparedStatement ps = conexion.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

                ps.setInt(1, usuario.getIdEstudianteUniversidad());
                ps.setString(2, usuario.getMatricula());

                int filas = ps.executeUpdate();
                if (filas == 0) {
                    throw new IllegalStateException("No se inserto el usuario de biblioteca.");
                }

                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) {
                        return new UsuarioBiblioteca(
                                rs.getInt(1),
                                usuario.getIdEstudianteUniversidad(),
                                usuario.getMatricula()
                        );
                    }
                }

                throw new IllegalStateException("La base de biblioteca no regreso el id del usuario.");
            }
        } catch (SQLException e) {
            throw new IllegalStateException("No fue posible guardar el usuario de biblioteca.", e);
        }
    }

    /**
     * Busca registros que coincidan con el criterio indicado.
     *
     * @param id identificador del registro.
     *
     * @return contenedor Optional con el registro encontrado, o vacio si no existe.
     */
    public Optional<UsuarioBiblioteca> buscarPorId(int id) {
        String sql = """
                SELECT id, estudiante_id_universidad, matricula, activo, fecha_registro,
                       prestamos_totales, prestamos_activos, prestamos_vencidos, sanciones_activas
                FROM usuarios_biblioteca
                WHERE id = ?
                """;

        try (Connection conexion = ConexionBibliotecaBD.obtenerConexion()) {
            asegurarTablaUsuarios(conexion);

            try (PreparedStatement ps = conexion.prepareStatement(sql)) {

                ps.setInt(1, id);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        return Optional.of(mapear(rs));
                    }
                }
            }
        } catch (SQLException e) {
            throw new IllegalStateException("No fue posible consultar el usuario por id.", e);
        }

        return Optional.empty();
    }

    /**
     * Busca registros que coincidan con el criterio indicado.
     *
     * @param matricula matricula del estudiante.
     *
     * @return contenedor Optional con el registro encontrado, o vacio si no existe.
     */
    public Optional<UsuarioBiblioteca> buscarPorMatricula(String matricula) {
        String sql = """
                SELECT id, estudiante_id_universidad, matricula, activo, fecha_registro,
                       prestamos_totales, prestamos_activos, prestamos_vencidos, sanciones_activas
                FROM usuarios_biblioteca
                WHERE matricula = ?
                """;

        try (Connection conexion = ConexionBibliotecaBD.obtenerConexion()) {
            asegurarTablaUsuarios(conexion);

            try (PreparedStatement ps = conexion.prepareStatement(sql)) {

                ps.setString(1, matricula);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        return Optional.of(mapear(rs));
                    }
                }
            }
        } catch (SQLException e) {
            throw new IllegalStateException("No fue posible consultar el usuario por matricula.", e);
        }

        return Optional.empty();
    }

    /**
     * Indica si se cumple la condicion evaluada por este metodo.
     *
     * @param matricula matricula del estudiante.
     *
     * @return true si la operacion se completo correctamente; false en caso contrario.
     */
    public boolean existePorMatricula(String matricula) {
        String sql = "SELECT 1 FROM usuarios_biblioteca WHERE matricula = ?";

        try (Connection conexion = ConexionBibliotecaBD.obtenerConexion()) {
            asegurarTablaUsuarios(conexion);

            try (PreparedStatement ps = conexion.prepareStatement(sql)) {
                ps.setString(1, matricula);
                try (ResultSet rs = ps.executeQuery()) {
                    return rs.next();
                }
            }
        } catch (SQLException e) {
            throw new IllegalStateException("No fue posible validar si el usuario ya existe.", e);
        }
    }

    /**
     * Lista los registros disponibles para la consulta solicitada.
     *
     * @return lista de resultados encontrados; puede estar vacia.
     */
    public List<UsuarioBiblioteca> listarTodos() {
        String sql = """
                SELECT id, estudiante_id_universidad, matricula, activo, fecha_registro,
                       prestamos_totales, prestamos_activos, prestamos_vencidos, sanciones_activas
                FROM usuarios_biblioteca
                ORDER BY fecha_registro DESC, id DESC
                """;

        List<UsuarioBiblioteca> usuarios = new ArrayList<>();

        try (Connection conexion = ConexionBibliotecaBD.obtenerConexion()) {
            asegurarTablaUsuarios(conexion);

            try (PreparedStatement ps = conexion.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    usuarios.add(mapear(rs));
                }
            }
        } catch (SQLException e) {
            throw new IllegalStateException("No fue posible listar los usuarios de biblioteca.", e);
        }

        return usuarios;
    }

    /**
     * Ejecuta la accion asociada a este metodo.
     *
     * @param conexion conexion JDBC activa.
     *
     * @throws SQLException si ocurre una condicion invalida durante la operacion.
     */
    private void asegurarTablaUsuarios(Connection conexion) throws SQLException {
        try (Statement statement = conexion.createStatement()) {
            statement.execute("""
                    CREATE TABLE IF NOT EXISTS usuarios_biblioteca (
                        id SERIAL PRIMARY KEY,
                        estudiante_id_universidad INTEGER NOT NULL,
                        matricula VARCHAR(20) NOT NULL UNIQUE,
                        activo BOOLEAN NOT NULL DEFAULT TRUE,
                        fecha_registro DATE NOT NULL DEFAULT CURRENT_DATE,
                        prestamos_totales INTEGER NOT NULL DEFAULT 0,
                        prestamos_activos INTEGER NOT NULL DEFAULT 0,
                        prestamos_vencidos INTEGER NOT NULL DEFAULT 0,
                        sanciones_activas INTEGER NOT NULL DEFAULT 0
                    )
                    """);
            statement.execute("""
                    ALTER TABLE usuarios_biblioteca
                        ADD COLUMN IF NOT EXISTS prestamos_totales INTEGER NOT NULL DEFAULT 0,
                        ADD COLUMN IF NOT EXISTS prestamos_activos INTEGER NOT NULL DEFAULT 0,
                        ADD COLUMN IF NOT EXISTS prestamos_vencidos INTEGER NOT NULL DEFAULT 0,
                        ADD COLUMN IF NOT EXISTS sanciones_activas INTEGER NOT NULL DEFAULT 0
                    """);
            statement.execute("""
                    CREATE INDEX IF NOT EXISTS idx_usuarios_biblioteca_matricula
                    ON usuarios_biblioteca (matricula)
                    """);
            statement.execute("""
                    CREATE INDEX IF NOT EXISTS idx_usuarios_biblioteca_estudiante
                    ON usuarios_biblioteca (estudiante_id_universidad)
                    """);
        }
    }

    /**
     * Ejecuta la accion asociada a este metodo.
     *
     * @param rs resultado JDBC que contiene los datos a mapear.
     *
     * @return resultado de la operacion.
     *
     * @throws SQLException si ocurre una condicion invalida durante la operacion.
     */
    private UsuarioBiblioteca mapear(ResultSet rs) throws SQLException {
        UsuarioBiblioteca usuario = new UsuarioBiblioteca(
                rs.getInt("id"),
                rs.getInt("estudiante_id_universidad"),
                rs.getString("matricula")
        );
        usuario.setContadores(
                rs.getInt("prestamos_totales"),
                rs.getInt("prestamos_activos"),
                rs.getInt("prestamos_vencidos"),
                rs.getInt("sanciones_activas")
        );
        return usuario;
    }
}
