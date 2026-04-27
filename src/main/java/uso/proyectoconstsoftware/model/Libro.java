package uso.proyectoconstsoftware.model;

import java.util.ArrayList;
import java.util.List;
import uso.proyectoconstsoftware.model.estados.EstadoLibro;
import uso.proyectoconstsoftware.model.estados.TipoEjemplar;

public class Libro {
    private int id;
    private String titulo;
    private String autor;
    private String anio;
    private String edicion;
    private String lugar;
    private String rutaPortada;
    private final List<EjemplarLibro> listaDeEjemplares;

    public Libro(String titulo, String autor, String anio, String edicion, String lugar) {
        this(0, titulo, autor, anio, edicion, lugar);
    }

    public Libro(int id, String titulo, String autor, String anio, String edicion, String lugar) {
        this.id = id;
        this.titulo = titulo;
        this.autor = autor;
        this.anio = anio;
        this.edicion = edicion;
        this.lugar = lugar;
        this.rutaPortada = null;
        this.listaDeEjemplares = new ArrayList<>();
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public String getAutor() {
        return autor;
    }

    public void setAutor(String autor) {
        this.autor = autor;
    }

    public String getAnio() {
        return anio;
    }

    public void setAnio(String anio) {
        this.anio = anio;
    }

    public String getEdicion() {
        return edicion;
    }

    public void setEdicion(String edicion) {
        this.edicion = edicion;
    }

    public String getLugar() {
        return lugar;
    }

    public void setLugar(String lugar) {
        this.lugar = lugar;
    }

    public String getRutaPortada() {
        return rutaPortada;
    }

    public void setRutaPortada(String rutaPortada) {
        this.rutaPortada = rutaPortada;
    }
    
    public List<EjemplarLibro> getListaDeEjemplares() {
        return List.copyOf(listaDeEjemplares);
    }

    public void cargarEjemplares(List<EjemplarLibro> ejemplares) {
        listaDeEjemplares.clear();
        if (ejemplares != null) {
            listaDeEjemplares.addAll(ejemplares);
        }
    }

    public void agregarEjemplar(EjemplarLibro ejemplar) {
        if (ejemplar == null) {
            throw new IllegalArgumentException("El ejemplar es obligatorio.");
        }

        listaDeEjemplares.add(ejemplar);
    }

    public int getNumeroDeEjemplaresTotales() {
        return listaDeEjemplares.size();
    }

    public int getNumeroDeEjemplaresDisponibles() {
        return contarPorEstado(EstadoLibro.DISPONIBLE);
    }

    public int getNumeroDeEjemplaresDisponiblesParaPrestamo() {
        return contarPorTipoYEstado(TipoEjemplar.PRESTAMO, EstadoLibro.DISPONIBLE);
    }

    public int getNumeroDeEjemplaresPrestados() {
        return contarPorEstado(EstadoLibro.PRESTADO);
    }

    public int getNumeroDeEjemplaresNoDisponibles() {
        return contarPorEstado(EstadoLibro.NO_DISPONIBLE);
    }

    public int getNumeroDeEjemplaresParaConsulta() {
        return contarPorTipo(TipoEjemplar.CONSULTA);
    }

    public int getNumeroDeEjemplaresParaPrestamo() {
        return contarPorTipo(TipoEjemplar.PRESTAMO);
    }

    private int contarPorEstado(EstadoLibro estado) {
        int total = 0;
        for (EjemplarLibro ejemplar : listaDeEjemplares) {
            if (ejemplar.getEstado() == estado) {
                total++;
            }
        }
        return total;
    }

    private int contarPorTipo(TipoEjemplar tipo) {
        int total = 0;
        for (EjemplarLibro ejemplar : listaDeEjemplares) {
            if (ejemplar.getTipo() == tipo) {
                total++;
            }
        }
        return total;
    }

    private int contarPorTipoYEstado(TipoEjemplar tipo, EstadoLibro estado) {
        int total = 0;
        for (EjemplarLibro ejemplar : listaDeEjemplares) {
            if (ejemplar.getTipo() == tipo && ejemplar.getEstado() == estado) {
                total++;
            }
        }
        return total;
    }
}
