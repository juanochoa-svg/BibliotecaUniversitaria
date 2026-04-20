# Clase `VerCatalogoController`

## Atributos

```java
@FXML
private ComboBox<String> comboCategoria;
```

Este atributo está conectado al combo de categorías de la vista `VerCatalogo.fxml`.

## Ubicación de las clases

**Clase `ComboBox`:**

```text
javafx.scene.control
```

**Anotación `FXML`:**

```text
javafx.fxml
```

## Constructores

La clase no declara un constructor propio. Java usa un constructor por defecto:

```java
public VerCatalogoController() {
}
```

FXMLLoader crea este controlador al cargar la vista del catálogo.

## Métodos

### 1. `initialize()`

```java
@FXML
public void initialize() {
    comboCategoria.getItems().addAll("ID", "Titulo", "Autor");
}
```

Este método se ejecuta cuando JavaFX termina de cargar la vista.

Agrega las opciones `ID`, `Titulo` y `Autor` al combo de categorías. Esas opciones se usan como criterios visuales de búsqueda en el catálogo.
