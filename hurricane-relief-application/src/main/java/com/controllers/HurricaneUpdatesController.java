package com.controllers;

import java.io.IOException;
import java.net.URL;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.Map;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hurricanerelief.App;
import com.location.Address;
import com.location.Coordinates;
import com.location.MapTools;
import com.model.HurricaneFeedService;
import com.model.HurricaneFeedService.Snapshot;
import com.model.HurricaneFeedService.Storm;
import com.model.User;
import com.model.UserType;

import javafx.animation.KeyFrame;
import javafx.animation.PauseTransition;
import javafx.animation.Timeline;
import javafx.concurrent.Task;
import javafx.concurrent.Worker;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.web.WebView;
import javafx.util.Duration;

/** Interactive online map and current Atlantic NHC observations. */
public class HurricaneUpdatesController {
    private static final ObjectMapper JSON = new ObjectMapper();
    private static final DateTimeFormatter TIME = DateTimeFormatter
            .ofPattern("HH:mm:ss z").withZone(ZoneId.systemDefault());

    @FXML
    private Label stormSummaryLabel;

    @FXML
    private Label dataSourceLabel;

    @FXML
    private Hyperlink mapStatusLink;

    @FXML
    private WebView hurricaneMap;

    private final HurricaneFeedService feed = new HurricaneFeedService();
    private Snapshot snapshot;
    private Task<Snapshot> pendingRequest;
    private Task<Coordinates> pendingCenterRequest;
    private Map<String, Object> configuredCenter;
    private boolean centerDelivered;
    private boolean centerFailed;
    private PauseTransition mapResize;
    private Timeline clock;
    private Instant lastAttempt;
    private String feedState = "loading";
    private boolean documentReady;
    private boolean disposed;
    private int mapChecks;
    private long dataVersion;
    private long deliveredVersion = -1;

    @FXML
    private void initialize() {
        mapResize = new PauseTransition(Duration.millis(100));
        mapResize.setOnFinished(event -> resizeSharedMap());
        hurricaneMap.setContextMenuEnabled(false);
        hurricaneMap.getEngine().setUserAgent(hurricaneMap.getEngine().getUserAgent()
                + " HurricaneReliefStudentApplication/1.0");
        hurricaneMap.getEngine().getLoadWorker().stateProperty().addListener(
                (observable, previous, state) -> {
                    if (disposed) {
                        return;
                    }
                    documentReady = state == Worker.State.SUCCEEDED;
                    if (state == Worker.State.FAILED) {
                        mapStatusLink.setText("Map unavailable - select here to retry");
                    }
                    if (documentReady) {
                        renderMap();
                        mapResize.playFromStart();
                    }
                });
        hurricaneMap.widthProperty().addListener((observable, previous, width) -> mapResize.playFromStart());
        hurricaneMap.heightProperty().addListener((observable, previous, height) -> mapResize.playFromStart());

        // App replaces each scene root on navigation. Stop timers and requests then.
        hurricaneMap.sceneProperty().addListener((observable, previous, scene) -> {
            if (previous != null && scene == null) {
                dispose();
            }
        });

        clock = new Timeline(new KeyFrame(Duration.seconds(1), event -> tick()));
        clock.setCycleCount(Timeline.INDEFINITE);
        clock.play();
        loadMapPage();
        resolveConfiguredCenter();
        refreshFeed();
    }

    private void tick() {
        if (disposed) {
            return;
        }
        renderMap();
        if (lastAttempt != null && pendingRequest == null
                && java.time.Duration.between(lastAttempt, Instant.now()).toSeconds() >= 300) {
            refreshFeed();
        }
    }

    private void loadMapPage() {
        documentReady = false;
        deliveredVersion = -1;
        centerDelivered = false;
        mapChecks = 0;
        mapStatusLink.setText("Loading interactive map...");
        URL page = getClass().getResource("/com/hurricanerelief/map.html");
        if (page == null) {
            mapStatusLink.setText("Map resource missing");
            return;
        }
        hurricaneMap.getEngine().load(page.toExternalForm());
    }

