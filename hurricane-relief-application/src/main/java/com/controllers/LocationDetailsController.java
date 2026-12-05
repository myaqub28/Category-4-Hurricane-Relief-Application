package com.controllers;

import java.io.IOException;

import com.hurricanerelief.App;
import com.model.ReliefSystem;

import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.TextField;

public class LocationDetailsController {

    private final ReliefSystem reliefSystem = App.getReliefSystem();

    @FXML
    private TextField streetAddressField;

    @FXML
    private TextField cityField;

    @FXML
    private TextField stateField;

    @FXML
    private TextField zipCodeField;

    @FXML
    private void goBack() throws IOException {
        App.goBack();
    }

    @FXML
    private void goRequests() throws IOException {
        App.setRoot("myreliefrequests");
    }

    @FXML
    private void goHome() throws IOException {
        App.setRoot("victimdashboard");
    }

    @FXML
    private void goProfile() throws IOException {
        App.setRoot("victimprofile");
    }

    @FXML
    private void handleContinue() throws IOException {

        if (streetAddressField.getText() == null
                || streetAddressField.getText().isBlank()) {
            showAlert("Please enter your street address.");
            return;
        }

        if (cityField.getText() == null
                || cityField.getText().isBlank()) {
            showAlert("Please enter your city.");
            return;
        }

        if (stateField.getText() == null
                || stateField.getText().isBlank()) {
            showAlert("Please enter your state.");
            return;
        }

        if (zipCodeField.getText() == null
                || !zipCodeField.getText().matches("\\d{5}")) {
            showAlert("Please enter a valid 5-digit zip code.");
            return;
        }

        // Saves in Facade
        reliefSystem.setDraftLocation(
                streetAddressField.getText().trim(),
                cityField.getText().trim(),
                stateField.getText().trim(),
                zipCodeField.getText().trim());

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