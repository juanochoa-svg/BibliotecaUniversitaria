# Clase `Libro`

## Atributos

```java
private int id;
private String titulo;
private String autor;
private String anio;
private String edicion;
private String lugar;
private int ejemplaresTotales;
private int prestados;
private int disponibles;
```

Estos atributos guardan los datos bibliográficos y los conteos que se muestran en el catálogo.

## Ubicación de las clases

```text
uso.proyectoconstsoftware.model
```

## Constructores

### 1. Constructor vacío

```java
public Libro() {
}
```

Permite crear un objeto `Libro` sin datos iniciales.

### 2. Constructor con datos básicos

```java
public Libro(String titulo, String autor, String anio, String edicion, String lugar) {
    this(titulo, autor, anio, edicion, lugar, 1, 0, 1);
}
```

Recibe los datos bibliográficos básicos y asigna valores por defecto para catálogo: un ejemplar total, cero prestados y uno disponible.

### 3. Constructor con `id` y datos básicos

```java
public Libro(int id, String titulo, String autor, String anio, String edicion, String lugar) {
    this(id, titulo, autor, anio, edicion, lugar, 1, 0, 1);
}
```

Se usa cuando el libro ya tiene identificador, por ejemplo al leerlo desde la base de datos.

### 4. Constructor completo

```java
public Libro(
        int id,
        String titulo,
        String autor,
        String anio,
        String edicion,
        String lugar,
        int ejemplaresTotales,
        int prestados,
        int disponibles) {
    this.id = id;
    this.titulo = titulo;
    this.autor = autor;
    this.anio = anio;
    this.edicion = edicion;
    this.lugar = lugar;
    this.ejemplaresTotales = ejemplaresTotales;
    this.prestados = prestados;
    this.disponibles = disponibles;
}
```

Inicializa todos los datos del libro, incluyendo los conteos del catálogo.

## Métodos

### 1. Getters

```java
public int getId()
public String getTitulo()
public String getAutor()
public String getAnio()
public String getEdicion()
public String getLugar()
public int getEjemplaresTotales()
public int getPrestados()
public int getDisponibles()
```

Estos métodos retornan los valores guardados en el objeto.

### 2. Setters

```java
public void setId(int id)
public void setTitulo(String titulo)
public void setAutor(String autor)
public void setAnio(String anio)
public void setEdicion(String edicion)
public void setLugar(String lugar)
public void setEjemplaresTotales(int ejemplaresTotales)
public void setPrestados(int prestados)
public void setDisponibles(int disponibles)
```

Estos métodos modifican los valores del libro.

El repositorio usa `setId(...)` para colocar el identificador generado por la base de datos después de guardar un libro.
