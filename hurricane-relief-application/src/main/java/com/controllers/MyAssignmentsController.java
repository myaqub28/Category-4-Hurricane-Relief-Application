package com.controllers;

import java.io.IOException;
import java.util.ArrayList;

import com.hurricanerelief.App;
import com.model.AssignmentStatus;
import com.model.ReliefAssignment;
import com.model.ReliefRequest;
import com.model.RequestType;
import com.model.User;

import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.SVGPath;
import javafx.scene.shape.StrokeLineCap;
import javafx.scene.shape.StrokeLineJoin;

public class MyAssignmentsController {

    @FXML
    private VBox assignmentsContainer;

    @FXML
    public void initialize() {
        loadAssignments();
    }
    
    @FXML
    private void goBack() throws IOException {
        App.goBack();
    }

    private void loadAssignments() {
        assignmentsContainer.getChildren().clear();

        ArrayList<ReliefAssignment> assignments =
                App.getReliefSystem().getMyAssignments();

        if (assignments.isEmpty()) {
            Label noAssignmentsLabel = new Label(
                    "You do not have any assignments yet.");
            noAssignmentsLabel.getStyleClass().add("empty-message");
            assignmentsContainer.getChildren().add(noAssignmentsLabel);
            return;
        }

        for (ReliefAssignment assignment : assignments) {
            assignmentsContainer.getChildren().add(
                    createAssignmentCard(assignment));
        }
    }

    private VBox createAssignmentCard(ReliefAssignment assignment) {
    VBox card = new VBox(10);
    card.setMaxWidth(Double.MAX_VALUE);
    card.setMinHeight(210);
    card.getStyleClass().add("assignment-card");

    ReliefRequest request = assignment.getReliefRequest();

    String titleText = "Relief Assignment";
    String locationText = "Location unavailable";
    String detailsText = "Assignment details unavailable";

    if (request != null) {
        if (request.getRequestType() != null) {
            titleText = formatWords(request.getRequestType().name())
                    + " Assignment";
        }

        if (request.getLocation() != null) {
            String region = request.getLocation().getRegion();
            String address = request.getLocation().getAddress();

            if (region != null && !region.isBlank()) {
                locationText = region;
            } else if (address != null && !address.isBlank()) {
                locationText = address;
            }
        }

        int people = request.getVictims().size();
        detailsText = people + (people == 1 ? " Person" : " People");

        if (request.getUrgency() != null) {
            detailsText += " - "
                    + formatWords(request.getUrgency().name())
                    + " Urgency";
        }
    }

    Label titleLabel = new Label(titleText);
    titleLabel.setWrapText(true);
    titleLabel.getStyleClass().add("assignment-title");

    Label locationLabel = new Label(locationText);
    locationLabel.setWrapText(true);
    locationLabel.getStyleClass().add("assignment-location");

    VBox heading = new VBox(4);
    heading.getChildren().addAll(titleLabel, locationLabel);

    AssignmentStatus status = assignment.getStatus();
    String statusText = "Unknown";

    if (status == AssignmentStatus.ASSIGNED
            || status == AssignmentStatus.IN_PROGRESS) {
        statusText = "Active";
    } else if (status != null) {
        statusText = formatWords(status.name());
    }

    Label statusLabel = new Label(statusText);
    statusLabel.setMinWidth(Label.USE_PREF_SIZE);
    statusLabel.getStyleClass().add("assignment-status");

    if (status == AssignmentStatus.COMPLETED) {
        statusLabel.getStyleClass().add("assignment-completed");
    } else if (status == AssignmentStatus.ASSIGNED
            || status == AssignmentStatus.IN_PROGRESS) {
        statusLabel.getStyleClass().add("assignment-active");
    }

    BorderPane header = new BorderPane();
    header.setCenter(heading);
    header.setRight(statusLabel);
    BorderPane.setMargin(
            statusLabel, new javafx.geometry.Insets(0, 0, 0, 8));
    
    if (request != null
            && request.getRequestType() == RequestType.TRANSPORTATION) {
        SVGPath icon = new SVGPath();
        icon.setContent(
                "M 5 3 H 17 Q 20 3 20 6 V 16 "
                + "Q 20 18 18 18 H 4 Q 2 18 2 16 V 6 "
                + "Q 2 3 5 3 Z "
                + "M 2 11 H 20 M 11 3 V 11 "
                + "M 5 18 V 21 M 17 18 V 21 "
                + "M 5 14 H 7 M 15 14 H 17");
        icon.setFill(Color.TRANSPARENT);
        icon.setStroke(Color.web("#3167FF"));
        icon.setStrokeWidth(1.6);
        icon.setStrokeLineCap(StrokeLineCap.ROUND);
        icon.setStrokeLineJoin(StrokeLineJoin.ROUND);

        header.setLeft(icon);
        BorderPane.setAlignment(icon, javafx.geometry.Pos.TOP_LEFT);
        BorderPane.setMargin(icon, new Insets(4, 8, 0, 0));
    }

    String volunteerText = "Volunteer information unavailable";
    User currentUser = App.getReliefSystem().getCurrentUser();

    if (currentUser != null) {
        volunteerText = "Assigned to "
                + currentUser.getFirstName()
                + " " + currentUser.getLastName();
    }

    Label volunteerLabel = new Label(volunteerText);
    volunteerLabel.setWrapText(true);
    volunteerLabel.getStyleClass().add("assignment-info");

    Label detailsLabel = new Label(detailsText);
    detailsLabel.setWrapText(true);
    detailsLabel.getStyleClass().add("assignment-info");

    VBox information = new VBox(6);

    if (status == AssignmentStatus.COMPLETED) {
        String completionText = "Relief assignment completed.";

        if (request != null && request.getRequestType() != null) {
            completionText = formatWords(request.getRequestType().name())
                    + " assistance completed.";
        }

        Label completionLabel = new Label(completionText);
        completionLabel.setWrapText(true);
        completionLabel.getStyleClass().add("assignment-info");
        information.getChildren().add(completionLabel);
    } else {
        information.getChildren().addAll(volunteerLabel, detailsLabel);
    }

    if (assignment.getSelectedShelter() != null) {
        Label shelterLabel = new Label(
                "Shelter: " + assignment.getSelectedShelter().getName());
        shelterLabel.setWrapText(true);
        shelterLabel.getStyleClass().add("assignment-info");
        information.getChildren().add(shelterLabel);
    }

    Button detailsButton = new Button("View Details >>");
    detailsButton.setMaxWidth(Double.MAX_VALUE);
    detailsButton.getStyleClass().add("assignment-details-button");
    
    detailsButton.setOnAction(event -> {
        try {
            App.showAssignmentDetails(assignment);
        } catch (IOException | IllegalArgumentException e) {
            e.printStackTrace();

            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Assignment Details");
            alert.setHeaderText("Unable to open assignment");
            alert.setContentText("The assignment could not be opened. " + "Check the terminal for details.");
            alert.showAndWait();
        }
    });

    Region spacer = new Region();
    VBox.setVgrow(spacer, Priority.ALWAYS);

    card.getChildren().addAll(
            header,
            information,
            spacer,
            detailsButton);

    return card;
}

    private String formatWords(String value) {
    String[] words = value.toLowerCase(java.util.Locale.ROOT).split("_");
    StringBuilder result = new StringBuilder();

    for (String word : words) {
        if (word.isEmpty()) {
            continue;
        }

        if (result.length() > 0) {
            result.append(" ");
        }

        result.append(Character.toUpperCase(word.charAt(0)));
        result.append(word.substring(1));
    }

    return result.toString();
}
}