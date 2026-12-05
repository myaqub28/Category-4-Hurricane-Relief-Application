package com.controllers;

import java.io.IOException;

import com.hurricanerelief.App;

import javafx.fxml.FXML;

public class RequestSubmittedController {

    @FXML
    private void handleMyReliefRequests() throws IOException {
        App.setRoot("myreliefrequests");
    }

    @FXML
    private void goHome() throws IOException {
        App.resetNavigation("victimdashboard");
    }
     @FXML
    private void goRequests() throws IOException {
        App.setRoot("myreliefrequests");
    }

    
}