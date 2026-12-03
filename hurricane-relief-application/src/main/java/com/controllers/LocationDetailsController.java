package com.controllers;

import java.io.IOException;
<<<<<<< HEAD

import com.hurricanerelief.App;

=======
import com.hurricanerelief.App;
>>>>>>> 55e42d6b684f2f227ca75f9fcf846351b2d9e6c1
import javafx.fxml.FXML;

public class LocationDetailsController {

    @FXML
    private void goBack() throws IOException {
        App.goBack();
    }

    @FXML
<<<<<<< HEAD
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
=======
    private void handleContinue() throws IOException {
        App.setRoot("affectedpeople");
>>>>>>> 55e42d6b684f2f227ca75f9fcf846351b2d9e6c1
    }
}