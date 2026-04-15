package uso.proyectoconstsoftware.controller;

import javafx.fxml.FXML;
import javafx.event.ActionEvent;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.Node;
import javafx.stage.Stage;
import java.io.IOException;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.ButtonType;
import javafx.scene.layout.StackPane;
import javafx.scene.control.Alert;
import java.util.Optional;
import javafx.scene.control.Button;
import uso.proyectoconstsoftware.util.Navegador;

public class AdministradorController {

   @FXML
    private Button botonCerrarSesion;
   
   @FXML
   private StackPane contenedorVista;

    @FXML
    public void initialize() {
        
    }

    
    @FXML
    private void cerrarSesion() {
        Alert alerta = new Alert(Alert.AlertType.CONFIRMATION);
        alerta.setTitle("Confirmación");
        alerta.setHeaderText("Cerrar sesión");
        alerta.setContentText("¿Seguro que quieres salir?");

        Optional<ButtonType> resultado = alerta.showAndWait();

        if (resultado.isPresent() && resultado.get() == ButtonType.OK) {
            volverIniciarSesion();
        }
    }
    
    private void cargarVista(String rutaFXML) {
        try {
            Parent vista = FXMLLoader.load(getClass().getResource(rutaFXML));
            contenedorVista.getChildren().setAll(vista);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    
    @FXML
    private void agregarTitulos(){
        cargarVista("/uso/proyectoconstsoftware/view/AgregarLibros.fxml");
    }
    
  

    @FXML
    private void volverIniciarSesion() {
        try {
            Stage stage = (Stage) botonCerrarSesion.getScene().getWindow();
            Navegador.cambiarVista(stage, "/uso/proyectoconstsoftware/view/IniciarSesion.fxml", "Iniciar Sesión");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void irAgregarLibro(ActionEvent event) {
        Navegador.cambiarVista(event, "/uso/proyectoconstsoftware/view/AgregarLibros.fxml", "Agregar libro");
    }
    
        
}

