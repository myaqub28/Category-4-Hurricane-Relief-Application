package com.controllers;

import java.io.IOException;

import com.hurricanerelief.App;

import javafx.fxml.FXML;

public class HomeScreenController {

    @FXML
    private void switchToSecondary() throws IOException {
        App.setRoot("signin");
    }
    @FXML 
    private void openMap() throws IOException {
        App.setRoot("map");
    }

    @FXML
    private void openHurricaneUpdates() throws IOException {
        App.setRoot("hurricaneupdates");
    }
}
