package uso.proyectoconstsoftware.service;

import java.util.List;
import uso.proyectoconstsoftware.model.Prestamo;
import uso.proyectoconstsoftware.repository.PrestamoRepository;

/**
 * Servicio destinado a manejar reglas de negocio de prestamos.
 */
public class PrestamoService {
    private final PrestamoRepository prestamoRepository;

    /**
     * Crea una instancia de PrestamoService con los datos proporcionados.
     */
    public PrestamoService() {
        this(new PrestamoRepository());
    }

    /**
     * Crea una instancia de PrestamoService con los datos proporcionados.
     *
     * @param prestamoRepository valor de prestamoRepository usado por la operacion.
     */
    public PrestamoService(PrestamoRepository prestamoRepository) {
        this.prestamoRepository = prestamoRepository;
    }

    /*--------------------------*/
    public boolean registrarPrestamo(Prestamo prestamo) {
        return prestamoRepository.registrarPrestamo(prestamo);
    }

    /**
     * Busca registros que coincidan con el criterio indicado.
     *
     * @param id identificador del registro.
     *
     * @return resultado de la operacion.
     */
    public Prestamo buscarPrestamoPorId(int id) {
        if(id <= 0){
            throw new IllegalArgumentException("El id no debe ser menor a uno.");
        }
        return prestamoRepository.buscarPrestamoPorId(id);
    }

    /**
     * Busca registros que coincidan con el criterio indicado.
     *
     * @param nombre nombre usado para la busqueda.
     *
     * @return lista de resultados encontrados; puede estar vacia.
     */
    public List<Prestamo> buscarPrestamoPorNombreDeUsuario(String nombre) {
        return prestamoRepository.buscarPrestamoPorNombreDeUsuario(nombre);
    }

    /**
     * Busca registros que coincidan con el criterio indicado.
     *
     * @param matricula matricula del estudiante.
     *
     * @return lista de resultados encontrados; puede estar vacia.
     */
    public List<Prestamo> buscarPrestamoPorMatricula(String matricula) {
        return prestamoRepository.buscarPrestamoPorMatricula(matricula);
    }

    /**
     * Cambia el estado o la vista solicitada.
     *
     * @param prestamo prestamo usado por la operacion.
     *
     * @return true si la operacion se completo correctamente; false en caso contrario.
     */
    public boolean cambiarEstadoDePrestamo(Prestamo prestamo) {
        return prestamoRepository.cambiarEstadoDePrestamo(prestamo);
    }

    /**
     * Lista los registros disponibles para la consulta solicitada.
     *
     * @param idUsuario valor de idUsuario usado por la operacion.
     *
     * @return lista de resultados encontrados; puede estar vacia.
     */
    public List<Prestamo> listarPrestamosDeUnUsuario(int idUsuario) {
        return prestamoRepository.listarPrestamosDeUnUsuario(idUsuario);
    }

    /**
     * Lista los registros disponibles para la consulta solicitada.
     *
     * @param idUsuario valor de idUsuario usado por la operacion.
     *
     * @return lista de resultados encontrados; puede estar vacia.
     */
    public List<Prestamo> listarPrestamosActivosDeUnUsuario(int idUsuario) {
        return prestamoRepository.listarPrestamosActivosDeUnUsuario(idUsuario);
    }

    /**
     * Lista los registros disponibles para la consulta solicitada.
     *
     * @param idUsuario valor de idUsuario usado por la operacion.
     *
     * @return lista de resultados encontrados; puede estar vacia.
     */
    public List<Prestamo> listarPrestamosDevueltosDeUnUsuario(int idUsuario) {
        return prestamoRepository.listarPrestamosDevueltosDeUnUsuario(idUsuario);
    }

    /**
     * Lista los registros disponibles para la consulta solicitada.
     *
     * @param idUsuario valor de idUsuario usado por la operacion.
     *
     * @return lista de resultados encontrados; puede estar vacia.
     */
    public List<Prestamo> listarPrestamosVencidosDeUnUsuario(int idUsuario) {
        return prestamoRepository.listarPrestamosVencidosDeUnUsuario(idUsuario);
    }

    /**
     * Lista los registros disponibles para la consulta solicitada.
     *
     * @return lista de resultados encontrados; puede estar vacia.
     */
    public List<Prestamo> listarPrestamosBiblioteca() {
        return prestamoRepository.listarPrestamosBiblioteca();
    }

    /**
     * Lista los registros disponibles para la consulta solicitada.
     *
     * @return lista de resultados encontrados; puede estar vacia.
     */
    public List<Prestamo> listarPrestamosActivosBiblioteca() {
        return prestamoRepository.listarPrestamosActivosBiblioteca();
    }

    /**
     * Lista los registros disponibles para la consulta solicitada.
     *
     * @return lista de resultados encontrados; puede estar vacia.
     */
    public List<Prestamo> listarPrestamosDevueltosBiblioteca() {
        return prestamoRepository.listarPrestamosDevueltosBiblioteca();
    }

    /**
     * Lista los registros disponibles para la consulta solicitada.
     *
     * @return lista de resultados encontrados; puede estar vacia.
     */
    public List<Prestamo> listarPrestamosVencidosBiblioteca() {
        return prestamoRepository.listarPrestamosVencidosBiblioteca();
    }
}