    /** Uses the same address and key-backed MapTools call as the existing MapController. */
    private void resolveConfiguredCenter() {
        if (disposed || pendingCenterRequest != null || configuredCenter != null) {
            return;
        }
        centerFailed = false;
        Address reference = new Address("1600 Hampton Street", "Columbia", "SC", "29201");
        Task<Coordinates> request = new Task<>() {
            @Override
            protected Coordinates call() throws IOException, InterruptedException {
                return MapTools.getInstance().getCoordinates(reference);
            }
        };
        pendingCenterRequest = request;
        request.setOnSucceeded(event -> {
            pendingCenterRequest = null;
            if (disposed) {
                return;
            }
            Coordinates coordinates = request.getValue();
            if (coordinates == null || !Double.isFinite(coordinates.getLatitude())
                    || !Double.isFinite(coordinates.getLongitude())
                    || Math.abs(coordinates.getLatitude()) > 90
                    || Math.abs(coordinates.getLongitude()) > 180) {
                centerFailed = true;
                renderMap();
                return;
            }
            configuredCenter = new LinkedHashMap<>();
            configuredCenter.put("latitude", coordinates.getLatitude());
            configuredCenter.put("longitude", coordinates.getLongitude());
            configuredCenter.put("address", "Configured map reference: " + reference.toString());
            centerDelivered = false;
            System.out.println("Hurricane map center resolved through existing MapTools using MAP_API_KEY.");
            renderMap();
            mapResize.playFromStart();
        });
        request.setOnFailed(event -> {
            pendingCenterRequest = null;
            if (!disposed) {
                centerFailed = true;
                // Do not log request URLs or response bodies that might contain a key.
                System.err.println("MapTools could not resolve the configured map reference. "
                        + "Check MAP_API_KEY and connectivity; the key value was not logged.");
                renderMap();
            }
        });
        Thread worker = new Thread(request, "existing-map-geocoding");
        worker.setDaemon(true);
        worker.start();
    }

    private void refreshFeed() {
        if (disposed || pendingRequest != null) {
            return;
        }
        lastAttempt = Instant.now();
        if (snapshot == null) {
            stormSummaryLabel.setText("Checking current Atlantic storm activity...");
            dataSourceLabel.setText("Connecting to the National Hurricane Center");
        } else {
            dataSourceLabel.setText("Refreshing NHC data...");
        }

        Task<Snapshot> request = new Task<>() {
            @Override
            protected Snapshot call() throws IOException, InterruptedException {
                return feed.fetch();
            }
        };
        pendingRequest = request;
        request.setOnSucceeded(event -> {
            pendingRequest = null;
            if (disposed) {
                return;
            }
            snapshot = request.getValue();
            feedState = "ok";
            int count = snapshot.getStorms().size();
            stormSummaryLabel.setText(count == 0
                    ? "No active Atlantic storms reported"
                    : count + " active Atlantic system" + (count == 1 ? "" : "s"));
            dataSourceLabel.setText("NHC checked " + TIME.format(snapshot.getCheckedAt()));
            dataVersion++;
            renderMap();
        });
        request.setOnFailed(event -> {
            pendingRequest = null;
            if (disposed) {
                return;
            }
            request.getException().printStackTrace();
            feedState = snapshot == null ? "unavailable" : "stale";
            stormSummaryLabel.setText(snapshot == null
                    ? "Live storm activity unavailable"
                    : "Refresh failed - showing earlier NHC data");
            dataSourceLabel.setText(snapshot == null
                    ? "Select Storm Activity to retry"
                    : "Last successful check " + TIME.format(snapshot.getCheckedAt()));
            dataVersion++;
            renderMap();
        });
        Thread worker = new Thread(request, "nhc-current-storms");
        worker.setDaemon(true);
        worker.start();
    }

    /** Polls actual JavaScript readiness instead of guessing a page-load delay. */
    private void renderMap() {
        if (!documentReady || disposed) {
            return;
        }
        try {
            Object state = hurricaneMap.getEngine().executeScript(
                    "window.reliefMapApi ? "
                    + "(window.reliefMapApi.ready ? 'ready' : "
                    + "(window.reliefMapApi.failed ? 'failed' : 'loading')) : 'loading'");
            if (!"ready".equals(state)) {
                mapChecks++;
                if ("failed".equals(state) || mapChecks >= 20) {
                    mapStatusLink.setText("Map still unavailable - select here to retry");
                }
                return;
            }
            hurricaneMap.getEngine().executeScript("window.reliefMapApi.setMode('hurricane');");
            mapStatusLink.setText(centerFailed ? "Map center unavailable - select here to retry"
                    : configuredCenter == null ? "Finding configured map center..."
                    : "Interactive map - select here to reload");
            if (configuredCenter != null && !centerDelivered) {
                String referenceJson = JSON.writeValueAsString(java.util.List.of(configuredCenter));
                hurricaneMap.getEngine().executeScript("window.showLocations(" + referenceJson
                        + ",{preserveStormView:true,openPopup:false});");
                centerDelivered = true;
                mapResize.playFromStart();
            }
            if (deliveredVersion == dataVersion) {
                return;
            }
            Map<String, Object> payload = snapshot == null
                    ? new LinkedHashMap<>() : snapshot.asMap();
            payload.put("state", feedState);
            payload.put("message", stormSummaryLabel.getText());
            String json = JSON.writeValueAsString(payload)
                    .replace(Character.toString((char) 0x2028), "\\u2028")
                    .replace(Character.toString((char) 0x2029), "\\u2029");
            hurricaneMap.getEngine().executeScript("window.reliefMapApi.updateStorms(" + json + ");");
            deliveredVersion = dataVersion;
            mapResize.playFromStart();
        } catch (IOException | RuntimeException exception) {
            exception.printStackTrace();
            documentReady = false;
            mapStatusLink.setText("Unable to update map - select here to retry");
        }
    }

