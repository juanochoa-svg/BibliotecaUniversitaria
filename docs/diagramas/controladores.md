# Controladores y navegación

```mermaid
flowchart LR
    App["BibliotecaUniversitaria"]
    Nav["Navegador"]
    Pagina["PaginaPrincipalController"]
    Login["IniciarSesionController"]
    Admin["AdministradorController"]

    VerCatalogo["VerCatalogoController"]
    AgregarLibros["AgregarLibrosController"]
    AgregarUsuarios["AgregarUsuariosController"]
    BaseUsuarios["BaseDatosUsuariosController"]
    Prestamos["Vistas de préstamos"]

    FXMLPrincipal["PaginaPrincipal.fxml"]
    FXMLLogin["IniciarSesion.fxml"]
    FXMLAdmin["Administrador.fxml"]
    FXMLCatalogo["VerCatalogo.fxml"]
    FXMLAgregarLibros["AgregarLibros.fxml"]
    FXMLAgregarUsuarios["AgregarUsuarios.fxml"]
    FXMLBaseUsuarios["BaseDatosUsuarios.fxml"]

    App --> Nav
    Nav --> FXMLPrincipal

    Pagina --> Nav
    Pagina --> FXMLLogin

    Login --> Nav
    Login --> FXMLAdmin

    Admin --> FXMLCatalogo
    Admin --> FXMLAgregarLibros
    Admin --> FXMLAgregarUsuarios
    Admin --> FXMLBaseUsuarios
    Admin --> Prestamos

    FXMLCatalogo --> VerCatalogo
    FXMLAgregarLibros --> AgregarLibros
    FXMLAgregarUsuarios --> AgregarUsuarios
    FXMLBaseUsuarios --> BaseUsuarios
```

## Flujo de pantallas

1. `BibliotecaUniversitaria` abre `PaginaPrincipal.fxml`.
2. Desde la pantalla principal se navega a `IniciarSesion.fxml`.
3. El login abre `Administrador.fxml`.
4. `AdministradorController` reemplaza el contenido central con las vistas internas.
5. Cada vista interna usa su propio controlador.
