package com.controllers;

import java.io.IOException;
import java.util.Locale;
import java.util.StringJoiner;

import com.hurricanerelief.App;
import com.model.IssueReport;
import com.model.IssueType;
import com.model.ReliefAssignment;
import com.model.ReliefRequest;

import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.Tooltip;

public class ReportIssueController extends ShelterNavigationController{

    @FXML
    private TextField relatedAssignmentField;

    @FXML
    private ComboBox<IssueType> issueTypeComboBox;

    @FXML
    private TextArea descriptionTextArea;

    @FXML
    private Button submitReportButton;

    private ReliefAssignment assignment;
    private boolean submitted;

    @FXML
    private void initialize() {
        issueTypeComboBox.getItems().setAll(IssueType.values());

        assignment = App.getIssueReportAssignment();

        if (!isCurrentUsersAssignment()) {
            relatedAssignmentField.setText("Assignment unavailable");
            issueTypeComboBox.setDisable(true);
            descriptionTextArea.setDisable(true);
            submitReportButton.setDisable(true);
            return;
        }

        String fullId = assignment.getAssignmentId() == null
                ? "Unavailable"
                : assignment.getAssignmentId().toString();

        String shortId = assignment.getAssignmentId() == null
                ? "Unavailable"
                : fullId.substring(0, 8) + "...";

        String title = "Relief Assignment";
        ReliefRequest request = assignment.getReliefRequest();

        if (request != null && request.getRequestType() != null) {
            title = formatWords(request.getRequestType().name());
        }

        relatedAssignmentField.setText(shortId + " - " + title);
        relatedAssignmentField.setTooltip(
                new Tooltip("Full assignment ID: " + fullId));
    }

    private boolean isCurrentUsersAssignment() {
        return assignment != null
                && App.getReliefSystem()
                        .getMyAssignments().contains(assignment);
    }

    @FXML
    private void handleSubmitReport() {
        if (submitted) {
            return;
        }

        if (!isCurrentUsersAssignment()) {
            submitReportButton.setDisable(true);
            showAlert(Alert.AlertType.ERROR,
                    "Assignment unavailable",
                    "Return to My Assignments and select an assignment.");
            return;
        }

        IssueType issueType = issueTypeComboBox.getValue();

        if (issueType == null) {
            showAlert(Alert.AlertType.WARNING,
                    "Issue type required",
                    "Select an issue type before submitting.");
            issueTypeComboBox.requestFocus();
            return;
        }

        String description = descriptionTextArea.getText();

        if (description == null || description.isBlank()) {
            showAlert(Alert.AlertType.WARNING,
                    "Description required",
                    "Describe the issue before submitting.");
            descriptionTextArea.requestFocus();
            return;
        }

        submitReportButton.setDisable(true);

        IssueReport report;

        try {
            report = App.getReliefSystem().submitIssueReport(
                    assignment, issueType, description);
        } catch (IOException exception) {
            exception.printStackTrace();
            submitReportButton.setDisable(false);

            showAlert(Alert.AlertType.ERROR,
                    "Report could not be saved",
                    "Your report was not confirmed as saved. "
                    + "Check the terminal for details and try again.");
            return;
        }

        if (report == null) {
            submitReportButton.setDisable(false);

            showAlert(Alert.AlertType.ERROR,
                    "Report could not be submitted",
                    "Check that you are signed in as the volunteer "
                    + "assigned to this work.");
            return;
        }

        submitted = true;
        issueTypeComboBox.setDisable(true);
        descriptionTextArea.setDisable(true);

        showAlert(Alert.AlertType.INFORMATION, "Report submitted", "Your issue report has been saved.");

        try {
            App.goBack();
        } catch (IOException exception) {
            exception.printStackTrace();

            showAlert(Alert.AlertType.ERROR,
                    "Unable to return",
                    "Your report was saved, but the previous screen "
                    + "could not be opened. Check the terminal for details.");
        }
    }

    @FXML
    private void goBack() throws IOException {
        App.goBack();
    }

    private void showAlert(Alert.AlertType type,
            String heading, String message) {
        Alert alert = new Alert(type);
        alert.initOwner(submitReportButton.getScene().getWindow());
        alert.setTitle("Report an Issue");
        alert.setHeaderText(heading);
        alert.setContentText(message);
        alert.showAndWait();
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