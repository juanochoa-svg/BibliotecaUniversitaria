package uso.proyectoconstsoftware.service;

import uso.proyectoconstsoftware.model.Libro;
import uso.proyectoconstsoftware.repository.LibroRepository;

import java.util.List;

/**
 * Contiene la logica de aplicacion relacionada con libro.
 */
public class LibroService {
    
    private final LibroRepository libroRepository;

    /**
     * Crea una instancia de LibroService con los datos proporcionados.
     */
    public LibroService() {
        this(new LibroRepository());
    }

    /**
     * Crea una instancia de LibroService con los datos proporcionados.
     *
     * @param libroRepository valor de libroRepository usado por la operacion.
     */
    public LibroService(LibroRepository libroRepository) {
        this.libroRepository = libroRepository;
    }
    
    /**
     * Registra la operacion solicitada en el dominio.
     *
     * @param titulo titulo del libro.
     * @param autor autor del libro.
     * @param anio anio de publicacion.
     * @param edicion edicion del libro.
     * @param lugar lugar de publicacion.
     *
     * @return true si la operacion se completo correctamente; false en caso contrario.
     */
    public boolean registrarLibro(
              String titulo,
              String autor,
              String anio,
              String edicion,
              String lugar
    ){
        return registrarLibro(titulo, autor, anio, edicion, lugar, null);
    }

    /**
     * Registra la operacion solicitada en el dominio.
     *
     * @param titulo titulo del libro.
     * @param autor autor del libro.
     * @param anio anio de publicacion.
     * @param edicion edicion del libro.
     * @param lugar lugar de publicacion.
     * @param rutaPortada ruta de la imagen de portada.
     *
     * @return true si la operacion se completo correctamente; false en caso contrario.
     */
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
    
    /**
     * Elimina el registro indicado.
     *
     * @param libro libro usado por la operacion.
     *
     * @return true si la operacion se completo correctamente; false en caso contrario.
     */
    public boolean eliminarLibro(Libro libro){
        if(libro == null){
            return false;
        }
        
        if (libro.getId() <= 0) {
            return false;
        }

        return libroRepository.eliminarLibro(libro.getId());
    }

    /**
     * Elimina el registro indicado.
     *
     * @param id identificador del registro.
     *
     * @return true si la operacion se completo correctamente; false en caso contrario.
     */
    public boolean eliminarLibro(int id){
        if(id <= 0){
            return false;
        }

        return libroRepository.eliminarLibro(id);
    }
    
    /**
     * Busca registros que coincidan con el criterio indicado.
     *
     * @param id identificador del registro.
     *
     * @return resultado de la operacion.
     */
    public Libro buscarLibroPorId(int id){
        if(id <= 0){
            return null;
        }
        return libroRepository.buscarPorId(id);
    }

    /**
     * Obtiene el dato solicitado.
     *
     * @param id identificador del registro.
     *
     * @return resultado de la operacion.
     */
    public Libro obtenerLibroPorId(int id){
        return buscarLibroPorId(id);
    }

    /**
     * Actualiza la informacion indicada.
     *
     * @param id identificador del registro.
     * @param titulo titulo del libro.
     * @param autor autor del libro.
     * @param anio anio de publicacion.
     * @param edicion edicion del libro.
     * @param lugar lugar de publicacion.
     *
     * @return true si la operacion se completo correctamente; false en caso contrario.
     */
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

    /**
     * Actualiza la informacion indicada.
     *
     * @param id identificador del registro.
     * @param titulo titulo del libro.
     * @param autor autor del libro.
     * @param anio anio de publicacion.
     * @param edicion edicion del libro.
     * @param lugar lugar de publicacion.
     * @param rutaPortada ruta de la imagen de portada.
     *
     * @return true si la operacion se completo correctamente; false en caso contrario.
     */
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

    /**
     * Lista los registros disponibles para la consulta solicitada.
     *
     * @return lista de resultados encontrados; puede estar vacia.
     */
    public List<Libro> listarTodos(){
        return libroRepository.listarTodos();
    }
    
    /**
     * Busca registros que coincidan con el criterio indicado.
     *
     * @param titulo titulo del libro.
     *
     * @return lista de resultados encontrados; puede estar vacia.
     */
    public List<Libro> buscarLibroPorTitulo(String titulo){
        if(titulo == null || titulo.isBlank()){
            throw new IllegalArgumentException("Ingrese el título del libro.");
        }
        return libroRepository.buscarPorTitulo(titulo);
    }
    
    /**
     * Busca registros que coincidan con el criterio indicado.
     *
     * @param autor autor del libro.
     *
     * @return lista de resultados encontrados; puede estar vacia.
     */
    public List<Libro> buscarLibroPorAutor(String autor){
        if(autor == null || autor.isBlank()){
            throw new IllegalArgumentException("Ingrese el nombre del autor.");
        }
        return libroRepository.buscarPorAutor(autor);
    }
    
    
}
