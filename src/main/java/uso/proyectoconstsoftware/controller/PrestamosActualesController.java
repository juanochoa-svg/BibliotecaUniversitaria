package uso.proyectoconstsoftware.controller;

import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import uso.proyectoconstsoftware.model.Libro;
import uso.proyectoconstsoftware.model.Prestamo;
import uso.proyectoconstsoftware.model.UsuarioBiblioteca;
import uso.proyectoconstsoftware.model.universidad.EstudianteUniversidad;
import uso.proyectoconstsoftware.repository.LibroRepository;
import uso.proyectoconstsoftware.repository.UsuarioRepository;
import uso.proyectoconstsoftware.repository.universidad.EstudianteRepository;
import uso.proyectoconstsoftware.service.PrestamoService;

/**
 * Controlador JavaFX de la vista asociada a PrestamosActualesController.
 */
public class PrestamosActualesController {
    private static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final PrestamoService prestamoService = new PrestamoService();
    private final UsuarioRepository usuarioRepository = new UsuarioRepository();
    private final EstudianteRepository estudianteRepository = new EstudianteRepository();
    private final LibroRepository libroRepository = new LibroRepository();
    private final List<PrestamoActualFila> prestamosActuales = new ArrayList<>();

    @FXML
    private TextField campoBuscarUsuario;
    @FXML
    private TextField campoBuscarLibro;
    @FXML
    private TableView<PrestamoActualFila> tablaPrestamos;
    @FXML
    private TableColumn<PrestamoActualFila, String> columnaUsuario;
    @FXML
    private TableColumn<PrestamoActualFila, String> columnaLibro;
    @FXML
    private TableColumn<PrestamoActualFila, String> columnaSalida;
    @FXML
    private TableColumn<PrestamoActualFila, String> columnaLimite;
    @FXML
    private TableColumn<PrestamoActualFila, String> columnaEstado;

    /**
     * Inicializa los controles y datos de la vista despues de cargar el FXML.
     */
    @FXML
    private void initialize() {
        columnaUsuario.setCellValueFactory(new PropertyValueFactory<>("usuario"));
        columnaLibro.setCellValueFactory(new PropertyValueFactory<>("libro"));
        columnaSalida.setCellValueFactory(new PropertyValueFactory<>("salida"));
        columnaLimite.setCellValueFactory(new PropertyValueFactory<>("limite"));
        columnaEstado.setCellValueFactory(new PropertyValueFactory<>("estado"));

        cargarPrestamosActuales();
    }

    /**
     * Ejecuta la accion asociada a este metodo.
     */
    @FXML
    private void filtrar() {
        String usuario = normalizar(campoBuscarUsuario.getText());
        String libro = normalizar(campoBuscarLibro.getText());

        List<PrestamoActualFila> filtrados = prestamosActuales.stream()
                .filter(fila -> usuario.isBlank() || normalizar(fila.getUsuario()).contains(usuario))
                .filter(fila -> libro.isBlank() || normalizar(fila.getLibro()).contains(libro))
                .toList();

        tablaPrestamos.setItems(FXCollections.observableArrayList(filtrados));
    }

    /**
     * Carga la informacion necesaria para continuar el flujo.
     */
    private void cargarPrestamosActuales() {
        try {
            prestamosActuales.clear();
            prestamosActuales.addAll(prestamoService.listarPrestamosActivosBiblioteca().stream()
                    .map(this::crearFila)
                    .toList());
            prestamosActuales.addAll(prestamoService.listarPrestamosVencidosBiblioteca().stream()
                    .map(this::crearFila)
                    .toList());

            tablaPrestamos.setItems(FXCollections.observableArrayList(prestamosActuales));
        } catch (RuntimeException e) {
            mostrarError("No fue posible cargar los prestamos actuales", e.getMessage());
        }
    }

