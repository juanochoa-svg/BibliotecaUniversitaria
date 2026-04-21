# Diagramas del proyecto

Este documento contiene los diagramas principales del sistema de biblioteca universitaria.

## Diagrama de clases

```mermaid
classDiagram
    direction LR

    class BibliotecaUniversitaria {
        +start(Stage primaryStage)
        +main(String[] args)
    }

    class Navegador {
        +cambiarVista(ActionEvent event, String rutaFXML, String titulo)
        +cambiarVista(Stage stage, String rutaFXML, String titulo)
    }

    class ConexionBD {
        -String ARCHIVO_CONFIGURACION
        -String URL_POR_DEFECTO
        -Properties PROPIEDADES
        +obtenerConexion() Connection
        +obtenerConexion(String claveUrl, String claveEntornoUrl, String claveUsuario, String claveEntornoUsuario, String clavePassword, String claveEntornoPassword, String urlPorDefecto) Connection
    }

    class ConexionBibliotecaBD {
        +obtenerConexion() Connection
    }

    class ConexionUniversidadBD {
        +obtenerConexion() Connection
    }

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
        +getId() int
        +setId(int id)
        +getTitulo() String
        +getAutor() String
        +getAnio() String
        +getEdicion() String
        +getLugar() String
        +getEjemplaresTotales() int
        +getPrestados() int
        +getDisponibles() int
    }

    class EjemplarLibro {
        -int numEjemplar
        -EstadoLibro estado
        +registrarPrestamo() EstadoLibro
        +registrarDevolucion() EstadoLibro
        +quitarLibro() EstadoLibro
    }

    class UsuarioBiblioteca {
        -int idUsuarioBiblioteca
        -int idEstudianteUniversidad
        -String matricula
        -boolean activo
        -LocalDate fechaRegistro
        +getIdUsuarioBiblioteca() int
        +getIdEstudianteUniversidad() int
        +getMatricula() String
        +isActivo() boolean
        +getFechaRegistro() LocalDate
    }

    class EstudianteUniversidad {
        -int idEstudianteUniversidad
        -String matricula
        -String nombre
        -String apellidoPaterno
        -String apellidoMaterno
        -String plantel
        -int materiasInscritas
        -String correo
        +getNombreCompleto() String
    }

    class Prestamo {
        -int id
        -int usuarioId
        -int libroId
        -LocalDate fechaPrestamo
        -LocalDate fechaLimite
        -LocalDate fechaDevolucionReal
        -EstadoPrestamo estado
        +estaVencido(LocalDate hoy) boolean
        +registrarDevolucion(LocalDate fechaDevolucion)
        +marcarComoVencido(LocalDate hoy)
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
        +estaActiva(LocalDate hoy) boolean
        +marcarCumplida(LocalDate hoy)
    }

    class EstadoLibro {
        <<enumeration>>
        PRESTADO
        DISPONIBLE
        NO_DISPONIBLE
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

    class LibroRepository {
        +guardar(Libro libro) boolean
        +buscarPorId(int id) Libro
        +buscarPorTitulo(String titulo) List~Libro~
        +buscarPorAutor(String autor) List~Libro~
        +listarTodos() List~Libro~
        +actualizar(Libro libro) boolean
        +eliminar(int id) boolean
    }

    class UsuarioRepository {
        +guardar(UsuarioBiblioteca usuario) UsuarioBiblioteca
        +buscarPorId(int id) Optional~UsuarioBiblioteca~
        +buscarPorMatricula(String matricula) Optional~UsuarioBiblioteca~
        +existePorMatricula(String matricula) boolean
        +listarTodos() List~UsuarioBiblioteca~
    }

    class EstudianteRepository {
        +listarTodos() List~EstudianteUniversidad~
        +buscarPorId(int idUniversidad) Optional~EstudianteUniversidad~
        +buscarPorMatricula(String matricula) Optional~EstudianteUniversidad~
        +buscarPorNombre(String texto) List~EstudianteUniversidad~
    }

    class PrestamoRepository {
        -Map~Integer, Prestamo~ prestamosPorId
        -int siguienteId
        +guardar(Prestamo prestamo) Prestamo
        +buscarPorId(int id) Optional~Prestamo~
        +actualizar(Prestamo prestamo) boolean
        +buscarActivos() List~Prestamo~
        +buscarActivosPorUsuario(int usuarioId) List~Prestamo~
    }

    class SancionRepository {
        -Map~Integer, Sancion~ sancionesPorId
        -int siguienteId
        +guardar(Sancion sancion) Sancion
        +buscarSancionesActivasPorUsuario(int usuarioId) List~Sancion~
        +crearPorRetraso(Prestamo prestamo, int dias, LocalDate fechaInicio) Sancion
    }

    class LibroService {
        -LibroRepository libroRepository
        +registrarLibro(...) boolean
        +obtenerLibroPorId(int id) Libro
        +obtenerTodosLosLibros() List~Libro~
        +actualizarLibro(...) boolean
        +eliminarLibro(int id) boolean
    }

    class RegistroUsuarioService {
        -EstudianteRepository estudianteRepository
        -UsuarioRepository usuarioRepository
        +buscarEstudiantesPorNombre(String texto) List~EstudianteUniversidad~
        +registrarDesdeMatricula(String matricula) UsuarioBiblioteca
        +registrarDesdeEstudiante(EstudianteUniversidad estudiante) UsuarioBiblioteca
    }

    class PrestamoService {
        -UsuarioRepository usuarioRepository
        -LibroRepository libroRepository
        -PrestamoRepository prestamoRepository
        -SancionRepository sancionRepository
        +registrarPrestamo(String matricula, int libroId) Prestamo
        +devolverLibro(int prestamoId) Prestamo
        +usuarioTieneSancionActiva(int usuarioId) boolean
    }

    class AdministradorController
    class AgregarLibrosController
    class AgregarUsuariosController
    class BaseDatosUsuariosController
    class IniciarSesionController
    class PaginaPrincipalController
    class VerCatalogoController

    EjemplarLibro --|> Libro
    EjemplarLibro --> EstadoLibro
    Prestamo --> EstadoPrestamo
    Sancion --> EstadoSancion
    Prestamo --> UsuarioBiblioteca : usuarioId
    Prestamo --> Libro : libroId
    Sancion --> UsuarioBiblioteca : usuarioId
    Sancion --> Prestamo : prestamoId
    UsuarioBiblioteca --> EstudianteUniversidad : idEstudianteUniversidad

    LibroRepository --> Libro
    LibroRepository --> ConexionBibliotecaBD
    UsuarioRepository --> UsuarioBiblioteca
    UsuarioRepository --> ConexionBibliotecaBD
    EstudianteRepository --> EstudianteUniversidad
    EstudianteRepository --> ConexionUniversidadBD
    PrestamoRepository --> Prestamo
    SancionRepository --> Sancion

    LibroService --> LibroRepository
    RegistroUsuarioService --> EstudianteRepository
    RegistroUsuarioService --> UsuarioRepository
    PrestamoService --> UsuarioRepository
    PrestamoService --> LibroRepository
    PrestamoService --> PrestamoRepository
    PrestamoService --> SancionRepository

    AgregarLibrosController --> LibroService
    AgregarUsuariosController --> EstudianteRepository
    AgregarUsuariosController --> RegistroUsuarioService
    BaseDatosUsuariosController --> UsuarioRepository
    BaseDatosUsuariosController --> EstudianteRepository
    VerCatalogoController --> LibroRepository
    AdministradorController --> Navegador
    IniciarSesionController --> Navegador
    PaginaPrincipalController --> Navegador
    BibliotecaUniversitaria --> Navegador

    ConexionBibliotecaBD --> ConexionBD
    ConexionUniversidadBD --> ConexionBD
```

