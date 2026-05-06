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
    
    public boolean registrarLibro(
              String titulo,
              String autor,
              String anio,
              String edicion,
              String lugar
    ){
        return registrarLibro(titulo, autor, anio, edicion, lugar, null);
    }

    public boolean registrarLibro(
              String titulo,
              String autor,
              String anio,
              String edicion,
              String lugar,
              String rutaPortada
    ){
        if (titulo == null || titulo.isBlank()) {
              return false;
        }

        if (autor == null || autor.isBlank()) {
              return false;
        }

        Libro libro = new Libro(titulo, autor, anio, edicion, lugar);
        libro.setRutaPortada(rutaPortada);
        return libroRepository.guardarLibro(libro);
    }
    
    public boolean eliminarLibro(Libro libro){
        if(libro == null){
            return false;
        }
        
        if (libro.getId() <= 0) {
            return false;
        }

        return libroRepository.eliminarLibro(libro.getId());
    }

    public boolean eliminarLibro(int id){
        if(id <= 0){
            return false;
        }

        return libroRepository.eliminarLibro(id);
    }
    
    public Libro buscarLibroPorId(int id){
        if(id <= 0){
            return null;
        }
        return libroRepository.buscarPorId(id);
    }

    public Libro obtenerLibroPorId(int id){
        return buscarLibroPorId(id);
    }

    public boolean actualizarLibro(
            int id,
            String titulo,
            String autor,
            String anio,
            String edicion,
            String lugar
    ){
        return actualizarLibro(id, titulo, autor, anio, edicion, lugar, null);
    }

    public boolean actualizarLibro(
            int id,
            String titulo,
            String autor,
            String anio,
            String edicion,
            String lugar,
            String rutaPortada
    ){
        if(id <= 0 || titulo == null || titulo.isBlank() || autor == null || autor.isBlank()){
            return false;
        }

        Libro libro = new Libro(id, titulo, autor, anio, edicion, lugar);
        libro.setRutaPortada(rutaPortada);
        return libroRepository.editarLibro(libro, id);
    }

    public List<Libro> listarTodos(){
        return libroRepository.listarTodos();
    }
    
    public List<Libro> buscarLibroPorTitulo(String titulo){
        if(titulo == null || titulo.isBlank()){
            throw new IllegalArgumentException("Ingrese el título del libro.");
        }
        return libroRepository.buscarPorTitulo(titulo);
    }
    
    public List<Libro> buscarLibroPorAutor(String autor){
        if(autor == null || autor.isBlank()){
            throw new IllegalArgumentException("Ingrese el nombre del autor.");
        }
        return libroRepository.buscarPorAutor(autor);
    }
    
    
}
