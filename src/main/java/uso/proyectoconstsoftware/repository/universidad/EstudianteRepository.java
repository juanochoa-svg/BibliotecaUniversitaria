package uso.proyectoconstsoftware.repository.universidad;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.StringJoiner;
import java.util.function.Function;
import java.util.stream.Collectors;
import uso.proyectoconstsoftware.model.universidad.EstudianteUniversidad;
import uso.proyectoconstsoftware.model.estados.Planteles;
import uso.proyectoconstsoftware.util.ConexionUniversidadBD;

/**
 * Consulta estudiantes desde la base institucional.
 */
public class EstudianteRepository {

    /**
     * Lista los registros disponibles para la consulta solicitada.
     *
     * @return lista de resultados encontrados; puede estar vacia.
     */
    public List<EstudianteUniversidad> listarTodos() {
        String sql = """
                SELECT id, matricula, nombre, apellido_paterno, apellido_materno, plantel, materias_inscritas, correo
                FROM estudiantes
                ORDER BY id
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

    /**
     * Busca registros que coincidan con el criterio indicado.
     *
     * @param idUniversidad valor de idUniversidad usado por la operacion.
     *
     * @return contenedor Optional con el registro encontrado, o vacio si no existe.
     */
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

    public Map<Integer, EstudianteUniversidad> buscarPorIds(Collection<Integer> idsUniversidad) {
        if (idsUniversidad == null || idsUniversidad.isEmpty()) {
            return Map.of();
        }

        List<Integer> ids = idsUniversidad.stream()
                .filter(id -> id != null && id > 0)
                .distinct()
                .toList();

        if (ids.isEmpty()) {
            return Map.of();
        }

        StringJoiner parametros = new StringJoiner(", ");
        ids.forEach(id -> parametros.add("?"));

        String sql = """
                SELECT id, matricula, nombre, apellido_paterno, apellido_materno, plantel, materias_inscritas, correo
                FROM estudiantes
                WHERE id IN (%s)
                """.formatted(parametros);

        List<EstudianteUniversidad> estudiantes = new ArrayList<>();

        try (Connection conexion = ConexionUniversidadBD.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            for (int indice = 0; indice < ids.size(); indice++) {
                ps.setInt(indice + 1, ids.get(indice));
            }

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    estudiantes.add(crearObjetoEstudianteUniversidad(rs));
                }
            }
        } catch (SQLException e) {
            throw new IllegalStateException("No fue posible consultar estudiantes por ids.", e);
        }

        return estudiantes.stream()
                .collect(Collectors.toMap(
                        EstudianteUniversidad::getIdEstudianteUniversidad,
                        Function.identity()
                ));
    }

    /**
     * Busca registros que coincidan con el criterio indicado.
     *
     * @param matricula matricula del estudiante.
     *
     * @return contenedor Optional con el registro encontrado, o vacio si no existe.
     */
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

    /**
     * Busca registros que coincidan con el criterio indicado.
     *
     * @param texto texto usado como criterio de busqueda.
     *
     * @return lista de resultados encontrados; puede estar vacia.
     */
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

    /**
     * Construye un objeto a partir de los datos recibidos.
     *
     * @param rs resultado JDBC que contiene los datos a mapear.
     *
     * @return resultado de la operacion.
     *
     * @throws SQLException si ocurre una condicion invalida durante la operacion.
     */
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
