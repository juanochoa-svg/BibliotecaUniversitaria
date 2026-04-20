# Clase `AdministradorController`

## Atributos

```java
private static final String VISTA_CATALOGO = "/uso/proyectoconstsoftware/view/VerCatalogo.fxml";
private static final String VISTA_AGREGAR_LIBROS = "/uso/proyectoconstsoftware/view/AgregarLibros.fxml";
private static final String VISTA_INFO_PRESTAMOS = "/uso/proyectoconstsoftware/view/InformacionPrestamos.fxml";
private static final String VISTA_USUARIOS = "/uso/proyectoconstsoftware/view/BaseDatosUsuarios.fxml";
private static final String VISTA_AGREGAR_USUARIOS = "/uso/proyectoconstsoftware/view/AgregarUsuarios.fxml";
private static final String VISTA_EDITAR_USUARIOS = "/uso/proyectoconstsoftware/view/EditarUsuarios.fxml";
private static final String VISTA_PRESTAMOS_ACTUALES = "/uso/proyectoconstsoftware/view/PrestamosActuales.fxml";
private static final String VISTA_REALIZAR_PRESTAMO = "/uso/proyectoconstsoftware/view/RealizarPrestamo.fxml";
```

También tiene dos atributos conectados al archivo FXML:

```java
@FXML
private Button botonCerrarSesion;

@FXML
private StackPane contenedorVista;
```

## Ubicación de las clases

**Clase `Navegador`:**

```text
uso.proyectoconstsoftware.util
```

**Clases JavaFX usadas por el controlador:**

```text
javafx.fxml
javafx.scene
javafx.scene.control
javafx.scene.layout
javafx.stage
```

## Constructores

La clase no declara un constructor propio. Java usa un constructor por defecto:

```java
public AdministradorController() {
}
```

FXMLLoader crea este controlador cuando carga `Administrador.fxml`.

## Métodos

### 1. `initialize()`

```java
@FXML
public void initialize() {
    cargarVista(VISTA_CATALOGO);
}
```

Este método se ejecuta al cargar la vista del administrador.

Su función es mostrar el catálogo como primera pantalla dentro del panel administrativo.

### 2. `cerrarSesion()`

```java
@FXML
private void cerrarSesion() {
    Alert alerta = new Alert(Alert.AlertType.CONFIRMATION);
    alerta.setTitle("Confirmación");
    alerta.setHeaderText("Cerrar sesión");
    alerta.setContentText("¿Seguro que quieres salir?");

    Optional<ButtonType> resultado = alerta.showAndWait();

    if (resultado.isPresent() && resultado.get() == ButtonType.OK) {
        volverIniciarSesion();
    }
}
```

Muestra una ventana de confirmación antes de cerrar sesión.

Si el usuario confirma con `OK`, llama a `volverIniciarSesion()` para regresar a la pantalla de inicio de sesión.

### 3. `cargarVista(String rutaFXML)`

```java
private void cargarVista(String rutaFXML) {
    try {
        Parent vista = FXMLLoader.load(getClass().getResource(rutaFXML));
        contenedorVista.getChildren().setAll(vista);
    } catch (IOException e) {
        e.printStackTrace();
    }
}
```

Carga una vista FXML y reemplaza el contenido del `StackPane` principal.

Este método permite cambiar entre los módulos del administrador sin abrir otra ventana.

### 4. Métodos de navegación interna

```java
private void verCatalogo() {
    cargarVista(VISTA_CATALOGO);
}

private void agregarTitulos() {
    cargarVista(VISTA_AGREGAR_LIBROS);
}

private void consultarUsuarios() {
    cargarVista(VISTA_USUARIOS);
}
```

Estos métodos están conectados a botones del menú lateral.

Cada uno llama a `cargarVista(...)` con la ruta del módulo que debe mostrarse.

### 5. `volverIniciarSesion()`

```java
@FXML
private void volverIniciarSesion() {
    try {
        Stage stage = (Stage) botonCerrarSesion.getScene().getWindow();
        Navegador.cambiarVista(stage, "/uso/proyectoconstsoftware/view/IniciarSesion.fxml", "Iniciar Sesión");
    } catch (Exception e) {
        e.printStackTrace();
    }
}
```

Obtiene la ventana actual desde el botón `botonCerrarSesion`.

Después usa `Navegador.cambiarVista(...)` para cargar `IniciarSesion.fxml`.
