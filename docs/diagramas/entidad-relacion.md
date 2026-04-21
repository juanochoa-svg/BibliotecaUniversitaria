# Diagrama entidad-relación

```mermaid
erDiagram
    ESTUDIANTES {
        int id PK
        varchar matricula UK
        varchar nombre
        varchar apellido_paterno
        varchar apellido_materno
        varchar plantel
        int materias_inscritas
        varchar correo UK
    }

    USUARIOS_BIBLIOTECA {
        int id PK
        int estudiante_id_universidad
        varchar matricula UK
        boolean activo
        date fecha_registro
    }

    LIBROS {
        int id PK
        varchar titulo
        varchar autor
        varchar anio
        varchar edicion
        varchar lugar
        int ejemplares_totales
        int prestados
        int disponibles
    }

    PRESTAMOS {
        int id PK
        int usuario_id FK
        int libro_id FK
        date fecha_prestamo
        date fecha_limite
        date fecha_devolucion_real
        varchar estado
    }

    SANCIONES {
        int id PK
        int usuario_id FK
        int prestamo_id FK
        date fecha_inicio
        int dias
        varchar motivo
        varchar estado
    }

    ESTUDIANTES ||--o| USUARIOS_BIBLIOTECA : "se registra como"
    USUARIOS_BIBLIOTECA ||--o{ PRESTAMOS : "realiza"
    LIBROS ||--o{ PRESTAMOS : "se presta en"
    USUARIOS_BIBLIOTECA ||--o{ SANCIONES : "recibe"
    PRESTAMOS ||--o{ SANCIONES : "genera"
```

## Notas

- `ESTUDIANTES` está en la base `universidad`.
- `USUARIOS_BIBLIOTECA` y `LIBROS` están en la base `libros`.
- `PRESTAMOS` y `SANCIONES` existen como modelo Java y repositorio en memoria. El diagrama muestra su relación lógica si se persisten en base de datos.
- La relación entre `ESTUDIANTES` y `USUARIOS_BIBLIOTECA` cruza bases de datos, por eso no se declara como foreign key directa en PostgreSQL.
