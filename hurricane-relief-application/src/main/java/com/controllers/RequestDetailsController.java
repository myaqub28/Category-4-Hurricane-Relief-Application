package com.controllers;

import java.io.IOException;
import java.net.URL;
import java.util.Locale;

import com.hurricanerelief.App;
import com.model.*;

import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.Clipboard;
import javafx.scene.input.ClipboardContent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.SVGPath;

public class RequestDetailsController {

    @FXML
    private VBox requestDetailsContainer;

    @FXML
    private Button acceptRequestButton;

    private final ReliefSystem reliefSystem = App.getReliefSystem();

    private ReliefRequest request;

    private static final String BLUE = "#1000A0";
    private static final String DARK = "#262626";
    private static final String GREEN = "#15803D";
    private static final String RED = "#B91C1C";
    private static final String GRAY = "#666666";

    /**
     * Initializes the screen using the selected relief request.
     */
    @FXML
    private void initialize() {
        ReliefRequest selectedRequest = App.getSelectedReliefRequest();

        if (selectedRequest != null && isVolunteer()) {
            request = reliefSystem.getOpenReliefRequest(
                    selectedRequest.getRequestId());
        }

        displayRequestDetails();
    }

    /**
     * Generates all request detail cards.
     */
    private void displayRequestDetails() {
        requestDetailsContainer.getChildren().clear();

        if (!isVolunteer() || request == null) {
            requestDetailsContainer.getChildren().add(
                    createLabel("This request is unavailable.",
                            15, false, GRAY));

            acceptRequestButton.setDisable(true);
            return;
        }

        boolean accepted = hasAcceptedAssignment();
        boolean available = reliefSystem.getOpenReliefRequest(
                request.getRequestId()) != null;

        if (!accepted && !available) {
            requestDetailsContainer.getChildren().add(
                    createLabel("This request is no longer available.",
                            15, false, GRAY));

            acceptRequestButton.setDisable(true);
            return;
        }

        requestDetailsContainer.getChildren().addAll(
                createRequestInformationCard(accepted),
                createLocationCard(),
                createAffectedPeopleCard(),
                createAnimalAssistanceCard(),
                createVictimContactCard(accepted));

        acceptRequestButton.setDisable(accepted || !available);

        acceptRequestButton.setText(accepted
                ? "Request Accepted"
                : "Accept Relief Request");
    }

    /**
     * Creates the request information card.
     */
    private VBox createRequestInformationCard(boolean accepted) {
        VBox card = createCard();

        Label typeLabel = createLabel(
                formatEnumName(request.getRequestType()),
                18, true, DARK);

        Label statusLabel = createLabel(
                accepted ? "Accepted" : "Available",
                13, true, GREEN);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox titleRow = new HBox(8,
                typeLabel, spacer, statusLabel);

        titleRow.setAlignment(Pos.CENTER_LEFT);

        Label idLabel = createLabel(
                "Request ID: " + request.getRequestId(),
                12, false, GRAY);

        String urgency = formatEnumName(request.getUrgency());

        HBox urgencyRow = createIconRow(
                "triangle-exclamation-point.png",
                urgency + " Urgency",
                14, true, getUrgencyColor(urgency));

        card.getChildren().addAll(
                titleRow, idLabel, urgencyRow);

        return card;
    }

    /**
     * Creates the location card.
     */
    private VBox createLocationCard() {
        VBox card = createCard();

        String address = "Location not provided";

        if (request.getLocation() != null) {
            address = request.getLocation().getAddress();

            if (address == null || address.isBlank()) {
                address = request.getLocation().getRegion();
            }

            if (address == null || address.isBlank()) {
                address = "Location not provided";
            }
        }

        card.getChildren().addAll(
                createLabel("Location", 18, true, DARK),
                createIconRow("map-pin.png",
                        address, 14, false, DARK));

        return card;
    }

