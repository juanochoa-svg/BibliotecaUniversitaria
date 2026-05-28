package uso.proyectoconstsoftware.controller;

import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ResourceBundle;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.FileChooser;
import javafx.stage.Window;
import uso.proyectoconstsoftware.service.LibroService;

/**
 * Controlador base de la vista para registrar nuevos libros.
 */
public class AgregarLibrosController implements Initializable {

    private static final Path CARPETA_IMAGENES = Path.of(
            "src", "main", "resources", "uso", "proyectoconstsoftware", "images"
    );
    private static final Path CARPETA_IMAGENES_COMPILADAS = Path.of(
            "target", "classes", "uso", "proyectoconstsoftware", "images"
    );
    private static final String RUTA_RECURSO_IMAGENES = "/uso/proyectoconstsoftware/images/";

    private final LibroService libroService = new LibroService();
    private String rutaPortadaSeleccionada;

    @FXML
    private TextField campoTitulo;

    @FXML
    private TextField campoAutor;

    @FXML
    private TextField campoEdicion;

    @FXML
    private TextField campoLugar;

    @FXML
    private TextField campoAnio;

    @FXML
    private Label etiquetaPortada;

    /**
     * Punto de inicialización reservado para la futura lógica del formulario.
     */
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        // La vista todavía no tiene lógica de carga inicial.
    }

    /**
     * Agrega el elemento indicado.
     */
    @FXML
    private void agregarLibro() {
        boolean libroGuardado = libroService.registrarLibro(
                campoTitulo.getText(),
                campoAutor.getText(),
                campoAnio.getText(),
                campoEdicion.getText(),
                campoLugar.getText(),
                rutaPortadaSeleccionada
        );

        if (libroGuardado) {
            limpiarFormulario();
            mostrarAlerta(Alert.AlertType.INFORMATION, "Libro agregado", "El libro se guardó correctamente.");
            return;
        }

        mostrarAlerta(
                Alert.AlertType.ERROR,
                "No fue posible guardar",
                "Verifica los datos capturados y la configuración de la conexión a la base de datos."
        );
    }

    /**
     * Agrega el elemento indicado.
     */
    @FXML
    private void agregarPortada() {
        FileChooser selector = new FileChooser();
        selector.setTitle("Seleccionar portada");
        selector.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Imagenes", "*.png", "*.jpg", "*.jpeg", "*.gif", "*.webp")
        );

        Window ventana = campoTitulo.getScene() == null ? null : campoTitulo.getScene().getWindow();
        File archivoSeleccionado = selector.showOpenDialog(ventana);
        if (archivoSeleccionado == null) {
            return;
        }

        try {
            Path portadaGuardada = guardarPortadaEnProyecto(archivoSeleccionado.toPath());
            rutaPortadaSeleccionada = RUTA_RECURSO_IMAGENES + portadaGuardada.getFileName();
            etiquetaPortada.setText(portadaGuardada.getFileName().toString());
        } catch (IOException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "No fue posible guardar la portada", e.getMessage());
        }
    }

    /**
     * Limpia el estado visual o los campos de captura.
     */
    private void limpiarFormulario() {
        campoTitulo.clear();
        campoAutor.clear();
        campoEdicion.clear();
        campoLugar.clear();
        campoAnio.clear();
        rutaPortadaSeleccionada = null;
        etiquetaPortada.setText("Sin portada");
    }

    /**
     * Guarda el registro indicado en la base de datos.
     *
     * @param origen valor de origen usado por la operacion.
     *
     * @return resultado de la operacion.
     *
     * @throws IOException si ocurre una condicion invalida durante la operacion.
     */
    private Path guardarPortadaEnProyecto(Path origen) throws IOException {
        Files.createDirectories(CARPETA_IMAGENES);

        String extension = obtenerExtension(origen.getFileName().toString());
        if (extension.isBlank()) {
            throw new IOException("Selecciona una imagen con extensión png, jpg, jpeg, gif o webp.");
        }

        Path destino = CARPETA_IMAGENES.resolve("portada-" + System.currentTimeMillis() + extension);
        Files.copy(origen, destino, StandardCopyOption.REPLACE_EXISTING);

        if (Files.isDirectory(CARPETA_IMAGENES_COMPILADAS)) {
            Files.copy(
                    destino,
                    CARPETA_IMAGENES_COMPILADAS.resolve(destino.getFileName()),
                    StandardCopyOption.REPLACE_EXISTING
            );
        }

        return destino;
    }

    /**
     * Obtiene el dato solicitado.
     *
     * @param nombreArchivo valor de nombreArchivo usado por la operacion.
     *
     * @return texto resultante.
     */
    private String obtenerExtension(String nombreArchivo) {
        int indicePunto = nombreArchivo.lastIndexOf('.');
        if (indicePunto < 0 || indicePunto == nombreArchivo.length() - 1) {
            return "";
        }

        String extension = nombreArchivo.substring(indicePunto).toLowerCase();
        return switch (extension) {
            case ".png", ".jpg", ".jpeg", ".gif", ".webp" -> extension;
            default -> "";
        };
    }

    /**
     * Muestra informacion o una vista al usuario.
     *
     * @param tipo tipo de ejemplar.
     * @param titulo titulo del libro.
     * @param mensaje mensaje mostrado al usuario.
     */
    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alerta = new Alert(tipo);
        alerta.setTitle(titulo);
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }
}
