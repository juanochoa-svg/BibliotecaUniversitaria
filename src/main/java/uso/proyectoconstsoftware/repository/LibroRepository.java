package uso.proyectoconstsoftware.repository;

import uso.proyectoconstsoftware.model.Libro;
import uso.proyectoconstsoftware.util.ConexionBibliotecaBD;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class LibroRepository {

    private static final String COLUMNA_EJEMPLARES_TOTALES = "ejemplares_totales";
    private static final String COLUMNA_PRESTADOS = "prestados";
    private static final String COLUMNA_DISPONIBLES = "disponibles";

    public boolean guardar(Libro libro) {
        try (Connection conexion = ConexionBibliotecaBD.obtenerConexion();
             PreparedStatement ps = prepararInsert(conexion, libro)) {

            int filasAfectadas = ps.executeUpdate();

            if (filasAfectadas > 0) {
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) {
                        libro.setId(rs.getInt(1));
                        EjemplarLibroRepository.generarEjemplaresParaLibro(conexion, libro.getId());
                    }
                }
                return true;
            }

            return false;

        } catch (SQLException e) {
            System.out.println("Error al guardar libro: " + e.getMessage());
            return false;
        }
    }

    private PreparedStatement prepararInsert(Connection conexion, Libro libro) throws SQLException {
        boolean tieneColumnasCatalogo = tieneColumnasCatalogo(conexion);
        String sql = tieneColumnasCatalogo
                ? "INSERT INTO libros (titulo, autor, anio, edicion, lugar, ejemplares_totales, prestados, disponibles) VALUES (?, ?, ?, ?, ?, ?, ?, ?)"
                : "INSERT INTO libros (titulo, autor, anio, edicion, lugar) VALUES (?, ?, ?, ?, ?)";

        PreparedStatement ps = conexion.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
        ps.setString(1, libro.getTitulo());
        ps.setString(2, libro.getAutor());
        ps.setString(3, libro.getAnio());
        ps.setString(4, libro.getEdicion());
        ps.setString(5, libro.getLugar());

        if (tieneColumnasCatalogo) {
            ps.setInt(6, libro.getEjemplaresTotales());
            ps.setInt(7, libro.getPrestados());
            ps.setInt(8, libro.getDisponibles());
        }

        return ps;
    }

    public Libro buscarPorId(int id) {
        try (Connection conexion = ConexionBibliotecaBD.obtenerConexion()) {
            EjemplarLibroRepository.asegurarEstructuraYDatos(conexion);

            try (PreparedStatement ps = conexion.prepareStatement(sqlSelectLibros(conexion) + " WHERE id = ?")) {
                ps.setInt(1, id);

                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        return mapearLibro(rs);
                    }
                }
            }

        } catch (SQLException e) {
            System.out.println("Error al buscar libro por ID: " + e.getMessage());
        }

        return null;
    }

    public List<Libro> buscarPorTitulo(String titulo) {
        List<Libro> libros = new ArrayList<>();

        try (Connection conexion = ConexionBibliotecaBD.obtenerConexion()) {
            EjemplarLibroRepository.asegurarEstructuraYDatos(conexion);

            try (PreparedStatement ps = conexion.prepareStatement(sqlSelectLibros(conexion) + " WHERE titulo LIKE ?")) {
                ps.setString(1, "%" + titulo + "%");

                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        libros.add(mapearLibro(rs));
                    }
                }
            }

        } catch (SQLException e) {
            System.out.println("Error al buscar libros por título: " + e.getMessage());
        }

        return libros;
    }

    public List<Libro> buscarPorAutor(String autor) {
        List<Libro> libros = new ArrayList<>();

        try (Connection conexion = ConexionBibliotecaBD.obtenerConexion()) {
            EjemplarLibroRepository.asegurarEstructuraYDatos(conexion);

            try (PreparedStatement ps = conexion.prepareStatement(sqlSelectLibros(conexion) + " WHERE autor LIKE ?")) {
                ps.setString(1, "%" + autor + "%");

                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        libros.add(mapearLibro(rs));
                    }
                }
            }

        } catch (SQLException e) {
            System.out.println("Error al buscar libros por autor: " + e.getMessage());
        }

        return libros;
    }

    public List<Libro> listarTodos() {
        List<Libro> libros = new ArrayList<>();

        try (Connection conexion = ConexionBibliotecaBD.obtenerConexion()) {
            EjemplarLibroRepository.asegurarEstructuraYDatos(conexion);

            try (PreparedStatement ps = conexion.prepareStatement(sqlSelectLibros(conexion));
                 ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    libros.add(mapearLibro(rs));
                }
            }

        } catch (SQLException e) {
            System.out.println("Error al listar libros: " + e.getMessage());
        }

        return libros;
    }

    public boolean actualizar(Libro libro) {
        try (Connection conexion = ConexionBibliotecaBD.obtenerConexion();
             PreparedStatement ps = prepararUpdate(conexion, libro)) {

            int filasAfectadas = ps.executeUpdate();
            return filasAfectadas > 0;

        } catch (SQLException e) {
            System.out.println("Error al actualizar libro: " + e.getMessage());
            return false;
        }
    }

    private PreparedStatement prepararUpdate(Connection conexion, Libro libro) throws SQLException {
        boolean tieneColumnasCatalogo = tieneColumnasCatalogo(conexion);
        String sql = tieneColumnasCatalogo
                ? "UPDATE libros SET titulo = ?, autor = ?, anio = ?, edicion = ?, lugar = ?, ejemplares_totales = ?, prestados = ?, disponibles = ? WHERE id = ?"
                : "UPDATE libros SET titulo = ?, autor = ?, anio = ?, edicion = ?, lugar = ? WHERE id = ?";

        PreparedStatement ps = conexion.prepareStatement(sql);
        ps.setString(1, libro.getTitulo());
        ps.setString(2, libro.getAutor());
        ps.setString(3, libro.getAnio());
        ps.setString(4, libro.getEdicion());
        ps.setString(5, libro.getLugar());

        if (tieneColumnasCatalogo) {
            ps.setInt(6, libro.getEjemplaresTotales());
            ps.setInt(7, libro.getPrestados());
            ps.setInt(8, libro.getDisponibles());
            ps.setInt(9, libro.getId());
        } else {
            ps.setInt(6, libro.getId());
        }

        return ps;
    }

    public boolean eliminar(int id) {
        String sql = "DELETE FROM libros WHERE id = ?";

        try (Connection conexion = ConexionBibliotecaBD.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setInt(1, id);

            int filasAfectadas = ps.executeUpdate();
            return filasAfectadas > 0;

        } catch (SQLException e) {
            System.out.println("Error al eliminar libro: " + e.getMessage());
            return false;
        }
    }

    private String sqlSelectLibros(Connection conexion) throws SQLException {
        if (EjemplarLibroRepository.existeTabla(conexion)) {
            return """
                    SELECT *
                    FROM (
                        SELECT
                            l.id,
                            l.titulo,
                            l.autor,
                            l.anio,
                            l.edicion,
                            l.lugar,
                            COALESCE(COUNT(e.id), 0)::int AS ejemplares_totales,
                            COALESCE(COUNT(e.id) FILTER (WHERE e.estado = 'PRESTADO'), 0)::int AS prestados,
                            COALESCE(COUNT(e.id) FILTER (WHERE e.tipo = 'PRESTAMO' AND e.estado = 'DISPONIBLE'), 0)::int AS disponibles
                        FROM libros l
                        LEFT JOIN ejemplares_libro e ON e.libro_id = l.id
                        GROUP BY l.id, l.titulo, l.autor, l.anio, l.edicion, l.lugar
                    ) catalogo
                    """;
        }

        if (tieneColumnasCatalogo(conexion)) {
            return """
                    SELECT *
                    FROM (
                        SELECT id, titulo, autor, anio, edicion, lugar, ejemplares_totales, prestados, disponibles
                        FROM libros
                    ) catalogo
                    """;
        }

        return """
                SELECT *
                FROM (
                    SELECT id, titulo, autor, anio, edicion, lugar, 1 AS ejemplares_totales, 0 AS prestados, 1 AS disponibles
                    FROM libros
                ) catalogo
                """;
    }

    private Libro mapearLibro(ResultSet rs) throws SQLException {
        return new Libro(
                rs.getInt("id"),
                rs.getString("titulo"),
                rs.getString("autor"),
                rs.getString("anio"),
                rs.getString("edicion"),
                rs.getString("lugar"),
                rs.getInt(COLUMNA_EJEMPLARES_TOTALES),
                rs.getInt(COLUMNA_PRESTADOS),
                rs.getInt(COLUMNA_DISPONIBLES)
        );
    }

    private boolean tieneColumnasCatalogo(Connection conexion) throws SQLException {
        return existeColumna(conexion, COLUMNA_EJEMPLARES_TOTALES)
                && existeColumna(conexion, COLUMNA_PRESTADOS)
                && existeColumna(conexion, COLUMNA_DISPONIBLES);
    }

    private boolean existeColumna(Connection conexion, String columna) throws SQLException {
        try (ResultSet columnas = conexion.getMetaData().getColumns(null, null, "libros", columna)) {
            if (columnas.next()) {
                return true;
            }
        }

        try (ResultSet columnas = conexion.getMetaData().getColumns(null, null, "LIBROS", columna.toUpperCase())) {
            return columnas.next();
        }
    }
}
