package uso.proyectoconstsoftware.app;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.Parent;
import javafx.stage.Stage;
import uso.proyectoconstsoftware.util.Navegador;

public class BibliotecaUniversitaria extends Application {

    @Override
    public void start(Stage stage) throws Exception {
        Navegador.cambiarVista(stage, "/uso/proyectoconstsoftware/view/PaginaPrincipal.fxml", "Biblioteca");
    }

    public static void main(String[] args) {
        launch(args);
    }
    
    
    
}
