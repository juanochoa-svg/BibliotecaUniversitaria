package uso.proyectoconstsoftware.service;

import uso.proyectoconstsoftware.model.Libro;
import uso.proyectoconstsoftware.repository.LibroRepository;

import java.util.List;

public class LibroService {

    private final LibroRepository libroRepository;

    public LibroService() {
        this(new LibroRepository());
    }

    public LibroService(LibroRepository libroRepository) {
        this.libroRepository = libroRepository;
    }

    public boolean registrarLibro(String titulo, String autor, String anio, String edicion, String lugar) {
        return registrarLibro(titulo, autor, anio, edicion, lugar, 1, 0, 1);
    }

    public boolean registrarLibro(
            String titulo,
            String autor,
            String anio,
            String edicion,
            String lugar,
            int ejemplaresTotales,
            int prestados,
            int disponibles) {
        if (titulo == null || titulo.isBlank()) {
            return false;
        }

        if (autor == null || autor.isBlank()) {
            return false;
        }

        if (!conteosValidos(ejemplaresTotales, prestados, disponibles)) {
            return false;
        }

        Libro libro = new Libro(titulo, autor, anio, edicion, lugar, ejemplaresTotales, prestados, disponibles);
        return libroRepository.guardar(libro);
    }

    public Libro obtenerLibroPorId(int id) {
        if (id <= 0) {
            return null;
        }

        return libroRepository.buscarPorId(id);
    }

    public List<Libro> obtenerTodosLosLibros() {
        return libroRepository.listarTodos();
    }

    public boolean actualizarLibro(int id, String titulo, String autor, String anio, String edicion, String lugar) {
        return actualizarLibro(id, titulo, autor, anio, edicion, lugar, 1, 0, 1);
    }

    public boolean actualizarLibro(
            int id,
            String titulo,
            String autor,
            String anio,
            String edicion,
            String lugar,
            int ejemplaresTotales,
            int prestados,
            int disponibles) {
        if (id <= 0) {
            return false;
        }

        if (titulo == null || titulo.isBlank()) {
            return false;
        }

        if (autor == null || autor.isBlank()) {
            return false;
        }

        if (!conteosValidos(ejemplaresTotales, prestados, disponibles)) {
            return false;
        }

        Libro libro = new Libro(id, titulo, autor, anio, edicion, lugar, ejemplaresTotales, prestados, disponibles);
        return libroRepository.actualizar(libro);
    }

    public boolean eliminarLibro(int id) {
        if (id <= 0) {
            return false;
        }

        return libroRepository.eliminar(id);
    }

    private boolean conteosValidos(int ejemplaresTotales, int prestados, int disponibles) {
        if (ejemplaresTotales < 0 || prestados < 0 || disponibles < 0) {
            return false;
        }

        return prestados + disponibles == ejemplaresTotales;
    }
}
