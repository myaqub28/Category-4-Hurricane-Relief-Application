package com.controllers;

import java.io.IOException;
import java.util.Locale;
import java.util.StringJoiner;

import com.hurricanerelief.App;
import com.model.AssignmentStatus;
import com.model.ReliefAssignment;
import com.model.ReliefRequest;
import com.model.RequestType;
import com.model.VictimProfile;

import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Tooltip;
import javafx.scene.shape.SVGPath;

public class AssignmentDetailsController {

    @FXML
    private SVGPath assignmentTypeIcon;
    
    @FXML
    private Label assignmentTitleLabel;

    @FXML
    private Label assignmentIdLabel;

    @FXML
    private Label assignmentStatusLabel;

    @FXML
    private Label urgencyLabel;

    @FXML
    private Label locationLabel;

    @FXML
    private Label peopleLabel;

    @FXML
    private Label animalAssistanceLabel;

    @FXML
    private Label assignmentStatusTextLabel;

    @FXML
    private Label instructionsLabel;

    @FXML
    private Button contactVictimButton;

    @FXML
    private Label contactHintLabel;

    private ReliefAssignment assignment;

    @FXML
    public void initialize() {
        assignmentTypeIcon.setVisible(false);
        assignmentTypeIcon.setManaged(false);
        contactVictimButton.setDisable(true);
        assignment = App.getSelectedAssignment();

        if (!isCurrentUsersAssignment()) {
            assignmentTitleLabel.setText("Assignment unavailable");
            contactHintLabel.setText(
                    "Return to My Assignments and select an assignment.");
            return;
        }

        loadAssignment();
    }

    private boolean isCurrentUsersAssignment() {
        return assignment != null
                && App.getReliefSystem()
                        .getMyAssignments().contains(assignment);
    }

    private void loadAssignment() {
    String fullId = assignment.getAssignmentId() == null
            ? "Unavailable"
            : assignment.getAssignmentId().toString();

    String displayId = assignment.getAssignmentId() == null
            ? "Unavailable"
            : fullId.substring(0, 8) + "...";

    assignmentIdLabel.setText("Assignment ID: " + displayId);
    assignmentIdLabel.setTooltip(
            new Tooltip("Full assignment ID: " + fullId));

        AssignmentStatus status = assignment.getStatus();
        String badgeText = "Unknown";

        assignmentStatusLabel.getStyleClass().removeAll(
                "assignment-active", "assignment-completed");

        if (status == AssignmentStatus.ASSIGNED
                || status == AssignmentStatus.IN_PROGRESS) {
            badgeText = "Active";
            assignmentStatusLabel.getStyleClass().add(
                    "assignment-active");
        } else if (status == AssignmentStatus.COMPLETED) {
            badgeText = "Completed";
            assignmentStatusLabel.getStyleClass().add(
                    "assignment-completed");
        } else if (status != null) {
            badgeText = formatWords(status.name());
        }

        assignmentStatusLabel.setText(badgeText);
        assignmentStatusTextLabel.setText(
                status == null ? "Unknown" : formatWords(status.name()));

        instructionsLabel.setText("No additional instructions provided.");

        ReliefRequest request = assignment.getReliefRequest();

        if (request == null) {
            contactHintLabel.setText("Request information unavailable.");
            return;
        }

        RequestType requestType = request.getRequestType();

        boolean hasTypeIcon =
                requestType == RequestType.TRANSPORTATION
                || requestType == RequestType.FOOD;

        if (requestType == RequestType.TRANSPORTATION) {
            assignmentTypeIcon.setContent(
                    "M 5 3 H 17 Q 20 3 20 6 V 16 "
                    + "Q 20 18 18 18 H 4 Q 2 18 2 16 V 6 "
                    + "Q 2 3 5 3 Z "
                    + "M 2 11 H 20 M 11 3 V 11 "
                    + "M 5 18 V 21 M 17 18 V 21 "
                    + "M 5 14 H 7 M 15 14 H 17");
        } else if (requestType == RequestType.FOOD) {
            assignmentTypeIcon.setContent(
                    "M 4 3 V 7 A 3 3 0 0 0 10 7 V 3 "
                    + "M 7 3 V 21 "
                    + "M 20 21 V 3 "
                    + "C 16 3 14 7 14 11 V 13 H 20");
        }

        assignmentTypeIcon.setVisible(hasTypeIcon);
        assignmentTypeIcon.setManaged(hasTypeIcon);

        assignmentTitleLabel.setText(
                request.getRequestType() == null
                        ? "Relief Assignment"
                        : formatWords(request.getRequestType().name()));

        urgencyLabel.setText(
                request.getUrgency() == null
                        ? "Unavailable"
                        : formatWords(request.getUrgency().name()));

        if (request.getLocation() != null) {
            String address = request.getLocation().getAddress();
            String region = request.getLocation().getRegion();

            if (address != null && !address.isBlank()) {
                locationLabel.setText(address);
            } else if (region != null && !region.isBlank()) {
                locationLabel.setText(region);
            }
        }

        StringJoiner names = new StringJoiner(", ");

        for (VictimProfile person : request.getVictims()) {
            if (person != null) {
                names.add(person.getFirstName()
                        + " " + person.getLastName());
            }
        }

        peopleLabel.setText(
                names.length() == 0
                        ? "No people listed"
                        : names.toString());

        animalAssistanceLabel.setText(
                request.isAnimalAssistanceNeeded() ? "Yes" : "No");

        updateContactAvailability();
    }