## Diagrama entidad-relación

```mermaid
erDiagram
    ESTUDIANTES {
        int id PK
        varchar matricula UK
        varchar nombre
        varchar apellido_paterno
        varchar apellido_materno
        varchar plantel
        int materias_inscritas
        varchar correo UK
    }

    USUARIOS_BIBLIOTECA {
        int id PK
        int estudiante_id_universidad
        varchar matricula UK
        boolean activo
        date fecha_registro
    }

    LIBROS {
        int id PK
        varchar titulo
        varchar autor
        varchar anio
        varchar edicion
        varchar lugar
        int ejemplares_totales
        int prestados
        int disponibles
    }

    PRESTAMOS {
        int id PK
        int usuario_id FK
        int libro_id FK
        date fecha_prestamo
        date fecha_limite
        date fecha_devolucion_real
        varchar estado
    }

    SANCIONES {
        int id PK
        int usuario_id FK
        int prestamo_id FK
        date fecha_inicio
        int dias
        varchar motivo
        varchar estado
    }

    ESTUDIANTES ||--o| USUARIOS_BIBLIOTECA : "se registra como"
    USUARIOS_BIBLIOTECA ||--o{ PRESTAMOS : "realiza"
    LIBROS ||--o{ PRESTAMOS : "se presta en"
    USUARIOS_BIBLIOTECA ||--o{ SANCIONES : "recibe"
    PRESTAMOS ||--o{ SANCIONES : "puede generar"
```

