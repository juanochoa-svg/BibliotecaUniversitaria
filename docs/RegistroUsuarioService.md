# Clase `RegistroUsuarioService`

## Atributos

```java
private final EstudianteRepository estudianteRepository;
private final UsuarioRepository usuarioRepository;
```

## Ubicación de las clases

**Clase `EstudianteRepository`:**

```text
uso.proyectoconstsoftware.repository.universidad
```

**Clase `UsuarioRepository`:**

```text
uso.proyectoconstsoftware.repository.biblioteca
```

## Constructores

```java
public RegistroUsuarioService() {
    this(new EstudianteRepository(), new UsuarioRepository());
}
```

Llama al otro constructor que se encuentra en la misma clase:

```java
public RegistroUsuarioService(EstudianteRepository estudianteRepository, UsuarioRepository usuarioRepository) {
    this.estudianteRepository = estudianteRepository;
    this.usuarioRepository = usuarioRepository;
}
```

Entonces, el constructor sin parámetros delega la tarea de inicializar los **atributos** o **dependencias** al constructor principal.

## Métodos

### 1. `buscarEstudiantesPorNombre(String texto)`

```java
public List<EstudianteUniversidad> buscarEstudiantesPorNombre(String texto) {
    if (texto == null || texto.isBlank()) {
        throw new IllegalArgumentException("Debes capturar un criterio de búsqueda.");
    }

    return estudianteRepository.buscarPorNombre(texto.trim());
}
```

Verifica que el parámetro `texto` no sea nulo ni esté en blanco. Si lo es, se lanzará una excepción.

En caso de que sí contenga un valor válido, se invocará al método `buscarPorNombre` de la clase `EstudianteRepository` con el parámetro `texto` ya limpio mediante `trim()`, lo cual elimina espacios al inicio y al final de la cadena. El método retornará el valor que devuelva el repositorio.

Ese valor será una lista de objetos de tipo `EstudianteUniversidad`, es decir, la lista de los alumnos que coincidan con la búsqueda realizada. Si no hay coincidencias, lo normal es que se devuelva una lista vacía, salvo que el repositorio haya sido programado de otra forma.

### 2. `registrarDesdeMatricula(String matricula)`

```java
public UsuarioBiblioteca registrarDesdeMatricula(String matricula) {
    if (matricula == null || matricula.isBlank()) {
        throw new IllegalArgumentException("La matrícula es obligatoria.");
    }

    EstudianteUniversidad estudiante = estudianteRepository.buscarPorMatricula(matricula.trim())
            .orElseThrow(() -> new IllegalArgumentException("El estudiante no existe en la base universitaria."));

    return registrarDesdeEstudiante(estudiante);
}
```

Verifica que el parámetro `matricula` no sea nulo ni esté en blanco. En caso de que lo esté, lanzará una excepción.

Si el parámetro contiene un valor válido, entonces se creará una variable de tipo `EstudianteUniversidad` llamada `estudiante`.

```java
EstudianteUniversidad estudiante = estudianteRepository.buscarPorMatricula(matricula.trim())
        .orElseThrow(() -> new IllegalArgumentException("El estudiante no existe en la base universitaria."));
```

#### Significado

**`.buscarPorMatricula(matricula.trim())`**: es un método de la clase `EstudianteRepository` que devuelve un `Optional<EstudianteUniversidad>`. Eso significa que puede traer un estudiante o venir vacío si no se encontró ninguno. Además, `trim()` elimina espacios al inicio y al final de la matrícula antes de realizar la búsqueda.

**`.orElseThrow(() -> new IllegalArgumentException("El estudiante no existe en la base universitaria."));`**: si el `Optional` contiene un estudiante, ese valor se asigna a la variable `estudiante`. Si el `Optional` está vacío, se lanzará la excepción indicada.

Si se le asigna un valor a `estudiante`, se retornará el valor que devuelva el método `registrarDesdeEstudiante(estudiante)`, que se encuentra en la misma clase. El valor de retorno es de tipo `UsuarioBiblioteca`.

En otras palabras, si se quiere registrar a un estudiante en la biblioteca a partir de su matrícula, el método primero busca esa matrícula en la base de datos de la universidad y, si la encuentra, llama a otro método que lo registrará en la base de datos de la biblioteca.

### 3. `registrarDesdeEstudiante(EstudianteUniversidad estudiante)`

```java
public UsuarioBiblioteca registrarDesdeEstudiante(EstudianteUniversidad estudiante) {
    if (estudiante == null) {
        throw new IllegalArgumentException("Debes seleccionar un estudiante.");
    }

    if (estudiante.getMateriasInscritas() <= 0) {
        throw new IllegalArgumentException("El estudiante debe tener al menos una materia inscrita.");
    }

    if (usuarioRepository.existePorMatricula(estudiante.getMatricula())) {
        throw new IllegalStateException("El estudiante ya está registrado en biblioteca.");
    }

    UsuarioBiblioteca usuario = new UsuarioBiblioteca(
            0,
            estudiante.getIdEstudianteUniversidad(),
            estudiante.getMatricula(),
            true,
            LocalDate.now()
    );

    return usuarioRepository.guardar(usuario);
}
```

Primero verifica que el objeto `estudiante` no sea `null`. Si lo es, lanza una excepción porque no se puede registrar un estudiante inexistente.

Después valida que el estudiante tenga al menos una materia inscrita. Si `getMateriasInscritas()` es menor o igual a cero, se lanza una `IllegalArgumentException`.

Luego valida si el estudiante ya está registrado en la biblioteca mediante el método `existePorMatricula(...)` del `UsuarioRepository`. Si ya existe un registro con esa matrícula, se lanza una `IllegalStateException`.

Si el estudiante es válido y todavía no está registrado, entonces se crea un nuevo objeto `UsuarioBiblioteca` con los datos necesarios:

- `0` como identificador inicial,
- el identificador del estudiante universitario,
- la matrícula,
- el valor `true` para indicar que el usuario está activo,
- y `LocalDate.now()` para guardar la fecha actual.

Finalmente, el método retorna el valor que devuelva `usuarioRepository.guardar(usuario)`, es decir, el usuario ya guardado en la base de datos de la biblioteca.
