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

    @FXML
    private void initialize() {
        columnaUsuario.setCellValueFactory(new PropertyValueFactory<>("usuario"));
        columnaLibro.setCellValueFactory(new PropertyValueFactory<>("libro"));
        columnaSalida.setCellValueFactory(new PropertyValueFactory<>("salida"));
        columnaLimite.setCellValueFactory(new PropertyValueFactory<>("limite"));
        columnaEstado.setCellValueFactory(new PropertyValueFactory<>("estado"));

        cargarPrestamosActuales();
    }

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

    private PrestamoActualFila crearFila(Prestamo prestamo) {
        return new PrestamoActualFila(
                obtenerNombreUsuario(prestamo.getUsuarioId()),
                obtenerTituloLibro(prestamo.getLibroId(), prestamo.getNumeroDeEjemplar()),
                prestamo.getFechaPrestamo().format(FORMATO_FECHA),
                prestamo.getFechaLimite().format(FORMATO_FECHA),
                prestamo.getEstado().name()
        );
    }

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

    private String obtenerTituloLibro(int libroId, int numeroEjemplar) {
        Libro libro = libroRepository.buscarPorId(libroId);
        if (libro == null) {
            return "Libro " + libroId + " / Ejemplar " + numeroEjemplar;
        }

        return libro.getTitulo() + " / Ejemplar " + numeroEjemplar;
    }

    private String normalizar(String texto) {
        if (texto == null) {
            return "";
        }

        return texto.trim().toLowerCase();
    }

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

        public PrestamoActualFila(String usuario, String libro, String salida, String limite, String estado) {
            this.usuario = usuario;
            this.libro = libro;
            this.salida = salida;
            this.limite = limite;
            this.estado = estado;
        }

        public String getUsuario() {
            return usuario;
        }

        public String getLibro() {
            return libro;
        }

        public String getSalida() {
            return salida;
        }

        public String getLimite() {
            return limite;
        }

        public String getEstado() {
            return estado;
        }
    }
}
