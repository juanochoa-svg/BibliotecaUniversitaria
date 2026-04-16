# ConexionBD

## Ubicacion

Clase fuente: [src/main/java/uso/proyectoconstsoftware/util/ConexionBD.java](/home/juan/Proyectoconstsoftware/src/main/java/uso/proyectoconstsoftware/util/ConexionBD.java:1)

## Proposito general

`ConexionBD` es una clase utilitaria encargada de construir conexiones JDBC hacia PostgreSQL. Su trabajo es resolver la configuracion de acceso y devolver un objeto `Connection` listo para ser usado por los repositorios.

## Tipo de clase

Es una clase utilitaria estatica.

### Que significa eso en este caso

- No se usa para crear objetos con estado.
- Sus datos y comportamientos son compartidos a nivel de clase.
- Los repositorios llaman directamente a `ConexionBD.obtenerConexion()`.

## Atributos

    private static final String ARCHIVO_CONFIGURACION = "database.properties";
    private static final String URL_POR_DEFECTO = "jdbc:postgresql://localhost:5432/biblioteca";
    private static final Properties PROPIEDADES = cargarPropiedades();

## `ARCHIVO_CONFIGURACION`

Ubicacion: [ConexionBD.java](/home/juan/Proyectoconstsoftware/src/main/java/uso/proyectoconstsoftware/util/ConexionBD.java:13)

### Tipo

- `private static final String`

### Valor actual

- `"database.properties"`

### Funcion

Guarda el nombre del archivo de configuracion que la clase intenta cargar desde `resources`.

### Uso dentro de la clase

Se utiliza en `cargarPropiedades()` para localizar el archivo con `getResourceAsStream(...)`.

## `URL_POR_DEFECTO`

Ubicacion: [ConexionBD.java](/home/juan/Proyectoconstsoftware/src/main/java/uso/proyectoconstsoftware/util/ConexionBD.java:14)

### Tipo

- `private static final String`

### Valor actual

- `"jdbc:postgresql://localhost:5432/biblioteca"`

### Funcion

Define una URL base a usar cuando no se encuentre otra configuracion para `db.url`.
Si no defines URL_POR_DEFECTO, entonces obtenerConexion() dependería por completo de que exista una configuración externa para db.url.

  En la práctica pasarían estas dos cosas:

  - Si db.url sí viene por System.getProperty, variable de entorno o database.properties, no hay problema.
  - Si db.url no viene de ningún lado, terminarías intentando abrir la conexión con una URL vacía o null, y DriverManager.getConnection(...) lanzaría una SQLException.

  O sea: la URL por defecto actúa como red de seguridad mínima. Sin ella, la clase se vuelve más estricta y obliga a configurar la URL siempre.

  En tu implementación actual:

  - db.user sí es obligatorio
  - db.password puede quedar vacío
  - db.url puede omitirse porque existe URL_POR_DEFECTO

  Si quitaras la URL por defecto, lo correcto sería validar también eso explícitamente, por ejemplo lanzando un error claro como:

  if (url == null || url.isBlank()) {
      throw new SQLException("Falta configurar la URL de la base de datos.");
  }

  Eso sería mejor que dejar que falle más abajo con un mensaje menos claro.
s

### Observaciones

- Solo aplica como valor por defecto de la URL.
- El usuario y la contrasena no tienen un valor real por defecto.

## `PROPIEDADES`

Ubicacion: [ConexionBD.java](/home/juan/Proyectoconstsoftware/src/main/java/uso/proyectoconstsoftware/util/ConexionBD.java:15)

### Tipo

- `private static final Properties`

### Funcion

Almacena las propiedades cargadas desde `database.properties`.

### Como se inicializa

Se construye una sola vez al cargar la clase mediante `cargarPropiedades()`.

### Observaciones

- Esto evita leer el archivo en cada conexion.
- Si el archivo no existe, la estructura queda vacia y la clase puede seguir funcionando con otras fuentes de configuracion.

## Constructor

## `ConexionBD()`

Ubicacion: [ConexionBD.java](/home/juan/Proyectoconstsoftware/src/main/java/uso/proyectoconstsoftware/util/ConexionBD.java:17)

### Tipo

- `private`

### Proposito

Evita que alguien cree instancias de `ConexionBD`.

### Por que es correcto aqui

La clase fue diseñada solo para ofrecer metodos estaticos. No necesita objetos propios.

## Metodos

## `obtenerConexion()`

Ubicacion: [ConexionBD.java](/home/juan/Proyectoconstsoftware/src/main/java/uso/proyectoconstsoftware/util/ConexionBD.java:20)