    /**
     * Construye un objeto a partir de los datos recibidos.
     *
     * @param prestamo prestamo usado por la operacion.
     *
     * @return resultado de la operacion.
     */
    private PrestamoActualFila crearFila(Prestamo prestamo) {
        return new PrestamoActualFila(
                obtenerNombreUsuario(prestamo.getUsuarioId()),
                obtenerTituloLibro(prestamo.getLibroId(), prestamo.getNumeroDeEjemplar()),
                prestamo.getFechaPrestamo().format(FORMATO_FECHA),
                prestamo.getFechaLimite().format(FORMATO_FECHA),
                prestamo.getEstado().name()
        );
    }

    /**
     * Obtiene el dato solicitado.
     *
     * @param usuarioId valor de usuarioId usado por la operacion.
     *
     * @return texto resultante.
     */
    private String obtenerNombreUsuario(int usuarioId) {
        Optional<UsuarioBiblioteca> usuario = usuarioRepository.buscarPorId(usuarioId);
        if (usuario.isEmpty()) {
            return "Usuario " + usuarioId;
        }

        Optional<EstudianteUniversidad> estudiante = estudianteRepository.buscarPorId(usuario.get().getIdEstudianteUniversidad());
        return estudiante
                .map(EstudianteUniversidad::getNombreCompleto)
                .filter(nombre -> !nombre.isBlank())
                .map(nombre -> nombre + " (" + usuario.get().getMatricula() + ")")
                .orElse(usuario.get().getMatricula());
    }

    /**
     * Obtiene el dato solicitado.
     *
     * @param libroId valor de libroId usado por la operacion.
     * @param numeroEjemplar valor de numeroEjemplar usado por la operacion.
     *
     * @return texto resultante.
     */
    private String obtenerTituloLibro(int libroId, int numeroEjemplar) {
        Libro libro = libroRepository.buscarPorId(libroId);
        if (libro == null) {
            return "Libro " + libroId + " / Ejemplar " + numeroEjemplar;
        }

        return libro.getTitulo() + " / Ejemplar " + numeroEjemplar;
    }

    /**
     * Normaliza el texto para comparaciones consistentes.
     *
     * @param texto texto usado como criterio de busqueda.
     *
     * @return texto resultante.
     */
    private String normalizar(String texto) {
        if (texto == null) {
            return "";
        }

        return texto.trim().toLowerCase();
    }

    /**
     * Muestra informacion o una vista al usuario.
     *
     * @param titulo titulo del libro.
     * @param mensaje mensaje mostrado al usuario.
     */
    private void mostrarError(String titulo, String mensaje) {
        Alert alerta = new Alert(Alert.AlertType.ERROR);
        alerta.setTitle(titulo);
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }

    public static class PrestamoActualFila {
        private final String usuario;
        private final String libro;
        private final String salida;
        private final String limite;
        private final String estado;

        /**
         * Crea una instancia de PrestamoActualFila con los datos proporcionados.
         *
         * @param usuario usuario usado por la operacion.
         * @param libro libro usado por la operacion.
         * @param salida valor de salida usado por la operacion.
         * @param limite valor de limite usado por la operacion.
         * @param estado estado que se aplicara o consultara.
         */
        public PrestamoActualFila(String usuario, String libro, String salida, String limite, String estado) {
            this.usuario = usuario;
            this.libro = libro;
            this.salida = salida;
            this.limite = limite;
            this.estado = estado;
        }

        /**
         * Obtiene el valor de usuario.
         *
         * @return texto resultante.
         */
        public String getUsuario() {
            return usuario;
        }

        /**
         * Obtiene el valor de libro.
         *
         * @return texto resultante.
         */
        public String getLibro() {
            return libro;
        }

        /**
         * Obtiene el valor de salida.
         *
         * @return texto resultante.
         */
        public String getSalida() {
            return salida;
        }

        /**
         * Obtiene el valor de limite.
         *
         * @return texto resultante.
         */
        public String getLimite() {
            return limite;
        }

        /**
         * Obtiene el valor de estado.
         *
         * @return texto resultante.
         */
        public String getEstado() {
            return estado;
        }
    }
}
