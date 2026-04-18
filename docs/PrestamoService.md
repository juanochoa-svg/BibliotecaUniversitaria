# PrestamoService

## Ubicacion

Clase fuente: [src/main/java/uso/proyectoconstsoftware/service/PrestamoService.java](/home/juan/Proyectoconstsoftware/src/main/java/uso/proyectoconstsoftware/service/PrestamoService.java:1)

## Proposito general

`PrestamoService` concentra la logica principal del flujo de prestamos. Su trabajo es coordinar usuarios de biblioteca, catalogo de libros, prestamos y sanciones para decidir si un prestamo puede registrarse o si una devolucion debe generar sancion.

## Atributos

## `usuarioRepository`

Ubicacion: [PrestamoService.java](/home/juan/Proyectoconstsoftware/src/main/java/uso/proyectoconstsoftware/service/PrestamoService.java:17)

### Tipo

- `private final UsuarioRepository`

### Funcion

Consultar usuarios ya registrados en biblioteca.

## `libroRepository`

Ubicacion: [PrestamoService.java](/home/juan/Proyectoconstsoftware/src/main/java/uso/proyectoconstsoftware/service/PrestamoService.java:18)

### Tipo

- `private final LibroRepository`

### Funcion

Consultar libros del catalogo local.

## `prestamoRepository`

Ubicacion: [PrestamoService.java](/home/juan/Proyectoconstsoftware/src/main/java/uso/proyectoconstsoftware/service/PrestamoService.java:19)

### Tipo

- `private final PrestamoRepository`

### Funcion

Guardar y actualizar prestamos.

## `sancionRepository`

Ubicacion: [PrestamoService.java](/home/juan/Proyectoconstsoftware/src/main/java/uso/proyectoconstsoftware/service/PrestamoService.java:20)

### Tipo

- `private final SancionRepository`

### Funcion

Consultar y guardar sanciones relacionadas con prestamos vencidos.

## Constructores

## `PrestamoService()`

Ubicacion: [PrestamoService.java](/home/juan/Proyectoconstsoftware/src/main/java/uso/proyectoconstsoftware/service/PrestamoService.java:22)

### Proposito

Crear el servicio con implementaciones reales o temporales por defecto.

### Flujo interno

1. Construye `UsuarioRepository`.
2. Construye `LibroRepository`.
3. Construye `PrestamoRepository`.
4. Construye `SancionRepository`.
5. Delega en el constructor principal.

### Observaciones

- Hoy mezcla repositorios JDBC reales con repositorios temporales en memoria.

## `PrestamoService(UsuarioRepository usuarioRepository, LibroRepository libroRepository, PrestamoRepository prestamoRepository, SancionRepository sancionRepository)`

Ubicacion: [PrestamoService.java](/home/juan/Proyectoconstsoftware/src/main/java/uso/proyectoconstsoftware/service/PrestamoService.java:30)

### Proposito

Permitir inyectar dependencias especificas.

### Utilidad

- Facilita pruebas.
- Permite sustituir implementaciones temporales por persistencia real sin cambiar la logica central.

## Metodos

## `registrarPrestamo(String matricula, int libroId)`

Ubicacion: [PrestamoService.java](/home/juan/Proyectoconstsoftware/src/main/java/uso/proyectoconstsoftware/service/PrestamoService.java:41)

### Proposito

Crear un nuevo prestamo para un usuario de biblioteca identificado por matricula.

### Parametros

- `matricula`: matricula del usuario de biblioteca.
- `libroId`: identificador del libro a prestar.

### Flujo interno

1. Busca al usuario en `UsuarioRepository`.
2. Si no existe, lanza `IllegalArgumentException`.
3. Verifica si el usuario tiene sancion activa.
4. Si tiene sancion, lanza `IllegalStateException`.
5. Busca el libro por `id`.
6. Si no existe, lanza `IllegalArgumentException`.
7. Toma la fecha actual.
8. Construye un nuevo `Prestamo` con estado `ACTIVO` y fecha limite a siete dias.
9. Guarda el prestamo en `PrestamoRepository`.
10. Devuelve el prestamo persistido.

### Valor de retorno

- Un `Prestamo` registrado.

### Observaciones

- El metodo aun no valida disponibilidad fisica de ejemplares.
- La duracion del prestamo esta codificada a siete dias.

## `devolverLibro(int prestamoId)`

Ubicacion: [PrestamoService.java](/home/juan/Proyectoconstsoftware/src/main/java/uso/proyectoconstsoftware/service/PrestamoService.java:65)

### Proposito

Registrar la devolucion de un prestamo y generar sancion si hubo retraso.

### Parametros

- `prestamoId`: identificador del prestamo a devolver.

### Flujo interno

1. Busca el prestamo por `id`.
2. Si no existe, lanza `IllegalArgumentException`.
3. Obtiene la fecha actual.
4. Marca la devolucion en el objeto `Prestamo`.
5. Actualiza el prestamo en el repositorio.
6. Si la devolucion ocurre despues de la fecha limite:
7. Consulta sanciones activas del usuario.
8. Si no hay sanciones activas, crea una por retraso de tres dias y la guarda.
9. Devuelve el prestamo actualizado.

### Valor de retorno

- El `Prestamo` ya devuelto.

### Observaciones

- La duracion de la sancion tambien esta codificada a tres dias.
- El metodo evita duplicar sanciones activas para el mismo usuario en este flujo puntual.

## `usuarioTieneSancionActiva(int usuarioId)`

Ubicacion: [PrestamoService.java](/home/juan/Proyectoconstsoftware/src/main/java/uso/proyectoconstsoftware/service/PrestamoService.java:83)

### Proposito

Comprobar si un usuario tiene sanciones activas vigentes.

### Parametros

- `usuarioId`: identificador del usuario de biblioteca.

### Flujo interno

1. Pide al repositorio las sanciones activas del usuario.
2. Recorre el resultado.
3. Confirma nuevamente con `estaActiva(LocalDate.now())`.
4. Devuelve `true` si alguna sancion sigue activa.

### Valor de retorno

- `true`: si existe al menos una sancion activa.
- `false`: si no existe ninguna.

## Dependencias usadas por la clase

- `UsuarioRepository`: consulta usuarios de biblioteca.
- `LibroRepository`: consulta el catalogo de libros.
- `PrestamoRepository`: registra y actualiza prestamos.
- `SancionRepository`: consulta y guarda sanciones.
- `Prestamo`, `Sancion`, `Libro`, `UsuarioBiblioteca`: modelos implicados en el flujo.
- `EstadoPrestamo`: enum para inicializar el estado del prestamo.
- `LocalDate`: fecha actual para prestamos, devoluciones y sanciones.

## Resumen tecnico

`PrestamoService` actua como orquestador del caso de uso de prestamos. Sus responsabilidades actuales son:

- validar que el usuario exista en biblioteca
- impedir prestamos a usuarios sancionados
- validar que el libro exista
- registrar prestamos con una fecha limite fija
- registrar devoluciones
- generar sanciones por retraso

La logica principal ya esta bien separada del controlador, aunque todavia depende de reglas fijas y de repositorios temporales para prestamos y sanciones.
