package uso.proyectoconstsoftware.controller;

import java.net.URL;
import java.util.ResourceBundle;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.scene.control.TextField;
import uso.proyectoconstsoftware.service.LibroService;

/**
 * Controlador base de la vista para registrar nuevos libros.
 */
public class AgregarLibrosController implements Initializable {

    private final LibroService libroService = new LibroService();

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

    /**
     * Punto de inicialización reservado para la futura lógica del formulario.
     */
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        // La vista todavía no tiene lógica de carga inicial.
    }

    @FXML
    private void agregarLibro() {
        boolean libroGuardado = libroService.registrarLibro(
                campoTitulo.getText(),
                campoAutor.getText(),
                campoAnio.getText(),
                campoEdicion.getText(),
                campoLugar.getText()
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

    private void limpiarFormulario() {
        campoTitulo.clear();
        campoAutor.clear();
        campoEdicion.clear();
        campoLugar.clear();
        campoAnio.clear();
    }

    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alerta = new Alert(tipo);
        alerta.setTitle(titulo);
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }
}
