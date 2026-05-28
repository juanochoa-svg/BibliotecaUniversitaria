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

/**
 * Controla el panel del administrador y el cambio entre sus submódulos.
 */
public class AdministradorController {

    private static final String VISTA_CATALOGO = "/uso/proyectoconstsoftware/view/VerCatalogo.fxml";
    private static final String VISTA_AGREGAR_LIBROS = "/uso/proyectoconstsoftware/view/AgregarLibros.fxml";
    private static final String VISTA_INFO_PRESTAMOS = "/uso/proyectoconstsoftware/view/InformacionPrestamos.fxml";
    private static final String VISTA_USUARIOS = "/uso/proyectoconstsoftware/view/BaseDatosUsuarios.fxml";
    private static final String VISTA_AGREGAR_USUARIOS = "/uso/proyectoconstsoftware/view/AgregarUsuarios.fxml";
    private static final String VISTA_EDITAR_USUARIOS = "/uso/proyectoconstsoftware/view/EditarUsuarios.fxml";
    private static final String VISTA_PRESTAMOS_ACTUALES = "/uso/proyectoconstsoftware/view/PrestamosActuales.fxml";
    private static final String VISTA_REALIZAR_PRESTAMO = "/uso/proyectoconstsoftware/view/RealizarPrestamo.fxml";

    @FXML
    private Button botonCerrarSesion;

    /**
     * Contenedor donde se van cargando las vistas secundarias del panel.
     */
    @FXML
    private StackPane contenedorVista;

    /**
     * Muestra el catálogo por defecto al abrir el panel.
     */
    @FXML
    public void initialize() {
        cargarVista(VISTA_CATALOGO);
    }

    /**
     * Solicita confirmación antes de cerrar la sesión.
     */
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

    /**
     * Reemplaza el contenido actual del panel con la vista solicitada.
     */
    private void cargarVista(String rutaFXML) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(rutaFXML));
            Parent vista = loader.load();
            Object controller = loader.getController();
            if (controller instanceof VerCatalogoController verCatalogoController) {
                verCatalogoController.setModoAdministrador(true);
            }
            contenedorVista.getChildren().setAll(vista);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /**
     * Ejecuta la accion asociada a este metodo.
     */
    @FXML
    private void verCatalogo() {
        cargarVista(VISTA_CATALOGO);
    }

    /**
     * Agrega el elemento indicado.
     */
    @FXML
    private void agregarTitulos() {
        cargarVista(VISTA_AGREGAR_LIBROS);
    }

    /**
     * Ejecuta la accion asociada a este metodo.
     */
    @FXML
    private void verInformacionPrestamos() {
        cargarVista(VISTA_INFO_PRESTAMOS);
    }

    /**
     * Ejecuta la accion asociada a este metodo.
     */
    @FXML
    private void consultarUsuarios() {
        cargarVista(VISTA_USUARIOS);
    }

    /**
     * Agrega el elemento indicado.
     */
    @FXML
    private void agregarUsuarios() {
        cargarVista(VISTA_AGREGAR_USUARIOS);
    }

    /**
     * Actualiza la informacion del registro indicado.
     */
    @FXML
    private void editarUsuarios() {
        cargarVista(VISTA_EDITAR_USUARIOS);
    }

    /**
     * Ejecuta la accion asociada a este metodo.
     */
    @FXML
    private void consultarPrestamosActuales() {
        cargarVista(VISTA_PRESTAMOS_ACTUALES);
    }

    /**
     * Ejecuta la accion asociada a este metodo.
     */
    @FXML
    private void realizarPrestamo() {
        cargarVista(VISTA_REALIZAR_PRESTAMO);
    }

    /**
     * Regresa a la pantalla de inicio de sesión usando el escenario actual.
     */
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
