package uso.proyectoconstsoftware.repository;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import uso.proyectoconstsoftware.model.estados.EstadoPrestamo;
import uso.proyectoconstsoftware.model.Prestamo;

/**
 * Implementacion temporal en memoria para definir el contrato de prestamos.
 */
public class PrestamoRepository {
    private final Map<Integer, Prestamo> prestamosPorId = new LinkedHashMap<>();
    private int siguienteId = 1;

    public Prestamo guardar(Prestamo prestamo) {
        int id = prestamo.getIdPrestamo() > 0 ? prestamo.getIdPrestamo() : siguienteId++;
        Prestamo persistido = new Prestamo(
                id,
                prestamo.getUsuarioId(),
                prestamo.getLibroId(),
                prestamo.getNumeroDeEjemplar(),
                prestamo.getFechaPrestamo(),
                prestamo.getFechaLimite(),
                prestamo.getFechaDevolucionReal(),
                prestamo.getEstado()
        );
        prestamosPorId.put(id, persistido);
        return persistido;
    }

    public Optional<Prestamo> buscarPorId(int id) {
        return Optional.ofNullable(prestamosPorId.get(id));
    }

    public boolean actualizar(Prestamo prestamo) {
        if (!prestamosPorId.containsKey(prestamo.getIdPrestamo())) {
            return false;
        }
        prestamosPorId.put(prestamo.getIdPrestamo(), prestamo);
        return true;
    }

    public java.util.List<Prestamo> buscarActivos() {
        return prestamosPorId.values().stream()
                .filter(prestamo -> prestamo.getEstado() == EstadoPrestamo.ACTIVO)
                .collect(java.util.stream.Collectors.toCollection(ArrayList::new));
    }

    public java.util.List<Prestamo> buscarActivosPorUsuario(int usuarioId) {
        return prestamosPorId.values().stream()
                .filter(prestamo -> prestamo.getUsuarioId() == usuarioId)
                .filter(prestamo -> prestamo.getEstado() == EstadoPrestamo.ACTIVO)
                .collect(java.util.stream.Collectors.toCollection(ArrayList::new));
    }
}
