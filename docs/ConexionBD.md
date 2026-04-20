# Clase `ConexionBD`

## Atributos

```java
private static final String ARCHIVO_CONFIGURACION = "database.properties";
private static final String URL_POR_DEFECTO = "jdbc:postgresql://localhost:5432/biblioteca";
private static final Properties PROPIEDADES = cargarPropiedades();
```

`URL_POR_DEFECTO` funciona como respaldo cuando `db.url`, `DB_URL` y el archivo `database.properties` no proporcionan una URL. En cambio, el usuario de base de datos sigue siendo obligatorio y se valida antes de abrir la conexión.

## Ubicación de las clases

**Clase `Properties`:**

```text
java.util
```

**Clase `DriverManager`:**

```text
java.sql
```

**Driver de PostgreSQL:**

```text
org.postgresql.Driver
```

## Constructores

```java
private ConexionBD() {
}
```

El constructor es privado porque esta clase funciona como una utilidad. Eso significa que no está pensada para crear objetos con `new ConexionBD()`.

Sus métodos se usan de forma estática, por ejemplo:

```java
ConexionBD.obtenerConexion();
```

## Métodos

### 1. `obtenerConexion()`

```java
public static Connection obtenerConexion() throws SQLException {
    return obtenerConexion("db.url", "DB_URL", "db.user", "DB_USER", "db.password", "DB_PASSWORD", URL_POR_DEFECTO);
}
```

Este método usa la configuración general de la base de datos.

No abre la conexión directamente. En realidad llama al método sobrecargado `obtenerConexion(...)` y le pasa las claves de configuración por defecto.

### 2. `obtenerConexion(...)` con claves de configuración

```java
public static Connection obtenerConexion(
        String claveUrl,
        String claveEntornoUrl,
        String claveUsuario,
        String claveEntornoUsuario,
        String clavePassword,
        String claveEntornoPassword,
        String urlPorDefecto
) throws SQLException {
    String url = obtenerConfiguracion(claveUrl, claveEntornoUrl, urlPorDefecto);
    String usuario = obtenerConfiguracion(claveUsuario, claveEntornoUsuario, "");
    String password = obtenerConfiguracion(clavePassword, claveEntornoPassword, "");

    if (usuario.isBlank()) {
        throw new SQLException("Falta configurar el usuario de la base de datos.");
    }

    DriverManager.registerDriver(new org.postgresql.Driver());

    Properties propiedadesConexion = new Properties();
    propiedadesConexion.setProperty("user", usuario);
    propiedadesConexion.setProperty("password", password);

    return DriverManager.getConnection(url, propiedadesConexion);
}
```

Primero obtiene la URL, el usuario y la contraseña mediante `obtenerConfiguracion(...)`.

Después valida que el usuario no esté vacío. Si no se configuró usuario, lanza una `SQLException`, porque la conexión no puede crearse correctamente.

Luego registra el driver de PostgreSQL y crea un objeto `Properties` con el usuario y la contraseña.

Finalmente, llama a `DriverManager.getConnection(...)` para abrir y retornar la conexión.

### 3. `cargarPropiedades()`

```java
private static Properties cargarPropiedades() {
    Properties propiedades = new Properties();

    try (InputStream input = ConexionBD.class.getClassLoader().getResourceAsStream(ARCHIVO_CONFIGURACION)) {
        if (input != null) {
            propiedades.load(input);
        }
    } catch (IOException e) {
        throw new IllegalStateException("No fue posible cargar " + ARCHIVO_CONFIGURACION, e);
    }

    return propiedades;
}
```

Crea un objeto `Properties` vacío y busca el archivo `database.properties` dentro de los recursos del proyecto.

Si el archivo existe, carga sus valores. Si no existe, la clase puede seguir funcionando con propiedades del sistema o variables de entorno.

Si ocurre un error al leer el archivo, lanza una `IllegalStateException`.

### 4. `obtenerConfiguracion(String clavePropiedad, String claveEntorno, String valorPorDefecto)`

```java
private static String obtenerConfiguracion(String clavePropiedad, String claveEntorno, String valorPorDefecto) {
    String valorSistema = System.getProperty(clavePropiedad);
    if (valorSistema != null && !valorSistema.isBlank()) {
        return valorSistema;
    }

    String valorEntorno = System.getenv(claveEntorno);
    if (valorEntorno != null && !valorEntorno.isBlank()) {
        return valorEntorno;
    }

    String valorArchivo = PROPIEDADES.getProperty(clavePropiedad);
    if (valorArchivo != null && !valorArchivo.isBlank()) {
        return valorArchivo;
    }

    return valorPorDefecto;
}
```

Busca una configuración siguiendo un orden de prioridad.

Primero revisa las propiedades del sistema, por ejemplo valores enviados con `-D`. Si no encuentra nada, revisa variables de entorno. Después revisa el archivo `database.properties`.

Si ninguna fuente tiene un valor válido, retorna el valor por defecto recibido como parámetro.
