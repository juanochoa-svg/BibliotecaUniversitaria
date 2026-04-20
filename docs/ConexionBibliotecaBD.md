# Clase `ConexionBibliotecaBD`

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
private ConexionBibliotecaBD() {
}
```

El constructor es privado porque la clase funciona como punto de acceso estático a la conexión de biblioteca.

## Métodos

### 1. `obtenerConexion()`

```java
public static Connection obtenerConexion() throws SQLException {
    return ConexionBD.obtenerConexion(
            "db.biblioteca.url",
            "DB_BIBLIOTECA_URL",
            "db.biblioteca.user",
            "DB_BIBLIOTECA_USER",
            "db.biblioteca.password",
            "DB_BIBLIOTECA_PASSWORD",
            "jdbc:postgresql://localhost:5432/biblioteca"
    );
}
```

Solicita a `ConexionBD` una conexión a la base de datos de biblioteca.

Le pasa las claves de configuración específicas para biblioteca y una URL por defecto. Si esas claves existen en propiedades del sistema, variables de entorno o `database.properties`, se usarán antes que el valor por defecto.
