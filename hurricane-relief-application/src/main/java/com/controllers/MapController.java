package com.controllers;

import java.io.IOException;
import java.net.URL;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hurricanerelief.App;
import com.location.Address;
import com.location.Coordinates;
import com.location.DrivingRoute;
import com.location.MapLocation;
import com.location.MapTools;
import com.model.Location;
import com.model.Shelter;
import com.model.ShelterViewData;
import com.model.ReliefResource;

import javafx.animation.KeyFrame;
import javafx.animation.PauseTransition;
import javafx.animation.Timeline;
import javafx.concurrent.Task;
import javafx.concurrent.Worker;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.scene.web.WebView;
import javafx.util.Duration;
import javafx.util.StringConverter;

public class MapController extends ShelterNavigationController {
    private static final ObjectMapper JSON = new ObjectMapper();
    @FXML
    private WebView webView;
    @FXML
    private ComboBox<Shelter> shelterChoice;
    @FXML
    private Label mapStatus;
    @FXML
    private Label routeStatus;
    @FXML
    private Button routeButton;

    private List<Shelter> listed;
    private Timeline readiness;
    private PauseTransition resize;
    private Task<RouteResult> pendingRoute;
    private List<Map<String, Object>> routePoints;
    private boolean documentReady;
    private boolean mapReady;
    private boolean disposed;
    private int readinessChecks;

    private String routeDirections = "";

    private static final class RouteResult {
        private final DrivingRoute route;
        private final String directions;

        private RouteResult(DrivingRoute route, String directions) {
            this.route = route;
            this.directions = directions;
        }
    }

    @FXML
    private void initialize() {
        routeStatus.setWrapText(true);
        routeStatus.setMinHeight(javafx.scene.layout.Region.USE_PREF_SIZE);
        listed = ShelterScreenState.current();
        shelterChoice.setConverter(new StringConverter<Shelter>() {
            @Override
            public String toString(Shelter shelter) {
                return shelter == null ? "" : shelter.getName();
            }

            @Override
            public Shelter fromString(String value) {
                return null;
            }
        });
        for (Shelter shelter : listed) {
            if (ShelterViewData.hasCoordinates(shelter.getLocation())) {
                shelterChoice.getItems().add(shelter);
            }
        }
        UUID selectedId = ShelterScreenState.selectedId();
        if (selectedId != null) {
            for (Shelter shelter : shelterChoice.getItems()) {
                if (selectedId.equals(shelter.getShelterId())) {
                    shelterChoice.setValue(shelter);
                    break;
                }
            }
        }
        shelterChoice.valueProperty().addListener((observable, previous, selected) -> {
            cancelRoute();
            routePoints = null;
            if (mapReady) {
                runScript("window.reliefMapApi.clearRoute();");
                sendLocations();
            }
            updateRouteControls();
        });
        resize = new PauseTransition(Duration.millis(100));
        resize.setOnFinished(event -> {
            if (mapReady && !disposed) {
                runScript("window.reliefMapApi.resize();");
            }
        });
        webView.widthProperty().addListener((observable, previous, value) -> resize.playFromStart());
        webView.heightProperty().addListener((observable, previous, value) -> resize.playFromStart());
        webView.setContextMenuEnabled(false);
        webView.getEngine().getLoadWorker().stateProperty().addListener((observable, previous, state) -> {
            documentReady = state == Worker.State.SUCCEEDED;
            if (!disposed && state == Worker.State.FAILED) {
                mapStatus.setText("Map could not load. Select Reload map to retry.");
            }
        });
        webView.sceneProperty().addListener((observable, previous, current) -> {
            if (previous != null && current == null) {
                dispose();
            }
        });
        readiness = new Timeline(new KeyFrame(Duration.millis(250), event -> checkReadiness()));
        readiness.setCycleCount(Timeline.INDEFINITE);
        updateRouteControls();
        reloadMap();
    }

    @FXML
    private void reloadMap() {
        if (disposed) {
            return;
        }
        mapReady = false;
        documentReady = false;
        readinessChecks = 0;
        mapStatus.setText("Loading shelter locations...");
        updateRouteControls();
        URL page = getClass().getResource("/com/hurricanerelief/map.html");
        if (page == null) {
            mapStatus.setText("The shared map resource is missing.");
            return;
        }
        webView.getEngine().load(page.toExternalForm());
        readiness.playFromStart();
    }

