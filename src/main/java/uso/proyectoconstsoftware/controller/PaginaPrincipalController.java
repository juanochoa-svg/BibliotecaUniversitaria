package uso.proyectoconstsoftware.controller;

import java.io.IOException;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextField;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

/**
 * Controla la página pública de consulta del catálogo.
 */
public class PaginaPrincipalController {

    @FXML
    private StackPane cuadro1;

    /**
     * Imagen decorativa principal de la portada.
     */
    @FXML
    private ImageView imagen;

    @FXML
    private ComboBox<String> menu1;

    @FXML
    private ComboBox<String> menu2;

    @FXML
    private TextField barraTexto;

    /**
     * Llena los menús y ajusta la imagen al ancho disponible.
     */
    @FXML
    public void initialize() {
        menu1.getItems().addAll("Título", "Autor", "Tema");
        menu2.getItems().addAll(
                "San Lorenzo Tezonco",
                "Cuautepec",
                "Centro Histórico",
                "Del Valle",
                "Casa Libertad"
        );

        imagen.fitWidthProperty().bind(cuadro1.widthProperty().subtract(16));
    }

    /**
     * Por ahora solo muestra en consola los filtros elegidos por el usuario.
     */
    @FXML
    private void buscar() {
        String texto = barraTexto.getText();
        String criterio = menu1.getValue();
        String biblioteca = menu2.getValue();

        System.out.println("Buscar: " + texto);
        System.out.println("Criterio: " + criterio);
        System.out.println("Biblioteca: " + biblioteca);
    }

    /**
     * Abre la vista de inicio de sesión conservando la hoja de estilos principal.
     */
    @FXML
    private void cambiarVentana(ActionEvent event) throws IOException {
        Parent root = FXMLLoader.load(getClass().getResource("/uso/proyectoconstsoftware/view/IniciarSesion.fxml"));

        Scene escena = new Scene(root, 1000, 700);
        escena.getStylesheets().add(
                getClass().getResource("/uso/proyectoconstsoftware/css/estilos.css").toExternalForm()
        );

        Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        stage.setScene(escena);
        stage.setMinWidth(760);
        stage.setTitle("Inicio de sesión");
        stage.show();
    }
}
