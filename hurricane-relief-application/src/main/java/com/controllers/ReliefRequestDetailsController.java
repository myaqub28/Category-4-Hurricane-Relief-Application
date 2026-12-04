package com.controllers;

import com.hurricanerelief.App;
import com.model.ReliefRequest;
import com.model.VictimProfile;
import com.model.PetProfile;
import java.io.IOException;
import java.net.URL;
import java.util.Locale;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

/** Displays the selected victim relief request. */
public class ReliefRequestDetailsController {
    @FXML
    private Label requestType, requestStatus, requestId, urgency, address;
    @FXML
    private Label people, animalAssistance, updateTitle, updateMessage;
    @FXML
    private Label waitTitle, waitMessage, contactMessage;
    @FXML
    private ImageView mapPreview, typeIcon;

    @FXML
    private void initialize() {
        // The prototype map is not tied to a real request address.
        mapPreview.setVisible(false);
        mapPreview.setManaged(false);
        ReliefRequest selected = MyReliefRequestsController.getSelectedRequest();
        ReliefRequest request = null;
        if (selected != null && App.getReliefSystem().getCurrentUser() != null) {
            for (ReliefRequest item : App.getReliefSystem().getMyReliefRequests()) {
                if (item != null && selected.getRequestId() != null &&
                        selected.getRequestId().equals(item.getRequestId())) {
                    request = item;
                    break;
                }
            }
        }
        if (request == null) {
            requestType.setText("Request unavailable");
            requestStatus.setText("Unknown");
            requestId.setText("");
            urgency.setText("");
            address.setText("");
            people.setText("");
            animalAssistance.setText("");
            updateTitle.setText("No request selected");
            updateMessage.setText("Return to My Relief Requests to select a request.");
            waitTitle.setText("");
            waitMessage.setText("");
            contactMessage.setText("Contact unavailable.");
            hideTypeIcon();
            return;
        }
        requestType.setText(format(request.getRequestType()));
        requestId.setText("Request ID: " + request.getRequestId());
        requestId.setWrapText(true);
        urgency.setText(format(request.getUrgency()) + " Urgency");
        String location = request.getLocation() == null ? null : request.getLocation().getAddress();
        address.setText(location == null || location.isBlank() ? "Location unavailable" : location);
        StringBuilder names = new StringBuilder();
        int count = 0;
        if (request.getVictims() != null) {
            for (VictimProfile victim : request.getVictims()) {
                if (victim == null)
                    continue;
                count++;
                // names.append("\n • ").append(victim.getFirstName()).append(" ").append(victim.getLastName());

                names.append("\n   • ")
                        .append(victim.getFirstName())
                        .append(" ")
                        .append(victim.getLastName())
                        .append(" (Age: ")
                        .append(victim.getAge())
                        .append(")");
            }
        }
        people.setText(count + (count == 1 ? " person" : " people") + names.toString());
        people.setWrapText(true);
        // animalAssistance.setText("Animal Assistance Service: " +
        // (request.isAnimalAssistanceNeeded() ? "Yes" : "No"));

        StringBuilder animals = new StringBuilder(
                "Animal Assistance Service: "
                        + (request.isAnimalAssistanceNeeded() ? "Yes" : "No"));

        for (PetProfile pet : request.getPets()) {
            animals.append("\n   • ")
                    .append(pet.getName())
                    .append(" (")
                    .append(pet.getType())
                    .append(")");

            if (pet.isServiceAnimal()) {
                animals.append(" - Service Animal");
            }
        }

        animalAssistance.setText(animals.toString());
        animalAssistance.setWrapText(true);

        String type = request.getRequestType() == null ? "" : request.getRequestType().name();
        if (!type.equals("TRANSPORTATION")) {
            if (type.equals("FOOD") || type.equals("WATER") || type.equals("FOOD_AND_WATER")) {
                URL icon = App.class.getResource("images/request-food.png");
                if (icon != null)
                    typeIcon.setImage(new Image(icon.toExternalForm()));
                else
                    hideTypeIcon();
            } else
                hideTypeIcon();
        }
        String status = request.getStatus() == null ? "" : request.getStatus().name();
        requestStatus.setText(format(request.getStatus()));
        String colors = status.equals("SUBMITTED") || status.equals("COMPLETED")
                ? "-fx-background-color: #D9FCE7; -fx-text-fill: #009B42;"
                : status.equals("ASSIGNED") || status.equals("IN_PROGRESS")
                        ? "-fx-background-color: #FFD18D; -fx-text-fill: #AC572B;"
                        : "-fx-background-color: #E7EDF4; -fx-text-fill: #413D3D;";
        requestStatus.setStyle(
                colors + "-fx-background-radius: 20; -fx-padding: 6 14; -fx-font-size: 15px; -fx-font-weight: bold;");
        updateTitle.setText("Current request status");
        updateMessage.setText(format(request.getStatus()));
        waitTitle.setText("Request updates");
        waitMessage.setText("Detailed update history is not available.");
        // Existing assignment lookup does not permit victim access.
        contactMessage.setText("Volunteer contact information is not available here yet.");
    }

    private void hideTypeIcon() {
        typeIcon.setVisible(false);
        typeIcon.setManaged(false);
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

    @FXML
    private void goBack() throws IOException {
        App.goBack();
    }

    @FXML
    private void goRequests() throws IOException {
        App.resetNavigation("myreliefrequests");
    }

    @FXML
    private void goHome() throws IOException {
        App.resetNavigation("victimdashboard");
    }

    @FXML
    private void goProfile() throws IOException {
        if (App.class.getResource("victimprofile.fxml") != null) {
            App.setRoot("victimprofile");
        } else {
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setHeaderText(null);
            alert.setContentText("Victim Profile is not yet available.");
            alert.showAndWait();
        }
    }
}
