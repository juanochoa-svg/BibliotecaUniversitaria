package uso.proyectoconstsoftware.repository;

import uso.proyectoconstsoftware.model.Libro;
import uso.proyectoconstsoftware.util.ConexionBibliotecaBD;
import uso.proyectoconstsoftware.model.EjemplarLibro;
import uso.proyectoconstsoftware.model.estados.TipoEjemplar;
import uso.proyectoconstsoftware.model.estados.EstadoLibro;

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
    
    public List<Libro> listarTodos(){
        
        String sql = """
                   SELECT id, titulo, autor, anio, edicion, lugar, ruta_portada
                   FROM libros
                   ORDER BY id
                   """;

        List<Libro> listaDeLibros = new ArrayList<>();
        
        try(Connection conexion = ConexionBibliotecaBD.obtenerConexion();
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

                    libro.setRutaPortada(rs.getString("ruta_portada"));
                    listaDeLibros.add(libro);
                } 
        }catch(SQLException e){
            System.out.println("Error al listar los libros: " + e.getMessage());
            
        }
        
        return listaDeLibros;
    } 
}

