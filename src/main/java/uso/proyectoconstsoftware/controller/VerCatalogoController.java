package uso.proyectoconstsoftware.controller;

import java.util.List;
import javafx.collections.FXCollections;
import javafx.fxml.FXMLLoader;
import javafx.fxml.FXML;
import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.ContextMenu;
import javafx.scene.control.MenuItem;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.StackPane;
import uso.proyectoconstsoftware.model.Libro;
import uso.proyectoconstsoftware.model.estados.EstadoLibro;
import uso.proyectoconstsoftware.repository.EjemplarLibroRepository;
import uso.proyectoconstsoftware.service.LibroService;

/**
 * Controlador JavaFX de la vista asociada a VerCatalogoController.
 */
public class VerCatalogoController {

    private static final String CATEGORIA_ID = "ID";
    private static final String CATEGORIA_TITULO = "Título";
    private static final String CATEGORIA_AUTOR = "Autor";
    private static final String VISTA_INFORMACION_LIBROS = "/uso/proyectoconstsoftware/view/InformacionLibros.fxml";

    private final LibroService libroService = new LibroService();
    private final EjemplarLibroRepository ejemplarLibroRepository = new EjemplarLibroRepository();
    private boolean modoAdministrador;

    @FXML
    private ComboBox<String> comboCategoria;

    @FXML
    private TextField campoBusqueda;

    @FXML
    private Button botonBuscar;

    @FXML
    private TableView<Libro> tablaLibros;

    @FXML
    private TableColumn<Libro, Integer> columnaId;

    @FXML
    private TableColumn<Libro, String> columnaTitulo;

    @FXML
    private TableColumn<Libro, String> columnaAutor;

    @FXML
    private TableColumn<Libro, String> columnaEdicion;

    @FXML
    private TableColumn<Libro, String> columnaAnio;

    @FXML
    private TableColumn<Libro, String> columnaLugar;

    @FXML
    private TableColumn<Libro, Integer> columnaEjemplaresTotales;

    @FXML
    private TableColumn<Libro, Integer> columnaPrestados;

    @FXML
    private TableColumn<Libro, Integer> columnaDisponibles;

    /**
     * Inicializa los controles y datos de la vista despues de cargar el FXML.
     */
    @FXML
    public void initialize() {
        comboCategoria.setItems(FXCollections.observableArrayList(CATEGORIA_ID, CATEGORIA_TITULO, CATEGORIA_AUTOR));
        comboCategoria.getSelectionModel().select(CATEGORIA_TITULO);

        columnaId.setCellValueFactory(new PropertyValueFactory<>("id"));
        columnaTitulo.setCellValueFactory(new PropertyValueFactory<>("titulo"));
        columnaAutor.setCellValueFactory(new PropertyValueFactory<>("autor"));
        columnaEdicion.setCellValueFactory(new PropertyValueFactory<>("edicion"));
        columnaAnio.setCellValueFactory(new PropertyValueFactory<>("anio"));
        columnaLugar.setCellValueFactory(new PropertyValueFactory<>("lugar"));
        columnaEjemplaresTotales.setCellValueFactory(new PropertyValueFactory<>("numeroDeEjemplaresTotales"));
        columnaPrestados.setCellValueFactory(new PropertyValueFactory<>("numeroDeEjemplaresPrestados"));
        columnaDisponibles.setCellValueFactory(new PropertyValueFactory<>("numeroDeEjemplaresDisponiblesParaPrestamo"));

        botonBuscar.setOnAction(event -> buscar());
        configurarMenuContextual();
        cargarCatalogo();
    }

    /**
     * Actualiza el valor de modoAdministrador.
     *
     * @param modoAdministrador valor de modoAdministrador usado por la operacion.
     */
    public void setModoAdministrador(boolean modoAdministrador) {
        this.modoAdministrador = modoAdministrador;
    }

    /**
     * Configura controles, listeners o dependencias de la vista.
     */
    private void configurarMenuContextual() {
        tablaLibros.setRowFactory(tabla -> {
            TableRow<Libro> fila = new TableRow<>();
            MenuItem opcionInformacion = new MenuItem("Ver información del libro");
            MenuItem opcionEliminar = new MenuItem("Eliminar libro");

            opcionInformacion.setOnAction(event -> {
                Libro libro = fila.getItem();
                if (libro != null) {
                    tablaLibros.getSelectionModel().select(libro);
                    mostrarInformacionLibro(libro);
                }
            });

            opcionEliminar.setOnAction(event -> {
                Libro libro = fila.getItem();
                if (libro != null) {
                    tablaLibros.getSelectionModel().select(libro);
                    eliminarLibro(libro);
                }
            });

            ContextMenu menu = new ContextMenu(opcionInformacion);
            if (modoAdministrador) {
                menu.getItems().add(opcionEliminar);
            }
            fila.contextMenuProperty().bind(
                    javafx.beans.binding.Bindings.when(fila.emptyProperty())
                            .then((ContextMenu) null)
                            .otherwise(menu)
            );

            return fila;
        });
    }

