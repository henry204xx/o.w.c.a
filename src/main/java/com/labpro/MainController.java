package com.labpro;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;

public class MainController {

    @FXML
    private Label messageLabel; // Make sure this name matches the fx:id in FXML

    @FXML
    private Button button;

    @FXML
    private void handleButtonClick() {
        messageLabel.setText("Button clicked! wow!");
    }
}