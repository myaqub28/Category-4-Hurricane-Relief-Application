package com.controllers;

import java.io.IOException;

import com.hurricanerelief.App;
import com.model.User;
import com.model.UserType;

import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

public class SignInController {

    @FXML
    private TextField usernameField;

    @FXML
    private PasswordField passwordField;

    @FXML
    private void goBack() throws IOException {
        App.goBack();
    }

    @FXML
    private void handleSignIn() throws IOException {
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
                App.resetNavigation("volunteerdashboard");
                break;

            case RELIEF_COORDINATOR:
                showAlert(Alert.AlertType.INFORMATION,
                    "Relief Coordinator signed in successfully.");

                break;

            case VICTIM:
                App.resetNavigation("victimdashboard");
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
        App.setRoot("createaccount");
    }

    @FXML
private void showSignInRequired() {
    showAlert(Alert.AlertType.INFORMATION, "You need to sign in to access.");
}
}