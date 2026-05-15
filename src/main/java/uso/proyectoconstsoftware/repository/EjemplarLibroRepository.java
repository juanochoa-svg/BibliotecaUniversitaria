package uso.proyectoconstsoftware.repository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import uso.proyectoconstsoftware.model.EjemplarLibro;
import uso.proyectoconstsoftware.model.estados.EstadoLibro;
import uso.proyectoconstsoftware.model.estados.TipoEjemplar;
import uso.proyectoconstsoftware.model.estados.Planteles;
import uso.proyectoconstsoftware.util.ConexionBibliotecaBD;

public class EjemplarLibroRepository {

    public boolean agregarEjemplar(EjemplarLibro ejemplar) {
        String sql = """
                   INSERT INTO ejemplares_libro (libro_id, numero_ejemplar, tipo, estado, plantel, nota)
                   VALUES (?, ?, ?, ?, ?, ?)
                   """;

        try (Connection conexion = ConexionBibliotecaBD.obtenerConexion(); PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setInt(1, ejemplar.getLibroId());
            ps.setInt(2, ejemplar.getNumeroEjemplar());
            ps.setString(3, ejemplar.getTipo().name());
            ps.setString(4, ejemplar.getEstado().name());
            ps.setString(5, ejemplar.getPlantel().name());
            ps.setString(6, ejemplar.getNota());

            int filasAgregadas = ps.executeUpdate();
            return filasAgregadas > 0;

        } catch (SQLException e) {
            System.out.println("Error al agregar el ejemplar: " + e.getMessage());
            return false;
        }
    }

    public boolean eliminarEjemplar(int id) {
        String sql = """
                   DELETE FROM ejemplares_libro
                   WHERE id = ?
                     AND estado <> 'PRESTADO'
                   """;

        try (Connection conexion = ConexionBibliotecaBD.obtenerConexion(); PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setInt(1, id);
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Error al eliminar el ejemplar: " + e.getMessage());
            return false;
        }
    }

    /**
     *
     * @param id
     * @param estado
     * @return Recibe el id del ejemplar y el estado al que queremos que cambie.
     * Acciones: -Busca el id dentro del ejemplar dentro de la base de datos y
     * cambia su estado por el estado que ingresa como parámetro. -Si el estado
     * se cambia correctamente devuelve true, en caso contrario lanza una
     * excepción y devuelve false.
     */
    public boolean modificarEstadoEjemplar(int id, EstadoLibro estado) {
        String sql = """
                     UPDATE ejemplares_libro
                     SET estado = ?
                     WHERE id = ?
                     """;

        try (Connection conexion = ConexionBibliotecaBD.obtenerConexion(); PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setString(1, estado.name());
            ps.setInt(2, id);

            int filasEditadas = ps.executeUpdate();
            return filasEditadas > 0;

        } catch (SQLException e) {
            System.out.println("Error al modificar el estado del ejemplar: " + e.getMessage());
            return false;
        }
    }

    /**
     *
     * @param id
     * @param tipo
     * @return Recibe el id del ejemplar y el tipo al que queremos que cambie.
     * Acciones: -Busca el id del ejemplar en la base de datos y cambia el tipo
     * de ejemplar -Si el tipo cambia correctamente devuelve true, en caso
     * contrario devuelve false y lanza una excepción
     */
    public boolean modificarTipoDeEjemplar(int id, TipoEjemplar tipo) {
        String sql = """
                     UPDATE ejemplares_libro
                     SET tipo = ?
                     WHERE id = ?
                     """;

        try (Connection conexion = ConexionBibliotecaBD.obtenerConexion(); PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setString(1, tipo.name());
            ps.setInt(2, id);

            int filasEditadas = ps.executeUpdate();
            return filasEditadas > 0;

        } catch (SQLException e) {
            System.out.println("Error al modificar el tipo del ejemplar: " + e.getMessage());
            return false;
        }
    }

