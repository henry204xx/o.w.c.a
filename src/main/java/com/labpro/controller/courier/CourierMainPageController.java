package com.labpro.controller.courier;

import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

public class CourierMainPageController {
    @FXML private VBox contentArea;

    private Parent view;

    public CourierMainPageController(Parent view){
        this.view = view;
    }

    @FXML
    public void initialize(){
        setContent(view);
    }

    public void setContent(Node node) {
        contentArea.getChildren().setAll(node);
        VBox.setVgrow(node, Priority.ALWAYS); // Let the content expand to fill space
    }

    public VBox getContentArea() {
        return contentArea;
    }
}