    private void checkReadiness() {
        if (disposed) {
            return;
        }
        readinessChecks++;
        if (documentReady) {
            try {
                Object state = webView.getEngine().executeScript(
                        "window.reliefMapApi ? (window.reliefMapApi.ready ? 'ready' : "
                                + "(window.reliefMapApi.failed ? 'failed' : 'loading')) : 'loading'");
                if ("ready".equals(state)) {
                    readiness.stop();
                    mapReady = true;
                    if (!runScript("window.reliefMapApi.setMode('shelter');")) {
                        return;
                    }
                    sendLocations();
                    if (!mapReady) {
                        return;
                    }
                    if (routePoints != null) {
                        sendRoute();
                    }
                    updateRouteControls();
                    resize.playFromStart();
                    return;
                }
                if ("failed".equals(state)) {
                    readinessChecks = 80;
                }
            } catch (RuntimeException exception) {
                readinessChecks = 80;
            }
        }
        if (readinessChecks >= 80) {
            readiness.stop();
            mapStatus.setText("Map unavailable. Check your connection and select Reload map.");
        }
    }

    private void sendLocations() {
        List<Map<String, Object>> locations = new ArrayList<>();
        List<ReliefResource> resources = App.getReliefSystem().getAllResources();
        for (Shelter shelter : shelterChoice.getItems()) {
            Location location = shelter.getLocation();
            Map<String, Object> marker = new LinkedHashMap<>();
            marker.put("id", shelter.getShelterId() == null ? "" : shelter.getShelterId().toString());
            marker.put("latitude", location.getLatitude());
            marker.put("longitude", location.getLongitude());
            marker.put("address", shelter.getName() + "\n" + location.getAddress()
                    + "\n" + location.getRegion()
                    + "\nStatus: " + ShelterViewData.statusText(shelter)
                    + "\nBeds available: " + ShelterViewData.availableBeds(shelter)
                    + "\nSupplies: " + ShelterViewData.suppliesStatus(shelter, resources));
            locations.add(marker);
        }
        Shelter selected = shelterChoice.getValue();
        Map<String, Object> options = new LinkedHashMap<>();
        options.put("openPopup", selected != null);
        options.put("selectedId", selected == null || selected.getShelterId() == null
                ? ""
                : selected.getShelterId().toString());
        try {
            if (!runScript("window.showLocations(" + javascriptJson(locations) + ","
                    + javascriptJson(options) + ");")) {
                return;
            }
            mapStatus.setText(locations.isEmpty() ? "No saved shelter coordinates to display."
                    : locations.size() + " saved shelter location" + (locations.size() == 1 ? "" : "s")
                            + (selected == null ? "; select a destination below."
                                    : "; selected: " + selected.getName()));
        } catch (IOException exception) {
            mapStatus.setText("Shelter locations could not be displayed.");
        }
    }

    @FXML
    private void showAllShelters() {
        boolean alreadyAll = shelterChoice.getValue() == null;
        shelterChoice.setValue(null);
        if (alreadyAll && mapReady) {
            clearRoute();
        }
    }

    @FXML
    private void clearRoute() {
        cancelRoute();
        routePoints = null;
        if (mapReady) {
            runScript("window.reliefMapApi.clearRoute();");
            sendLocations();
        }
        updateRouteControls();
    }

    private void updateRouteControls() {
        Shelter selected = shelterChoice.getValue();
        boolean busy = pendingRoute != null;
        routeButton.setDisable(!mapReady || busy || !ShelterViewData.acceptsArrivals(selected));
        if (busy) {
            routeStatus.setText("Finding driving route...");
        } else if (routePoints != null) {
            routeStatus.setText("Driving directions to " + selected.getName() + "\n\n" + routeDirections);
        } else if (selected == null) {
            routeStatus.setText("Choose a shelter to get a driving route.");
        } else if (!ShelterViewData.acceptsArrivals(selected)) {
            routeStatus.setText("This shelter is full or closed. Select an open shelter with space.");
        } else {
            routeStatus.setText("Enter your starting address to route to this shelter's saved location.");
        }
    }

