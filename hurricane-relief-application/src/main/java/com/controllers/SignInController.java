package com.controllers;

import java.io.IOException;

import com.hurricanerelief.App;

import javafx.fxml.FXML;

public class SignInController {

    @FXML
    private void goHome() throws IOException {
        App.setRoot("home");
    }
}