Notas:

- `ESTUDIANTES` pertenece a la base `universidad`.
- `USUARIOS_BIBLIOTECA` y `LIBROS` pertenecen a la base `libros`.
- `PRESTAMOS` y `SANCIONES` están modelados en Java, pero sus repositorios actuales son en memoria; el diagrama muestra la relación lógica de dominio si se persistieran en PostgreSQL.
- La relación entre `USUARIOS_BIBLIOTECA.estudiante_id_universidad` y `ESTUDIANTES.id` cruza bases de datos, por lo que en PostgreSQL local no se declara como foreign key directa.

## Diagrama de paquetes

```mermaid
flowchart LR
    app["uso.proyectoconstsoftware.app"]
    controller["uso.proyectoconstsoftware.controller"]
    service["uso.proyectoconstsoftware.service"]
    repository["uso.proyectoconstsoftware.repository"]
    repoBiblioteca["uso.proyectoconstsoftware.repository.biblioteca"]
    repoUniversidad["uso.proyectoconstsoftware.repository.universidad"]
    model["uso.proyectoconstsoftware.model"]
    modelBiblioteca["uso.proyectoconstsoftware.model.biblioteca"]
    modelUniversidad["uso.proyectoconstsoftware.model.universidad"]
    util["uso.proyectoconstsoftware.util"]
    resources["src/main/resources/uso/proyectoconstsoftware/view"]
    scripts["scripts"]

    app --> util
    app --> resources

    controller --> service
    controller --> repository
    controller --> repoBiblioteca
    controller --> repoUniversidad
    controller --> model
    controller --> modelBiblioteca
    controller --> modelUniversidad
    controller --> util
    controller --> resources

    service --> repository
    service --> repoBiblioteca
    service --> repoUniversidad
    service --> model
    service --> modelBiblioteca
    service --> modelUniversidad

    repository --> model
    repository --> util
    repoBiblioteca --> modelBiblioteca
    repoBiblioteca --> util
    repoUniversidad --> modelUniversidad
    repoUniversidad --> util

    model --> modelBiblioteca
    model --> modelUniversidad

    util --> resources
    scripts -.-> repoBiblioteca
    scripts -.-> repoUniversidad
    scripts -.-> repository
```

Resumen por paquete:

- `app`: punto de entrada JavaFX.
- `controller`: controladores asociados a las vistas FXML.
- `service`: reglas de negocio y coordinación entre repositorios.
- `repository`: acceso a datos de catálogo, préstamos y sanciones.
- `repository.biblioteca`: acceso a usuarios registrados en biblioteca.
- `repository.universidad`: acceso a estudiantes institucionales.
- `model`: entidades y enumeraciones principales del dominio.
- `model.biblioteca`: entidad de usuario registrado en biblioteca.
- `model.universidad`: entidad de estudiante institucional.
- `util`: navegación JavaFX y conexiones JDBC.
- `resources/view`: vistas FXML.
- `scripts`: creación/carga de tablas y datos iniciales.
