package uso.proyectoconstsoftware.repository;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import uso.proyectoconstsoftware.model.Prestamo;
import uso.proyectoconstsoftware.model.estados.EstadoPrestamo;
import uso.proyectoconstsoftware.model.universidad.EstudianteUniversidad;
import uso.proyectoconstsoftware.repository.universidad.EstudianteRepository;
import uso.proyectoconstsoftware.util.ConexionBibliotecaBD;

/**
 * Clase encargada de llevar los registros de todos los préstamos 
 * de la biblioteca en la base de datos.
 */
public class PrestamoRepository {
    
    /**
     * @param prestamo prestamo usado por la operacion.
     * @return valor booleano: true en caso de registrar el préstamo correctamente
     * y false en caso contrario.
     * 
     * 
     */
    public boolean registrarPrestamo(Prestamo prestamo){
        String sql = """
                INSERT INTO prestamos (
                    usuario_id,
                    libro_id,
                    numero_ejemplar,
                    fecha_prestamo,
                    fecha_limite,
                    fecha_devolucion_real,
                    estado
                )
                VALUES (?, ?, ?, ?, ?, ?, ?)
                """;

        try (Connection conexion = ConexionBibliotecaBD.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setInt(1, prestamo.getUsuarioId());
            ps.setInt(2, prestamo.getLibroId());
            ps.setInt(3, prestamo.getNumeroDeEjemplar());
            ps.setDate(4, Date.valueOf(prestamo.getFechaPrestamo()));
            ps.setDate(5, Date.valueOf(prestamo.getFechaLimite()));
            if (prestamo.getFechaDevolucionReal() == null) {
                ps.setDate(6, null);
            } else {
                ps.setDate(6, Date.valueOf(prestamo.getFechaDevolucionReal()));
            }
            ps.setString(7, prestamo.getEstado().name());

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Error al registrar el prestamo: " + e.getMessage());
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
    public Prestamo buscarPrestamoPorId(int id){
        String sql = """
                SELECT id, usuario_id, libro_id, numero_ejemplar, fecha_prestamo,
                       fecha_limite, fecha_devolucion_real, estado
                FROM prestamos
                WHERE id = ?
                """;

        try (Connection conexion = ConexionBibliotecaBD.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return crearObjetoPrestamo(rs);
                }
            }
        } catch (SQLException e) {
            System.out.println("Error al buscar el prestamo por id: " + e.getMessage());
        }

        return null;
    }
    
