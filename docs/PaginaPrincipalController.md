# Clase `PaginaPrincipalController`

## Atributos

```java
@FXML
private StackPane cuadro1;

@FXML
private ImageView imagen;

@FXML
private ComboBox<String> menu1;

@FXML
private ComboBox<String> menu2;

@FXML
private TextField barraTexto;
```

Estos atributos están conectados a la vista FXML de la página principal.

## Ubicación de las clases

**Clases JavaFX usadas por el controlador:**

```text
javafx.fxml
javafx.scene
javafx.scene.control
javafx.scene.image
javafx.scene.layout
javafx.stage
```

## Constructores

La clase no declara un constructor propio. Java usa un constructor por defecto:

```java
public PaginaPrincipalController() {
}
```

FXMLLoader crea este controlador cuando carga `PaginaPrincipal.fxml`.

## Métodos

### 1. `initialize()`

```java
@FXML
public void initialize() {
    menu1.getItems().addAll("Título", "Autor", "Tema");
    menu2.getItems().addAll(
            "San Lorenzo Tezonco",
            "Cuautepec",
            "Centro Histórico",
            "Del Valle",
            "Casa Libertad"
    );

    imagen.fitWidthProperty().bind(cuadro1.widthProperty().subtract(16));
}
```

Inicializa los menús de búsqueda de la página principal.

El primer menú contiene criterios de búsqueda y el segundo contiene sedes o planteles. También ajusta el ancho de la imagen al ancho disponible del contenedor.

### 2. `buscar()`

```java
@FXML
private void buscar() {
    String texto = barraTexto.getText();
    String criterio = menu1.getValue();
    String biblioteca = menu2.getValue();

    System.out.println("Buscar: " + texto);
    System.out.println("Criterio: " + criterio);
    System.out.println("Biblioteca: " + biblioteca);
}
```

Lee el texto capturado y las opciones seleccionadas por el usuario.

Actualmente imprime esos valores en consola. Todavía no ejecuta una consulta real al catálogo.

### 3. `cambiarVentana(ActionEvent event)`

```java
@FXML
private void cambiarVentana(ActionEvent event) throws IOException {
    Parent root = FXMLLoader.load(getClass().getResource("/uso/proyectoconstsoftware/view/IniciarSesion.fxml"));

    Scene escena = new Scene(root, 1000, 700);
    escena.getStylesheets().add(
            getClass().getResource("/uso/proyectoconstsoftware/css/estilos.css").toExternalForm()
    );

    Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
    stage.setScene(escena);
    stage.setMinWidth(760);
    stage.setTitle("Inicio de sesión");
    stage.show();
}
```

Carga la vista de inicio de sesión.

También conserva la hoja de estilos principal, cambia el título de la ventana y establece un ancho mínimo.
