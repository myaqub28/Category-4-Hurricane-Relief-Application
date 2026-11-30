package com.controllers;

import java.io.IOException;

import com.hurricanerelief.App;
import com.model.User;
import com.model.UserType;

import javafx.fxml.FXML;
import javafx.scene.control.Alert;

/** Footer actions shared by both shelter scenes. */
public abstract class ShelterNavigationController {
    @FXML
    protected void goHome() throws IOException {
        App.resetNavigation("home");
    }

    @FXML
    protected void goRequests() throws IOException {
        User user = App.getReliefSystem().getCurrentUser();
        if (user == null) {
            App.setRoot("signin");
        } else {
            App.setRoot(user.getUserType() == UserType.VOLUNTEER ? "myassignments" : "createrequest");
        }
    }

    @FXML
    protected void goProfile() throws IOException {
        User user = App.getReliefSystem().getCurrentUser();
        if (user == null) {
            App.setRoot("signin");
            return;
        }
        Alert profile = new Alert(Alert.AlertType.INFORMATION);
        profile.setTitle("Profile");
        profile.setHeaderText(user.getFirstName() + " " + user.getLastName());
        profile.setContentText("Username: " + user.getUserName() + "\nAccount type: " + user.getUserType());
        profile.showAndWait();
    }
}
