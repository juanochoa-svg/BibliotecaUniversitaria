package uso.proyectoconstsoftware.controller;

import java.io.IOException;
import java.util.Optional;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
import uso.proyectoconstsoftware.util.Navegador;

public class AdministradorController {

    private static final String VISTA_CATALOGO = "/uso/proyectoconstsoftware/view/VerCatalogo.fxml";
    private static final String VISTA_AGREGAR_LIBROS = "/uso/proyectoconstsoftware/view/AgregarLibros.fxml";
    private static final String VISTA_INFO_PRESTAMOS = "/uso/proyectoconstsoftware/view/InformacionPrestamos.fxml";
    private static final String VISTA_USUARIOS = "/uso/proyectoconstsoftware/view/BaseDatosUsuarios.fxml";
    private static final String VISTA_EDITAR_USUARIOS = "/uso/proyectoconstsoftware/view/EditarUsuarios.fxml";
    private static final String VISTA_PRESTAMOS_ACTUALES = "/uso/proyectoconstsoftware/view/PrestamosActuales.fxml";
    private static final String VISTA_REALIZAR_PRESTAMO = "/uso/proyectoconstsoftware/view/RealizarPrestamo.fxml";

    @FXML
    private Button botonCerrarSesion;

    @FXML
    private StackPane contenedorVista;

    @FXML
    public void initialize() {
        cargarVista(VISTA_CATALOGO);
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
    private void verCatalogo() {
        cargarVista(VISTA_CATALOGO);
    }

    @FXML
    private void agregarTitulos() {
        cargarVista(VISTA_AGREGAR_LIBROS);
    }

    @FXML
    private void verInformacionPrestamos() {
        cargarVista(VISTA_INFO_PRESTAMOS);
    }

    @FXML
    private void consultarUsuarios() {
        cargarVista(VISTA_USUARIOS);
    }

    @FXML
    private void editarUsuarios() {
        cargarVista(VISTA_EDITAR_USUARIOS);
    }

    @FXML
    private void consultarPrestamosActuales() {
        cargarVista(VISTA_PRESTAMOS_ACTUALES);
    }

    @FXML
    private void realizarPrestamo() {
        cargarVista(VISTA_REALIZAR_PRESTAMO);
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
}
