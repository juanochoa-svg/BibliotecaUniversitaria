# Clase `Navegador`

## Atributos

```java
private static final String CSS = "/uso/proyectoconstsoftware/css/estilos.css";
```

Este atributo guarda la ruta de la hoja de estilos global de la aplicación.

## Ubicación de las clases

**Clases JavaFX usadas por la utilidad:**

```text
javafx.event
javafx.fxml
javafx.scene
javafx.stage
```

## Constructores

```java
private Navegador() {
    // Evita instanciar esta clase porque solo tendrá métodos estáticos.
}
```

El constructor es privado porque esta clase funciona como utilidad.

Sus métodos se usan directamente desde la clase, sin crear objetos:

```java
Navegador.cambiarVista(...);
```

## Métodos

### 1. `cambiarVista(ActionEvent event, String rutaFXML, String titulo)`

```java
public static void cambiarVista(ActionEvent event, String rutaFXML, String titulo) {
    try {
        URL recursoFXML = Navegador.class.getResource(rutaFXML);

        if (recursoFXML == null) {
            throw new IllegalArgumentException("No se encontró el archivo FXML: " + rutaFXML);
        }

        Parent root = FXMLLoader.load(recursoFXML);

        Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        Scene escena = new Scene(root, 1000, 700);

        URL recursoCSS = Navegador.class.getResource(CSS);
        if (recursoCSS != null) {
            escena.getStylesheets().add(recursoCSS.toExternalForm());
        }

        stage.setTitle(titulo);
        stage.setScene(escena);
        stage.show();

    } catch (IOException e) {
        System.err.println("Error al cambiar de vista a: " + rutaFXML);
        e.printStackTrace();
    }
}
```

Cambia de vista usando el evento que disparó el botón o control de la interfaz.

Primero busca el archivo FXML. Si no existe, lanza una excepción. Después carga la vista, obtiene la ventana actual desde el evento y crea una nueva escena.

Si encuentra el CSS global, lo agrega a la escena. Finalmente cambia el título, coloca la escena en la ventana y la muestra.

### 2. `cambiarVista(Stage stage, String rutaFXML, String titulo)`

```java
public static void cambiarVista(Stage stage, String rutaFXML, String titulo) {
    try {
        URL recursoFXML = Navegador.class.getResource(rutaFXML);

        if (recursoFXML == null) {
            throw new IllegalArgumentException("No se encontró el archivo FXML: " + rutaFXML);
        }

        Parent root = FXMLLoader.load(recursoFXML);
        Scene escena = new Scene(root, 1000, 700);

        URL recursoCSS = Navegador.class.getResource(CSS);
        if (recursoCSS != null) {
            escena.getStylesheets().add(recursoCSS.toExternalForm());
        }

        stage.setTitle(titulo);
        stage.setScene(escena);
        stage.show();

    } catch (IOException e) {
        System.err.println("Error al cambiar de vista a: " + rutaFXML);
        e.printStackTrace();
    }
}
```

Esta variante recibe directamente el `Stage`.

Se usa cuando el código ya tiene una referencia a la ventana y no necesita obtenerla desde un `ActionEvent`.
