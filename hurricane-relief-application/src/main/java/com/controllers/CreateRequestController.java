package com.controllers;

import java.io.IOException;

import com.hurricanerelief.App;

import javafx.fxml.FXML;

public class CreateRequestController {

    @FXML
    private void goBack() throws IOException {
        App.goBack();
    }

    @FXML
    private void goHome() throws IOException {
        App.resetNavigation("victimdashboard");
    }

    @FXML
    private void goRequests() throws IOException {
        App.setRoot("createrequest");
    }

    @FXML
    private void goProfile() throws IOException {
        App.setRoot("victimprofile");
    }

    @FXML
    private void handleContinue() throws IOException {
        App.setRoot("locationdetails");
    }
}