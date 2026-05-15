package uso.proyectoconstsoftware.service;

import java.util.List;
import uso.proyectoconstsoftware.model.Prestamo;
import uso.proyectoconstsoftware.repository.PrestamoRepository;

/**
 * Servicio destinado a manejar reglas de negocio de prestamos.
 */
public class PrestamoService {
    private final PrestamoRepository prestamoRepository;

    public PrestamoService() {
        this(new PrestamoRepository());
    }

    public PrestamoService(PrestamoRepository prestamoRepository) {
        this.prestamoRepository = prestamoRepository;
    }

    /*--------------------------*/
    public boolean registrarPrestamo(Prestamo prestamo) {
        return prestamoRepository.registrarPrestamo(prestamo);
    }

    public Prestamo buscarPrestamoPorId(int id) {
        if(id <= 0){
            throw new IllegalArgumentException("El id no debe ser menor a uno.");
        }
        return prestamoRepository.buscarPrestamoPorId(id);
    }

    public List<Prestamo> buscarPrestamoPorNombreDeUsuario(String nombre) {
        return prestamoRepository.buscarPrestamoPorNombreDeUsuario(nombre);
    }

    public List<Prestamo> buscarPrestamoPorMatricula(String matricula) {
        return prestamoRepository.buscarPrestamoPorMatricula(matricula);
    }

    public boolean cambiarEstadoDePrestamo(Prestamo prestamo) {
        return prestamoRepository.cambiarEstadoDePrestamo(prestamo);
    }

    public List<Prestamo> listarPrestamosDeUnUsuario(int idUsuario) {
        return prestamoRepository.listarPrestamosDeUnUsuario(idUsuario);
    }

    public List<Prestamo> listarPrestamosActivosDeUnUsuario(int idUsuario) {
        return prestamoRepository.listarPrestamosActivosDeUnUsuario(idUsuario);
    }

    public List<Prestamo> listarPrestamosDevueltosDeUnUsuario(int idUsuario) {
        return prestamoRepository.listarPrestamosDevueltosDeUnUsuario(idUsuario);
    }

    public List<Prestamo> listarPrestamosVencidosDeUnUsuario(int idUsuario) {
        return prestamoRepository.listarPrestamosVencidosDeUnUsuario(idUsuario);
    }

    public List<Prestamo> listarPrestamosBiblioteca() {
        return prestamoRepository.listarPrestamosBiblioteca();
    }

    public List<Prestamo> listarPrestamosActivosBiblioteca() {
        return prestamoRepository.listarPrestamosActivosBiblioteca();
    }

    public List<Prestamo> listarPrestamosDevueltosBiblioteca() {
        return prestamoRepository.listarPrestamosDevueltosBiblioteca();
    }

    public List<Prestamo> listarPrestamosVencidosBiblioteca() {
        return prestamoRepository.listarPrestamosVencidosBiblioteca();
    }
}
