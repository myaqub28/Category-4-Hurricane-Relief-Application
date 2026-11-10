package com.controllers;

import java.io.IOException;
import javafx.fxml.FXML;
import com.hurricane_relief.App;

public class HomeScreenController {

    @FXML
    private void switchToSecondary() throws IOException {
        App.setRoot("secondary");
    }
}