    @FXML
    private void reloadMap() {
        loadMapPage();
        resolveConfiguredCenter();
        refreshFeed();
    }

    private void resizeSharedMap() {
        if (!documentReady || disposed) {
            return;
        }
        try {
            hurricaneMap.getEngine().executeScript(
                    "if(window.reliefMapApi && window.reliefMapApi.ready) window.reliefMapApi.resize();");
        } catch (RuntimeException exception) {
            mapStatusLink.setText("Map layout needs reloading - select here to retry");
        }
    }

    @FXML
    private void showStormDetails() {
        StringBuilder details = new StringBuilder("Source: National Hurricane Center\nAtlantic basin\n");
        if (snapshot == null) {
            details.append("\nNo successful live response has been received.\n")
                    .append("Storm activity is unknown until a request succeeds.");
        } else {
            details.append("Checked: ").append(TIME.format(snapshot.getCheckedAt())).append("\n");
            if (!"ok".equals(feedState)) {
                details.append("\nThe last refresh failed. These are earlier observations.\n");
            }
            if (snapshot.getStorms().isEmpty()) {
                details.append("\nThe NHC feed reported no active Atlantic systems at that check.");
            }
            for (Storm storm : snapshot.getStorms()) {
                details.append("\n\n").append(storm.getName()).append(" (").append(storm.getId())
                        .append(")\nClassification: ").append(storm.getClassification())
                        .append("\nWind (knots): ").append(storm.getWindKnots())
                        .append("\nNHC observation time: ").append(storm.getSourceTime())
                        .append("\nPosition: ").append(storm.getLatitude())
                        .append(", ").append(storm.getLongitude());
            }
        }

        Alert alert = createInformation("Atlantic storm activity", details.toString());
        ButtonType refresh = new ButtonType("Refresh");
        alert.getButtonTypes().add(refresh);
        if (alert.showAndWait().orElse(ButtonType.OK) == refresh) {
            refreshFeed();
        }
    }

    @FXML
    private void openEmergencyAlerts() {
        try {
            App.openOfficialHurricaneAlerts();
        } catch (RuntimeException exception) {
            exception.printStackTrace();
            createInformation("Official hurricane information",
                    "Open https://www.nhc.noaa.gov/ in your browser.").showAndWait();
        }
    }

    @FXML
    private void goBack() throws IOException {
        App.goBack();
    }

    @FXML
    private void backToDashboard() throws IOException {
        User user = App.getReliefSystem().getCurrentUser();
        App.setRoot(user != null && user.getUserType() == UserType.VOLUNTEER
                ? "myassignments" : "home");
    }

    private Alert createInformation(String heading, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.initOwner(hurricaneMap.getScene().getWindow());
        alert.setTitle("Nearby Hurricane Updates");
        alert.setHeaderText(heading);
        TextArea details = new TextArea(message);
        details.setEditable(false);
        details.setWrapText(true);
        details.setPrefColumnCount(38);
        details.setPrefRowCount(13);
        details.setMinHeight(180);
        details.setPrefHeight(290);
        details.setMaxWidth(Double.MAX_VALUE);
        alert.getDialogPane().setContent(details);
        alert.getDialogPane().setPrefWidth(430);
        alert.setResizable(true);
        return alert;
    }

    private void dispose() {
        disposed = true;
        if (clock != null) {
            clock.stop();
        }
        if (pendingRequest != null) {
            pendingRequest.cancel(true);
        }
        if (pendingCenterRequest != null) {
            pendingCenterRequest.cancel(true);
        }
        if (mapResize != null) {
            mapResize.stop();
        }
        hurricaneMap.getEngine().getLoadWorker().cancel();
    }
}