    private boolean hasAcceptedAssignment() {
        return assignment.getStatus() == AssignmentStatus.ASSIGNED
                || assignment.getStatus() == AssignmentStatus.IN_PROGRESS;
    }

    private void updateContactAvailability() {
        if (!hasAcceptedAssignment()) {
            contactVictimButton.setDisable(true);
            contactHintLabel.setText(
                    "Contact available for assigned or in-progress work.");
            return;
        }

        String phone = assignment.getReliefRequest().getContactPhone();
        boolean hasPhone = phone != null && !phone.isBlank();

        contactVictimButton.setDisable(!hasPhone);
        contactHintLabel.setText(
                hasPhone
                        ? "Select Contact Victim to view the phone number."
                        : "No contact phone number provided.");
    }

    @FXML
    private void handleContactVictim() {
        // Check again when clicked, in case the user or status changed.
        if (!isCurrentUsersAssignment()
                || !hasAcceptedAssignment()
                || assignment.getReliefRequest() == null) {
            contactVictimButton.setDisable(true);
            return;
        }

        String phone = assignment.getReliefRequest().getContactPhone();

        if (phone == null || phone.isBlank()) {
            updateContactAvailability();
            return;
        }

        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Contact Victim");
        alert.setHeaderText("Assignment contact");
        alert.setContentText("Phone: " + phone);
        alert.showAndWait();
    }

    
    @FXML
    private void handleReportIssue() {
        if (!isCurrentUsersAssignment()) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Report an Issue");
            alert.setHeaderText("Assignment unavailable");
            alert.setContentText("Return to My Assignments and select an assignment.");
            alert.showAndWait();
            return;
        }

        try {
            App.showIssueReport(assignment);
        } catch (IOException | IllegalArgumentException exception) {
            exception.printStackTrace();

            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Report an Issue");
            alert.setHeaderText("Unable to open report form");
            alert.setContentText("Check the terminal for details and try again.");
            alert.showAndWait();
        }
    }

    @FXML
    private void goBack() throws IOException {
        App.goBack();
    }

    private String formatWords(String value) {
        StringJoiner result = new StringJoiner(" ");

        for (String word : value.toLowerCase(Locale.ROOT).split("_")) {
            if (!word.isEmpty()) {
                result.add(Character.toUpperCase(word.charAt(0))
                        + word.substring(1));
            }
        }

        return result.toString();
    }
}