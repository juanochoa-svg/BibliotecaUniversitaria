# LibroService

## Ubicacion

Clase fuente: [src/main/java/uso/proyectoconstsoftware/service/LibroService.java](/home/juan/Proyectoconstsoftware/src/main/java/uso/proyectoconstsoftware/service/LibroService.java:1)

## Proposito general

`LibroService` concentra reglas de negocio sencillas antes de delegar operaciones al repositorio. Su papel es validar entradas basicas y decidir si una operacion debe continuar o no.

## Atributos

## `libroRepository`

Ubicacion: [LibroService.java](/home/juan/Proyectoconstsoftware/src/main/java/uso/proyectoconstsoftware/service/LibroService.java:10)

### Tipo

- `private final LibroRepository`

### Funcion

Es la dependencia que realmente ejecuta las operaciones de persistencia en la base de datos.

### Por que es `final`

- Se asigna una sola vez en el constructor.
- Garantiza que el servicio siempre tenga un repositorio valido durante su ciclo de vida.

## Constructores

## `LibroService()`

Ubicacion: [LibroService.java](/home/juan/Proyectoconstsoftware/src/main/java/uso/proyectoconstsoftware/service/LibroService.java:12)

### Proposito

Crea el servicio con un repositorio real de produccion.

### Flujo interno

1. Llama al otro constructor.
2. Le pasa `new LibroRepository()`.

### Uso tipico

Se usa cuando la aplicacion normal necesita trabajar con la base real.

## `LibroService(LibroRepository libroRepository)`

Ubicacion: [LibroService.java](/home/juan/Proyectoconstsoftware/src/main/java/uso/proyectoconstsoftware/service/LibroService.java:16)

### Proposito

Permite inyectar un repositorio especifico.

### Utilidad

- Facilita pruebas unitarias con mocks.
- Permite cambiar la implementacion del repositorio sin tocar la logica del servicio.

## Metodos

## `registrarLibro(String titulo, String autor, String anio, String edicion, String lugar)`

Ubicacion: [LibroService.java](/home/juan/Proyectoconstsoftware/src/main/java/uso/proyectoconstsoftware/service/LibroService.java:20)

### Proposito

Valida datos minimos y registra un nuevo libro.

### Parametros

- `titulo`: nombre del libro.
- `autor`: autor del libro.
- `anio`: anio de publicacion.
- `edicion`: numero o descripcion de la edicion.
- `lugar`: lugar de publicacion o referencia equivalente.

### Flujo interno

1. Verifica que `titulo` no sea `null` ni una cadena vacia.
2. Verifica que `autor` no sea `null` ni vacio.
3. Si alguna validacion falla, devuelve `false`.
4. Si todo es valido, crea un nuevo `Libro`.
5. Llama a `libroRepository.guardar(libro)`.
6. Devuelve exactamente lo que responda el repositorio.

### Valor de retorno

- `true`: si el libro fue guardado.
- `false`: si faltan datos obligatorios o si el repositorio no pudo guardar.

### Observaciones

- Solo valida `titulo` y `autor`.
- `anio`, `edicion` y `lugar` pueden llegar vacios.
- No transforma ni limpia espacios mas alla de `isBlank()`.

## `obtenerLibroPorId(int id)`

Ubicacion: [LibroService.java](/home/juan/Proyectoconstsoftware/src/main/java/uso/proyectoconstsoftware/service/LibroService.java:33)

### Proposito

Recupera un libro por identificador, aplicando una validacion basica previa.

### Parametros

- `id`: identificador del libro.

### Flujo interno

1. Revisa si `id <= 0`.
2. Si no es valido, devuelve `null`.
3. Si es valido, delega en `libroRepository.buscarPorId(id)`.

### Valor de retorno

- Un `Libro` si existe y el `id` es valido.
- `null` si el `id` no es valido o si el repositorio no encuentra nada.

### Observaciones

- La validacion del servicio evita llamadas innecesarias a la base para ids imposibles.

## `obtenerTodosLosLibros()`

Ubicacion: [LibroService.java](/home/juan/Proyectoconstsoftware/src/main/java/uso/proyectoconstsoftware/service/LibroService.java:41)

### Proposito

Pedir al repositorio la lista completa de libros.

### Flujo interno

1. Llama a `libroRepository.listarTodos()`.
2. Devuelve el resultado sin transformarlo.

### Valor de retorno

- `List<Libro>` con cero o mas elementos.

### Observaciones

- Este metodo no agrega reglas de negocio adicionales; solo expone la capacidad del repositorio.

## `actualizarLibro(int id, String titulo, String autor, String anio, String edicion, String lugar)`

Ubicacion: [LibroService.java](/home/juan/Proyectoconstsoftware/src/main/java/uso/proyectoconstsoftware/service/LibroService.java:45)

### Proposito

Validar datos minimos y actualizar un libro existente.

### Parametros

- `id`: identificador del libro que se quiere modificar.
- `titulo`: nuevo titulo.
- `autor`: nuevo autor.
- `anio`: nuevo anio.
- `edicion`: nueva edicion.
- `lugar`: nuevo lugar.

### Flujo interno

1. Valida que `id` sea mayor a cero.
2. Valida que `titulo` no sea `null` ni blanco.
3. Valida que `autor` no sea `null` ni blanco.
4. Si alguna validacion falla, devuelve `false`.
5. Construye un objeto `Libro` con `id` y nuevos valores.
6. Llama a `libroRepository.actualizar(libro)`.
7. Devuelve el resultado del repositorio.

### Valor de retorno

- `true`: si la actualizacion se hizo.
- `false`: si los datos son invalidos o el repositorio no actualizo nada.

### Observaciones

- El servicio no confirma si el libro existe antes de actualizar; eso lo resuelve la base al afectar o no filas.

## `eliminarLibro(int id)`

Ubicacion: [LibroService.java](/home/juan/Proyectoconstsoftware/src/main/java/uso/proyectoconstsoftware/service/LibroService.java:62)

### Proposito

Eliminar un libro por `id`, aplicando una validacion previa.

### Parametros

- `id`: identificador del libro a eliminar.

### Flujo interno

1. Revisa si `id <= 0`.
2. Si es invalido, devuelve `false`.
3. Si es valido, llama a `libroRepository.eliminar(id)`.

### Valor de retorno

- `true`: si se elimino el registro.
- `false`: si el `id` es invalido o si no hubo eliminacion real.

### Observaciones

- Este metodo solo protege contra ids invalidos; no contiene reglas extras de autorizacion ni confirmacion.

## Dependencias usadas por la clase

- `Libro`: se usa para construir objetos antes de enviarlos al repositorio.
- `LibroRepository`: dependencia principal para acceder a persistencia.
- `List`: tipo de retorno para colecciones de libros.

## Resumen tecnico

`LibroService` es una capa intermedia entre la interfaz y el repositorio. Su valor actual esta en:

- aplicar validaciones basicas
- evitar llamadas inutiles con ids invalidos
- construir objetos `Libro`
- centralizar el acceso al repositorio

Hoy su logica de negocio es ligera, pero ya marca una separacion correcta de responsabilidades.
