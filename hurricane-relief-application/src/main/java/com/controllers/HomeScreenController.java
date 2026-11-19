package com.controllers;

import java.io.IOException;

import com.hurricanerelief.App;

import javafx.fxml.FXML;
<<<<<<< HEAD
import com.hurricanerelief.App;
=======
>>>>>>> cf6753723d3913ecb4142e9cfa1e99fe3dc04dc3

public class HomeScreenController {

    @FXML
    private void switchToSecondary() throws IOException {
        App.setRoot("signin");
<<<<<<< HEAD
=======
    }
    @FXML 
    private void openMap() throws IOException {
        App.setRoot("map");
>>>>>>> cf6753723d3913ecb4142e9cfa1e99fe3dc04dc3
    }
}
