package com.controllers;

import java.io.IOException;

import com.hurricanerelief.App;

import javafx.fxml.FXML;

public class LocationDetailsController {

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
        App.setRoot("");
    }

    @FXML
    private void handleContinue() throws IOException {
        App.setRoot("");
    }
}