package uso.proyectoconstsoftware.controller;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import uso.proyectoconstsoftware.util.Navegador;

/**
 * Maneja la navegación básica de la pantalla de inicio de sesión.
 */
public class IniciarSesionController {

    /**
     * Regresa a la ventana pública principal.
     */
    @FXML
    private void volverVentana(ActionEvent event) {
        Navegador.cambiarVista(event, "/uso/proyectoconstsoftware/view/PaginaPrincipal.fxml", "Biblioteca");
    }

    /**
     * Envía al usuario al panel administrativo.
     */
    @FXML
    private void iniciarSesion(ActionEvent event) {
        Navegador.cambiarVista(event, "/uso/proyectoconstsoftware/view/Administrador.fxml", "Administrador");
    }
}
