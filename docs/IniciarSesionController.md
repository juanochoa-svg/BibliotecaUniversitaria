# Clase `IniciarSesionController`

## Atributos

La clase no declara atributos propios.

## Ubicación de las clases

**Clase `Navegador`:**

```text
uso.proyectoconstsoftware.util
```

**Clase `ActionEvent`:**

```text
javafx.event
```

## Constructores

La clase no declara un constructor propio. Java usa un constructor por defecto:

```java
public IniciarSesionController() {
}
```

FXMLLoader crea este controlador al cargar la vista de inicio de sesión.

## Métodos

### 1. `volverVentana(ActionEvent event)`

```java
@FXML
private void volverVentana(ActionEvent event) {
    Navegador.cambiarVista(event, "/uso/proyectoconstsoftware/view/PaginaPrincipal.fxml", "Biblioteca");
}
```

Este método regresa a la pantalla pública principal.

Recibe el evento del botón y usa `Navegador.cambiarVista(...)` para cargar `PaginaPrincipal.fxml`.

### 2. `iniciarSesion(ActionEvent event)`

```java
@FXML
private void iniciarSesion(ActionEvent event) {
    Navegador.cambiarVista(event, "/uso/proyectoconstsoftware/view/Administrador.fxml", "Administrador");
}
```

Este método envía al usuario al panel administrativo.

Usa el evento para obtener la ventana actual y cambiar la vista a `Administrador.fxml`.
