# Clases del catálogo

```mermaid
classDiagram
    direction LR

    class Libro {
        -int id
        -String titulo
        -String autor
        -String anio
        -String edicion
        -String lugar
        -int ejemplaresTotales
        -int prestados
        -int disponibles
    }

    class EjemplarLibro {
        -int numEjemplar
        -EstadoLibro estado
        +registrarPrestamo()
        +registrarDevolucion()
        +quitarLibro()
    }

    class EstadoLibro {
        <<enumeration>>
        PRESTADO
        DISPONIBLE
        NO_DISPONIBLE
    }

    class LibroRepository {
        +guardar(Libro) boolean
        +buscarPorId(int) Libro
        +buscarPorTitulo(String) List~Libro~
        +buscarPorAutor(String) List~Libro~
        +listarTodos() List~Libro~
        +actualizar(Libro) boolean
        +eliminar(int) boolean
    }

    class LibroService {
        +registrarLibro(...) boolean
        +obtenerLibroPorId(int) Libro
        +obtenerTodosLosLibros() List~Libro~
        +actualizarLibro(...) boolean
        +eliminarLibro(int) boolean
    }

    class VerCatalogoController {
        +initialize()
        -buscar()
        -cargarCatalogo()
    }

    class AgregarLibrosController {
        -guardarLibro()
        -limpiarFormulario()
    }

    EjemplarLibro --|> Libro
    EjemplarLibro --> EstadoLibro
    LibroService --> LibroRepository
    LibroRepository --> Libro
    VerCatalogoController --> LibroRepository
    AgregarLibrosController --> LibroService
```

## Flujo principal

1. `AgregarLibrosController` pide a `LibroService` registrar un libro.
2. `LibroService` valida datos y usa `LibroRepository`.
3. `LibroRepository` guarda o consulta la tabla `libros`.
4. `VerCatalogoController` usa `LibroRepository` para llenar la tabla “Ver catálogo”.
