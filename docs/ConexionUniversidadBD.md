# Clase `ConexionUniversidadBD`

## Atributos

La clase no declara atributos propios.

## Ubicación de las clases

**Clase `ConexionBD`:**

```text
uso.proyectoconstsoftware.util
```

**Clase `Connection`:**

```text
java.sql
```

## Constructores

```java
private ConexionUniversidadBD() {
}
```

El constructor es privado porque la clase solo expone métodos estáticos.

## Métodos

### 1. `obtenerConexion()`

```java
public static Connection obtenerConexion() throws SQLException {
    return ConexionBD.obtenerConexion(
            "db.universidad.url",
            "DB_UNIVERSIDAD_URL",
            "db.universidad.user",
            "DB_UNIVERSIDAD_USER",
            "db.universidad.password",
            "DB_UNIVERSIDAD_PASSWORD",
            "jdbc:postgresql://localhost:5432/universidad"
    );
}
```

Solicita a `ConexionBD` una conexión a la base institucional de universidad.

Usa claves de configuración separadas de la base de biblioteca para permitir que ambas bases tengan URL, usuario y contraseña diferentes.
