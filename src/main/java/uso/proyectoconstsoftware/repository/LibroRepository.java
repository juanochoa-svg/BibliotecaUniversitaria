package uso.proyectoconstsoftware.repository;

import uso.proyectoconstsoftware.model.Libro;
import uso.proyectoconstsoftware.util.ConexionBibliotecaBD;
import uso.proyectoconstsoftware.model.EjemplarLibro;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class LibroRepository {
    
    public boolean guardarLibro(Libro libro){
        String sql = """
                     INSERT INTO libros (titulo, autor, anio, edicion, lugar, ruta_portada)
                     VALUES (?,?,?,?,?,?)
                     """;
        try(Connection conexion = ConexionBibliotecaBD.obtenerConexion();
                PreparedStatement ps = conexion.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)){
    
                ps.setString(1, libro.getTitulo());
                ps.setString(2, libro.getAutor());
                ps.setString(3, libro.getAnio());
                ps.setString(4, libro.getEdicion());
                ps.setString(5, libro.getLugar());
                ps.setString(6, libro.getRutaPortada());
            
                int filasEditadas = ps.executeUpdate();
                
                if(filasEditadas > 0){
                    try (ResultSet rs = ps.getGeneratedKeys()) {
                        if (rs.next()) {
                            libro.setId(rs.getInt(1));
                        }
                    }
                    return true;
                }
                return false;   
        }catch(SQLException e){
            System.out.println("Error al guardar el libro: " + e.getMessage());
            return false;
        }
    }
    
    public boolean eliminarLibro(int id){
        String sql = """
                     DELETE FROM libros
                     WHERE id = ?
                     """;
        try(Connection conexion = ConexionBibliotecaBD.obtenerConexion();
                PreparedStatement ps = conexion.prepareStatement(sql)){
    
                ps.setInt(1, id);
                
                int filasEliminadas = ps.executeUpdate();
                return filasEliminadas > 0;   
        }catch(SQLException e){
            System.out.println("Error al eliminar el libro: " + e.getMessage());
            return false;
        }   
    }
    
    public Libro buscarPorId(int id){
        String sql = """
                     SELECT id, titulo, autor, anio, edicion, lugar, ruta_portada
                     FROM libros
                     WHERE id = ?
                     """;
        try(Connection conexion = ConexionBibliotecaBD.obtenerConexion();
            PreparedStatement ps = conexion.prepareStatement(sql)){

            ps.setInt(1, id);
            

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Libro libro = new Libro(
                        rs.getInt("id"),
                        rs.getString("titulo"),
                        rs.getString("autor"),
                        rs.getString("anio"),
                        rs.getString("edicion"),
                        rs.getString("lugar")
                    );

                    libro.setRutaPortada(rs.getString("ruta_portada"));
                    return libro;
                }
            }

            return null;   
        }catch(SQLException e){
            System.out.println("Error al buscar el libro: " + e.getMessage());
            return null;
        }
    }

    public List<Libro> buscarPorTitulo(String titulo){
        String sql = """
                     SELECT id, titulo, autor, anio, edicion, lugar, ruta_portada
                     FROM libros
                     WHERE titulo ILIKE ?
                     """;
        
        List<Libro> librosTitulosParecidos = new ArrayList<>();
        try(Connection conexion = ConexionBibliotecaBD.obtenerConexion();
            PreparedStatement ps = conexion.prepareStatement(sql)){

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

                    libro.setRutaPortada(rs.getString("ruta_portada"));
                    librosTitulosParecidos.add(libro);
                }
            }   
        }catch(SQLException e){
            System.out.println("Error al buscar el libro: " + e.getMessage());
            
        }
        
        return librosTitulosParecidos;
    }
    
    public List<Libro> buscarPorAutor(String autor){
        String sql = """
                     SELECT id, titulo, autor, anio, edicion, lugar, ruta_portada
                     FROM libros
                     WHERE autor ILIKE ?
                     """;
        
        List<Libro> librosAutoresParecidos = new ArrayList<>();
        try(Connection conexion = ConexionBibliotecaBD.obtenerConexion();
            PreparedStatement ps = conexion.prepareStatement(sql)){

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

                    libro.setRutaPortada(rs.getString("ruta_portada"));
                    librosAutoresParecidos.add(libro);
                }
            }   
        }catch(SQLException e){
            System.out.println("Error al buscar el libro: " + e.getMessage());
            
        }
        
        return librosAutoresParecidos;
    }
    
    public void editarLibros(Libro libro){
    
    }
    
    public void mostrarTodos(){
    
    }
    
    public void agregarEjemplares(Libro libro){
    
    }
    
    
    public void eliminarEjemplares(Libro libro){
    
    }
    
    /*
    private final EjemplarLibroRepository ejemplarLibroRepository = new EjemplarLibroRepository();

    public boolean guardar(Libro libro) { //Guarda el título en general, no a los ejemplares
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
        PreparedStatement ps = conexion.prepareStatement(
                "INSERT INTO libros (titulo, autor, anio, edicion, lugar) VALUES (?, ?, ?, ?, ?)",
                Statement.RETURN_GENERATED_KEYS
        );
        ps.setString(1, libro.getTitulo());
        ps.setString(2, libro.getAutor());
        ps.setString(3, libro.getAnio());
        ps.setString(4, libro.getEdicion());
        ps.setString(5, libro.getLugar());
        return ps;
    }

    public Libro buscarPorId(int id) {
        try (Connection conexion = ConexionBibliotecaBD.obtenerConexion()) {
            EjemplarLibroRepository.asegurarEstructuraYDatos(conexion);

            try (PreparedStatement ps = conexion.prepareStatement(sqlSelectLibros(conexion) + " WHERE id = ?")) {
                ps.setInt(1, id);

                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        return crearObjetoLibro(rs, ejemplarLibroRepository.listarPorLibroId(conexion, id));
                    }
                }
            }

        } catch (SQLException e) {
            System.out.println("Error al buscar libro por ID: " + e.getMessage());
        }

        return null;
    }

    public List<Libro> buscarPorTitulo(String titulo) {
        try (Connection conexion = ConexionBibliotecaBD.obtenerConexion()) {
            EjemplarLibroRepository.asegurarEstructuraYDatos(conexion);

            try (PreparedStatement ps = conexion.prepareStatement(sqlSelectLibros(conexion) + " WHERE titulo LIKE ?")) {
                ps.setString(1, "%" + titulo + "%");

                try (ResultSet rs = ps.executeQuery()) {
                    return mapearLibros(conexion, rs);
                }
            }

        } catch (SQLException e) {
            System.out.println("Error al buscar libros por título: " + e.getMessage());
        }

        return List.of();
    }

    public List<Libro> buscarPorAutor(String autor) {
        try (Connection conexion = ConexionBibliotecaBD.obtenerConexion()) {
            EjemplarLibroRepository.asegurarEstructuraYDatos(conexion);

            try (PreparedStatement ps = conexion.prepareStatement(sqlSelectLibros(conexion) + " WHERE autor LIKE ?")) {
                ps.setString(1, "%" + autor + "%");

                try (ResultSet rs = ps.executeQuery()) {
                    return mapearLibros(conexion, rs);
                }
            }

        } catch (SQLException e) {
            System.out.println("Error al buscar libros por autor: " + e.getMessage());
        }

        return List.of();
    }

    public List<Libro> listarTodos() {
        try (Connection conexion = ConexionBibliotecaBD.obtenerConexion()) {
            EjemplarLibroRepository.asegurarEstructuraYDatos(conexion);

            try (PreparedStatement ps = conexion.prepareStatement(sqlSelectLibros(conexion));
                 ResultSet rs = ps.executeQuery()) {
                return mapearLibros(conexion, rs);
            }

        } catch (SQLException e) {
            System.out.println("Error al listar libros: " + e.getMessage());
        }

        return List.of();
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
        PreparedStatement ps = conexion.prepareStatement(
                "UPDATE libros SET titulo = ?, autor = ?, anio = ?, edicion = ?, lugar = ? WHERE id = ?"
        );
        ps.setString(1, libro.getTitulo());
        ps.setString(2, libro.getAutor());
        ps.setString(3, libro.getAnio());
        ps.setString(4, libro.getEdicion());
        ps.setString(5, libro.getLugar());
        ps.setInt(6, libro.getId());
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
        return """
                SELECT id, titulo, autor, anio, edicion, lugar
                FROM libros
                """;
    }

    private List<Libro> mapearLibros(Connection conexion, ResultSet rs) throws SQLException {
        List<Libro> libros = new ArrayList<>();
        List<Integer> ids = new ArrayList<>();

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
            ids.add(libro.getId());
        }

        var ejemplaresPorLibro = ejemplarLibroRepository.listarPorLibrosIds(conexion, ids);
        for (Libro libro : libros) {
            libro.cargarEjemplares(ejemplaresPorLibro.getOrDefault(libro.getId(), List.of()));
        }

        return libros;
    }

    private Libro crearObjetoLibro(ResultSet rs, List<EjemplarLibro> ejemplares) throws SQLException {
        Libro libro = new Libro(
                rs.getInt("id"),
                rs.getString("titulo"),
                rs.getString("autor"),
                rs.getString("anio"),
                rs.getString("edicion"),
                rs.getString("lugar")
        );
        libro.cargarEjemplares(ejemplares);
        return libro;
    }
*/
}
