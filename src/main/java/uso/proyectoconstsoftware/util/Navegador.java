package uso.proyectoconstsoftware.util;

import java.io.IOException;
import java.net.URL;
import javafx.event.ActionEvent;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

/**
 * Utilidad central para cambiar entre vistas FXML y aplicar el estilo global.
 */
public class Navegador {

    /**
     * Hoja de estilos compartida por todas las escenas.
     */
    private static final String CSS = "/uso/proyectoconstsoftware/css/estilos.css";

    /**
     * Crea una instancia de Navegador con los datos proporcionados.
     */
    private Navegador() {
        // Evita instanciar esta clase porque solo tendrá métodos estáticos.
    }

    /**
     * Cambia la vista usando el escenario asociado al evento disparado desde la UI.
     */
    public static void cambiarVista(ActionEvent event, String rutaFXML, String titulo) {
        try {
            URL recursoFXML = Navegador.class.getResource(rutaFXML);

            if (recursoFXML == null) {
                throw new IllegalArgumentException("No se encontró el archivo FXML: " + rutaFXML);
            }

            Parent root = FXMLLoader.load(recursoFXML);

            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            Scene escena = new Scene(root, 1000, 700);

            URL recursoCSS = Navegador.class.getResource(CSS);
            if (recursoCSS != null) {
                escena.getStylesheets().add(recursoCSS.toExternalForm());
            }

            stage.setTitle(titulo);
            stage.setScene(escena);
            stage.setMinWidth(760);
            stage.setMinHeight(560);
            stage.show();

        } catch (IOException e) {
            System.err.println("Error al cambiar de vista a: " + rutaFXML);
            e.printStackTrace();
        }
    }

    /**
     * Variante para cambiar la vista cuando ya se tiene una referencia directa al escenario.
     */
    public static void cambiarVista(Stage stage, String rutaFXML, String titulo) {
        try {
            URL recursoFXML = Navegador.class.getResource(rutaFXML);

            if (recursoFXML == null) {
                throw new IllegalArgumentException("No se encontró el archivo FXML: " + rutaFXML);
            }

            Parent root = FXMLLoader.load(recursoFXML);
            Scene escena = new Scene(root, 1000, 700);

            URL recursoCSS = Navegador.class.getResource(CSS);
            if (recursoCSS != null) {
                escena.getStylesheets().add(recursoCSS.toExternalForm());
            }

            stage.setTitle(titulo);
            stage.setScene(escena);
            stage.setMinWidth(760);
            stage.setMinHeight(560);
            stage.show();

        } catch (IOException e) {
            System.err.println("Error al cambiar de vista a: " + rutaFXML);
            e.printStackTrace();
        }
    }
}
