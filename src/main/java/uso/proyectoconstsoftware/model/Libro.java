package uso.proyectoconstsoftware.model;

import java.util.ArrayList;
import java.util.List;
import uso.proyectoconstsoftware.model.estados.EstadoLibro;
import uso.proyectoconstsoftware.model.estados.TipoEjemplar;

/**
 * Representa la informacion de dominio correspondiente a Libro.
 */
public class Libro {
    private int id;
    private String titulo;
    private String autor;
    private String anio;
    private String edicion;
    private String lugar;
    private String rutaPortada;
    private int numeroDeEjemplaresTotales;
    private int numeroDeEjemplaresPrestados;
    private int numeroDeEjemplaresDisponiblesParaPrestamo;
    private List<EjemplarLibro> listaDeEjemplares;

    /**
     * Crea una instancia de Libro con los datos proporcionados.
     *
     * @param titulo titulo del libro.
     * @param autor autor del libro.
     * @param anio anio de publicacion.
     * @param edicion edicion del libro.
     * @param lugar lugar de publicacion.
     */
    public Libro(String titulo, String autor, String anio, String edicion, String lugar) {
        this(0, titulo, autor, anio, edicion, lugar);
    }

    /**
     * Crea una instancia de Libro con los datos proporcionados.
     *
     * @param id identificador del registro.
     * @param titulo titulo del libro.
     * @param autor autor del libro.
     * @param anio anio de publicacion.
     * @param edicion edicion del libro.
     * @param lugar lugar de publicacion.
     */
    public Libro(int id, String titulo, String autor, String anio, String edicion, String lugar) {
        this.id = id;
        this.titulo = titulo;
        this.autor = autor;
        this.anio = anio;
        this.edicion = edicion;
        this.lugar = lugar;
        this.rutaPortada = null;
        this.numeroDeEjemplaresTotales = 0;
        this.numeroDeEjemplaresPrestados = 0;
        this.numeroDeEjemplaresDisponiblesParaPrestamo = 0;
        this.listaDeEjemplares = new ArrayList<>();
    }

    /**
     * Obtiene el valor de id.
     *
     * @return valor numerico solicitado.
     */
    public int getId() {
        return id;
    }

    /**
     * Actualiza el valor de id.
     *
     * @param id identificador del registro.
     */
    public void setId(int id) {
        this.id = id;
    }

    /**
     * Obtiene el valor de titulo.
     *
     * @return texto resultante.
     */
    public String getTitulo() {
        return titulo;
    }

    /**
     * Actualiza el valor de titulo.
     *
     * @param titulo titulo del libro.
     */
    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    /**
     * Obtiene el valor de autor.
     *
     * @return texto resultante.
     */
    public String getAutor() {
        return autor;
    }

    /**
     * Actualiza el valor de autor.
     *
     * @param autor autor del libro.
     */
    public void setAutor(String autor) {
        this.autor = autor;
    }

    /**
     * Obtiene el valor de anio.
     *
     * @return texto resultante.
     */
    public String getAnio() {
        return anio;
    }

    /**
     * Actualiza el valor de anio.
     *
     * @param anio anio de publicacion.
     */
    public void setAnio(String anio) {
        this.anio = anio;
    }

    /**
     * Obtiene el valor de edicion.
     *
     * @return texto resultante.
     */
    public String getEdicion() {
        return edicion;
    }

    /**
     * Actualiza el valor de edicion.
     *
     * @param edicion edicion del libro.
     */
    public void setEdicion(String edicion) {
        this.edicion = edicion;
    }

    /**
     * Obtiene el valor de lugar.
     *
     * @return texto resultante.
     */
    public String getLugar() {
        return lugar;
    }

    /**
     * Actualiza el valor de lugar.
     *
     * @param lugar lugar de publicacion.
     */
    public void setLugar(String lugar) {
        this.lugar = lugar;
    }

    /**
     * Obtiene el valor de rutaPortada.
     *
     * @return texto resultante.
     */
    public String getRutaPortada() {
        return rutaPortada;
    }

    /**
     * Actualiza el valor de rutaPortada.
     *
     * @param rutaPortada ruta de la imagen de portada.
     */
    public void setRutaPortada(String rutaPortada) {
        this.rutaPortada = rutaPortada;
    }
    
    /**
     * Obtiene el valor de listaDeEjemplares.
     *
     * @return lista de resultados encontrados; puede estar vacia.
     */
    public List<EjemplarLibro> getListaDeEjemplares() {
        return List.copyOf(listaDeEjemplares);
    }

    /**
     * Carga la informacion necesaria para continuar el flujo.
     *
     * @param ejemplares valor de ejemplares usado por la operacion.
     */
    public void cargarEjemplares(List<EjemplarLibro> ejemplares) {
        listaDeEjemplares.clear();
        if (ejemplares != null) {
            listaDeEjemplares.addAll(ejemplares);
        }
        actualizarContadoresDesdeEjemplares();
    }

