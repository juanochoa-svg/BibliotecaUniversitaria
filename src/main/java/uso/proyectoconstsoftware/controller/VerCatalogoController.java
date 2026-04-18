/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package uso.proyectoconstsoftware.controller;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
/**
 *
 * @author juan
 */
public class VerCatalogoController {
     @FXML
    private ComboBox<String> comboCategoria;

    @FXML
    public void initialize() {
        comboCategoria.getItems().addAll("ID", "Titulo", "Autor");
    }
}
