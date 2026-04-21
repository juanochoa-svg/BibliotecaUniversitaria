# Clases de préstamos y sanciones

```mermaid
classDiagram
    direction LR

    class Prestamo {
        -int id
        -int usuarioId
        -int libroId
        -LocalDate fechaPrestamo
        -LocalDate fechaLimite
        -LocalDate fechaDevolucionReal
        -EstadoPrestamo estado
        +estaVencido(LocalDate) boolean
        +registrarDevolucion(LocalDate)
        +marcarComoVencido(LocalDate)
    }

    class Sancion {
        -int id
        -int usuarioId
        -int prestamoId
        -LocalDate fechaInicio
        -int dias
        -String motivo
        -EstadoSancion estado
        +getFechaFin() LocalDate
        +estaActiva(LocalDate) boolean
        +marcarCumplida(LocalDate)
    }

    class EstadoPrestamo {
        <<enumeration>>
        ACTIVO
        DEVUELTO
        VENCIDO
    }

    class EstadoSancion {
        <<enumeration>>
        ACTIVA
        CUMPLIDA
    }

    class PrestamoRepository {
        +guardar(Prestamo) Prestamo
        +buscarPorId(int) Optional~Prestamo~
        +actualizar(Prestamo) boolean
        +buscarActivos() List~Prestamo~
        +buscarActivosPorUsuario(int) List~Prestamo~
    }

    class SancionRepository {
        +guardar(Sancion) Sancion
        +buscarSancionesActivasPorUsuario(int) List~Sancion~
        +crearPorRetraso(Prestamo, int, LocalDate) Sancion
    }

    class PrestamoService {
        +registrarPrestamo(String, int) Prestamo
        +devolverLibro(int) Prestamo
        +usuarioTieneSancionActiva(int) boolean
    }

    Prestamo --> EstadoPrestamo
    Sancion --> EstadoSancion
    Sancion --> Prestamo : prestamoId
    PrestamoRepository --> Prestamo
    SancionRepository --> Sancion
    PrestamoService --> PrestamoRepository
    PrestamoService --> SancionRepository
    PrestamoService --> Prestamo
    PrestamoService --> Sancion
```

## Nota

`PrestamoRepository` y `SancionRepository` actualmente guardan datos en memoria. Todavía no tienen tablas persistidas en PostgreSQL.
