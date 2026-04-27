# Documentacion de la conexion a la base de datos

Este documento describe como la aplicacion obtiene conexiones JDBC hacia las bases de datos de biblioteca y universidad.

## Archivo de configuracion

La configuracion local se define en `src/main/resources/database.properties`.

```properties
db.biblioteca.url=jdbc:postgresql://localhost:5432/libros
db.biblioteca.usuario=juan
db.biblioteca.password=juan

db.universidad.url=jdbc:postgresql://localhost:5432/universidad
db.universidad.usuario=juan
db.universidad.password=juan
```

El archivo se carga desde el classpath mediante `ConexionBD.cargarPropiedades()`. Si el archivo no existe, la aplicacion puede seguir usando propiedades del sistema o variables de entorno.

## Prioridad de configuracion

`ConexionBD` resuelve cada valor en este orden:

1. Propiedades del sistema de la JVM, por ejemplo `-Ddb.biblioteca.url=jdbc:postgresql://localhost:5432/libros`.
2. Variables de entorno, por ejemplo `DB_BIBLIOTECA_URL`.
3. Archivo `database.properties`.
4. Valor por defecto recibido por el metodo, solo para la URL.

El usuario de base de datos es obligatorio. Si no se configura, `obtenerConexion(...)` lanza una `SQLException`.

## Clases responsables

### `ConexionBD`

Clase utilitaria que centraliza la apertura de conexiones JDBC. No representa una base de datos especifica.

Responsabilidades:

- Cargar `database.properties`.
- Resolver valores de configuracion.
- Validar que exista usuario de conexion.
- Registrar el driver de PostgreSQL.
- Crear y retornar un `Connection`.

El metodo principal es:

```java
public static Connection obtenerConexion(
        String claveUrl,
        String claveEntornoUrl,
        String claveUsuario,
        String claveEntornoUsuario,
        String clavePassword,
        String claveEntornoPassword,
        String urlPorDefecto
) throws SQLException
```

Internamente construye las propiedades JDBC con las claves esperadas por el driver:

```java
Properties propiedadesConexion = new Properties();
propiedadesConexion.setProperty("user", usuario);
propiedadesConexion.setProperty("password", password);
```

### `ConexionBibliotecaBD`

Punto de acceso para la base de datos de biblioteca.

Claves utilizadas:

```text
db.biblioteca.url
db.biblioteca.usuario
db.biblioteca.password
DB_BIBLIOTECA_URL
DB_BIBLIOTECA_USUARIO
DB_BIBLIOTECA_PASSWORD
```

URL por defecto:

```text
jdbc:postgresql://localhost:5432/libros
```

### `ConexionUniversidadBD`

Punto de acceso para la base de datos institucional de universidad.

Claves utilizadas:

```text
db.universidad.url
db.universidad.usuario
db.universidad.password
DB_UNIVERSIDAD_URL
DB_UNIVERSIDAD_USUARIO
DB_UNIVERSIDAD_PASSWORD
```

URL por defecto:

```text
jdbc:postgresql://localhost:5432/universidad
```

## Uso desde repositorios

Los repositorios no construyen la configuracion manualmente. Solo solicitan una conexion al punto de acceso correspondiente:

```java
try (Connection conexion = ConexionBibliotecaBD.obtenerConexion()) {
    // Operaciones SQL de biblioteca.
}
```

```java
try (Connection conexion = ConexionUniversidadBD.obtenerConexion()) {
    // Operaciones SQL de universidad.
}
```

El bloque `try-with-resources` asegura el cierre de la conexion al finalizar la operacion.
