package com.controllers;

import java.io.IOException;
import java.net.URL;

import com.hurricanerelief.App;
import com.location.Address;
import com.location.Coordinates;
import com.location.MapLocation;
import com.location.MapTools;

import javafx.animation.PauseTransition;
import javafx.concurrent.Task;
import javafx.concurrent.Worker;
import javafx.fxml.FXML;
import javafx.scene.web.WebView;
import javafx.util.Duration;

public class MapController {

    @FXML
    private WebView webView;

    private MapLocation[] locationsToShow;

    @FXML
    private void initialize() {
        webView.getEngine().getLoadWorker().stateProperty().addListener(
                (observable, oldState, newState) -> {
                    if (newState == Worker.State.SUCCEEDED) {
                        PauseTransition pause =
                                new PauseTransition(Duration.millis(250));

                        pause.setOnFinished(event -> showLocationsOnMap());
                        pause.play();
                    }
                }
        );

        Address testLocation = new Address(
                "1600 Hampton Street",
                "Columbia",
                "SC",
                "29201"
        );

        showAddressOnMap(testLocation);
    }

    private void showAddressOnMap(Address address) {
        Task<MapLocation> task = new Task<>() {
            @Override
            protected MapLocation call() throws Exception {
                Coordinates coordinates =
                        MapTools.getInstance().getCoordinates(address);

                return new MapLocation(address, coordinates);
            }
        };

        task.setOnSucceeded(event -> {
            locationsToShow = new MapLocation[] { task.getValue() };
            loadMapPage();
        });

        task.setOnFailed(event -> task.getException().printStackTrace());

        Thread backgroundThread = new Thread(task);
        backgroundThread.setDaemon(true);
        backgroundThread.start();
    }

    private void loadMapPage() {
        URL mapPage = MapController.class.getResource(
                "/com/hurricanerelief/map.html"
        );

        if (mapPage == null) {
            throw new IllegalStateException("Could not find map.html");
        }

        webView.getEngine().load(mapPage.toExternalForm());
    }

    private void showLocationsOnMap() {
        if (locationsToShow == null) {
            return;
        }

        MapLocation location = locationsToShow[0];

        double latitude = location.getCoordinates().getLatitude();
        double longitude = location.getCoordinates().getLongitude();
        String address = location.getAddress().toString()
                .replace("\\", "\\\\")
                .replace("'", "\\'");

        String javascript = "window.showLocations([{"
                + "latitude: " + latitude
                + ", longitude: " + longitude
                + ", address: '" + address + "'"
                + "}]);";

        webView.getEngine().executeScript(javascript);
    }
    @FXML
    private void goHome() throws IOException {
        App.setRoot("home");
    }
}