    /**
     * Creates the affected people card.
     */
    private VBox createAffectedPeopleCard() {
        VBox card = createCard();

        int count = request.getVictims().size();

        card.getChildren().addAll(
                createLabel("Affected People", 18, true, DARK),
                createIconRow("user-round-group.png",
                        count + (count == 1 ? " Person" : " People"),
                        14, true, DARK));

        for (VictimProfile victim : request.getVictims()) {
            Label nameLabel = createLabel(
                    "\u2022 " + victim.getFirstName()
                            + " " + victim.getLastName(),
                    14, false, DARK);

            VBox.setMargin(nameLabel,
                    new Insets(0, 0, 0, 28));

            card.getChildren().add(nameLabel);
        }

        return card;
    }

    /**
     * Creates the animal assistance card.
     */
    private VBox createAnimalAssistanceCard() {
        VBox card = createCard();

        card.getChildren().addAll(
                createLabel("Animal Assistance",
                        18, true, DARK),
                createIconRow("paw-print.png",
                        request.isAnimalAssistanceNeeded()
                                ? "Yes" : "No",
                        14, true, DARK));

        return card;
    }

    /**
     * Creates the victim contact card.
     */
    private VBox createVictimContactCard(boolean accepted) {
        VBox card = createCard();

        String message =
                "Contact enabled after accepted assignment.";

        boolean contactAvailable = false;

        if (accepted) {
            String phone = request.getContactPhone();

            contactAvailable = phone != null
                    && !phone.isBlank();

            message = contactAvailable
                    ? "Contact information is now available."
                    : "Phone number not provided.";
        }

        Label messageLabel = createLabel(
                message, 13, false, GRAY);

        Button callButton = new Button("Call Victim");

        callButton.setGraphic(createPhoneIcon());
        callButton.setMaxWidth(Double.MAX_VALUE);
        callButton.setPrefHeight(36);
        callButton.setDisable(!contactAvailable);

        callButton.setStyle(
                "-fx-background-color: "
                        + (contactAvailable ? BLUE : "#E5E5E5") + ";"
                + "-fx-text-fill: "
                        + (contactAvailable ? "white" : GRAY) + ";"
                + "-fx-background-radius: 8;"
                + "-fx-font-size: 14px;"
                + "-fx-font-weight: bold;"
                + "-fx-cursor: hand;");

        callButton.setOnAction(event -> callVictim());

        card.getChildren().addAll(
                createLabel("Victim Contact", 18, true, DARK),
                messageLabel,
                callButton);

        return card;
    }

    /**
     * Accepts the selected relief request.
     */
    @FXML
    private void acceptRequest() {
        if (!isVolunteer() || request == null
                || hasAcceptedAssignment()) {
            return;
        }

        boolean accepted = reliefSystem.acceptReliefRequest(
                request.getRequestId());

        displayRequestDetails();

        if (accepted) {
            showAlert(Alert.AlertType.INFORMATION,
                    "Request accepted successfully.");
        } else {
            showAlert(Alert.AlertType.WARNING,
                    "Unable to accept this request. "
                    + "Check your availability or refresh the requests.");
        }
    }

    /**
     * Checks whether the current volunteer owns
     * an active assignment for this request.
     */
    private boolean hasAcceptedAssignment() {
        if (!isVolunteer() || request == null) {
            return false;
        }

        for (ReliefAssignment assignment
                : reliefSystem.getMyAssignments()) {

            if (assignment.getReliefRequest() == null) {
                continue;
            }

            boolean sameRequest = request.getRequestId().equals(
                    assignment.getReliefRequest().getRequestId());

            boolean active =
                    assignment.getStatus() == AssignmentStatus.ASSIGNED
                    || assignment.getStatus()
                            == AssignmentStatus.IN_PROGRESS;

            if (sameRequest && active) {
                return true;
            }
        }

        return false;
    }

    /**
     * Displays and copies the victim's phone number
     * after verifying assignment ownership.
     */
    private void callVictim() {
        if (!hasAcceptedAssignment()) {
            return;
        }

        String phone = request.getContactPhone();

        if (phone == null || phone.isBlank()) {
            showAlert(Alert.AlertType.WARNING,
                    "Phone number not provided.");
            return;
        }

        ClipboardContent content = new ClipboardContent();
        content.putString(phone);

        boolean copied = Clipboard.getSystemClipboard()
                .setContent(content);

        showAlert(Alert.AlertType.INFORMATION,
                "Victim phone number: " + phone
                + (copied
                        ? "\n\nPhone number copied to clipboard."
                        : ""));
    }

