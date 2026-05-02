package uso.proyectoconstsoftware.service;

import uso.proyectoconstsoftware.model.Libro;
import uso.proyectoconstsoftware.repository.LibroRepository;

import java.util.List;

public class LibroService {
    
    private final LibroRepository libroRepository = new LibroRepository();

    
    
    public boolean registrarLibro(
              String titulo,
              String autor,
              String anio,
              String edicion,
              String lugar,
              String rutaPortada
    ){
        if (titulo == null || titulo.isBlank()) {
              throw new IllegalArgumentException("El título es obligatorio.");
          }

          if (autor == null || autor.isBlank()) {
              throw new IllegalArgumentException("El autor es obligatorio.");
          }

          Libro libro = new Libro(titulo, autor, anio, edicion, lugar);
          libro.setRutaPortada(rutaPortada);
          return libroRepository.guardarLibro(libro);
    }
    
    public boolean eliminarLibro(Libro libro){
        if(libro == null){
            throw new IllegalArgumentException("Seleccione un  libro");
        }
        
        if (libro.getId() <= 0) {
          throw new IllegalArgumentException("El libro seleccionado no tiene un id válido.");
      }

        return libroRepository.eliminarLibro(libro.getId());
    }
    
    public Libro buscarLibroPorId(int id){
        if(id <= 0){
            throw new IllegalArgumentException("Ingrese un id válido.");
        }
        return libroRepository.buscarPorId(id);
    }
    
    
    
/*
    private final LibroRepository libroRepository;

    public LibroService() {
        this(new LibroRepository());
    }

    public LibroService(LibroRepository libroRepository) {
        this.libroRepository = libroRepository;
    }

    

    public boolean registrarLibro(
            String titulo,
            String autor,
            String anio,
            String edicion,
            String lugar
            ) {
        if (titulo == null || titulo.isBlank()) {
            return false;
        }

        if (autor == null || autor.isBlank()) {
            return false;
        }

        Libro libro = new Libro(titulo, autor, anio, edicion, lugar);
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

    

    public boolean actualizarLibro(
            int id,
            String titulo,
            String autor,
            String anio,
            String edicion,
            String lugar) {
        if (id <= 0) {
            return false;
        }

        if (titulo == null || titulo.isBlank()) {
            return false;
        }

        if (autor == null || autor.isBlank()) {
            return false;
        }

        Libro libro = new Libro(id, titulo, autor, anio, edicion, lugar);
        return libroRepository.actualizar(libro);
    }

    public boolean eliminarLibro(int id) {
        if (id <= 0) {
            return false;
        }

        return libroRepository.eliminar(id);
    }
*/
}
