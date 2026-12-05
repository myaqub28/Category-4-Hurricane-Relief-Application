package com.controllers;

import java.io.IOException;
import java.util.List;

import com.hurricanerelief.App;
import com.model.ReliefSystem;
import com.model.VictimProfile;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.Alert;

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
    private void handleSubmitRequest() throws IOException {
        try {
            reliefSystem.submitDraftRequest();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            showSubmissionError("Request submission was interrupted.");
            return;
        } catch (IOException | IllegalStateException e) {
            showSubmissionError(e.getMessage());
            return;
        }

        App.setRoot("requestsubmitted");
    }

    /**
     * Displays an error if the request cannot be submitted.
     */
    private void showSubmissionError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Request Submission");
        alert.setHeaderText("Unable to submit request");
        alert.setContentText(message);
        alert.showAndWait();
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

        // People needing assistance
        List<VictimProfile> people = reliefSystem.getDraftPeople();
        StringBuilder peopleText = new StringBuilder();

        for (VictimProfile person : people) {
            peopleText.append(person.getFirstName())
                    .append(" ")
                    .append(person.getLastName())
                    .append(" (Age: ")
                    .append(person.getAge())
                    .append(")\n");
        }

        peopleLabel.setText(people.isEmpty()
                ? "None"
                : peopleText.toString().trim());

        // Animal assistance
        List<String> petNames = reliefSystem.getDraftPetNames();
        List<String> petTypes = reliefSystem.getDraftPetTypes();
        List<Boolean> serviceAnimals = reliefSystem.getDraftServiceAnimals();

        StringBuilder animalText = new StringBuilder();

        for (int i = 0; i < petNames.size(); i++) {
            animalText.append(petNames.get(i))
                    .append(" (")
                    .append(petTypes.get(i))
                    .append(")");

            if (serviceAnimals.get(i)) {
                animalText.append(" - Service Animal");
            }

            animalText.append("\n");
        }

        animalLabel.setText(petNames.isEmpty()
                ? "None"
                : animalText.toString().trim());

        peopleLabel.setWrapText(true);
        animalLabel.setWrapText(true);
    }
}