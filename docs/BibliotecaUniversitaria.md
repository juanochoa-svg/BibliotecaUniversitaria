# Clase `BibliotecaUniversitaria`

## Atributos

La clase no declara atributos propios.

Hereda de `Application`, que pertenece a JavaFX.

## Ubicación de las clases

**Clase `Application`:**

```text
javafx.application
```

**Clase `Stage`:**

```text
javafx.stage
```

**Clase `Navegador`:**

```text
uso.proyectoconstsoftware.util
```

## Constructores

La clase no declara un constructor propio. Java usa un constructor por defecto:

```java
public BibliotecaUniversitaria() {
}
```

JavaFX crea una instancia de esta clase cuando se ejecuta `launch(args)`.

## Métodos

### 1. `start(Stage stage)`

```java
@Override
public void start(Stage stage) throws Exception {
    Navegador.cambiarVista(stage, "/uso/proyectoconstsoftware/view/PaginaPrincipal.fxml", "Biblioteca");
}
```

Este método se ejecuta cuando JavaFX inicia la aplicación.

Recibe el `Stage`, que representa la ventana principal. Después llama a `Navegador.cambiarVista(...)` para cargar la vista `PaginaPrincipal.fxml` con el título `Biblioteca`.

### 2. `main(String[] args)`

```java
public static void main(String[] args) {
    launch(args);
}
```

Este método es el punto de entrada del programa.

Llama a `launch(args)`, que inicia el ciclo de vida de JavaFX y provoca que después se ejecute el método `start(...)`.
