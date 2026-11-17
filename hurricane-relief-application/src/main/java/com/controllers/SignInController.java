package com.controllers;

import java.io.IOException;
import javafx.fxml.FXML;
import com.hurricanerelief.App;

public class SignInController {

    @FXML
    private void goHome() throws IOException {
        App.setRoot("home");
    }
}