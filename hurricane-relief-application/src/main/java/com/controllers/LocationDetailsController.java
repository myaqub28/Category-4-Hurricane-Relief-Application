package com.controllers;

import java.io.IOException;

import com.hurricanerelief.App;

import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.TextField;

public class LocationDetailsController {

    @FXML private TextField streetAddressField;
    @FXML private TextField cityField;
    @FXML private TextField stateField;
    @FXML private TextField zipCodeField;

    @FXML
    private void goBack() throws IOException {
        App.goBack();
    }

    @FXML
    private void handleContinue() throws IOException {

        // Check Street Address
        if (streetAddressField.getText() == null
                || streetAddressField.getText().isBlank()) {
            showAlert("Please enter your street address.");
            return;
        }

        // Check City
        if (cityField.getText() == null
                || cityField.getText().isBlank()) {
            showAlert("Please enter your city.");
            return;
        }

        // Check State
        if (stateField.getText() == null
                || stateField.getText().isBlank()) {
            showAlert("Please enter your state.");
            return;
        }

        // Check Zip Code
        if (zipCodeField.getText() == null
                || !zipCodeField.getText().matches("\\d{5}")) {
            showAlert("Please enter a valid 5-digit zip code.");
            return;
        }

        // All fields are valid, continue to next screen
        App.setRoot("affectedpeople");
    }

    private void showAlert(String message) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle("Location Details");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}