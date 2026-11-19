package com.controllers;

import java.io.IOException;

import com.hurricanerelief.App;

import javafx.fxml.FXML;

public class SignInController {

    @FXML
    private void switchToPrimary() throws IOException {
        App.setRoot("home");
    }
}