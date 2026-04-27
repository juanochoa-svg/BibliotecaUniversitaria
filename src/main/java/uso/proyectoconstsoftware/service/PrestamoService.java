package uso.proyectoconstsoftware.service;

import java.time.LocalDate;
import java.util.List;
import uso.proyectoconstsoftware.model.estados.EstadoPrestamo;
import uso.proyectoconstsoftware.model.Libro;
import uso.proyectoconstsoftware.model.Prestamo;
import uso.proyectoconstsoftware.model.Sancion;
import uso.proyectoconstsoftware.model.UsuarioBiblioteca;
import uso.proyectoconstsoftware.repository.LibroRepository;
import uso.proyectoconstsoftware.repository.PrestamoRepository;
import uso.proyectoconstsoftware.repository.SancionRepository;
import uso.proyectoconstsoftware.repository.UsuarioRepository;

/**
 * Servicio destinado a manejar reglas de negocio de prestamos.
 */
public class PrestamoService {
    private final UsuarioRepository usuarioRepository;
    private final LibroRepository libroRepository;
    private final PrestamoRepository prestamoRepository;
    private final SancionRepository sancionRepository;

    public PrestamoService() {
        this(
                new UsuarioRepository(),
                new LibroRepository(),
                new PrestamoRepository(),
                new SancionRepository()
        );
    }

    public PrestamoService(
            UsuarioRepository usuarioRepository,
            LibroRepository libroRepository,
            PrestamoRepository prestamoRepository,
            SancionRepository sancionRepository
    ) {
        this.usuarioRepository = usuarioRepository;
        this.libroRepository = libroRepository;
        this.prestamoRepository = prestamoRepository;
        this.sancionRepository = sancionRepository;
    }

    public Prestamo registrarPrestamo(String matricula, int libroId, int numeroDeEjemplar) {
        UsuarioBiblioteca usuario = usuarioRepository.buscarPorMatricula(matricula)
                .orElseThrow(() -> new IllegalArgumentException("No existe un usuario con esa matricula."));

        if (usuarioTieneSancionActiva(usuario.getIdUsuarioBiblioteca())) {
            throw new IllegalStateException("El usuario tiene una sancion activa.");
        }

        Libro libro = libroRepository.buscarPorId(libroId);
        if (libro == null) {
            throw new IllegalArgumentException("No existe un libro con ese id.");
        }

        LocalDate hoy = LocalDate.now();
        Prestamo prestamo = new Prestamo(
                0,
                usuario.getIdUsuarioBiblioteca(),
                libro.getId(),
                numeroDeEjemplar,
                hoy,
                hoy.plusDays(7),
                null,
                EstadoPrestamo.ACTIVO
        );

        return prestamoRepository.guardar(prestamo);
    }

    public Prestamo devolverLibro(int prestamoId) {
        Prestamo prestamo = prestamoRepository.buscarPorId(prestamoId)
                .orElseThrow(() -> new IllegalArgumentException("No existe un prestamo con ese id."));

        LocalDate hoy = LocalDate.now();
        prestamo.registrarDevolucion(hoy);
        prestamoRepository.actualizar(prestamo);

        if (hoy.isAfter(prestamo.getFechaLimite())) {
            List<Sancion> sanciones = sancionRepository.buscarSancionesActivasPorUsuario(prestamo.getUsuarioId());
            if (sanciones.isEmpty()) {
                sancionRepository.guardar(SancionRepository.crearPorRetraso(prestamo, 3, hoy));
            }
        }

        return prestamo;
    }

    public boolean usuarioTieneSancionActiva(int usuarioId) {
        return sancionRepository.buscarSancionesActivasPorUsuario(usuarioId).stream()
                .anyMatch(sancion -> sancion.estaActiva(LocalDate.now()));
    }
}
