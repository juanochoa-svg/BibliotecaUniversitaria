package uso.proyectoconstsoftware.controller;

import java.text.Collator;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import uso.proyectoconstsoftware.model.universidad.EstudianteUniversidad;
import uso.proyectoconstsoftware.repository.universidad.EstudianteRepository;

/**
 * Controla la consulta de estudiantes institucionales para alta de usuarios.
 */
public class AgregarUsuariosController {

    private static final String CATEGORIA_MATRICULA = "Matrícula";
    private static final String CATEGORIA_NOMBRE = "Nombre";
    private static final Collator ORDEN_TEXTO = Collator.getInstance(Locale.forLanguageTag("es-MX"));

    private final EstudianteRepository estudianteRepository = new EstudianteRepository();

    @FXML
    private ComboBox<String> comboCategoria;

    @FXML
    private TextField campoBusqueda;

    @FXML
    private TableView<EstudianteUniversidad> tablaEstudiantes;

    @FXML
    private TableColumn<EstudianteUniversidad, Integer> columnaId;

    @FXML
    private TableColumn<EstudianteUniversidad, String> columnaMatricula;

    @FXML
    private TableColumn<EstudianteUniversidad, String> columnaApellidoPaterno;

    @FXML
    private TableColumn<EstudianteUniversidad, String> columnaApellidoMaterno;

    @FXML
    private TableColumn<EstudianteUniversidad, String> columnaNombre;

    @FXML
    private TableColumn<EstudianteUniversidad, String> columnaPlantel;

    @FXML
    private TableColumn<EstudianteUniversidad, Integer> columnaMateriasInscritas;

    @FXML
    private TableColumn<EstudianteUniversidad, String> columnaCorreo;

    @FXML
    public void initialize() {
        comboCategoria.setItems(FXCollections.observableArrayList(CATEGORIA_MATRICULA, CATEGORIA_NOMBRE));
        comboCategoria.getSelectionModel().select(CATEGORIA_NOMBRE);

        columnaId.setCellValueFactory(new PropertyValueFactory<>("idEstudianteUniversidad"));
        columnaMatricula.setCellValueFactory(new PropertyValueFactory<>("matricula"));
        columnaApellidoPaterno.setCellValueFactory(new PropertyValueFactory<>("apellidoPaterno"));
        columnaApellidoMaterno.setCellValueFactory(new PropertyValueFactory<>("apellidoMaterno"));
        columnaNombre.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        columnaPlantel.setCellValueFactory(new PropertyValueFactory<>("plantel"));
        columnaMateriasInscritas.setCellValueFactory(new PropertyValueFactory<>("materiasInscritas"));
        columnaCorreo.setCellValueFactory(new PropertyValueFactory<>("correo"));

        configurarOrdenamiento();
        cargarEstudiantes();
    }

    @FXML
    private void buscar() {
        String categoria = comboCategoria.getValue();
        String texto = campoBusqueda.getText();

        if (texto == null || texto.isBlank()) {
            cargarEstudiantes();
            return;
        }

        try {
            List<EstudianteUniversidad> estudiantes;
            if (CATEGORIA_MATRICULA.equals(categoria)) {
                estudiantes = estudianteRepository.buscarPorMatricula(texto.trim())
                        .map(List::of)
                        .orElseGet(List::of);
            } else {
                estudiantes = estudianteRepository.buscarPorNombre(texto.trim());
            }

            actualizarTabla(estudiantes);
        } catch (IllegalStateException e) {
            mostrarError("No fue posible consultar estudiantes", e.getMessage());
        }
    }

    private void cargarEstudiantes() {
        try {
            actualizarTabla(estudianteRepository.listarTodos());
        } catch (IllegalStateException e) {
            mostrarError("No fue posible cargar estudiantes", e.getMessage());
        }
    }

    private void configurarOrdenamiento() {
        columnaId.setSortable(true);
        columnaApellidoPaterno.setSortable(true);
        columnaApellidoMaterno.setSortable(true);

        columnaApellidoPaterno.setComparator(comparadorTexto());
        columnaApellidoMaterno.setComparator(comparadorTexto());
    }

    private Comparator<String> comparadorTexto() {
        return Comparator.nullsLast(ORDEN_TEXTO::compare);
    }

    private void actualizarTabla(List<EstudianteUniversidad> estudiantes) {
        tablaEstudiantes.setItems(FXCollections.observableArrayList(estudiantes));
        tablaEstudiantes.sort();
    }

    private void mostrarError(String titulo, String mensaje) {
        Alert alerta = new Alert(Alert.AlertType.ERROR);
        alerta.setTitle(titulo);
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }
}
