package uso.proyectoconstsoftware.repository;

import uso.proyectoconstsoftware.model.Libro;
import uso.proyectoconstsoftware.util.ConexionBD;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;


public class LibroRepository {

    public boolean guardar(Libro libro) {
        String sql = "INSERT INTO libros (titulo, autor, anio, edicion, lugar) VALUES (?, ?, ?, ?, ?)";

        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, libro.getTitulo());
            ps.setString(2, libro.getAutor());
            ps.setString(3, libro.getAnio());
            ps.setString(4, libro.getEdicion());
            ps.setString(5, libro.getLugar());

            int filasAfectadas = ps.executeUpdate();

            if (filasAfectadas > 0) {
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) {
                        libro.setId(rs.getInt(1));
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

    public Libro buscarPorId(int id) {
        String sql = "SELECT id, titulo, autor, anio, edicion, lugar FROM libros WHERE id = ?";

        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Libro(
                            rs.getInt("id"),
                            rs.getString("titulo"),
                            rs.getString("autor"),
                            rs.getString("anio"),
                            rs.getString("edicion"),
                            rs.getString("lugar")
                    );
                }
            }

        } catch (SQLException e) {
            System.out.println("Error al buscar libro por ID: " + e.getMessage());
        }

        return null;
    }

    public List<Libro> buscarPorTitulo(String titulo) {
        String sql = "SELECT id, titulo, autor, anio, edicion, lugar " +
                    "FROM libros " +
                    "WHERE titulo LIKE ?";

        List<Libro> libros = new ArrayList<>();

        try (Connection conexion = ConexionBD.obtenerConexion();
            PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setString(1, "%" + titulo + "%");

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Libro libro = new Libro(
                            rs.getInt("id"),
                            rs.getString("titulo"),
                            rs.getString("autor"),
                            rs.getString("anio"),
                            rs.getString("edicion"),
                            rs.getString("lugar")
                    );

                    libros.add(libro);
                }
            }

        } catch (SQLException e) {
            System.out.println("Error al buscar libros por título: " + e.getMessage());
        }

        return libros;
    }

    public List<Libro> buscarPorAutor(String autor) {
        String sql = "SELECT id, titulo, autor, anio, edicion, lugar " +
                    "FROM libros " +
                    "WHERE autor LIKE ?";

        List<Libro> libros = new ArrayList<>();

        try (Connection conexion = ConexionBD.obtenerConexion();
            PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setString(1, "%" + autor + "%");

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Libro libro = new Libro(
                            rs.getInt("id"),
                            rs.getString("titulo"),
                            rs.getString("autor"),
                            rs.getString("anio"),
                            rs.getString("edicion"),
                            rs.getString("lugar")
                    );

                    libros.add(libro);
                }
            }

        } catch (SQLException e) {
            System.out.println("Error al buscar libros por autor: " + e.getMessage());
        }

        return libros;
    }

    public List<Libro> listarTodos() {
        String sql = "SELECT id, titulo, autor, anio, edicion, lugar FROM libros";
        List<Libro> libros = new ArrayList<>();

        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Libro libro = new Libro(
                        rs.getInt("id"),
                        rs.getString("titulo"),
                        rs.getString("autor"),
                        rs.getString("anio"),
                        rs.getString("edicion"),
                        rs.getString("lugar")
                );

                libros.add(libro);
            }

        } catch (SQLException e) {
            System.out.println("Error al listar libros: " + e.getMessage());
        }

        return libros;
    }

    public boolean actualizar(Libro libro) {
        String sql = "UPDATE libros SET titulo = ?, autor = ?, anio = ?, edicion = ?, lugar = ? WHERE id = ?";

        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setString(1, libro.getTitulo());
            ps.setString(2, libro.getAutor());
            ps.setString(3, libro.getAnio());
            ps.setString(4, libro.getEdicion());
            ps.setString(5, libro.getLugar());
            ps.setInt(6, libro.getId());

            int filasAfectadas = ps.executeUpdate();
            return filasAfectadas > 0;

        } catch (SQLException e) {
            System.out.println("Error al actualizar libro: " + e.getMessage());
            return false;
        }
    }

    public boolean eliminar(int id) {
        String sql = "DELETE FROM libros WHERE id = ?";

        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setInt(1, id);

            int filasAfectadas = ps.executeUpdate();
            return filasAfectadas > 0;

        } catch (SQLException e) {
            System.out.println("Error al eliminar libro: " + e.getMessage());
            return false;
        }
    }
}