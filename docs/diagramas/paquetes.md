# Diagrama de paquetes

```mermaid
flowchart LR
    app["app"]
    controller["controller"]
    service["service"]
    repository["repository"]
    repoBiblioteca["repository.biblioteca"]
    repoUniversidad["repository.universidad"]
    model["model"]
    modelBiblioteca["model.biblioteca"]
    modelUniversidad["model.universidad"]
    util["util"]
    fxml["resources/view"]
    scripts["scripts SQL"]

    app --> util
    app --> fxml

    controller --> service
    controller --> repository
    controller --> model
    controller --> util
    controller --> fxml

    service --> repository
    service --> repoBiblioteca
    service --> repoUniversidad
    service --> model
    service --> modelBiblioteca
    service --> modelUniversidad

    repository --> model
    repository --> util
    repoBiblioteca --> modelBiblioteca
    repoBiblioteca --> util
    repoUniversidad --> modelUniversidad
    repoUniversidad --> util

    util --> fxml
    scripts -.-> repository
    scripts -.-> repoBiblioteca
    scripts -.-> repoUniversidad
```

## Lectura rápida

- `controller` controla las vistas FXML.
- `service` contiene reglas de negocio.
- `repository` consulta o modifica datos.
- `model` contiene entidades del dominio.
- `util` contiene navegación y conexión JDBC.
- `scripts` crea y carga datos en PostgreSQL.
