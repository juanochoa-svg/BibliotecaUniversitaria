# Clase `AgregarLibrosController`

## Atributos

```java
private final LibroService libroService = new LibroService();
```

También tiene campos conectados al formulario FXML:

```java
@FXML
private TextField campoTitulo;
private TextField campoAutor;
private TextField campoEdicion;
private TextField campoLugar;
private TextField campoAnio;
```

## Ubicación de las clases

**Clase `LibroService`:**

```text
uso.proyectoconstsoftware.service
```

**Clases JavaFX usadas por el controlador:**

```text
javafx.fxml
javafx.scene.control
```

## Constructores

La clase no declara un constructor propio. Java usa un constructor por defecto:

```java
public AgregarLibrosController() {
}
```

Cuando se crea el controlador, también se crea su atributo `libroService`.

## Métodos

### 1. `initialize(URL url, ResourceBundle rb)`

```java
@Override
public void initialize(URL url, ResourceBundle rb) {
    // La vista todavía no tiene lógica de carga inicial.
}
```

Este método se ejecuta cuando JavaFX termina de cargar la vista.

Actualmente no realiza ninguna acción, pero queda preparado para inicializar datos del formulario en el futuro.

### 2. `agregarLibro()`

```java
@FXML
private void agregarLibro() {
    boolean libroGuardado = libroService.registrarLibro(
            campoTitulo.getText(),
            campoAutor.getText(),
            campoAnio.getText(),
            campoEdicion.getText(),
            campoLugar.getText()
    );

    if (libroGuardado) {
        limpiarFormulario();
        mostrarAlerta(Alert.AlertType.INFORMATION, "Libro agregado", "El libro se guardó correctamente.");
        return;
    }

    mostrarAlerta(
            Alert.AlertType.ERROR,
            "No fue posible guardar",
            "Verifica los datos capturados y la configuración de la conexión a la base de datos."
    );
}
```

Toma los valores escritos en los campos del formulario.

Después llama al método `registrarLibro(...)` de `LibroService`. Si el servicio regresa `true`, limpia el formulario y muestra una alerta de éxito.

Si el servicio regresa `false`, muestra una alerta de error.

### 3. `limpiarFormulario()`

```java
private void limpiarFormulario() {
    campoTitulo.clear();
    campoAutor.clear();
    campoEdicion.clear();
    campoLugar.clear();
    campoAnio.clear();
}
```

Limpia todos los campos de texto del formulario.

Se usa después de guardar correctamente un libro.

### 4. `mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje)`

```java
private void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje) {
    Alert alerta = new Alert(tipo);
    alerta.setTitle(titulo);
    alerta.setHeaderText(null);
    alerta.setContentText(mensaje);
    alerta.showAndWait();
}
```

Crea y muestra una ventana de alerta.

El tipo, título y mensaje se reciben como parámetros para reutilizar el mismo método en casos de éxito y error.
