package com.controllers;

import java.io.IOException;

import com.hurricanerelief.App;

import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.TextArea;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

public class CreateRequestController {

    @FXML private VBox assistanceCard;
    @FXML private HBox moreOptions;
    @FXML private Hyperlink viewMoreLink;
    @FXML private ToggleGroup assistanceGroup;
    @FXML private ToggleGroup urgency;
    @FXML private TextArea descriptionArea;

    private boolean expanded = false;

    @FXML
    private void toggleMore() {
        expanded = !expanded;

        moreOptions.setVisible(expanded);
        moreOptions.setManaged(expanded);

        double height = expanded ? 289 : 185;
        assistanceCard.setMinHeight(height);
        assistanceCard.setPrefHeight(height);
        assistanceCard.setMaxHeight(height);

        viewMoreLink.setText(expanded ? "View less" : "View more...");
    }

    @FXML
    private void goBack() throws IOException {
        App.goBack();
    }

    @FXML
    private void goHome() throws IOException {
        App.resetNavigation("victimdashboard");
    }

    @FXML
    private void goRequests() throws IOException {
        App.setRoot("createrequest");
    }

    @FXML
    private void handleContinue() throws IOException {
        if (assistanceGroup.getSelectedToggle() == null) {
            showAlert("Please select the type of assistance you need.");
            return;
        }

        if (urgency.getSelectedToggle() == null) {
            showAlert("Please select how urgent your request is.");
            return;
        }

        if (descriptionArea.getText() == null
                || descriptionArea.getText().isBlank()) {
            showAlert("Please describe your situation.");
            return;
        }

        App.setRoot("locationdetails");
    }

    private void showAlert(String message) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle("Create Request");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}