public static Connection obtenerConexion() throws SQLException {
        // La prioridad es: propiedades del sistema, variables de entorno y luego archivo local.
        String url = obtenerConfiguracion("db.url", "DB_URL", URL_POR_DEFECTO);
        String usuario = obtenerConfiguracion("db.user", "DB_USER", "");
        String password = obtenerConfiguracion("db.password", "DB_PASSWORD", "");

        if (usuario.isBlank()) {
            throw new SQLException("Falta configurar el usuario de la base de datos.");
        }

        DriverManager.registerDriver(new org.postgresql.Driver());

        Properties propiedadesConexion = new Properties();
        propiedadesConexion.setProperty("user", usuario);
        propiedadesConexion.setProperty("password", password);

        return DriverManager.getConnection(url, propiedadesConexion);
    }

### Proposito

Construir y devolver una conexion activa a PostgreSQL.

### Flujo interno

1. Obtiene la URL usando `obtenerConfiguracion("db.url", "DB_URL", URL_POR_DEFECTO)`.
2. Obtiene el usuario usando `obtenerConfiguracion("db.user", "DB_USER", "")`.
3. Obtiene la contrasena usando `obtenerConfiguracion("db.password", "DB_PASSWORD", "")`.

    El segundo parámetro en cada llamada a obtenerConfiguracion(...) es el nombre de la variable de entorno que el programa va a buscar en el sistema operativo.
    Diferencia entre una variable de entorno y una propiedad del sistema
        1. Propiedad del sistema

            Una propiedad del sistema es un valor que se le pasa directamente a la JVM cuando ejecutas el programa.

            Se lee con:

                System.getProperty("db.user");

            Ejemplo

                java -Ddb.user=postgres -Ddb.password=1234 -jar miapp.jar

            Aquí:

                -Ddb.user=postgres
                -Ddb.password=1234

            son propiedades del sistema.

            Características
                Existen dentro de la ejecución de la JVM.
                Solo afectan a ese proceso de Java.
                Se usan mucho para cambiar configuración al arrancar la aplicación.
                Normalmente tienen nombres como:
                    db.user
                    db.password
                    app.env
                En tu código
                    String valorSistema = System.getProperty(clavePropiedad);

            Eso intenta leer cosas como:
                System.getProperty("db.user");
                System.getProperty("db.password");
                System.getProperty("db.url");

        2. Variable de entorno

            Una variable de entorno es un valor definido en el sistema operativo, no en Java directamente.

            Se lee con:

                System.getenv("DB_USER");
            Ejemplo en Linux
                export DB_USER=postgres
                export DB_PASSWORD=1234
                java -jar miapp.jar

            Aquí DB_USER y DB_PASSWORD ya existen en el entorno de la terminal antes de ejecutar Java.

            Características
                No pertenecen solo a Java; cualquier programa puede leerlas.
                Normalmente se usan para credenciales, rutas, puertos y configuraciones del entorno.
                Son muy comunes en servidores, Docker, CI/CD y despliegues.
                Suelen escribirse en mayúsculas:
                    DB_USER
                    DB_PASSWORD
                    DB_URL
                En tu código
                    String valorEntorno = System.getenv(claveEntorno);

            Eso intenta leer cosas como:

                System.getenv("DB_USER");
                System.getenv("DB_PASSWORD");
                System.getenv("DB_URL");

        3. Diferencia central

            La diferencia más importante es esta:

                Propiedad del sistema

                    Se pasa a Java al momento de ejecutar la aplicación.

                Variable de entorno

                    Se define en el sistema operativo y luego Java la consulta.

    La firma del método es esta:

        private static String obtenerConfiguracion(String clavePropiedad, String claveEntorno, String valorPorDefecto)

    Entonces:

        primer parámetro → nombre de la propiedad del sistema
        segundo parámetro → nombre de la variable de entorno
        tercer parámetro → valor por defecto si no encuentra nada
    En las tres llamadas
        String url = obtenerConfiguracion("db.url", "DB_URL", URL_POR_DEFECTO);
        String usuario = obtenerConfiguracion("db.user", "DB_USER", "");
        String password = obtenerConfiguracion("db.password", "DB_PASSWORD", "");

    el segundo parámetro significa esto:

    1. "DB_URL"

        Le dice al método:

        “Si no encuentras db.url como propiedad del sistema, busca una variable de entorno llamada DB_URL”.

    2. "DB_USER"

        Le dice:

        “Busca el usuario en una variable de entorno llamada DB_USER”.

    3. "DB_PASSWORD"

        Le dice:

        “Busca la contraseña en una variable de entorno llamada DB_PASSWORD”.

        Dónde se usa exactamente

    Dentro del método:

        String valorEntorno = System.getenv(claveEntorno);

        Aquí claveEntorno es justamente ese segundo parámetro.

        Por ejemplo, en esta llamada:

            obtenerConfiguracion("db.user", "DB_USER", "")

        el valor de claveEntorno será "DB_USER".

        Entonces Java ejecuta internamente algo equivalente a:

            System.getenv("DB_USER");

        y trata de leer esa variable del sistema operativo.

    Ejemplo práctico
        Si en Linux haces esto en la terminal:
            export DB_USER=postgres
            export DB_PASSWORD=1234
        entonces estas llamadas:
            String usuario = obtenerConfiguracion("db.user", "DB_USER", "");
            String password = obtenerConfiguracion("db.password", "DB_PASSWORD", "");
        podrán recuperar esos valores desde el entorno.

    Por qué se usa ese segundo parámetro

        Porque permite que el programa tome configuración sin escribirla dentro del código ni depender solo del archivo .properties.

    Eso es útil para:
        cambiar credenciales según el entorno
        no dejar contraseñas fijas en el proyecto
        ejecutar el mismo programa en distintas máquinas