    @FXML
    private void getDrivingRoute() {
        Shelter destination = shelterChoice.getValue();

        if (!mapReady || pendingRoute != null
                || !ShelterViewData.acceptsArrivals(destination)) {
            return;
        }

        Address origin = askStartingAddress();
        if (origin == null) {
            return;
        }

        routePoints = null;
        routeDirections = "";
        runScript("window.reliefMapApi.clearRoute();");

        Location location = destination.getLocation();
        Coordinates end = new Coordinates(
                location.getLatitude(), location.getLongitude());

        Task<RouteResult> request = new Task<>() {
            @Override
            protected RouteResult call()
                    throws IOException, InterruptedException {
                MapTools tools = MapTools.getInstance();
                Coordinates start = tools.getCoordinates(origin);
                Address label = new Address(
                        location.getAddress(), location.getRegion(), "", "");

                DrivingRoute route = tools.getDrivingRoute(
                        new MapLocation(origin, start),
                        new MapLocation(label, end));

                String directions;

                try {
                    String[] steps = tools.getDrivingDirections(start, end);
                    StringBuilder text = new StringBuilder();

                    for (int i = 0; i < steps.length; i++) {
                        if (i > 0) {
                            text.append("\n\n");
                        }

                        text.append(i + 1).append(". ").append(steps[i]);
                    }

                    directions = text.toString();
                } catch (IOException exception) {
                    directions = "The route is shown on the map, but written "
                            + "directions could not be loaded. Try again.";
                }

                return new RouteResult(route, directions);
            }
        };

        pendingRoute = request;
        updateRouteControls();

        request.setOnSucceeded(event -> {
            if (disposed || pendingRoute != request) {
                return;
            }

            pendingRoute = null;
            RouteResult result = request.getValue();
            routeDirections = result.directions;
            routePoints = new ArrayList<>();

            for (Coordinates point : result.route.getRoutePoints()) {
                Map<String, Object> row = new LinkedHashMap<>();
                row.put("latitude", point.getLatitude());
                row.put("longitude", point.getLongitude());
                routePoints.add(row);
            }

            updateRouteControls();

            if (mapReady) {
                sendRoute();
            }
        });

        request.setOnFailed(event -> {
            if (disposed || pendingRoute != request) {
                return;
            }

            pendingRoute = null;
            updateRouteControls();
            routeStatus.setText(
                    "Route unavailable. Check your starting address, "
                            + "map service configuration and connection, then retry.");
            System.err.println("Shelter driving route could not be resolved.");
        });

        Thread worker = new Thread(request, "shelter-driving-route");
        worker.setDaemon(true);
        worker.start();
    }

    private Address askStartingAddress() {
        Dialog<Address> dialog = new Dialog<>();
        dialog.initOwner(webView.getScene().getWindow());
        dialog.setTitle("Driving route");
        dialog.setHeaderText("Enter your starting address");
        TextField street = new TextField();
        TextField city = new TextField();
        TextField state = new TextField("SC");
        TextField zip = new TextField();
        street.setPromptText("Street number and street name");
        city.setPromptText("City");
        zip.setPromptText("ZIP code (optional)");
        Label validation = new Label();
        validation.setWrapText(true);
        VBox fields = new VBox(6, new Label("Street"), street, new Label("City"), city,
                new Label("State (two letters)"), state, new Label("ZIP code"), zip, validation);
        fields.setPrefWidth(300);
        dialog.getDialogPane().setContent(fields);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
        dialog.getDialogPane().lookupButton(ButtonType.OK).addEventFilter(ActionEvent.ACTION, event -> {
            if (street.getText().isBlank() || city.getText().isBlank()
                    || !state.getText().trim().matches("[A-Za-z]{2}")
                    || (!zip.getText().isBlank() && !zip.getText().trim().matches("\\d{5}(-\\d{4})?"))) {
                validation.setText("Enter a street, city, two-letter state, and a valid ZIP code or leave ZIP blank.");
                event.consume();
            }
        });
        dialog.setResultConverter(button -> button == ButtonType.OK
                ? new Address(street.getText().trim(), city.getText().trim(),
                        state.getText().trim().toUpperCase(java.util.Locale.ROOT), zip.getText().trim())
                : null);
        return dialog.showAndWait().orElse(null);
    }

    private void sendRoute() {
        try {
            if (!runScript("window.reliefMapApi.showRoute(" + javascriptJson(routePoints) + ");")) {
                routeStatus.setText("The route could not be drawn. Reload the map to retry.");
            }
        } catch (IOException exception) {
            routeStatus.setText("The route could not be drawn. Select Clear route and try again.");
        }
    }

    private String javascriptJson(Object value) throws IOException {
        return JSON.writeValueAsString(value).replace(Character.toString((char) 0x2028), "\\u2028")
                .replace(Character.toString((char) 0x2029), "\\u2029");
    }

    private boolean runScript(String script) {
        try {
            webView.getEngine().executeScript(script);
            return true;
        } catch (RuntimeException exception) {
            mapReady = false;
            routeButton.setDisable(true);
            mapStatus.setText("Map update failed. Select Reload map to retry.");
            return false;
        }
    }

    private void cancelRoute() {
        Task<RouteResult> request = pendingRoute;
        pendingRoute = null;
        if (request != null) {
            request.cancel(true);
        }
    }

    @FXML
    private void backToShelters() throws IOException {
        App.setRoot("nearbyshelters");
    }

    @FXML
    private void goBack() throws IOException {
        App.goBack();
    }

    private void dispose() {
        disposed = true;
        cancelRoute();
        readiness.stop();
        resize.stop();
        webView.getEngine().getLoadWorker().cancel();
    }
}
