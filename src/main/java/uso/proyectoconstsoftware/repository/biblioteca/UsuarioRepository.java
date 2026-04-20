package uso.proyectoconstsoftware.repository.biblioteca;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import uso.proyectoconstsoftware.model.biblioteca.UsuarioBiblioteca;
import uso.proyectoconstsoftware.util.ConexionBibliotecaBD;

/**
 * Persistencia de usuarios ya registrados en biblioteca.
 */
public class UsuarioRepository {

    public UsuarioBiblioteca guardar(UsuarioBiblioteca usuario) {
        String sql = """
                INSERT INTO usuarios_biblioteca (estudiante_id_universidad, matricula, activo, fecha_registro)
                VALUES (?, ?, ?, ?)
                """;

        try (Connection conexion = ConexionBibliotecaBD.obtenerConexion()) {
            asegurarTablaUsuarios(conexion);

            try (PreparedStatement ps = conexion.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

                ps.setInt(1, usuario.getIdEstudianteUniversidad());
                ps.setString(2, usuario.getMatricula());
                ps.setBoolean(3, usuario.isActivo());
                ps.setDate(4, Date.valueOf(usuario.getFechaRegistro()));

                int filas = ps.executeUpdate();
                if (filas == 0) {
                    throw new IllegalStateException("No se inserto el usuario de biblioteca.");
                }

                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) {
                        return new UsuarioBiblioteca(
                                rs.getInt(1),
                                usuario.getIdEstudianteUniversidad(),
                                usuario.getMatricula(),
                                usuario.isActivo(),
                                usuario.getFechaRegistro()
                        );
                    }
                }

                throw new IllegalStateException("La base de biblioteca no regreso el id del usuario.");
            }
        } catch (SQLException e) {
            throw new IllegalStateException("No fue posible guardar el usuario de biblioteca.", e);
        }
    }

    public Optional<UsuarioBiblioteca> buscarPorId(int id) {
        String sql = """
                SELECT id, estudiante_id_universidad, matricula, activo, fecha_registro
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

    public Optional<UsuarioBiblioteca> buscarPorMatricula(String matricula) {
        String sql = """
                SELECT id, estudiante_id_universidad, matricula, activo, fecha_registro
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

    public List<UsuarioBiblioteca> listarTodos() {
        String sql = """
                SELECT id, estudiante_id_universidad, matricula, activo, fecha_registro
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

    private void asegurarTablaUsuarios(Connection conexion) throws SQLException {
        try (Statement statement = conexion.createStatement()) {
            statement.execute("""
                    CREATE TABLE IF NOT EXISTS usuarios_biblioteca (
                        id SERIAL PRIMARY KEY,
                        estudiante_id_universidad INTEGER NOT NULL,
                        matricula VARCHAR(20) NOT NULL UNIQUE,
                        activo BOOLEAN NOT NULL DEFAULT TRUE,
                        fecha_registro DATE NOT NULL DEFAULT CURRENT_DATE
                    )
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

    private UsuarioBiblioteca mapear(ResultSet rs) throws SQLException {
        return new UsuarioBiblioteca(
                rs.getInt("id"),
                rs.getInt("estudiante_id_universidad"),
                rs.getString("matricula"),
                rs.getBoolean("activo"),
                rs.getDate("fecha_registro").toLocalDate()
        );
    }
}
