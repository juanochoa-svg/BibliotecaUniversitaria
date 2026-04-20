# Clase `AgregarUsuariosController`

## Atributos

```java
private static final String CATEGORIA_MATRICULA = "Matrícula";
private static final String CATEGORIA_NOMBRE = "Nombre";
private static final Collator ORDEN_TEXTO = Collator.getInstance(Locale.forLanguageTag("es-MX"));
private final EstudianteRepository estudianteRepository = new EstudianteRepository();
```

También contiene campos y columnas conectados al archivo FXML:

```java
@FXML
private ComboBox<String> comboCategoria;
private TextField campoBusqueda;
private TableView<EstudianteUniversidad> tablaEstudiantes;
private TableColumn<EstudianteUniversidad, Integer> columnaId;
```

## Ubicación de las clases

**Clase `EstudianteRepository`:**

```text
uso.proyectoconstsoftware.repository.universidad
```

**Clase `EstudianteUniversidad`:**

```text
uso.proyectoconstsoftware.model.universidad
```

## Constructores

La clase no declara un constructor propio. Java usa un constructor por defecto:

```java
public AgregarUsuariosController() {
}
```

Al crear el controlador también se crea un `EstudianteRepository`.

## Métodos

### 1. `initialize()`

```java
@FXML
public void initialize() {
    comboCategoria.setItems(FXCollections.observableArrayList(CATEGORIA_MATRICULA, CATEGORIA_NOMBRE));
    comboCategoria.getSelectionModel().select(CATEGORIA_NOMBRE);

    columnaId.setCellValueFactory(new PropertyValueFactory<>("idEstudianteUniversidad"));
    columnaMatricula.setCellValueFactory(new PropertyValueFactory<>("matricula"));
    columnaApellidoPaterno.setCellValueFactory(new PropertyValueFactory<>("apellidoPaterno"));
    columnaApellidoMaterno.setCellValueFactory(new PropertyValueFactory<>("apellidoMaterno"));
    columnaNombre.setCellValueFactory(new PropertyValueFactory<>("nombre"));
    columnaPlantel.setCellValueFactory(new PropertyValueFactory<>("plantel"));
    columnaMateriasInscritas.setCellValueFactory(new PropertyValueFactory<>("materiasInscritas"));
    columnaCorreo.setCellValueFactory(new PropertyValueFactory<>("correo"));

    configurarOrdenamiento();
    cargarEstudiantes();
}
```

Inicializa el combo de categorías y selecciona `Nombre` como valor por defecto.

También enlaza cada columna de la tabla con una propiedad del modelo `EstudianteUniversidad`.

Finalmente configura el ordenamiento de columnas y carga todos los estudiantes desde la base universitaria.

### 2. `buscar()`

```java
@FXML
private void buscar() {
    String categoria = comboCategoria.getValue();
    String texto = campoBusqueda.getText();

    if (texto == null || texto.isBlank()) {
        cargarEstudiantes();
        return;
    }

    try {
        List<EstudianteUniversidad> estudiantes;
        if (CATEGORIA_MATRICULA.equals(categoria)) {
            estudiantes = estudianteRepository.buscarPorMatricula(texto.trim())
                    .map(List::of)
                    .orElseGet(List::of);
        } else {
            estudiantes = estudianteRepository.buscarPorNombre(texto.trim());
        }

        actualizarTabla(estudiantes);
    } catch (IllegalStateException e) {
        mostrarError("No fue posible consultar estudiantes", e.getMessage());
    }
}
```

Lee la categoría seleccionada y el texto capturado por el usuario.

Si el texto está vacío, carga todos los estudiantes. Si la categoría es matrícula, busca un estudiante exacto. Si la categoría es nombre, busca coincidencias por nombre o apellidos.

Si ocurre un error al consultar la base, muestra una alerta.

### 3. `cargarEstudiantes()`

```java
private void cargarEstudiantes() {
    try {
        actualizarTabla(estudianteRepository.listarTodos());
    } catch (IllegalStateException e) {
        mostrarError("No fue posible cargar estudiantes", e.getMessage());
    }
}
```

Obtiene todos los estudiantes desde `EstudianteRepository` y los coloca en la tabla.

### 4. `configurarOrdenamiento()`

```java
private void configurarOrdenamiento() {
    columnaId.setSortable(true);
    columnaApellidoPaterno.setSortable(true);
    columnaApellidoMaterno.setSortable(true);

    columnaApellidoPaterno.setComparator(comparadorTexto());
    columnaApellidoMaterno.setComparator(comparadorTexto());
}
```

Permite ordenar por `ID`, `Apellido Paterno` y `Apellido Materno`.

Para los apellidos usa un comparador en español de México, lo que ayuda con letras acentuadas.

### 5. `actualizarTabla(List<EstudianteUniversidad> estudiantes)`

```java
private void actualizarTabla(List<EstudianteUniversidad> estudiantes) {
    tablaEstudiantes.setItems(FXCollections.observableArrayList(estudiantes));
    tablaEstudiantes.sort();
}
```

Convierte la lista recibida en una lista observable de JavaFX.

Después llama a `sort()` para conservar el orden seleccionado por el usuario en la tabla.
