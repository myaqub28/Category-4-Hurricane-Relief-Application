package com.controllers;

import com.hurricanerelief.App;
import com.model.ReliefSystem;
import com.model.ReliefRequest;
import com.model.User;
import com.model.UserType;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Locale;

/** Controls the Victim Dashboard screen. */
public class VictimDashboardController {
    @FXML private Label dashboardTitle;
    @FXML private Label requestsTitle;
    @FXML private Label requestsSummary;

    private final ReliefSystem reliefSystem = App.getReliefSystem();

    @FXML
    private void initialize() {
        User user = reliefSystem.getCurrentUser();
        dashboardTitle.setText("Victim Dashboard");
        requestsTitle.setText("My Relief Requests (0)");
        requestsSummary.setText("No relief requests yet.");
        if (user == null || user.getUserType() != UserType.VICTIM) {
            return;
        }
        dashboardTitle.setText(user.getFirstName() + " " + user.getLastName() + "’s Dashboard");
        ArrayList<ReliefRequest> requests = reliefSystem.getMyReliefRequests();
        requestsTitle.setText("My Relief Requests (" + requests.size() + ")");
        if (!requests.isEmpty()) {
            StringBuilder summary = new StringBuilder();
            for (int i = 0; i < Math.min(2, requests.size()); i++) {
                ReliefRequest request = requests.get(i);
                if (i > 0) summary.append(" | ");
                summary.append(formatEnumName(request.getRequestType()))
                       .append(": ").append(formatEnumName(request.getStatus()));
            }
            if (requests.size() > 2) summary.append(" | +").append(requests.size() - 2).append(" more");
            requestsSummary.setText(summary.toString());
        }
    }

    @FXML private void goBack() throws IOException { App.goBack(); }
    @FXML private void goHome() throws IOException { App.resetNavigation("victimdashboard"); }
    @FXML private void goCreateRequest() throws IOException { App.setRoot("createrequest"); }
    @FXML private void goMyRequests() throws IOException { openScreen("myreliefrequests", "My Relief Requests"); }
    @FXML private void goHurricaneUpdates() throws IOException { App.setRoot("hurricaneupdates"); }
    @FXML private void goNearbyShelters() throws IOException { App.setRoot("nearbyshelters"); }
    @FXML
    private void openMap() throws IOException {
        ShelterScreenState.openMap(ShelterScreenState.refresh(), null);
    }
    @FXML private void goProfile() throws IOException { openScreen("victimprofile", "Victim Profile"); }

    private void openScreen(String fileName, String screenName) throws IOException {
        if (App.class.getResource(fileName + ".fxml") == null) {
            showUnavailableScreen(screenName);
            return;
        }
        App.setRoot(fileName);
    }

    private void showUnavailableScreen(String screenName) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Victim Dashboard");
        alert.setHeaderText(null);
        alert.setContentText(screenName + " is not yet available.");
        alert.showAndWait();
    }

    private String formatEnumName(Enum<?> value) {
        if (value == null) return "Unknown";
        String text = value.name().toLowerCase(Locale.ROOT).replace('_', ' ');
        return Character.toUpperCase(text.charAt(0)) + text.substring(1);
    }
}