    public boolean editarEjemplar(int id, TipoEjemplar tipo, Planteles plantel, String nota) {
        String sql = """
                     UPDATE ejemplares_libro
                     SET tipo = ?,
                         plantel = ?,
                         nota = ?
                     WHERE id = ?
                     """;

        try (Connection conexion = ConexionBibliotecaBD.obtenerConexion(); PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setString(1, tipo.name());
            ps.setString(2, plantel.name());
            ps.setString(3, nota);
            ps.setInt(4, id);

            int filasEditadas = ps.executeUpdate();
            return filasEditadas > 0;

        } catch (SQLException e) {
            System.out.println("Error al editar el ejemplar: " + e.getMessage());
            return false;
        }
    }

    public List<EjemplarLibro> verListaDeEjemplares(int id) {
        String sql = """
                     SELECT *
                     FROM ejemplares_libro
                     WHERE libro_id = ?
                     ORDER BY numero_ejemplar
                     """;

        List<EjemplarLibro> listaDeEjemplares = new ArrayList<>();

        try (Connection conexion = ConexionBibliotecaBD.obtenerConexion(); PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    
                    listaDeEjemplares.add(crearObjetoEjemplarLibro(rs));
                }
            }

        } catch (SQLException e) {
            System.out.println("Error al listar los ejemplares: " + e.getMessage());
        }

        return listaDeEjemplares;
    }
    
    public List<EjemplarLibro> listarLibrosPorPlantel(Planteles plantel, int id){
        String sql = """
                     SELECT *
                     FROM ejemplares_libro
                     WHERE libro_id = ?
                     AND plantel = ?
                     ORDER BY numero_ejemplar
                     """;
        
        List<EjemplarLibro> listaDeEjemplares = new ArrayList<>();
        
        try (Connection conexion = ConexionBibliotecaBD.obtenerConexion(); PreparedStatement ps = conexion.prepareStatement(sql)){
            ps.setInt(1, id);
            ps.setString(2, String.valueOf(plantel));
            
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    
                    listaDeEjemplares.add(crearObjetoEjemplarLibro(rs));
                }
            }
            
        } catch (SQLException e) {
            System.out.println("Error al listar los ejemplares: " + e.getMessage());
        }
        
        return listaDeEjemplares;
    }

    public List<EjemplarLibro> listarLibrosPorEstado(EstadoLibro estado, int id){
        String sql = """
                     SELECT *
                     FROM ejemplares_libro
                     WHERE libro_id = ?
                     AND estado = ?
                     ORDER BY numero_ejemplar
                     """;
        
        List<EjemplarLibro> listaDeEjemplares = new ArrayList<>();
        
        try (Connection conexion = ConexionBibliotecaBD.obtenerConexion(); PreparedStatement ps = conexion.prepareStatement(sql)){
            ps.setInt(1, id);
            ps.setString(2, String.valueOf(estado));
            
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    
                    listaDeEjemplares.add(crearObjetoEjemplarLibro(rs));
                }
            }
            
        } catch (SQLException e) {
            System.out.println("Error al listar los ejemplares: " + e.getMessage());
        }
        
        return listaDeEjemplares;
    }
    
    public List<EjemplarLibro> listarLibrosPorTipo(TipoEjemplar tipo, int id){
        String sql = """
                     SELECT *
                     FROM ejemplares_libro
                     WHERE libro_id = ?
                     AND tipo = ?
                     ORDER BY numero_ejemplar
                     """;
        
        List<EjemplarLibro> listaDeEjemplares = new ArrayList<>();
        
        try (Connection conexion = ConexionBibliotecaBD.obtenerConexion(); PreparedStatement ps = conexion.prepareStatement(sql)){
            ps.setInt(1, id);
            ps.setString(2, String.valueOf(tipo));
            
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    
                    listaDeEjemplares.add(crearObjetoEjemplarLibro(rs));
                }
            }
            
        } catch (SQLException e) {
            System.out.println("Error al listar los ejemplares: " + e.getMessage());
        }
        
        return listaDeEjemplares;
    }
    
    public EjemplarLibro crearObjetoEjemplarLibro(ResultSet rs) throws SQLException{
        return new EjemplarLibro(
                            rs.getInt("id"),
                            rs.getInt("libro_id"),
                            rs.getInt("numero_ejemplar"),
                            TipoEjemplar.valueOf(rs.getString("tipo")),
                            EstadoLibro.valueOf(rs.getString("estado")),
                            Planteles.valueOf(rs.getString("plantel")),
                            rs.getString("nota")
                    );
    
    }
}
