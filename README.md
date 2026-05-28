# Biblioteca Universitaria

Aplicación de escritorio desarrollada con JavaFX para administrar una biblioteca universitaria. El sistema permite consultar el catálogo público, gestionar libros y ejemplares, registrar usuarios de biblioteca a partir de estudiantes institucionales, realizar préstamos, consultar préstamos actuales y manejar sanciones por retraso.

## Tecnologías

- Java 23
- JavaFX 25.0.2
- Maven
- PostgreSQL
- JDBC
- JUnit 5
- Mockito

## Funcionalidades principales

- Consulta pública del catálogo de libros.
- Búsqueda y filtrado por título, autor, estado de disponibilidad y plantel.
- Visualización detallada de libros, portadas y ejemplares.
- Administración de catálogo: alta, edición, eliminación y cambio de portada de libros.
- Administración de ejemplares físicos por libro.
- Registro de usuarios de biblioteca desde la base institucional de estudiantes.
- Consulta de usuarios registrados y sus contadores de préstamos o sanciones.
- Registro y seguimiento de préstamos.
- Identificación de préstamos activos, devueltos y vencidos.
- Creación y consulta de sanciones activas por retraso.

## Estructura del proyecto

```text
src/main/java/uso/proyectoconstsoftware
├── app/            Punto de entrada JavaFX.
├── controller/     Controladores de pantallas FXML.
├── model/          Entidades y enums del dominio.
├── repository/     Acceso JDBC a PostgreSQL.
├── service/        Reglas de aplicación y validaciones.
└── util/           Navegación JavaFX y conexiones JDBC.

src/main/resources
├── database.properties
└── uso/proyectoconstsoftware
    ├── css/        Hoja de estilos global.
    ├── images/     Recursos gráficos y portadas.
    └── view/       Vistas FXML.

docs/
├── Conexión a la base de datos.md
├── migracion_contadores_libros.sql
└── migracion_contadores_usuarios_sanciones.sql
```

## Arquitectura

El proyecto usa una separación por capas:

- `controller`: recibe eventos de la interfaz JavaFX, carga datos visuales y coordina navegación entre pantallas.
- `service`: contiene validaciones y operaciones de aplicación antes de llamar a la persistencia.
- `repository`: ejecuta consultas SQL mediante JDBC y transforma resultados en objetos del dominio.
- `model`: representa libros, ejemplares, usuarios, préstamos, sanciones, estudiantes y estados.
- `util`: centraliza la navegación FXML y la configuración de conexiones PostgreSQL.

La clase principal es `uso.proyectoconstsoftware.app.BibliotecaUniversitaria`. Al iniciar, carga la vista `PaginaPrincipal.fxml`.

## Módulos principales

### Catálogo

Clases principales:

- `PaginaPrincipalController`
- `VerCatalogoController`
- `InformacionLibrosController`
- `LibroService`
- `LibroRepository`
- `EjemplarLibroRepository`

Permite listar libros, buscar por título o autor, filtrar por disponibilidad o plantel, consultar detalles y administrar ejemplares.

### Usuarios

Clases principales:

- `AgregarUsuariosController`
- `BaseDatosUsuariosController`
- `RegistroUsuarioService`
- `UsuarioRepository`
- `EstudianteRepository`

La aplicación consulta estudiantes desde la base institucional `universidad` y registra usuarios válidos dentro de la base de biblioteca.

### Préstamos

Clases principales:

- `RealizarPrestamoController`
- `PrestamosActualesController`
- `PrestamoService`
- `PrestamoRepository`

Gestiona préstamos de ejemplares disponibles, consulta préstamos por usuario, matrícula o estado, y registra devoluciones.

### Sanciones

Clases principales:

- `Sancion`
- `SancionRepository`
- `EstadoSancion`

Registra sanciones activas o cumplidas asociadas a préstamos vencidos.

## Modelos del dominio

- `Libro`: título bibliográfico con datos editoriales, portada y contadores de ejemplares.
- `EjemplarLibro`: copia física de un libro, asociada a plantel, tipo y estado.
- `UsuarioBiblioteca`: usuario registrado para usar servicios de biblioteca.
- `EstudianteUniversidad`: estudiante consultado desde la base institucional.
- `Prestamo`: préstamo de un ejemplar a un usuario.
- `Sancion`: penalización asociada a retrasos.

Enums:

- `EstadoLibro`: `PRESTADO`, `DISPONIBLE`, `NO_DISPONIBLE`.
- `TipoEjemplar`: `CONSULTA`, `PRESTAMO`.
- `EstadoPrestamo`: `ACTIVO`, `DEVUELTO`, `VENCIDO`.
- `EstadoSancion`: `ACTIVA`, `CUMPLIDA`.
- `Planteles`: planteles universitarios soportados por el sistema.

