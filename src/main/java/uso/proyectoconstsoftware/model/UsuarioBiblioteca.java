package uso.proyectoconstsoftware.model;

import java.util.ArrayList;
import uso.proyectoconstsoftware.model.Prestamo;
import uso.proyectoconstsoftware.model.Sancion;

/**
 * Representa a un estudiante ya registrado en la base de biblioteca.
 */
public class UsuarioBiblioteca {
    private final int idUsuarioBiblioteca;
    private final int idEstudianteUniversidad;
    private final String matricula;
    private int prestamosTotales;
    private int prestamosActivos;
    private int prestamosVencidos;
    private int sancionesActivas;
    private ArrayList<Prestamo> listaDePrestamos;
    private ArrayList<Sancion> listaDeSanciones;
    

    /**
     * Crea una instancia de UsuarioBiblioteca con los datos proporcionados.
     *
     * @param id identificador del registro.
     * @param idEstudianteUniversidad valor de idEstudianteUniversidad usado por la operacion.
     * @param matricula matricula del estudiante.
     */
    public UsuarioBiblioteca(int id, int idEstudianteUniversidad, String matricula) {
        this.idUsuarioBiblioteca = id;
        this.idEstudianteUniversidad = idEstudianteUniversidad;
        this.matricula = matricula;
        this.prestamosTotales = 0;
        this.prestamosActivos = 0;
        this.prestamosVencidos = 0;
        this.sancionesActivas = 0;
        this.listaDePrestamos = new ArrayList<>();
        this.listaDeSanciones = new ArrayList<>();
    }

    /**
     * Obtiene el valor de idUsuarioBiblioteca.
     *
     * @return valor numerico solicitado.
     */
    public int getIdUsuarioBiblioteca() {
        return idUsuarioBiblioteca;
    }

    /**
     * Obtiene el valor de idEstudianteUniversidad.
     *
     * @return valor numerico solicitado.
     */
    public int getIdEstudianteUniversidad() {
        return idEstudianteUniversidad;
    }

    /**
     * Obtiene el valor de matricula.
     *
     * @return texto resultante.
     */
    public String getMatricula() {
        return matricula;
    }

    /**
     * Obtiene el valor de listaDePrestamos.
     *
     * @return resultado de la operacion.
     */
    public ArrayList<Prestamo> getListaDePrestamos() {
        return listaDePrestamos;
    }

    /**
     * Agrega el elemento indicado.
     *
     * @param prestamo prestamo usado por la operacion.
     */
    public void agregarPrestamo(Prestamo prestamo) {
        if (listaDePrestamos.size() >= 3) {
            throw new IllegalStateException("El alumno ha alcanzado el máximo de préstamos.");
        }
        listaDePrestamos.add(prestamo);
        prestamosTotales = listaDePrestamos.size();
    }
    
    /**
     * Obtiene el valor de numeroDePrestamos.
     *
     * @return valor numerico solicitado.
     */
    public int getNumeroDePrestamos(){
        return prestamosTotales;
    }

    /**
     * Obtiene el valor de prestamosTotales.
     *
     * @return valor numerico solicitado.
     */
    public int getPrestamosTotales() {
        return prestamosTotales;
    }

    /**
     * Obtiene el valor de prestamosActivos.
     *
     * @return valor numerico solicitado.
     */
    public int getPrestamosActivos() {
        return prestamosActivos;
    }

    /**
     * Obtiene el valor de prestamosVencidos.
     *
     * @return valor numerico solicitado.
     */
    public int getPrestamosVencidos() {
        return prestamosVencidos;
    }

    /**
     * Obtiene el valor de sancionesActivas.
     *
     * @return valor numerico solicitado.
     */
    public int getSancionesActivas() {
        return sancionesActivas;
    }

    /**
     * Actualiza el valor de contadores.
     *
     * @param prestamosTotales valor de prestamosTotales usado por la operacion.
     * @param prestamosActivos valor de prestamosActivos usado por la operacion.
     * @param prestamosVencidos valor de prestamosVencidos usado por la operacion.
     * @param sancionesActivas valor de sancionesActivas usado por la operacion.
     */
    public void setContadores(int prestamosTotales, int prestamosActivos, int prestamosVencidos, int sancionesActivas) {
        this.prestamosTotales = Math.max(0, prestamosTotales);
        this.prestamosActivos = Math.max(0, prestamosActivos);
        this.prestamosVencidos = Math.max(0, prestamosVencidos);
        this.sancionesActivas = Math.max(0, sancionesActivas);
    }

    /**
     * Obtiene el valor de listaDeSanciones.
     *
     * @return resultado de la operacion.
     */
    public ArrayList<Sancion> getListaDeSanciones() {
        return listaDeSanciones;
    }

    /**
     * Agrega el elemento indicado.
     *
     * @param sancion sancion usada por la operacion.
     */
    public void agregarSancion(Sancion sancion) {
        if (listaDeSanciones.size() >= 3) {
            throw new IllegalStateException("El alumno ha alcanzado el máximo de sanciones.");
        }
        
        listaDeSanciones.add(sancion);
        sancionesActivas = listaDeSanciones.size();
    }    
    
    /**
     * Obtiene el valor de numeroDeSanciones.
     *
     * @return valor numerico solicitado.
     */
    public int getNumeroDeSanciones(){
        return sancionesActivas;
    }
}
