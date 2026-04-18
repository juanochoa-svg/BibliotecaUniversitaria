# SancionRepository

## Ubicacion

Clase fuente: [src/main/java/uso/proyectoconstsoftware/repository/SancionRepository.java](/home/juan/Proyectoconstsoftware/src/main/java/uso/proyectoconstsoftware/repository/SancionRepository.java:1)

## Proposito general

`SancionRepository` es una implementacion temporal en memoria para almacenar y consultar objetos `Sancion`. Su objetivo principal es sostener la logica del modulo de prestamos mientras todavia no existe una persistencia JDBC real para sanciones.

## Atributos

## `sancionesPorId`

Ubicacion: [SancionRepository.java](/home/juan/Proyectoconstsoftware/src/main/java/uso/proyectoconstsoftware/repository/SancionRepository.java:14)

### Tipo

- `private final Map<Integer, Sancion>`

### Funcion

Guardar en memoria las sanciones usando su `id` como clave.

## `siguienteId`

Ubicacion: [SancionRepository.java](/home/juan/Proyectoconstsoftware/src/main/java/uso/proyectoconstsoftware/repository/SancionRepository.java:15)

### Tipo

- `private int`

### Funcion

Asignar ids secuenciales a nuevas sanciones.

### Observacion de arquitectura

Al igual que `PrestamoRepository`, este repositorio no usa base de datos. Todos los datos viven en memoria y se pierden al terminar el proceso.

## Metodos

## `guardar(Sancion sancion)`

Ubicacion: [SancionRepository.java](/home/juan/Proyectoconstsoftware/src/main/java/uso/proyectoconstsoftware/repository/SancionRepository.java:17)

### Proposito

Registrar una sancion dentro del almacenamiento temporal en memoria.

### Parametros

- `sancion`: objeto a guardar.

### Flujo interno

1. Revisa si la sancion ya tiene `id`.
2. Si no tiene, asigna el siguiente identificador disponible.
3. Construye una copia de la sancion con los mismos datos.
4. La almacena dentro del mapa.
5. Devuelve la copia persistida.

### Valor de retorno

- Una nueva instancia `Sancion` con `id` valido dentro del repositorio.

## `buscarSancionesActivasPorUsuario(int usuarioId)`

Ubicacion: [SancionRepository.java](/home/juan/Proyectoconstsoftware/src/main/java/uso/proyectoconstsoftware/repository/SancionRepository.java:32)

### Proposito

Recuperar las sanciones activas asociadas a un usuario especifico.

### Parametros

- `usuarioId`: identificador del usuario de biblioteca.

### Flujo interno

1. Obtiene la fecha actual con `LocalDate.now()`.
2. Recorre las sanciones guardadas.
3. Filtra por `usuarioId`.
4. Conserva solo las sanciones para las que `estaActiva(hoy)` devuelve `true`.
5. Devuelve una lista nueva con el resultado.

### Valor de retorno

- Lista de sanciones activas del usuario.

### Observaciones

- El metodo depende de la fecha actual del sistema.
- No devuelve sanciones ya vencidas o cumplidas.

## `crearPorRetraso(Prestamo prestamo, int dias, LocalDate fechaInicio)`

Ubicacion: [SancionRepository.java](/home/juan/Proyectoconstsoftware/src/main/java/uso/proyectoconstsoftware/repository/SancionRepository.java:40)

### Tipo

- Metodo `static`

### Proposito

Construir una sancion estandar a partir de un prestamo retrasado.

### Parametros

- `prestamo`: prestamo que origino la sancion.
- `dias`: numero de dias de sancion.
- `fechaInicio`: fecha desde la que se empieza a contar la sancion.

### Flujo interno

1. Crea un nuevo objeto `Sancion`.
2. Usa el `usuarioId` del prestamo.
3. Usa el `id` del prestamo como referencia.
4. Coloca el motivo fijo `"Retraso en la devolucion del libro"`.
5. Marca la sancion con estado `EstadoSancion.ACTIVA`.

### Valor de retorno

- Una nueva `Sancion` aun no guardada.

### Observaciones

- Este metodo encapsula una regla de creacion basica para retrasos.
- No persiste nada por si mismo; solo construye el objeto.

## Dependencias usadas por la clase

- `Sancion`: entidad principal almacenada.
- `Prestamo`: fuente de datos para construir sanciones por retraso.
- `EstadoSancion`: enum usado al crear sanciones activas.
- `LocalDate`: usado para evaluar actividad segun la fecha actual.
- `Map`, `LinkedHashMap`, `ArrayList`: estructuras en memoria.

## Resumen tecnico

`SancionRepository` es un repositorio temporal en memoria que hoy cubre dos necesidades principales:

- `guardar`: registrar sanciones
- `buscarSancionesActivasPorUsuario`: consultar sanciones activas de un usuario

Ademas ofrece `crearPorRetraso` como ayuda para construir una sancion estandar a partir de un prestamo vencido. Es util para pruebas y para sostener la logica de servicio, pero todavia no resuelve persistencia real.
