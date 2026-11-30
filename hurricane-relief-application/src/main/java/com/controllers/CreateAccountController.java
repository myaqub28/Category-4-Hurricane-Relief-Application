package com.controllers;

import java.io.IOException;

import com.hurricanerelief.App;
import com.model.User;
import com.model.UserType;

import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.PasswordField;
import javafx.scene.control.RadioButton;
import javafx.scene.control.TextField;

public class CreateAccountController {

    @FXML
    private TextField firstNameField;

    @FXML
    private TextField lastNameField;

    @FXML
    private TextField usernameField;

    @FXML
    private TextField emailField;

    @FXML
    private PasswordField passwordField;

    @FXML
    private PasswordField confirmPasswordField;

    @FXML
    private RadioButton victimRadioButton;

    @FXML
    private RadioButton volunteerRadioButton;

    @FXML
    private void goBack() throws IOException {
        App.goBack();
    }
    
    private void goSignIn() throws IOException {
        App.resetNavigation("signin");
    }

    @FXML
    private void handleCreateAccount() throws IOException {
        String firstName = firstNameField.getText();
        String lastName = lastNameField.getText();
        String username = usernameField.getText();
        String email = emailField.getText();
        String password = passwordField.getText();
        String confirmPassword = confirmPasswordField.getText();

        if (firstName.isBlank() || lastName.isBlank()
        || username.isBlank() || email.isBlank()
        || password.isBlank() || confirmPassword.isBlank()) {
            showAlert(Alert.AlertType.WARNING, "Please complete all required fields.");
            return;
        }

        if (!password.equals(confirmPassword)) {
            showAlert(Alert.AlertType.WARNING, "Passwords do not match.");
            return;
        }

        UserType userType;

        if (victimRadioButton.isSelected()) {
            userType = UserType.VICTIM;
        }
        else if (volunteerRadioButton.isSelected()) {
            userType = UserType.VOLUNTEER;
        }
        else {
            showAlert(Alert.AlertType.WARNING, "Please select your account type");
            return;
        }

        User user = App.getReliefSystem().signUp(
            firstName,
            lastName,
            username,
            userType,
            email,
            password
        );

        if (user == null) {
            showAlert(Alert.AlertType.ERROR,
                "Unable to create account. Please check your information and try again.");
            return;
        }

        showAlert(Alert.AlertType.INFORMATION,
            "Account created successfully. Please sign in.");

        goSignIn();
    }

    private void showAlert(Alert.AlertType type, String message) {
        Alert alert = new Alert(type);
        alert.setTitle("Create Account");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

}
