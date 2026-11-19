package com.controllers;

import java.io.IOException;

import com.hurricane_relief.App;

import javafx.fxml.FXML;

public class HomeScreenController {

    @FXML
    private void switchToSecondary() throws IOException {
        App.setRoot("signin");
    }
}
