package uso.proyectoconstsoftware.app;

import javafx.application.Application;
import javafx.stage.Stage;
import uso.proyectoconstsoftware.util.Navegador;

/**
 * Punto de entrada de la aplicación de biblioteca.
 */
public class BibliotecaUniversitaria extends Application {

    /**
     * Carga la ventana principal cuando JavaFX inicia la aplicación.
     */
    @Override
    public void start(Stage stage) throws Exception {
        Navegador.cambiarVista(stage, "/uso/proyectoconstsoftware/view/PaginaPrincipal.fxml", "Biblioteca");
    }

    /**
     * Delega el arranque al ciclo de vida de JavaFX.
     */
    public static void main(String[] args) {
        launch(args);
    }
}