    /**
     * @param nombre nombre usado para la busqueda.
     * @return resultado de la operacion.
     * Se puede buscar por nombre o apellidos por solo un patrón o una parte del
     * nombre.
     */
    public List<Prestamo> buscarPrestamoPorNombreDeUsuario(String nombre){
        String sql = """
                SELECT p.id, p.usuario_id, p.libro_id, p.numero_ejemplar, p.fecha_prestamo,
                       p.fecha_limite, p.fecha_devolucion_real, p.estado
                FROM prestamos p
                INNER JOIN usuarios_biblioteca u ON u.id = p.usuario_id
                WHERE u.estudiante_id_universidad = ?
                ORDER BY p.fecha_prestamo DESC, p.id DESC
                """;

        List<Prestamo> prestamos = new ArrayList<>();
        List<EstudianteUniversidad> estudiantes = new EstudianteRepository().buscarPorNombre(nombre);

        try (Connection conexion = ConexionBibliotecaBD.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            for (EstudianteUniversidad estudiante : estudiantes) {
                ps.setInt(1, estudiante.getIdEstudianteUniversidad());
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        prestamos.add(crearObjetoPrestamo(rs));
                    }
                }
            }
        } catch (SQLException e) {
            System.out.println("Error al buscar el prestamo por usuario: " + e.getMessage());
        }

        return prestamos;
    }

    /**
     * Busca registros que coincidan con el criterio indicado.
     *
     * @param matricula matricula del estudiante.
     *
     * @return lista de resultados encontrados; puede estar vacia.
     */
    public List<Prestamo> buscarPrestamoPorMatricula(String matricula){
        String sql = """
                SELECT p.id, p.usuario_id, p.libro_id, p.numero_ejemplar, p.fecha_prestamo,
                       p.fecha_limite, p.fecha_devolucion_real, p.estado
                FROM prestamos p
                INNER JOIN usuarios_biblioteca u ON u.id = p.usuario_id
                WHERE u.matricula = ?
                ORDER BY p.fecha_prestamo DESC, p.id DESC
                """;

        List<Prestamo> prestamos = new ArrayList<>();

        try (Connection conexion = ConexionBibliotecaBD.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setString(1, matricula);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    prestamos.add(crearObjetoPrestamo(rs));
                }
            }
        } catch (SQLException e) {
            System.out.println("Error al buscar prestamos por matricula: " + e.getMessage());
        }

        return prestamos;
    }
    
    /**
     * Cambia el estado o la vista solicitada.
     *
     * @param prestamo prestamo usado por la operacion.
     *
     * @return true si la operacion se completo correctamente; false en caso contrario.
     */
    public boolean cambiarEstadoDePrestamo(Prestamo prestamo){
        String sql = """
                UPDATE prestamos
                SET estado = ?,
                    fecha_devolucion_real = ?
                WHERE id = ?
                """;

        try (Connection conexion = ConexionBibliotecaBD.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setString(1, prestamo.getEstado().name());
            if (prestamo.getFechaDevolucionReal() == null) {
                ps.setDate(2, null);
            } else {
                ps.setDate(2, Date.valueOf(prestamo.getFechaDevolucionReal()));
            }
            ps.setInt(3, prestamo.getIdPrestamo());

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Error al cambiar el estado del prestamo: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Lista los registros disponibles para la consulta solicitada.
     *
     * @param idUsuario valor de idUsuario usado por la operacion.
     *
     * @return lista de resultados encontrados; puede estar vacia.
     */
    public List<Prestamo> listarPrestamosDeUnUsuario(int idUsuario){
        String sql = """
                SELECT id, usuario_id, libro_id, numero_ejemplar, fecha_prestamo,
                       fecha_limite, fecha_devolucion_real, estado
                FROM prestamos
                WHERE usuario_id = ?
                ORDER BY fecha_prestamo DESC, id DESC
                """;

        List<Prestamo> prestamos = new ArrayList<>();

        try (Connection conexion = ConexionBibliotecaBD.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setInt(1, idUsuario);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    prestamos.add(crearObjetoPrestamo(rs));
                }
            }
        } catch (SQLException e) {
            System.out.println("Error al listar prestamos de un usuario: " + e.getMessage());
        }

        return prestamos;
    }
    
    /**
     * Lista los registros disponibles para la consulta solicitada.
     *
     * @param idUsuario valor de idUsuario usado por la operacion.
     *
     * @return lista de resultados encontrados; puede estar vacia.
     */
    public List<Prestamo> listarPrestamosActivosDeUnUsuario(int idUsuario){
        String sql = """
                SELECT id, usuario_id, libro_id, numero_ejemplar, fecha_prestamo,
                       fecha_limite, fecha_devolucion_real, estado
                FROM prestamos
                WHERE usuario_id = ?
                  AND estado = 'ACTIVO'
                ORDER BY fecha_prestamo DESC, id DESC
                """;

        List<Prestamo> prestamos = new ArrayList<>();

        try (Connection conexion = ConexionBibliotecaBD.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setInt(1, idUsuario);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    prestamos.add(crearObjetoPrestamo(rs));
                }
            }
        } catch (SQLException e) {
            System.out.println("Error al listar prestamos activos de un usuario: " + e.getMessage());
        }

        return prestamos;
    }
    
    /**
     * Lista los registros disponibles para la consulta solicitada.
     *
     * @param idUsuario valor de idUsuario usado por la operacion.
     *
     * @return lista de resultados encontrados; puede estar vacia.
     */
    public List<Prestamo> listarPrestamosDevueltosDeUnUsuario(int idUsuario){
        String sql = """
                SELECT id, usuario_id, libro_id, numero_ejemplar, fecha_prestamo,
                       fecha_limite, fecha_devolucion_real, estado
                FROM prestamos
                WHERE usuario_id = ?
                  AND estado = 'DEVUELTO'
                ORDER BY fecha_prestamo DESC, id DESC
                """;

        List<Prestamo> prestamos = new ArrayList<>();

        try (Connection conexion = ConexionBibliotecaBD.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setInt(1, idUsuario);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    prestamos.add(crearObjetoPrestamo(rs));
                }
            }
        } catch (SQLException e) {
            System.out.println("Error al listar prestamos devueltos de un usuario: " + e.getMessage());
        }

        return prestamos;
    }
    
    /**
     * Lista los registros disponibles para la consulta solicitada.
     *
     * @param idUsuario valor de idUsuario usado por la operacion.
     *
     * @return lista de resultados encontrados; puede estar vacia.
     */
    public List<Prestamo> listarPrestamosVencidosDeUnUsuario(int idUsuario){
        String sql = """
                SELECT id, usuario_id, libro_id, numero_ejemplar, fecha_prestamo,
                       fecha_limite, fecha_devolucion_real, estado
                FROM prestamos
                WHERE usuario_id = ?
                  AND estado = 'VENCIDO'
                ORDER BY fecha_prestamo DESC, id DESC
                """;

        List<Prestamo> prestamos = new ArrayList<>();

        try (Connection conexion = ConexionBibliotecaBD.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setInt(1, idUsuario);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    prestamos.add(crearObjetoPrestamo(rs));
                }
            }
        } catch (SQLException e) {
            System.out.println("Error al listar prestamos vencidos de un usuario: " + e.getMessage());
        }

        return prestamos;
    }
    /*
    Los próximos métodos son para listar los préstamos de toda la biblioteca 
    en general.
    */
    public List<Prestamo> listarPrestamosBiblioteca(){
        String sql = """
                SELECT id, usuario_id, libro_id, numero_ejemplar, fecha_prestamo,
                       fecha_limite, fecha_devolucion_real, estado
                FROM prestamos
                ORDER BY fecha_prestamo DESC, id DESC
                """;

        List<Prestamo> prestamos = new ArrayList<>();

        try (Connection conexion = ConexionBibliotecaBD.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                prestamos.add(crearObjetoPrestamo(rs));
            }
        } catch (SQLException e) {
            System.out.println("Error al listar prestamos de la biblioteca: " + e.getMessage());
        }

        return prestamos;
    }
    
    /**
     * Lista los registros disponibles para la consulta solicitada.
     *
     * @return lista de resultados encontrados; puede estar vacia.
     */
    public List<Prestamo> listarPrestamosActivosBiblioteca(){
        String sql = """
                SELECT id, usuario_id, libro_id, numero_ejemplar, fecha_prestamo,
                       fecha_limite, fecha_devolucion_real, estado
                FROM prestamos
                WHERE estado = 'ACTIVO'
                ORDER BY fecha_prestamo DESC, id DESC
                """;

        List<Prestamo> prestamos = new ArrayList<>();

        try (Connection conexion = ConexionBibliotecaBD.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                prestamos.add(crearObjetoPrestamo(rs));
            }
        } catch (SQLException e) {
            System.out.println("Error al listar prestamos activos de la biblioteca: " + e.getMessage());
        }

        return prestamos;
    }
    
    /**
     * Lista los registros disponibles para la consulta solicitada.
     *
     * @return lista de resultados encontrados; puede estar vacia.
     */
    public List<Prestamo> listarPrestamosDevueltosBiblioteca(){
        String sql = """
                SELECT id, usuario_id, libro_id, numero_ejemplar, fecha_prestamo,
                       fecha_limite, fecha_devolucion_real, estado
                FROM prestamos
                WHERE estado = 'DEVUELTO'
                ORDER BY fecha_prestamo DESC, id DESC
                """;

        List<Prestamo> prestamos = new ArrayList<>();

        try (Connection conexion = ConexionBibliotecaBD.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                prestamos.add(crearObjetoPrestamo(rs));
            }
        } catch (SQLException e) {
            System.out.println("Error al listar prestamos devueltos de la biblioteca: " + e.getMessage());
        }

        return prestamos;
    }
    
    /**
     * Lista los registros disponibles para la consulta solicitada.
     *
     * @return lista de resultados encontrados; puede estar vacia.
     */
    public List<Prestamo> listarPrestamosVencidosBiblioteca(){
        String sql = """
                SELECT id, usuario_id, libro_id, numero_ejemplar, fecha_prestamo,
                       fecha_limite, fecha_devolucion_real, estado
                FROM prestamos
                WHERE estado = 'VENCIDO'
                ORDER BY fecha_prestamo DESC, id DESC
                """;

        List<Prestamo> prestamos = new ArrayList<>();

        try (Connection conexion = ConexionBibliotecaBD.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                prestamos.add(crearObjetoPrestamo(rs));
            }
        } catch (SQLException e) {
            System.out.println("Error al listar prestamos vencidos de la biblioteca: " + e.getMessage());
        }

        return prestamos;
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
    private Prestamo crearObjetoPrestamo(ResultSet rs) throws SQLException {
        Date fechaDevolucion = rs.getDate("fecha_devolucion_real");
        return new Prestamo(
                rs.getInt("id"),
                rs.getInt("usuario_id"),
                rs.getInt("libro_id"),
                rs.getInt("numero_ejemplar"),
                rs.getDate("fecha_prestamo").toLocalDate(),
                rs.getDate("fecha_limite").toLocalDate(),
                fechaDevolucion == null ? null : fechaDevolucion.toLocalDate(),
                EstadoPrestamo.valueOf(rs.getString("estado"))
        );
    }
}
