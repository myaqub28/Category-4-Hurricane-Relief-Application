package com.controllers;

import com.hurricanerelief.App;
import com.model.ReliefRequest;
import com.model.UserType;
import java.io.IOException;
import java.net.URL;
import java.util.Locale;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

/** Displays relief requests belonging to the signed-in victim. */
public class MyReliefRequestsController {
    @FXML
    private VBox requestsList;
    private static ReliefRequest selectedRequest;

    @FXML
    private void initialize() {
        requestsList.getChildren().clear();
        selectedRequest = null;
        if (App.getReliefSystem().getCurrentUser() == null ||
                App.getReliefSystem().getCurrentUser().getUserType() != UserType.VICTIM) {
            requestsList.getChildren().add(new Label("Sign in as a victim to view requests."));
            return;
        }
        for (ReliefRequest request : App.getReliefSystem().getMyReliefRequests()) {
            requestsList.getChildren().add(createCard(request));
        }
        if (requestsList.getChildren().isEmpty()) {
            requestsList.getChildren().add(new Label("No relief requests yet."));
        }
    }

    private VBox createCard(ReliefRequest request) {
        VBox card = new VBox(8);
        card.getStyleClass().add("card");
        card.setPadding(new Insets(32, 10, 18, 10));
        card.setMinHeight(225);
        card.setMaxWidth(Double.MAX_VALUE);
        HBox heading = new HBox(8);
        heading.setAlignment(Pos.CENTER_LEFT);
        String type = request.getRequestType() == null ? "" : request.getRequestType().name();
        String icon = type.equals("TRANSPORTATION") ? "request-transportation.png"
                : (type.equals("FOOD") || type.equals("WATER") || type.equals("FOOD_AND_WATER")) ? "request-food.png"
                        : null;
        if (icon != null) {
            URL url = App.class.getResource("images/" + icon);
            if (url != null) {
                ImageView image = new ImageView(new Image(url.toExternalForm()));
                image.setFitWidth(26);
                image.setFitHeight(26);
                image.setPreserveRatio(true);
                heading.getChildren().add(image);
            }
        }
        Label title = new Label(format(request.getRequestType()));
        title.setWrapText(true);
        title.setMinWidth(0);
        title.setStyle("-fx-font-size: 19px; -fx-font-weight: bold; -fx-text-fill: #413D3D;");
        Region space = new Region();
        HBox.setHgrow(space, Priority.ALWAYS);
        Label status = new Label(format(request.getStatus()));
        String state = request.getStatus() == null ? "" : request.getStatus().name();
        String colors = state.equals("SUBMITTED") || state.equals("COMPLETED")
                ? "-fx-background-color: #D9FCE7; -fx-text-fill: #009B42;"
                : state.equals("ASSIGNED") || state.equals("IN_PROGRESS")
                        ? "-fx-background-color: #FFD18D; -fx-text-fill: #AC572B;"
                        : "-fx-background-color: #E7EDF4; -fx-text-fill: #413D3D;";
        status.setStyle(
                colors + "-fx-background-radius: 20; -fx-padding: 6 15; -fx-font-size: 15px; -fx-font-weight: bold;");
        heading.getChildren().addAll(title, space, status);
        String address = request.getLocation() == null ? null : request.getLocation().getAddress();
        Label location = detail(address == null || address.isBlank() ? "Location unavailable" : address);
        Label urgency = detail(
                request.getUrgency() == null ? "Urgency unavailable" : format(request.getUrgency()) + " Urgency");
        Region filler = new Region();
        VBox.setVgrow(filler, Priority.ALWAYS);
        Button details = new Button("View Details >>");
        details.setMaxWidth(Double.MAX_VALUE);
        details.setPrefHeight(49);
        details.setStyle(
                "-fx-background-color: #E7EDF4; -fx-background-radius: 20; -fx-text-fill: #0000A3; -fx-font-size: 18px; -fx-font-weight: bold;");
        VBox.setMargin(details, new Insets(0, 18, 0, 18));
        details.setOnAction(event -> {
            selectedRequest = request;
            if (App.class.getResource("reliefrequestdetails.fxml") == null) {
                notifyUser("Relief Request Details is not yet available.");
                return;
            }
            try {
                App.setRoot("reliefrequestdetails");
            } catch (IOException e) {
                notifyUser("Unable to open request details.");
            }
        });
        card.getChildren().addAll(heading, location, urgency, filler, details);
        return card;
    }

    private Label detail(String text) {
        Label label = new Label(text);
        label.setWrapText(true);
        label.setStyle("-fx-font-size: 15px; -fx-text-fill: #413D3D;");
        VBox.setMargin(label, new Insets(0, 0, 0, 60));
        return label;
    }

    private String format(Enum<?> value) {
        if (value == null)
            return "Unknown";
        StringBuilder result = new StringBuilder();
        for (String word : value.name().toLowerCase(Locale.ROOT).split("_")) {
            if (result.length() > 0)
                result.append(' ');
            result.append(Character.toUpperCase(word.charAt(0))).append(word.substring(1));
        }
        return result.toString();
    }

    public static ReliefRequest getSelectedRequest() {
        return selectedRequest;
    }

    @FXML
    private void goBack() throws IOException {
        App.goBack();
    }

    @FXML
    private void goHome() throws IOException {
        App.setRoot("victimdashboard");
    }

    @FXML
    private void goRequests() {
        initialize();
    }

    @FXML
    private void goCreateRequest() throws IOException {
        App.setRoot("createrequest");
    }

    // @FXML private void goProfile() throws IOException {
    // if (App.class.getResource("victimprofile.fxml") != null)
    // App.setRoot("victimprofile");
    // else notifyUser("Victim Profile is not yet available.");
    // }

    @FXML private void goProfile() throws IOException {
        App.setRoot("victimprofile");
    }

    private void notifyUser(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