## Base de datos

El proyecto usa dos bases PostgreSQL:

- `libros`: base de datos operativa de biblioteca.
- `universidad`: base institucional de estudiantes.

La configuración local está en:

```text
src/main/resources/database.properties
```

Ejemplo:

```properties
db.biblioteca.url=jdbc:postgresql://localhost:5432/libros
db.biblioteca.usuario=juan
db.biblioteca.password=juan

db.universidad.url=jdbc:postgresql://localhost:5432/universidad
db.universidad.usuario=juan
db.universidad.password=juan
```

También se pueden usar propiedades de JVM o variables de entorno. La prioridad es:

1. Propiedades de sistema, por ejemplo `-Ddb.biblioteca.url=...`.
2. Variables de entorno, por ejemplo `DB_BIBLIOTECA_URL`.
3. Archivo `database.properties`.
4. URL por defecto definida en código.

Variables de entorno reconocidas:

```text
DB_BIBLIOTECA_URL
DB_BIBLIOTECA_USUARIO
DB_BIBLIOTECA_PASSWORD
DB_UNIVERSIDAD_URL
DB_UNIVERSIDAD_USUARIO
DB_UNIVERSIDAD_PASSWORD
```

## Tablas esperadas

La base de biblioteca usa, entre otras, estas tablas:

- `libros`
- `ejemplares_libro`
- `usuarios_biblioteca`
- `prestamos`
- `sanciones`

La base institucional usa:

- `estudiantes`

Algunas tablas e índices se crean automáticamente desde repositorios como `UsuarioRepository` y `SancionRepository`. Los contadores y triggers complementarios están documentados en:

```text
docs/migracion_contadores_libros.sql
docs/migracion_contadores_usuarios_sanciones.sql
```

## Requisitos previos

1. Instalar JDK 23.
2. Instalar Maven.
3. Instalar y ejecutar PostgreSQL.
4. Crear o configurar las bases `libros` y `universidad`.
5. Ajustar credenciales en `src/main/resources/database.properties` o mediante variables de entorno.

## Instalación

Clonar o abrir el proyecto y compilar:

```bash
mvn clean compile
```

Ejecutar pruebas unitarias:

```bash
mvn test
```

Ejecutar la aplicación JavaFX:

```bash
mvn javafx:run
```

## Generar Javadoc

La documentación Javadoc se genera con:

```bash
mvn -DskipTests javadoc:javadoc
```

Salida esperada:

```text
target/reports/apidocs/index.html
```

## Pruebas

El proyecto incluye pruebas unitarias para `LibroService` usando Mockito.

También existe una prueba de integración para `LibroRepository`. Esta prueba requiere una base PostgreSQL disponible y propiedades de conexión de prueba. Si no se configuran, la prueba se omite mediante `Assumptions`.

Comando general:

```bash
mvn test
```

## Vistas JavaFX

Las pantallas están en:

```text
src/main/resources/uso/proyectoconstsoftware/view
```

Vistas principales:

- `PaginaPrincipal.fxml`: catálogo público.
- `IniciarSesion.fxml`: acceso administrativo.
- `Administrador.fxml`: menú de administración.
- `VerCatalogo.fxml`: administración del catálogo.
- `InformacionLibros.fxml`: detalle y edición de libro.
- `AgregarLibros.fxml`: registro de libros.
- `AgregarUsuarios.fxml`: alta de usuarios desde estudiantes.
- `BaseDatosUsuarios.fxml`: consulta de usuarios registrados.
- `RealizarPrestamo.fxml`: registro de préstamos.
- `PrestamosActuales.fxml`: consulta de préstamos.

## Recursos visuales

Los estilos globales se encuentran en:

```text
src/main/resources/uso/proyectoconstsoftware/css/estilos.css
```

Las imágenes, iconos y portadas están en:

```text
src/main/resources/uso/proyectoconstsoftware/images
```

## Comandos útiles

Compilar sin ejecutar pruebas:

```bash
mvn -DskipTests compile
```

Limpiar artefactos generados:

```bash
mvn clean
```

Generar documentación:

```bash
mvn -DskipTests javadoc:javadoc
```

Ejecutar la app:

```bash
mvn javafx:run
```

## Notas de desarrollo

- La navegación entre pantallas se centraliza en `Navegador`.
- Las conexiones JDBC se centralizan en `ConexionBD`, `ConexionBibliotecaBD` y `ConexionUniversidadBD`.
- Las consultas usan `PreparedStatement`.
- Los repositorios devuelven listas vacías cuando no hay resultados en consultas de listado.
- Las reglas de negocio básicas se validan en servicios y modelos antes de persistir datos.
- Los archivos dentro de `target/` son artefactos generados y no forman parte del código fuente principal.