4. Verifica que el usuario no venga vacio.
5. Registra el driver de PostgreSQL con `DriverManager.registerDriver(new org.postgresql.Driver())`.
6. Construye un objeto `Properties` para la autenticacion.
7. Guarda `user` y `password` dentro de esas propiedades.
8. Llama a `DriverManager.getConnection(url, propiedadesConexion)`.
9. Devuelve el objeto `Connection`.

### Valor de retorno

- Un `Connection` listo para ejecutar consultas SQL.

### Excepciones

- Lanza `SQLException` si falta el usuario o si no se puede abrir la conexion.

### Orden de prioridad de configuracion

Este metodo no toma valores directos del codigo duro, sino que delega a `obtenerConfiguracion(...)`. La prioridad es:

1. Propiedades del sistema Java
2. Variables de entorno
3. Archivo `database.properties`
4. Valor por defecto recibido por parametro

### Ejemplos de configuracion que reconoce

- `-Ddb.url=...`
- variable de entorno `DB_URL`
- propiedad en archivo `db.url=...`

## `cargarPropiedades()`

Ubicacion: [ConexionBD.java](/home/juan/Proyectoconstsoftware/src/main/java/uso/proyectoconstsoftware/util/ConexionBD.java:39)

### Proposito

Leer el archivo `database.properties` desde `resources` y cargarlo en un objeto `Properties`.

### Flujo interno

1. Crea un nuevo objeto `Properties`.
2. Busca el archivo usando el classloader.
3. Si el archivo existe, ejecuta `propiedades.load(input)`.
4. Si ocurre un error de lectura, lanza `IllegalStateException`.
5. Devuelve el objeto `Properties`.

### Valor de retorno

- Un objeto `Properties` con cero o mas claves cargadas.

### Observaciones

- Si el archivo no existe, no falla automaticamente; simplemente devuelve propiedades vacias.
- Si existe pero no puede leerse correctamente, entonces si lanza una excepcion.

## `obtenerConfiguracion(String clavePropiedad, String claveEntorno, String valorPorDefecto)`

Ubicacion: [ConexionBD.java](/home/juan/Proyectoconstsoftware/src/main/java/uso/proyectoconstsoftware/util/ConexionBD.java:54)

### Proposito

Resolver un valor de configuracion a partir de varias fuentes posibles.

### Parametros

- `clavePropiedad`: nombre de la system property, por ejemplo `db.url`.
- `claveEntorno`: nombre de la variable de entorno, por ejemplo `DB_URL`.
- `valorPorDefecto`: valor que se usa si no se encuentra nada en las otras fuentes.

### Flujo interno

1. Busca el valor en `System.getProperty(clavePropiedad)`.
2. Si existe y no esta vacio, lo devuelve.
3. Si no, revisa `System.getenv(claveEntorno)`.
4. Si existe y no esta vacio, lo devuelve.
5. Si no, busca en `PROPIEDADES.getProperty(clavePropiedad)`.
6. Si encuentra un valor no vacio, lo devuelve.
7. Si ninguna fuente aporta valor, devuelve `valorPorDefecto`.

### Valor de retorno

- Una cadena con la configuracion resuelta.

### Observaciones

- Este metodo centraliza la politica de prioridad.
- Gracias a este metodo, la clase puede adaptarse a desarrollo local, pruebas o despliegue sin cambiar codigo fuente.

## Dependencias usadas por la clase

- `InputStream` e `IOException`: para leer el archivo de propiedades.
- `Connection`, `DriverManager`, `SQLException`: para construir conexiones JDBC.
- `Properties`: para almacenar y transportar parametros de configuracion.
- `org.postgresql.Driver`: driver JDBC concreto de PostgreSQL.

## Resumen tecnico

`ConexionBD` resuelve configuracion y abre conexiones. Su comportamiento actual se resume asi:

- intenta leer `database.properties`
- permite sobrescribir valores con system properties o variables de entorno
- exige que exista usuario configurado
- registra el driver de PostgreSQL
- devuelve una conexion JDBC lista para usar

Es una clase simple, pero central para todo el acceso a base de datos del proyecto.
