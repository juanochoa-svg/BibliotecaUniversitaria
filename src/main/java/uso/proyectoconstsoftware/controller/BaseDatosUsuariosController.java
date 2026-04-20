package uso.proyectoconstsoftware.controller;

import java.util.List;
import java.util.Optional;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import uso.proyectoconstsoftware.model.biblioteca.UsuarioBiblioteca;
import uso.proyectoconstsoftware.model.universidad.EstudianteUniversidad;
import uso.proyectoconstsoftware.repository.biblioteca.UsuarioRepository;
import uso.proyectoconstsoftware.repository.universidad.EstudianteRepository;

/**
 * Controla la consulta de usuarios registrados en biblioteca.
 */
public class BaseDatosUsuariosController {

    private static final String CATEGORIA_MATRICULA = "Matrícula";
    private static final String CATEGORIA_ID = "ID";
    private static final String CATEGORIA_NOMBRE = "Nombre";

    private final UsuarioRepository usuarioRepository = new UsuarioRepository();
    private final EstudianteRepository estudianteRepository = new EstudianteRepository();

    @FXML
    private ComboBox<String> comboCategoria;

    @FXML
    private TextField campoBusqueda;

    @FXML
    private Button botonBuscar;

    @FXML
    private TableView<UsuarioRegistradoFila> tablaUsuarios;

    @FXML
    private TableColumn<UsuarioRegistradoFila, Integer> columnaId;

    @FXML
    private TableColumn<UsuarioRegistradoFila, String> columnaNombreUsuario;

    @FXML
    private TableColumn<UsuarioRegistradoFila, String> columnaMatricula;

    @FXML
    private TableColumn<UsuarioRegistradoFila, String> columnaEstado;

    @FXML
    private TableColumn<UsuarioRegistradoFila, Integer> columnaPrestamosVigentes;

    @FXML
    private TableColumn<UsuarioRegistradoFila, Integer> columnaPrestamosVencidos;

    @FXML
    private TableColumn<UsuarioRegistradoFila, String> columnaSancion;

    @FXML
    public void initialize() {
        comboCategoria.setItems(FXCollections.observableArrayList(
                CATEGORIA_MATRICULA,
                CATEGORIA_ID,
                CATEGORIA_NOMBRE
        ));
        comboCategoria.getSelectionModel().select(CATEGORIA_MATRICULA);

        columnaId.setCellValueFactory(new PropertyValueFactory<>("id"));
        columnaNombreUsuario.setCellValueFactory(new PropertyValueFactory<>("nombreUsuario"));
        columnaMatricula.setCellValueFactory(new PropertyValueFactory<>("matricula"));
        columnaEstado.setCellValueFactory(new PropertyValueFactory<>("estado"));
        columnaPrestamosVigentes.setCellValueFactory(new PropertyValueFactory<>("prestamosVigentes"));
        columnaPrestamosVencidos.setCellValueFactory(new PropertyValueFactory<>("prestamosVencidos"));
        columnaSancion.setCellValueFactory(new PropertyValueFactory<>("sancion"));

        botonBuscar.setOnAction(event -> buscar());
        cargarUsuarios();
    }

    @FXML
    private void buscar() {
        String texto = campoBusqueda.getText();
        if (texto == null || texto.isBlank()) {
            cargarUsuarios();
            return;
        }

        try {
            String criterio = texto.trim();
            List<UsuarioRegistradoFila> usuarios = usuarioRepository.listarTodos().stream()
                    .map(this::crearFila)
                    .filter(fila -> coincideConBusqueda(fila, criterio))
                    .toList();
            tablaUsuarios.setItems(FXCollections.observableArrayList(usuarios));
        } catch (IllegalStateException e) {
            mostrarError("No fue posible buscar usuarios", e.getMessage());
        }
    }

    private void cargarUsuarios() {
        try {
            List<UsuarioRegistradoFila> usuarios = usuarioRepository.listarTodos().stream()
                    .map(this::crearFila)
                    .toList();
            tablaUsuarios.setItems(FXCollections.observableArrayList(usuarios));
        } catch (IllegalStateException e) {
            mostrarError("No fue posible cargar usuarios", e.getMessage());
        }
    }

    private boolean coincideConBusqueda(UsuarioRegistradoFila fila, String criterio) {
        String categoria = comboCategoria.getValue();
        String texto = criterio.toLowerCase();

        if (CATEGORIA_ID.equals(categoria)) {
            return Integer.toString(fila.getId()).equals(criterio);
        }

        if (CATEGORIA_NOMBRE.equals(categoria)) {
            return fila.getNombreUsuario().toLowerCase().contains(texto);
        }

        return fila.getMatricula().toLowerCase().contains(texto);
    }

    private UsuarioRegistradoFila crearFila(UsuarioBiblioteca usuario) {
        Optional<EstudianteUniversidad> estudiante = estudianteRepository.buscarPorId(usuario.getIdEstudianteUniversidad());
        String nombre = estudiante
                .map(EstudianteUniversidad::getNombreCompleto)
                .filter(valor -> !valor.isBlank())
                .orElse("Estudiante " + usuario.getIdEstudianteUniversidad());

        return new UsuarioRegistradoFila(
                usuario.getIdUsuarioBiblioteca(),
                nombre,
                usuario.getMatricula(),
                usuario.isActivo() ? "Activo" : "Inactivo",
                0,
                0,
                "Sin sanción"
        );
    }

    private void mostrarError(String titulo, String mensaje) {
        Alert alerta = new Alert(Alert.AlertType.ERROR);
        alerta.setTitle(titulo);
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }

    public static class UsuarioRegistradoFila {
        private final int id;
        private final String nombreUsuario;
        private final String matricula;
        private final String estado;
        private final int prestamosVigentes;
        private final int prestamosVencidos;
        private final String sancion;

        public UsuarioRegistradoFila(
                int id,
                String nombreUsuario,
                String matricula,
                String estado,
                int prestamosVigentes,
                int prestamosVencidos,
                String sancion
        ) {
            this.id = id;
            this.nombreUsuario = nombreUsuario;
            this.matricula = matricula;
            this.estado = estado;
            this.prestamosVigentes = prestamosVigentes;
            this.prestamosVencidos = prestamosVencidos;
            this.sancion = sancion;
        }

        public int getId() {
            return id;
        }

        public String getNombreUsuario() {
            return nombreUsuario;
        }

        public String getMatricula() {
            return matricula;
        }

        public String getEstado() {
            return estado;
        }

        public int getPrestamosVigentes() {
            return prestamosVigentes;
        }

        public int getPrestamosVencidos() {
            return prestamosVencidos;
        }

        public String getSancion() {
            return sancion;
        }
    }
}