    /**
     * Checks the current user's role.
     */
    private boolean isVolunteer() {
        return reliefSystem.getCurrentUser() != null
                && reliefSystem.getCurrentUser().getUserType()
                        == UserType.VOLUNTEER;
    }

    /**
     * Creates a reusable white card.
     */
    private VBox createCard() {
        VBox card = new VBox(8);

        card.setPadding(new Insets(12));
        card.setMaxWidth(Double.MAX_VALUE);
        card.setMinHeight(Region.USE_PREF_SIZE);

        card.setStyle(
                "-fx-background-color: white;"
                + "-fx-background-radius: 12;");

        return card;
    }

    /**
     * Creates a reusable styled label.
     */
    private Label createLabel(String text, int fontSize,
            boolean bold, String color) {

        Label label = new Label(text);

        label.setWrapText(true);
        label.setMinWidth(0);
        label.setMaxWidth(Double.MAX_VALUE);
        label.setMinHeight(Region.USE_PREF_SIZE);

        label.setStyle(
                "-fx-font-size: " + fontSize + "px;"
                + "-fx-text-fill: " + color + ";"
                + "-fx-font-weight: "
                        + (bold ? "bold" : "normal") + ";");

        return label;
    }

    /**
     * Creates a horizontal row containing an icon and text.
     */
    private HBox createIconRow(String iconName, String text,
            int fontSize, boolean bold, String color) {

        HBox row = new HBox(8);
        row.setAlignment(Pos.CENTER_LEFT);

        Label label = createLabel(text, fontSize, bold, color);

        Node icon = createIcon(iconName);

        if (icon != null) {
            row.getChildren().add(icon);
        }

        row.getChildren().add(label);
        HBox.setHgrow(label, Priority.ALWAYS);

        return row;
    }

    /**
     * Loads an existing project icon.
     */
    private ImageView createIcon(String fileName) {
        URL resource = App.class.getResource(fileName);

        if (resource == null) {
            resource = App.class.getResource("images/" + fileName);
        }

        if (resource == null) {
            return null;
        }

        ImageView icon = new ImageView(
                new Image(resource.toExternalForm()));

        icon.setFitWidth(20);
        icon.setFitHeight(20);
        icon.setPreserveRatio(true);

        return icon;
    }

    /**
     * Creates a phone icon without external dependencies.
     */
    private SVGPath createPhoneIcon() {
        SVGPath phone = new SVGPath();

        phone.setContent(
                "M 6 2 L 9 6 L 7 8 "
                + "Q 10 14 16 17 L 18 15 "
                + "L 22 18 L 20 22 "
                + "Q 8 23 2 10 "
                + "Q 0 4 6 2 Z");

        phone.setFill(Color.TRANSPARENT);
        phone.setStroke(Color.web(GRAY));
        phone.setStrokeWidth(1.8);
        phone.setScaleX(0.7);
        phone.setScaleY(0.7);

        return phone;
    }

    /**
     * Formats enum values for display.
     */
    private String formatEnumName(Enum<?> value) {
        if (value == null) {
            return "Unknown";
        }

        String text = value.name()
                .toLowerCase(Locale.ROOT)
                .replace('_', ' ');

        return Character.toUpperCase(text.charAt(0))
                + text.substring(1);
    }

    /**
     * Returns the display color for the urgency level.
     */
    private String getUrgencyColor(String urgency) {
        switch (urgency.toUpperCase(Locale.ROOT)) {
            case "CRITICAL":
            case "HIGH":
                return RED;

            case "MEDIUM":
            case "MODERATE":
                return "#B45309";

            case "LOW":
                return GREEN;

            default:
                return DARK;
        }
    }

    private void showAlert(Alert.AlertType type, String message) {
        Alert alert = new Alert(type);

        alert.setTitle("Request Details");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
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
    private void goAvailableRequests() throws IOException {
        App.setRoot("availablereliefrequests");
    }

    @FXML
    private void goProfile() throws IOException {
        App.setRoot("volunteerprofile");
    }

}