    /**
     * Elimina el registro indicado.
     *
     * @param libro libro usado por la operacion.
     */
    private void eliminarLibro(Libro libro) {
        libro.cargarEjemplares(ejemplarLibroRepository.verListaDeEjemplares(libro.getId()));

        boolean tienePrestados = libro.getListaDeEjemplares().stream()
                .anyMatch(ejemplar -> ejemplar.getEstado() == EstadoLibro.PRESTADO);

        if (tienePrestados) {
            mostrarError("No se puede eliminar", "El libro tiene ejemplares prestados.");
            return;
        }

        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setHeaderText(null);
        confirmacion.setContentText("¿Estás seguro que quieres eliminar este libro?");
        ButtonType aceptar = new ButtonType("Aceptar", ButtonBar.ButtonData.OK_DONE);
        ButtonType cancelar = new ButtonType("Cancelar", ButtonBar.ButtonData.CANCEL_CLOSE);
        confirmacion.getButtonTypes().setAll(aceptar, cancelar);

        confirmacion.showAndWait()
                .filter(respuesta -> respuesta == aceptar)
                .ifPresent(respuesta -> {
                    if (!libroService.eliminarLibro(libro)) {
                        mostrarError("No se pudo eliminar", "Verifica que el libro no tenga ejemplares asociados.");
                        return;
                    }

                    cargarCatalogo();
                });
    }

    /**
     * Muestra informacion o una vista al usuario.
     *
     * @param libro libro usado por la operacion.
     */
    private void mostrarInformacionLibro(Libro libro) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(VISTA_INFORMACION_LIBROS));
            Parent vista = loader.load();
            InformacionLibrosController controller = loader.getController();
            StackPane contenedor = buscarContenedorVista();

            controller.setContenedorVista(contenedor);
            controller.setModoAdministrador(modoAdministrador);
            controller.mostrarLibro(libro);

            if (contenedor != null) {
                contenedor.getChildren().setAll(vista);
            }
        } catch (Exception e) {
            mostrarError("No se pudo abrir la información", "Ocurrió un error al cargar la información del libro.");
            e.printStackTrace();
        }
    }

    /**
     * Busca registros que coincidan con el criterio indicado.
     *
     * @return resultado de la operacion.
     */
    private StackPane buscarContenedorVista() {
        javafx.scene.Node nodo = tablaLibros;
        while (nodo != null) {
            if (nodo instanceof StackPane stackPane && "contenedorVista".equals(stackPane.getId())) {
                return stackPane;
            }
            nodo = nodo.getParent();
        }

        if (tablaLibros.getScene() == null) {
            return null;
        }

        return (StackPane) tablaLibros.getScene().lookup("#contenedorVista");
    }

    /**
     * Busca registros que coincidan con el criterio indicado.
     */
    @FXML
    private void buscar() {
        String texto = campoBusqueda.getText();
        if (texto == null || texto.isBlank()) {
            cargarCatalogo();
            return;
        }

        String criterio = texto.trim();
        String categoria = comboCategoria.getValue();

        try {
            if (CATEGORIA_ID.equals(categoria)) {
                buscarPorId(criterio);
            } else if (CATEGORIA_AUTOR.equals(categoria)) {
                actualizarTabla(libroService.buscarLibroPorAutor(criterio));
            } else {
                actualizarTabla(libroService.buscarLibroPorTitulo(criterio));
            }
        } catch (NumberFormatException e) {
            mostrarError("Búsqueda inválida", "El ID debe ser un número.");
        }
    }

    /**
     * Busca registros que coincidan con el criterio indicado.
     *
     * @param criterio valor de criterio usado por la operacion.
     */
    private void buscarPorId(String criterio) {
        int id = Integer.parseInt(criterio);
        Libro libro = libroService.buscarLibroPorId(id);
        if (libro == null) {
            actualizarTabla(List.of());
            return;
        }

        actualizarTabla(List.of(libro));
    }

    /**
     * Carga la informacion necesaria para continuar el flujo.
     */
    private void cargarCatalogo() {
        actualizarTabla(libroService.listarTodos());
    }

    /**
     * Actualiza la informacion indicada.
     *
     * @param libros valor de libros usado por la operacion.
     */
    private void actualizarTabla(List<Libro> libros) {
        tablaLibros.setItems(FXCollections.observableArrayList(libros));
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
}
