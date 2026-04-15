package uso.proyectoconstsoftware.controller;


import java.io.IOException;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.Node;
import javafx.stage.Stage;
import uso.proyectoconstsoftware.util.Navegador;

public class IniciarSesionController {
    
    
    @FXML
    private void volverVentana(ActionEvent event){
        Navegador.cambiarVista(event, "/uso/proyectoconstsoftware/view/PaginaPrincipal.fxml", "Biblioteca");
    }
    
    
    
    @FXML
    private void iniciarSesion(ActionEvent event) {
        Navegador.cambiarVista(event, "/uso/proyectoconstsoftware/view/Administrador.fxml", "Administrador");
    }
}

