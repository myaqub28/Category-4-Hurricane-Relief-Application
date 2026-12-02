package com.controllers;

import java.io.IOException;
import java.util.Locale;

import com.hurricanerelief.App;
import com.model.Location;
import com.model.ReliefRequest;
import com.model.ReliefSystem;
import com.model.User;
import com.model.UserType;

import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;

/**
 * Manages the available relief requests screen.
 * Displays open requests and allows volunteers to view their details.
 */
public class AvailableReliefRequestsController {

    @FXML
    private VBox requestsContainer;

    private final ReliefSystem reliefSystem = App.getReliefSystem();

    /**
     * Loads the available requests when the screen opens.
     */
    @FXML
    private void initialize() {
        refreshRequests();
    }

    /**
     * Refreshes the list of available relief requests.
     */
    @FXML
    private void refreshRequests() {
        requestsContainer.getChildren().clear();

        User user = reliefSystem.getCurrentUser();

        if (user == null || user.getUserType() != UserType.VOLUNTEER) {
            displayMessage("Please sign in as a volunteer.");
            return;
        }

        for (ReliefRequest request : reliefSystem.getOpenReliefRequests()) {
            requestsContainer.getChildren().add(createRequestCard(request));
        }

        if (requestsContainer.getChildren().isEmpty()) {
            displayMessage("No available relief requests at this time.");
        }
    }

    /**
     * Creates a card displaying the information for one request.
     *
     * @param request the relief request to display
     * @return the request card
     */
    private VBox createRequestCard(ReliefRequest request) {
        VBox card = new VBox(8);
        card.setPadding(new Insets(12));
        card.setMaxWidth(Double.MAX_VALUE);
        card.setStyle(
                "-fx-background-color: white;"
                + "-fx-background-radius: 12;");

        Label title = createLabel(
                formatEnumName(request.getRequestType()), 18, true);

        Label location = createLabel(
                formatLocation(request.getLocation()), 13, false);

        Label urgency = createLabel(
                formatEnumName(request.getUrgency()) + " Urgency",
                13, true);

        urgency.setStyle(urgency.getStyle()
                + "-fx-text-fill: " + getUrgencyColor(request) + ";");

        int people = request.getVictims().size();

        Label description = createLabel(
                people + (people == 1
                        ? " person needs assistance"
                        : " people need assistance"),
                14, false);

        Button detailsButton = new Button("View Details");
        detailsButton.setMaxWidth(Double.MAX_VALUE);
        detailsButton.setPrefHeight(34);
        detailsButton.setStyle(
                "-fx-background-color: white;"
                + "-fx-border-color: #1000A0;"
                + "-fx-border-radius: 6;"
                + "-fx-background-radius: 6;"
                + "-fx-text-fill: #1000A0;"
                + "-fx-font-weight: bold;"
                + "-fx-cursor: hand;");

        detailsButton.setOnAction(event -> viewDetails(request));

        card.getChildren().addAll(
                title, location, urgency, description, detailsButton);

        return card;
    }

    /**
     * Creates a formatted label for a request card.
     */
    private Label createLabel(String value, int fontSize, boolean bold) {
        Label label = new Label(value);
        label.setWrapText(true);
        label.setMaxWidth(Double.MAX_VALUE);

        label.setStyle(
                "-fx-font-size: " + fontSize + "px;"
                + "-fx-font-weight: " + (bold ? "bold" : "normal") + ";");

        return label;
    }

    /**
     * Formats the location using available stored information.
     */
    private String formatLocation(Location location) {
        if (location == null) {
            return "Location not provided";
        }

        String region = location.getRegion();

        if (region != null && !region.isBlank()) {
            return region;
        }

        return "Region not provided";
    }

    /**
     * Returns a color representing the request's urgency.
     */
    private String getUrgencyColor(ReliefRequest request) {
        if (request.getUrgency() == null) {
            return "#333333";
        }

        switch (request.getUrgency().name()) {
            case "CRITICAL":
            case "HIGH":
                return "#B91C1C";

            case "MEDIUM":
            case "MODERATE":
                return "#B45309";

            case "LOW":
                return "#15803D";

            default:
                return "#333333";
        }
    }

    /**
     * Converts an enum value into readable text.
     */
    private String formatEnumName(Enum<?> value) {
        if (value == null) {
            return "Unknown";
        }

        String name = value.name()
                .toLowerCase(Locale.ROOT)
                .replace('_', ' ');

        return Character.toUpperCase(name.charAt(0))
                + name.substring(1);
    }

    /**
     * Displays a message when requests cannot be displayed.
     */
    private void displayMessage(String message) {
        Label label = createLabel(message, 14, false);
        label.setPadding(new Insets(12));
        requestsContainer.getChildren().add(label);
    }

    /**
     * Opens the details of the selected request.
     */
    private void viewDetails(ReliefRequest request) {
        try {
            App.showReliefRequestDetails(request);
        } catch (IllegalArgumentException exception) {
            showAlert(exception.getMessage());
            refreshRequests();
        } catch (IOException exception) {
            exception.printStackTrace();
            showAlert("Unable to open request details.");
        }
    }

    /**
     * Returns to the previous screen.
     */
    @FXML
    private void goBack() throws IOException {
        App.goBack();
    }

    /**
     * Opens the volunteer dashboard.
     */
    @FXML
    private void goHome() throws IOException {
        App.resetNavigation("volunteerdashboard");
    }

    /**
     * Opens the current volunteer's assignments.
     */
    @FXML
    private void goMyAssignments() throws IOException {
        App.setRoot("myassignments");
    }

    /**
     * Opens the volunteer profile.
     */
    @FXML
    private void goProfile() throws IOException {
        App.setRoot("volunteerprofile");
    }

    /**
     * Displays an informational alert.
     */
    private void showAlert(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Available Relief Requests");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

}
