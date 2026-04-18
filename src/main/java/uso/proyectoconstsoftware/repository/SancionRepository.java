package uso.proyectoconstsoftware.repository;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Map;
import uso.proyectoconstsoftware.model.EstadoSancion;
import uso.proyectoconstsoftware.model.Prestamo;
import uso.proyectoconstsoftware.model.Sancion;

/**
 * Implementacion temporal en memoria para definir el contrato de sanciones.
 */
public class SancionRepository {
    private final Map<Integer, Sancion> sancionesPorId = new LinkedHashMap<>();
    private int siguienteId = 1;

    public Sancion guardar(Sancion sancion) {
        int id = sancion.getId() > 0 ? sancion.getId() : siguienteId++;
        Sancion persistida = new Sancion(
                id,
                sancion.getUsuarioId(),
                sancion.getPrestamoId(),
                sancion.getFechaInicio(),
                sancion.getDias(),
                sancion.getMotivo(),
                sancion.getEstado()
        );
        sancionesPorId.put(id, persistida);
        return persistida;
    }

    public java.util.List<Sancion> buscarSancionesActivasPorUsuario(int usuarioId) {
        LocalDate hoy = LocalDate.now();
        return sancionesPorId.values().stream()
                .filter(sancion -> sancion.getUsuarioId() == usuarioId)
                .filter(sancion -> sancion.estaActiva(hoy))
                .collect(java.util.stream.Collectors.toCollection(ArrayList::new));
    }

    public static Sancion crearPorRetraso(Prestamo prestamo, int dias, LocalDate fechaInicio) {
        return new Sancion(
                0,
                prestamo.getUsuarioId(),
                prestamo.getId(),
                fechaInicio,
                dias,
                "Retraso en la devolucion del libro",
                EstadoSancion.ACTIVA
        );
    }
}
