package uso.proyectoconstsoftware.repository.universidad;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import uso.proyectoconstsoftware.model.universidad.EstudianteUniversidad;
import uso.proyectoconstsoftware.model.estados.Planteles;
import uso.proyectoconstsoftware.util.ConexionUniversidadBD;

/**
 * Consulta estudiantes desde la base institucional.
 */
public class EstudianteRepository {

    public List<EstudianteUniversidad> listarTodos() {
        String sql = """
                SELECT id, matricula, nombre, apellido_paterno, apellido_materno, plantel, materias_inscritas, correo
                FROM estudiantes
                ORDER BY apellido_paterno, apellido_materno, nombre
                """;

        List<EstudianteUniversidad> estudiantes = new ArrayList<>();

        try (Connection conexion = ConexionUniversidadBD.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                estudiantes.add(crearObjetoEstudianteUniversidad(rs));
            }
        } catch (SQLException e) {
            throw new IllegalStateException("No fue posible listar estudiantes.", e);
        }

        return estudiantes;
    }

    public Optional<EstudianteUniversidad> buscarPorId(int idUniversidad) {
        String sql = """
                SELECT id, matricula, nombre, apellido_paterno, apellido_materno, plantel, materias_inscritas, correo
                FROM estudiantes
                WHERE id = ?
                """;

        try (Connection conexion = ConexionUniversidadBD.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setInt(1, idUniversidad);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(crearObjetoEstudianteUniversidad(rs));
                }
            }
        } catch (SQLException e) {
            throw new IllegalStateException("No fue posible consultar el estudiante por id.", e);
        }

        return Optional.empty();
    }

    public Optional<EstudianteUniversidad> buscarPorMatricula(String matricula) {
        String sql = """
                SELECT id, matricula, nombre, apellido_paterno, apellido_materno, plantel, materias_inscritas, correo
                FROM estudiantes
                WHERE matricula = ?
                """;

        try (Connection conexion = ConexionUniversidadBD.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setString(1, matricula);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(crearObjetoEstudianteUniversidad(rs));
                }
            }
        } catch (SQLException e) {
            throw new IllegalStateException("No fue posible consultar el estudiante por matricula.", e);
        }

        return Optional.empty();
    }

    public List<EstudianteUniversidad> buscarPorNombre(String texto) {
        String sql = """
                SELECT id, matricula, nombre, apellido_paterno, apellido_materno, plantel, materias_inscritas, correo
                FROM estudiantes
                WHERE nombre ILIKE ? OR apellido_paterno ILIKE ? OR apellido_materno ILIKE ?
                ORDER BY apellido_paterno, apellido_materno, nombre
                """;

        List<EstudianteUniversidad> estudiantes = new ArrayList<>();
        String patron = "%" + texto + "%";

        try (Connection conexion = ConexionUniversidadBD.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setString(1, patron);
            ps.setString(2, patron);
            ps.setString(3, patron);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    estudiantes.add(crearObjetoEstudianteUniversidad(rs));
                }
            }
        } catch (SQLException e) {
            throw new IllegalStateException("No fue posible buscar estudiantes por nombre.", e);
        }

        return estudiantes;
    }

    private EstudianteUniversidad crearObjetoEstudianteUniversidad(ResultSet rs) throws SQLException {
        return new EstudianteUniversidad(
                rs.getInt("id"),
                rs.getString("matricula"),
                rs.getString("nombre"),
                rs.getString("apellido_paterno"),
                rs.getString("apellido_materno"),
                Planteles.valueOf(rs.getString("plantel")),
                rs.getInt("materias_inscritas"),
                rs.getString("correo")
        );
    }
}
