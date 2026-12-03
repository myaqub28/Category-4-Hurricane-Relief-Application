package com.controllers;

import java.io.IOException;

import com.hurricanerelief.App;

import javafx.fxml.FXML;
import javafx.scene.control.Alert;

public class RequestSubmittedController {

    @FXML
    private void goBack() throws IOException {
        App.goBack();
    }

    @FXML
    private void goHome() throws IOException {
        App.resetNavigation("victimdashboard");
    }

    @FXML
    private void goRequests() throws IOException {
        openScreen();
    }

    private void openScreen(String fileName, String screenName) throws IOException {
        if (App.class.getResource(fileName + ".fxml") == null) {
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Request Submitted");
            alert.setHeaderText(null);
            alert.setContentText(screenName + " is not yet available.");
            alert.showAndWait();
            return;
        }
        App.setRoot(fileName);
    }
}