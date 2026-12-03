package com.controllers;

import java.io.IOException;

import com.hurricanerelief.App;

import javafx.fxml.FXML;
import javafx.scene.control.Hyperlink;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

public class CreateRequestController {

    @FXML private VBox assistanceCard;
    @FXML private HBox moreOptions;
    @FXML private Hyperlink viewMoreLink;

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
        App.setRoot("locationdetails");
    }
}