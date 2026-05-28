package uso.proyectoconstsoftware.controller;

import java.util.List;
import java.util.Map;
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
import uso.proyectoconstsoftware.model.UsuarioBiblioteca;
import uso.proyectoconstsoftware.model.universidad.EstudianteUniversidad;
import uso.proyectoconstsoftware.repository.UsuarioRepository;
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

    /**
     * Inicializa los controles y datos de la vista despues de cargar el FXML.
     */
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

    /**
     * Busca registros que coincidan con el criterio indicado.
     */
    @FXML
    private void buscar() {
        String texto = campoBusqueda.getText();
        if (texto == null || texto.isBlank()) {
            cargarUsuarios();
            return;
        }

        try {
            String criterio = texto.trim();
            List<UsuarioRegistradoFila> usuarios = crearFilas(usuarioRepository.listarTodos()).stream()
                    .filter(fila -> coincideConBusqueda(fila, criterio))
                    .toList();
            tablaUsuarios.setItems(FXCollections.observableArrayList(usuarios));
        } catch (IllegalStateException e) {
            mostrarError("No fue posible buscar usuarios", e.getMessage());
        }
    }

    /**
     * Carga la informacion necesaria para continuar el flujo.
     */
    private void cargarUsuarios() {
        try {
            List<UsuarioRegistradoFila> usuarios = crearFilas(usuarioRepository.listarTodos());
            tablaUsuarios.setItems(FXCollections.observableArrayList(usuarios));
        } catch (IllegalStateException e) {
            mostrarError("No fue posible cargar usuarios", e.getMessage());
        }
    }

    /**
     * Ejecuta la accion asociada a este metodo.
     *
     * @param fila valor de fila usado por la operacion.
     * @param criterio valor de criterio usado por la operacion.
     *
     * @return true si la operacion se completo correctamente; false en caso contrario.
     */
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

    /**
     * Construye un objeto a partir de los datos recibidos.
     *
     * @param usuarios valor de usuarios usado por la operacion.
     *
     * @return lista de resultados encontrados; puede estar vacia.
     */
    private List<UsuarioRegistradoFila> crearFilas(List<UsuarioBiblioteca> usuarios) {
        Map<Integer, EstudianteUniversidad> estudiantesPorId = estudianteRepository.buscarPorIds(
                usuarios.stream()
                        .map(UsuarioBiblioteca::getIdEstudianteUniversidad)
                        .toList()
        );

        return usuarios.stream()
                .map(usuario -> crearFila(usuario, estudiantesPorId))
                .toList();
    }

    /**
     * Construye un objeto a partir de los datos recibidos.
     *
     * @param usuario usuario usado por la operacion.
     *
     * @return resultado de la operacion.
     */
    private UsuarioRegistradoFila crearFila(UsuarioBiblioteca usuario) {
        return crearFila(usuario, Map.of());
    }

    /**
     * Construye un objeto a partir de los datos recibidos.
     *
     * @param usuario usuario usado por la operacion.
     * @param estudiantesPorId valor de estudiantesPorId usado por la operacion.
     *
     * @return resultado de la operacion.
     */
    private UsuarioRegistradoFila crearFila(
            UsuarioBiblioteca usuario,
            Map<Integer, EstudianteUniversidad> estudiantesPorId
    ) {
        Optional<EstudianteUniversidad> estudiante = Optional.ofNullable(
                estudiantesPorId.get(usuario.getIdEstudianteUniversidad())
        );
        String nombre = estudiante
                .map(EstudianteUniversidad::getNombreCompleto)
                .filter(valor -> !valor.isBlank())
                .orElse("Estudiante " + usuario.getIdEstudianteUniversidad());

        return new UsuarioRegistradoFila(
                usuario.getIdUsuarioBiblioteca(),
                nombre,
                usuario.getMatricula(),
                "Activo",
                usuario.getPrestamosActivos(),
                usuario.getPrestamosVencidos(),
                usuario.getSancionesActivas() > 0 ? "Con sanción" : "Sin sanción"
        );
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

    public static class UsuarioRegistradoFila {
        private final int id;
        private final String nombreUsuario;
        private final String matricula;
        private final String estado;
        private final int prestamosVigentes;
        private final int prestamosVencidos;
        private final String sancion;

        /**
         * Crea una instancia de UsuarioRegistradoFila con los datos proporcionados.
         *
         * @param id identificador del registro.
         * @param nombreUsuario valor de nombreUsuario usado por la operacion.
         * @param matricula matricula del estudiante.
         * @param estado estado que se aplicara o consultara.
         * @param prestamosVigentes valor de prestamosVigentes usado por la operacion.
         * @param prestamosVencidos valor de prestamosVencidos usado por la operacion.
         * @param sancion sancion usada por la operacion.
         */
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

        /**
         * Obtiene el valor de id.
         *
         * @return valor numerico solicitado.
         */
        public int getId() {
            return id;
        }

        /**
         * Obtiene el valor de nombreUsuario.
         *
         * @return texto resultante.
         */
        public String getNombreUsuario() {
            return nombreUsuario;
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
         * Obtiene el valor de estado.
         *
         * @return texto resultante.
         */
        public String getEstado() {
            return estado;
        }

        /**
         * Obtiene el valor de prestamosVigentes.
         *
         * @return valor numerico solicitado.
         */
        public int getPrestamosVigentes() {
            return prestamosVigentes;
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
         * Obtiene el valor de sancion.
         *
         * @return texto resultante.
         */
        public String getSancion() {
            return sancion;
        }
    }
}
