package uso.proyectoconstsoftware.repository;

import uso.proyectoconstsoftware.model.Libro;
import uso.proyectoconstsoftware.util.ConexionBibliotecaBD;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;


/**
 * Gestiona las operaciones de persistencia relacionadas con libro.
 */
public class LibroRepository {
    
    /**
     * Guarda el registro indicado en la base de datos.
     *
     * @param libro libro usado por la operacion.
     *
     * @return true si la operacion se completo correctamente; false en caso contrario.
     */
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
    
    /**
     * Elimina el registro indicado.
     *
     * @param id identificador del registro.
     *
     * @return true si la operacion se completo correctamente; false en caso contrario.
     */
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
    
    /**
     * Busca registros que coincidan con el criterio indicado.
     *
     * @param id identificador del registro.
     *
     * @return resultado de la operacion.
     */
    public Libro buscarPorId(int id){
        String sql = """
                     SELECT id, titulo, autor, anio, edicion, lugar, ruta_portada,
                            ejemplares_totales, ejemplares_prestados, ejemplares_disponibles
                     FROM libros
                     WHERE id = ?
                     """;
        try(Connection conexion = ConexionBibliotecaBD.obtenerConexion();
            PreparedStatement ps = conexion.prepareStatement(sql)){

            ps.setInt(1, id);
            

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    
                    return crearObjetoLibro(rs);
                }
            }

            return null;   
        }catch(SQLException e){
            System.out.println("Error al buscar el libro: " + e.getMessage());
            return null;
        }
    }

    /**
     * Busca registros que coincidan con el criterio indicado.
     *
     * @param titulo titulo del libro.
     *
     * @return lista de resultados encontrados; puede estar vacia.
     */
    public List<Libro> buscarPorTitulo(String titulo){
        String sql = """
                     SELECT id, titulo, autor, anio, edicion, lugar, ruta_portada,
                            ejemplares_totales, ejemplares_prestados, ejemplares_disponibles
                     FROM libros
                     WHERE titulo ILIKE ?
                     """;
        
        List<Libro> librosTitulosParecidos = new ArrayList<>();
        try(Connection conexion = ConexionBibliotecaBD.obtenerConexion();
            PreparedStatement ps = conexion.prepareStatement(sql)){

            ps.setString(1, "%" + titulo + "%");
            

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    
                    librosTitulosParecidos.add(crearObjetoLibro(rs));
                }
            }   
        }catch(SQLException e){
            System.out.println("Error al buscar el libro: " + e.getMessage());
            
        }
        
        return librosTitulosParecidos;
    }
    
    /**
     * Busca registros que coincidan con el criterio indicado.
     *
     * @param autor autor del libro.
     *
     * @return lista de resultados encontrados; puede estar vacia.
     */
    public List<Libro> buscarPorAutor(String autor){
        String sql = """
                     SELECT id, titulo, autor, anio, edicion, lugar, ruta_portada,
                            ejemplares_totales, ejemplares_prestados, ejemplares_disponibles
                     FROM libros
                     WHERE autor ILIKE ?
                     """;
        
        List<Libro> librosAutoresParecidos = new ArrayList<>();
        try(Connection conexion = ConexionBibliotecaBD.obtenerConexion();
            PreparedStatement ps = conexion.prepareStatement(sql)){

            ps.setString(1, "%" + autor + "%");
            

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    librosAutoresParecidos.add(crearObjetoLibro(rs));
                }
            }   
        }catch(SQLException e){
            System.out.println("Error al buscar el libro: " + e.getMessage());
            
        }
        
        return librosAutoresParecidos;
    }
    
    /**
     * Actualiza la informacion del registro indicado.
     *
     * @param libro libro usado por la operacion.
     * @param id identificador del registro.
     *
     * @return true si la operacion se completo correctamente; false en caso contrario.
     */
    public boolean editarLibro(Libro libro, int id){
        String sql = """
                     UPDATE libros
                     SET titulo = ?,
                         autor = ?,
                         anio = ?,
                         edicion = ?,
                         lugar = ?,
                         ruta_portada = ?
                     WHERE id = ?
                     """;
        try(Connection conexion = ConexionBibliotecaBD.obtenerConexion();
                PreparedStatement ps = conexion.prepareStatement(sql)){
    
                ps.setString(1, libro.getTitulo());
                ps.setString(2, libro.getAutor());
                ps.setString(3, libro.getAnio());
                ps.setString(4, libro.getEdicion());
                ps.setString(5, libro.getLugar());
                ps.setString(6, libro.getRutaPortada());
                ps.setInt(7, id);
                
                int filasEditadas = ps.executeUpdate();
                
                return filasEditadas > 0;
                 
        }catch(SQLException e){
            System.out.println("Error al editar el libro: " + e.getMessage());
            return false;
        }  
        
    }
    
    /**
     * Lista los registros disponibles para la consulta solicitada.
     *
     * @return lista de resultados encontrados; puede estar vacia.
     */
    public List<Libro> listarTodos(){
        
        String sql = """
                   SELECT id, titulo, autor, anio, edicion, lugar, ruta_portada,
                          ejemplares_totales, ejemplares_prestados, ejemplares_disponibles
                   FROM libros
                   ORDER BY id
                   """;

        List<Libro> listaDeLibros = new ArrayList<>();
        
        try(Connection conexion = ConexionBibliotecaBD.obtenerConexion();
            PreparedStatement ps = conexion.prepareStatement(sql);
            ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    listaDeLibros.add(crearObjetoLibro(rs));
                } 
        }catch(SQLException e){
            System.out.println("Error al listar los libros: " + e.getMessage());
            
        }
        
        return listaDeLibros;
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
    private Libro crearObjetoLibro(ResultSet rs) throws SQLException {
        Libro libro = new Libro(
                        rs.getInt("id"),
                        rs.getString("titulo"),
                        rs.getString("autor"),
                        rs.getString("anio"),
                        rs.getString("edicion"),
                        rs.getString("lugar")
                    );
        libro.setRutaPortada(rs.getString("ruta_portada"));
        libro.setContadoresEjemplares(
                rs.getInt("ejemplares_totales"),
                rs.getInt("ejemplares_prestados"),
                rs.getInt("ejemplares_disponibles")
        );
        return libro;
    }
}
