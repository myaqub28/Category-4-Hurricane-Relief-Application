package com.controllers;

import com.hurricanerelief.App;
import com.model.ReliefSystem;
import com.model.User;
import com.model.UserType;
import com.model.VolunteerProfile;
import com.model.VolunteerSkill;
import com.model.VolunteerAvailability;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.Alert;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Locale;

import javafx.scene.control.Dialog;
import javafx.scene.control.ButtonType;
import javafx.scene.control.TextField;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.layout.VBox;
import javafx.geometry.Insets;

/**
 * Controls the My Volunteer Profile screen.
 */
public class VolunteerProfileController {

    @FXML private Label volunteerNameLabel;
    @FXML private Label volunteerIdLabel;
    @FXML private Label emailLabel;
    @FXML private Label phoneLabel;
    @FXML private Label skillsLabel;
    @FXML private Label availabilityLabel;

    private final ReliefSystem reliefSystem = App.getReliefSystem();

    /**
     * Displays the current volunteer's profile when the screen opens.
     */
    @FXML
    private void initialize() {
        displayProfile();
    }

    /**
     * Displays the volunteer's current profile information.
     */
    private void displayProfile() {

        User user = reliefSystem.getCurrentUser();

        if (user == null
                || user.getUserType() != UserType.VOLUNTEER
                || user.getVolunteerProfile() == null) {
            return;
        }

        VolunteerProfile profile = user.getVolunteerProfile();

        volunteerNameLabel.setText(
                user.getFirstName() + " " + user.getLastName());

        volunteerIdLabel.setText(
                "Volunteer ID: " + user.getUserId());

        emailLabel.setText(formatContact(user.getEmail()));
        phoneLabel.setText(formatContact(user.getPhoneNumber()));

        ArrayList<String> skillNames = new ArrayList<>();

        for (VolunteerSkill skill : profile.getSkills()) {
            skillNames.add(formatEnumName(skill.name()));
        }

        if (skillNames.isEmpty()) {
            skillsLabel.setText("No skills selected");
        } else {
            skillsLabel.setText(String.join(", ", skillNames));
        }

        VolunteerAvailability availability = profile.getAvailability();

        availabilityLabel.setText(
                formatEnumName(availability.name()));

        switch (availability) {
            case AVAILABLE:
                availabilityLabel.setStyle("-fx-text-fill: #15803D;");
                break;

            case LIMITED:
                availabilityLabel.setStyle("-fx-text-fill: #B45309;");
                break;

            case UNAVAILABLE:
                availabilityLabel.setStyle("-fx-text-fill: #B91C1C;");
                break;
        }
    }

    /**
     * Formats missing contact information.
     */
    private String formatContact(String value) {
        if (value == null || value.isBlank()) {
            return "Not provided";
        }

        return value;
    }

    /**
     * Converts an enum name into readable text.
     */
    private String formatEnumName(String name) {
        String text = name.toLowerCase(Locale.ROOT)
                .replace('_', ' ');

        return Character.toUpperCase(text.charAt(0))
                + text.substring(1);
    }

    @FXML
    private void goBack() throws IOException {
        goHome();
    }

    @FXML
    private void goHome() throws IOException {
        App.resetNavigation("volunteerdashboard");
    }

    @FXML
    private void goAvailableRequests() {
        showAlert("Available Relief Requests is not yet available.");
    }

    /**
     * Opens a dialog to edit the volunteer's phone number,
     * skills and availability.
     */
    @FXML
    private void editProfile() {
        User user = reliefSystem.getCurrentUser();

        if (user == null
                || user.getUserType() != UserType.VOLUNTEER
                || user.getVolunteerProfile() == null) {
            return;
        }

        VolunteerProfile profile = user.getVolunteerProfile();

        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Edit Volunteer Profile");
        dialog.setHeaderText("Update your skills and availability.");

        dialog.initOwner(volunteerNameLabel.getScene().getWindow());

        // Phone number
        TextField phoneField = new TextField(user.getPhoneNumber());
        phoneField.setPromptText("Enter phone number");

        // Volunteer skills
        VBox skillsBox = new VBox(8);
        ArrayList<CheckBox> skillCheckBoxes = new ArrayList<>();

        for (VolunteerSkill skill : VolunteerSkill.values()) {

            CheckBox checkBox = new CheckBox(
                    formatEnumName(skill.name()));

            checkBox.setSelected(profile.getSkills().contains(skill));

            skillCheckBoxes.add(checkBox);
            skillsBox.getChildren().add(checkBox);
        }

        // Availability
        ComboBox<VolunteerAvailability> availabilityBox =
                new ComboBox<>();

        availabilityBox.getItems().addAll(
                VolunteerAvailability.values());

        availabilityBox.setValue(profile.getAvailability());

        // Dialog layout
        VBox content = new VBox(10);
        content.setPadding(new Insets(15));
        content.setPrefWidth(300);

        content.getChildren().addAll(
                new Label("Phone Number"),
                phoneField,
                new Label("Skills"),
                skillsBox,
                new Label("Availability"),
                availabilityBox);

        dialog.getDialogPane().setContent(content);

        dialog.getDialogPane().getButtonTypes().addAll(
                ButtonType.OK, ButtonType.CANCEL);

        // Rename OK to Save.
        javafx.scene.control.Button saveButton =
                (javafx.scene.control.Button)
                dialog.getDialogPane().lookupButton(ButtonType.OK);

        saveButton.setText("Save");

        // Save only when the volunteer confirms.
        dialog.showAndWait().ifPresent(result -> {

            if (result == ButtonType.OK) {

                ArrayList<VolunteerSkill> selectedSkills =
                        new ArrayList<>();

                for (int i = 0; i < skillCheckBoxes.size(); i++) {
                    if (skillCheckBoxes.get(i).isSelected()) {
                        selectedSkills.add(VolunteerSkill.values()[i]);
                    }
                }

                boolean updated = reliefSystem.updateVolunteerProfile(
                        phoneField.getText(),
                        selectedSkills,
                        availabilityBox.getValue());

                if (updated) {
                    displayProfile();
                    showAlert("Profile updated successfully.");
                } else {
                    showAlert("Unable to update your profile.");
                }
            }
        });
    }

    private void showAlert(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("My Volunteer Profile");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
