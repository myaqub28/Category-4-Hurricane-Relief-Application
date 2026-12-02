package com.controllers;

import com.hurricanerelief.App;
import com.model.ReliefSystem;
import com.model.ReliefAssignment;
import com.model.User;

import javafx.fxml.FXML;
import javafx.scene.control.Label;

import java.io.IOException;
import javafx.scene.control.Alert;

import java.util.Locale;

/**
 * Controls the Volunteer Dashboard screen.
 */

public class VolunteerDashboardController {

    @FXML
    private Label welcomeLabel;

    @FXML
    private Label activeAssignmentsLabel;

    @FXML
    private Label peopleHelpedLabel;

    @FXML
    private Label latestUpdateLabel;

    private final ReliefSystem reliefSystem =
            App.getReliefSystem();

    /**
     * Initializes the volunteer dashboard
     */

    @FXML
    private void initialize() {
        User user = reliefSystem.getCurrentUser();

        if (user == null || user.getVolunteerProfile() == null) {
            return;
        }

        welcomeLabel.setText(
                "Welcome back, " + user.getFirstName() + "!");

        activeAssignmentsLabel.setText(
                String.valueOf(reliefSystem.getActiveAssignmentCount()));

        peopleHelpedLabel.setText(
                String.valueOf(reliefSystem.getPeopleHelpedCount()));

        displayLatestUpdate();
    }

    /**
     * Displays the volunteer's latest assignment update.
     */
    private void displayLatestUpdate() {
        ReliefAssignment assignment =
                reliefSystem.getLatestAssignmentUpdate();

        if (assignment == null) {
            latestUpdateLabel.setText("No recent updates");
            return;
        }

        String requestType = formatEnumName(
                assignment.getReliefRequest().getRequestType().name());

        String status = formatEnumName(
                assignment.getStatus().name());

        latestUpdateLabel.setText(requestType + " — " + status);
    }

    @FXML
    private void goBack() throws IOException {
        App.goBack();
    }

    @FXML
    private void goHome() throws IOException {
        App.resetNavigation("volunteerdashboard");
    }

    @FXML
    private void goMyAssignments() throws IOException {
        App.setRoot("myassignments");
    }

    @FXML
    private void goAvailableRequests() throws IOException {
        App.setRoot("availablereliefrequests");
    }

    @FXML
    private void goProfile() throws IOException {
        App.setRoot("volunteerprofile");
    }

    /**
     * Displays a message for a screen not yet implemented.
     *
     * @param screenName the name of the unavailable screen
     */
    private void showUnavailableScreen(String screenName) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Volunteer Dashboard");
        alert.setHeaderText(null);
        alert.setContentText(screenName + " is not yet available.");
        alert.showAndWait();
    }

    /**---------------Helper Methods---------------*/
    /**
     * Converts an enum name into readable display text.
     *
     * @param name the enum name
     * @return the formatted name
     */
    private String formatEnumName(String name) {
        String text = name.toLowerCase(Locale.ROOT)
                .replace('_', ' ');

        return Character.toUpperCase(text.charAt(0))
                + text.substring(1);
    }
}
