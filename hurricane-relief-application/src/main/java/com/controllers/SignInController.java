package com.controllers;

import java.io.IOException;
import javafx.fxml.FXML;
import com.hurricane_relief.App;

public class SignInController {

    @FXML
    private void switchToPrimary() throws IOException {
        App.setRoot("primary");
    }
}