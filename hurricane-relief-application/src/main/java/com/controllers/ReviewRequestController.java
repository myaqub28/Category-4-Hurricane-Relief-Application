package com.controllers;

import java.io.IOException;

import com.hurricanerelief.App;
import com.model.ReliefSystem;

import javafx.fxml.FXML;
import javafx.scene.control.Label;

public class ReviewRequestController {

    private final ReliefSystem reliefSystem = App.getReliefSystem();

    @FXML
    private Label requestTypeLabel;

    @FXML
    private Label urgencyLabel;

    @FXML
    private Label locationLabel;

    @FXML
    private Label peopleLabel;

    @FXML
    private Label animalLabel;

    @FXML
    private void goBack() throws IOException {
        App.goBack();
    }

    @FXML
    private void handleSubmitRequest() throws IOException {
        App.setRoot("requestsubmitted");
    }
    @FXML
    private void initialize() {

        // Request type
        if (reliefSystem.getDraftRequestType() != null) {
            requestTypeLabel.setText(
                    reliefSystem.getDraftRequestType().toString());
        }

        // Urgency
        if (reliefSystem.getDraftUrgency() != null) {
            urgencyLabel.setText(
                    reliefSystem.getDraftUrgency().toString());
        }

        // Location
        locationLabel.setText(
                reliefSystem.getDraftStreetAddress() + "\n"
                + reliefSystem.getDraftCity() + ", "
                + reliefSystem.getDraftState() + " "
                + reliefSystem.getDraftZipCode());
    }
}