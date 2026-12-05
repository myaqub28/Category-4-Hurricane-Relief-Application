
package com.controllers;

import com.hurricanerelief.App;
import com.model.ReliefSystem;
import com.model.User;
import com.model.UserType;

import javafx.fxml.FXML;
import javafx.scene.control.Label;

import java.io.IOException;

/**
 * Controls the Victim Profile screen.
 *
 * @author Myra Walker
 */
public class VictimProfileController {

    @FXML
    private Label profileTitle;
    @FXML
    private Label victimNameLabel;
    @FXML
    private Label victimIdLabel;
    @FXML
    private Label emailLabel;
    @FXML
    private Label phoneLabel;
    @FXML
    private Label accountLabel;
    @FXML
    private Label requestsLabel;

    private final ReliefSystem reliefSystem = App.getReliefSystem();

    /**
     * Displays the current victim's profile when the screen opens.
     */
    @FXML
    private void initialize() {
        displayProfile();
    }

    /**
     * Displays the victim's account and contact information.
     */
    private void displayProfile() {
        User user = reliefSystem.getCurrentUser();

        if (user == null || user.getUserType() != UserType.VICTIM) {
            return;
        }

        String fullName = user.getFirstName() + " " + user.getLastName();

        profileTitle.setText(fullName + "’s Profile");
        victimNameLabel.setText(fullName);
        victimIdLabel.setText("Victim ID: " + user.getUserId());

        emailLabel.setText(formatContact(user.getEmail()));
        phoneLabel.setText(formatContact(user.getPhoneNumber()));

        accountLabel.setText("Victim\nUsername: "
                + formatContact(user.getUserName()));

        requestsLabel.setText("Total Requests: "
                + reliefSystem.getMyReliefRequests().size());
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

    @FXML
    private void goBack() throws IOException {
        App.goBack();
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
    private void goMyRequests() throws IOException {
        App.setRoot("myreliefrequests");
    }
}