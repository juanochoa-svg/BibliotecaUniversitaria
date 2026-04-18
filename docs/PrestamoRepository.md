# PrestamoRepository

## Ubicacion

Clase fuente: [src/main/java/uso/proyectoconstsoftware/repository/PrestamoRepository.java](/home/juan/Proyectoconstsoftware/src/main/java/uso/proyectoconstsoftware/repository/PrestamoRepository.java:1)

## Proposito general

`PrestamoRepository` es una implementacion temporal en memoria para almacenar y consultar objetos `Prestamo`. Su responsabilidad principal es definir el contrato de acceso a prestamos mientras todavia no existe una persistencia JDBC real para ese modulo.

## Atributos

## `prestamosPorId`

Ubicacion: [PrestamoRepository.java](/home/juan/Proyectoconstsoftware/src/main/java/uso/proyectoconstsoftware/repository/PrestamoRepository.java:13)

### Tipo

- `private final Map<Integer, Prestamo>`

### Funcion

Almacena los prestamos en memoria usando el `id` como clave.

## `siguienteId`

Ubicacion: [PrestamoRepository.java](/home/juan/Proyectoconstsoftware/src/main/java/uso/proyectoconstsoftware/repository/PrestamoRepository.java:14)

### Tipo

- `private int`

### Funcion

Genera identificadores secuenciales para prestamos que aun no tienen `id`.

### Observacion de arquitectura

Este repositorio no usa base de datos. Toda la informacion vive en memoria del proceso, asi que se pierde al reiniciar la aplicacion.

## Metodos

## `guardar(Prestamo prestamo)`

Ubicacion: [PrestamoRepository.java](/home/juan/Proyectoconstsoftware/src/main/java/uso/proyectoconstsoftware/repository/PrestamoRepository.java:16)

### Proposito

Persistir un prestamo dentro del almacenamiento en memoria.

### Parametros

- `prestamo`: objeto a registrar.

### Flujo interno

1. Revisa si el prestamo ya tiene `id`.
2. Si no lo tiene, usa `siguienteId` para asignar uno nuevo.
3. Crea un nuevo objeto `Prestamo` con los mismos datos.
4. Guarda esa copia dentro del mapa.
5. Devuelve el prestamo persistido.

### Valor de retorno

- Un nuevo `Prestamo` con `id` valido dentro del repositorio.

### Observaciones

- El metodo guarda una copia, no necesariamente la misma instancia recibida.
- Este comportamiento ayuda a simular un repositorio real que devuelve una entidad persistida.

## `buscarPorId(int id)`

Ubicacion: [PrestamoRepository.java](/home/juan/Proyectoconstsoftware/src/main/java/uso/proyectoconstsoftware/repository/PrestamoRepository.java:31)

### Proposito

Buscar un prestamo por su identificador.

### Parametros

- `id`: identificador del prestamo.

### Valor de retorno

- `Optional` con el prestamo si existe.
- `Optional.empty()` si no existe.

## `actualizar(Prestamo prestamo)`

Ubicacion: [PrestamoRepository.java](/home/juan/Proyectoconstsoftware/src/main/java/uso/proyectoconstsoftware/repository/PrestamoRepository.java:35)

### Proposito

Reemplazar el prestamo almacenado por una version actualizada.

### Parametros

- `prestamo`: objeto con cambios ya aplicados.

### Flujo interno

1. Verifica si el `id` ya existe en el mapa.
2. Si no existe, devuelve `false`.
3. Si existe, reemplaza la entrada actual.
4. Devuelve `true`.

### Valor de retorno

- `true`: si el prestamo existia y se actualizo.
- `false`: si el prestamo no estaba registrado.

## `buscarActivos()`

Ubicacion: [PrestamoRepository.java](/home/juan/Proyectoconstsoftware/src/main/java/uso/proyectoconstsoftware/repository/PrestamoRepository.java:43)

### Proposito

Recuperar todos los prestamos cuyo estado sea `ACTIVO`.

### Flujo interno

1. Recorre todos los valores del mapa.
2. Filtra solo los prestamos con `EstadoPrestamo.ACTIVO`.
3. Los convierte a una lista nueva.

### Valor de retorno

- Lista de prestamos activos.

## `buscarActivosPorUsuario(int usuarioId)`

Ubicacion: [PrestamoRepository.java](/home/juan/Proyectoconstsoftware/src/main/java/uso/proyectoconstsoftware/repository/PrestamoRepository.java:49)

### Proposito

Recuperar los prestamos activos asociados a un usuario especifico.

### Parametros

- `usuarioId`: identificador del usuario de biblioteca.

### Flujo interno

1. Recorre todos los prestamos almacenados.
2. Filtra por `usuarioId`.
3. Filtra nuevamente por estado `ACTIVO`.
4. Devuelve los resultados en una lista nueva.

### Valor de retorno

- Lista de prestamos activos del usuario.

## Dependencias usadas por la clase

- `Prestamo`: modelo principal que se guarda y consulta.
- `EstadoPrestamo`: enum usado para filtrar prestamos activos.
- `Map`, `LinkedHashMap`: estructuras internas para almacenamiento.
- `Optional`: retorno para busquedas unicas.
- `ArrayList` y streams: construccion de listas filtradas.

## Resumen tecnico

`PrestamoRepository` hoy no es un repositorio persistente real; es una implementacion temporal en memoria. Sus metodos actuales permiten:

- `guardar`: registrar prestamos
- `buscarPorId`: consultar por id
- `actualizar`: reemplazar el objeto almacenado
- `buscarActivos`: consultar todos los activos
- `buscarActivosPorUsuario`: consultar activos de un usuario

Es suficiente para probar la logica de negocio de `PrestamoService`, pero no resuelve persistencia duradera.
