# Clase `LibroService`

## Atributos

```java
private final LibroRepository libroRepository;
```

## Ubicación de las clases

**Clase `LibroRepository`:**

```text
uso.proyectoconstsoftware.repository
```

**Clase `Libro`:**

```text
uso.proyectoconstsoftware.model
```

## Constructores

```java
public LibroService() {
    this(new LibroRepository());
}
```

Llama al otro constructor que se encuentra en la misma clase:

```java
public LibroService(LibroRepository libroRepository) {
    this.libroRepository = libroRepository;
}
```

Entonces, el constructor sin parámetros crea un `LibroRepository` y delega la inicialización de la dependencia al constructor principal.

## Métodos

### 1. `registrarLibro(String titulo, String autor, String anio, String edicion, String lugar)`

```java
public boolean registrarLibro(String titulo, String autor, String anio, String edicion, String lugar) {
    return registrarLibro(titulo, autor, anio, edicion, lugar, 1, 0, 1);
}
```

Este método recibe los datos básicos de un libro. No realiza directamente el registro, sino que llama al método sobrecargado de la misma clase y le agrega valores por defecto para el catálogo:

- `1` ejemplar total,
- `0` prestados,
- `1` disponible.

El resultado será el mismo valor `boolean` que devuelva el método sobrecargado.

### 2. `registrarLibro(...)` con datos de catálogo

```java
public boolean registrarLibro(
        String titulo,
        String autor,
        String anio,
        String edicion,
        String lugar,
        int ejemplaresTotales,
        int prestados,
        int disponibles) {
    if (titulo == null || titulo.isBlank()) {
        return false;
    }

    if (autor == null || autor.isBlank()) {
        return false;
    }

    if (!conteosValidos(ejemplaresTotales, prestados, disponibles)) {
        return false;
    }

    Libro libro = new Libro(titulo, autor, anio, edicion, lugar, ejemplaresTotales, prestados, disponibles);
    return libroRepository.guardar(libro);
}
```

Primero valida que `titulo` y `autor` no sean nulos ni estén en blanco. Si alguno de esos valores no es válido, retorna `false`.

Después valida los datos numéricos del catálogo mediante `conteosValidos(...)`. Esto evita registrar cantidades negativas o inconsistentes.

Si todo es correcto, crea un objeto `Libro` con la información recibida y llama al método `guardar(...)` del `LibroRepository`. El método retorna `true` si el repositorio pudo guardar el libro y `false` si no fue posible.

### 3. `obtenerLibroPorId(int id)`

```java
public Libro obtenerLibroPorId(int id) {
    if (id <= 0) {
        return null;
    }

    return libroRepository.buscarPorId(id);
}
```

Verifica que el `id` sea mayor que cero. Si no lo es, retorna `null` porque no tiene sentido buscar un libro con un identificador inválido.

Si el `id` es válido, llama al método `buscarPorId(...)` de `LibroRepository` y retorna el libro encontrado. Si el repositorio no encuentra coincidencias, también se retornará `null`.

### 4. `obtenerTodosLosLibros()`

```java
public List<Libro> obtenerTodosLosLibros() {
    return libroRepository.listarTodos();
}
```

Este método no recibe parámetros. Su responsabilidad es pedir al repositorio todos los libros registrados.

El valor de retorno es una lista de objetos `Libro`. Si no hay libros registrados, lo normal es que se devuelva una lista vacía.

### 5. `actualizarLibro(...)` con datos básicos

```java
public boolean actualizarLibro(int id, String titulo, String autor, String anio, String edicion, String lugar) {
    return actualizarLibro(id, titulo, autor, anio, edicion, lugar, 1, 0, 1);
}
```

Este método funciona como una versión corta para actualizar un libro. Recibe los datos bibliográficos básicos y llama al método sobrecargado agregando los valores por defecto del catálogo.

### 6. `actualizarLibro(...)` con datos de catálogo

```java
public boolean actualizarLibro(
        int id,
        String titulo,
        String autor,
        String anio,
        String edicion,
        String lugar,
        int ejemplaresTotales,
        int prestados,
        int disponibles) {
    if (id <= 0) {
        return false;
    }

    if (titulo == null || titulo.isBlank()) {
        return false;
    }

    if (autor == null || autor.isBlank()) {
        return false;
    }

    if (!conteosValidos(ejemplaresTotales, prestados, disponibles)) {
        return false;
    }

    Libro libro = new Libro(id, titulo, autor, anio, edicion, lugar, ejemplaresTotales, prestados, disponibles);
    return libroRepository.actualizar(libro);
}
```

Primero valida el identificador. Si `id` es menor o igual a cero, retorna `false`.

Luego valida que `titulo` y `autor` tengan contenido. Después revisa que los conteos del catálogo sean correctos.

Si todas las validaciones pasan, crea un objeto `Libro` con el `id` recibido y delega la actualización al repositorio.

### 7. `eliminarLibro(int id)`

```java
public boolean eliminarLibro(int id) {
    if (id <= 0) {
        return false;
    }

    return libroRepository.eliminar(id);
}
```

Verifica que el `id` sea válido. Si no lo es, retorna `false`.

Si el `id` es correcto, llama al método `eliminar(...)` del repositorio y devuelve el resultado de esa operación.

### 8. `conteosValidos(int ejemplaresTotales, int prestados, int disponibles)`

```java
private boolean conteosValidos(int ejemplaresTotales, int prestados, int disponibles) {
    if (ejemplaresTotales < 0 || prestados < 0 || disponibles < 0) {
        return false;
    }

    return prestados + disponibles == ejemplaresTotales;
}
```

Este método privado valida las cantidades usadas en el catálogo.

Primero revisa que ninguno de los valores sea negativo. Después verifica que la suma de libros prestados y disponibles sea igual al total de ejemplares.
