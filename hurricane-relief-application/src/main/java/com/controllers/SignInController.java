package com.controllers;

import java.io.IOException;

import com.hurricanerelief.App;

import javafx.fxml.FXML;

import javafx.scene.control.TextField;
import javafx.scene.control.PasswordField;
import javafx.scene.control.Alert;
import com.model.User;
import com.model.UserType;

public class SignInController {

    @FXML
    private TextField usernameField;

    @FXML
    private PasswordField passwordField;

    @FXML
    private void goHome() throws IOException {
        App.setRoot("home");
    }

    @FXML
    private void handleSignIn() {
        String username = usernameField.getText();
        String password = passwordField.getText();

        if (username.isBlank() || password.isBlank()) {
            showAlert(Alert.AlertType.WARNING, "Please enter your username and password.");
            return;
        }

        User user = App.getReliefSystem().login(username, password);

        if (user == null) {
            showAlert(Alert.AlertType.ERROR, "Invalid username or password.");
            return;
        }

        UserType userType = user.getUserType();

        switch (userType) {
            case VOLUNTEER:
                showAlert(Alert.AlertType.INFORMATION,
                    "Volunteer signed in successfully.");

                break;

            case RELIEF_COORDINATOR:
                showAlert(Alert.AlertType.INFORMATION,
                    "Relief Coordinator signed in successfully.");

                break;

            case VICTIM:
                showAlert(Alert.AlertType.INFORMATION,
                     "Victim signed in successfully.");

                break;

            case GENERAL:
                showAlert(Alert.AlertType.INFORMATION,
                     "General User signed in successfully.");

                break;

            case SHELTER_MANAGER:
                showAlert(Alert.AlertType.INFORMATION,
                     "Shelter Manager signed in successfully.");

                break;
        }
    }

    private void showAlert(Alert.AlertType type, String message) {
        Alert alert = new Alert(type);
        alert.setTitle("Sign In");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
    @FXML
    private void forgotPassword(){
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Forgot Password");
        alert.setHeaderText(null);
        alert.setContentText("Contact Admin for Password Reset");
        alert.showAndWait();
    }

    @FXML
    private void goCreateAccount() throws IOException {
        App.setRoot("CreateAccount");
    }
}