    /**
     * Agrega el elemento indicado.
     *
     * @param ejemplar valor de ejemplar usado por la operacion.
     */
    public void agregarEjemplar(EjemplarLibro ejemplar) {
        if (ejemplar == null) {
            throw new IllegalArgumentException("El ejemplar es obligatorio.");
        }

        listaDeEjemplares.add(ejemplar);
        actualizarContadoresDesdeEjemplares();
    }
    

    /**
     * Obtiene el valor de numeroDeEjemplaresTotales.
     *
     * @return valor numerico solicitado.
     */
    public int getNumeroDeEjemplaresTotales() {
        return numeroDeEjemplaresTotales;
    }

    /**
     * Obtiene el valor de numeroDeEjemplaresDisponibles.
     *
     * @return valor numerico solicitado.
     */
    public int getNumeroDeEjemplaresDisponibles() {
        return contarPorEstado(EstadoLibro.DISPONIBLE);
    }

    /**
     * Obtiene el valor de numeroDeEjemplaresDisponiblesParaPrestamo.
     *
     * @return valor numerico solicitado.
     */
    public int getNumeroDeEjemplaresDisponiblesParaPrestamo() {
        return numeroDeEjemplaresDisponiblesParaPrestamo;
    }

    /**
     * Obtiene el valor de numeroDeEjemplaresPrestados.
     *
     * @return valor numerico solicitado.
     */
    public int getNumeroDeEjemplaresPrestados() {
        return numeroDeEjemplaresPrestados;
    }

    /**
     * Actualiza el valor de contadoresEjemplares.
     *
     * @param totales valor de totales usado por la operacion.
     * @param prestados valor de prestados usado por la operacion.
     * @param disponiblesParaPrestamo valor de disponiblesParaPrestamo usado por la operacion.
     */
    public void setContadoresEjemplares(int totales, int prestados, int disponiblesParaPrestamo) {
        this.numeroDeEjemplaresTotales = Math.max(0, totales);
        this.numeroDeEjemplaresPrestados = Math.max(0, prestados);
        this.numeroDeEjemplaresDisponiblesParaPrestamo = Math.max(0, disponiblesParaPrestamo);
    }

    /**
     * Obtiene el valor de numeroDeEjemplaresNoDisponibles.
     *
     * @return valor numerico solicitado.
     */
    public int getNumeroDeEjemplaresNoDisponibles() {
        return contarPorEstado(EstadoLibro.NO_DISPONIBLE);
    }

    /**
     * Obtiene el valor de numeroDeEjemplaresParaConsulta.
     *
     * @return valor numerico solicitado.
     */
    public int getNumeroDeEjemplaresParaConsulta() {
        return contarPorTipo(TipoEjemplar.CONSULTA);
    }

    /**
     * Obtiene el valor de numeroDeEjemplaresParaPrestamo.
     *
     * @return valor numerico solicitado.
     */
    public int getNumeroDeEjemplaresParaPrestamo() {
        return contarPorTipo(TipoEjemplar.PRESTAMO);
    }

    /**
     * Ejecuta la accion asociada a este metodo.
     *
     * @param estado estado que se aplicara o consultara.
     *
     * @return valor numerico solicitado.
     */
    private int contarPorEstado(EstadoLibro estado) {
        int total = 0;
        for (EjemplarLibro ejemplar : listaDeEjemplares) {
            if (ejemplar.getEstado() == estado) {
                total++;
            }
        }
        return total;
    }

    /**
     * Ejecuta la accion asociada a este metodo.
     *
     * @param tipo tipo de ejemplar.
     *
     * @return valor numerico solicitado.
     */
    private int contarPorTipo(TipoEjemplar tipo) {
        int total = 0;
        for (EjemplarLibro ejemplar : listaDeEjemplares) {
            if (ejemplar.getTipo() == tipo) {
                total++;
            }
        }
        return total;
    }

    /**
     * Ejecuta la accion asociada a este metodo.
     *
     * @param tipo tipo de ejemplar.
     * @param estado estado que se aplicara o consultara.
     *
     * @return valor numerico solicitado.
     */
    private int contarPorTipoYEstado(TipoEjemplar tipo, EstadoLibro estado) {
        int total = 0;
        for (EjemplarLibro ejemplar : listaDeEjemplares) {
            if (ejemplar.getTipo() == tipo && ejemplar.getEstado() == estado) {
                total++;
            }
        }
        return total;
    }

    /**
     * Actualiza la informacion indicada.
     */
    private void actualizarContadoresDesdeEjemplares() {
        numeroDeEjemplaresTotales = listaDeEjemplares.size();
        numeroDeEjemplaresPrestados = contarPorEstado(EstadoLibro.PRESTADO);
        numeroDeEjemplaresDisponiblesParaPrestamo = contarPorTipoYEstado(TipoEjemplar.PRESTAMO, EstadoLibro.DISPONIBLE);
    }
}
