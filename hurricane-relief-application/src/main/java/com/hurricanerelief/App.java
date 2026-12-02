package com.hurricanerelief;

import java.io.IOException;
import java.util.ArrayDeque;
import java.util.Deque;

import com.model.ReliefAssignment;
import com.model.ReliefSystem;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Rectangle2D;
import javafx.scene.Group;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.layout.Pane;
import javafx.scene.transform.Scale;
import javafx.stage.Screen;
import javafx.stage.Stage;
import com.model.ReliefRequest;

/**
 * JavaFX App
 */
public class App extends Application {

    private static App runningApplication;

    private static final double DESIGN_WIDTH = 393;
    private static final double DESIGN_HEIGHT = 852;

    private static Scene scene;
    private static Pane contentPane;
    private static String currentScreen;
    private static final Deque<String> screenHistory = new ArrayDeque<>();

    private static final ReliefSystem reliefSystem = new ReliefSystem();
    private static ReliefAssignment selectedAssignment;
    private static ReliefAssignment issueReportAssignment;
    private static ReliefRequest selectedReliefRequest;

    @Override
    public void start(Stage stage) throws IOException {
        runningApplication = this;
        Rectangle2D bounds = Screen.getPrimary().getVisualBounds();

        double scale = Math.min(1.0, Math.min(
                (bounds.getWidth() - 40) / DESIGN_WIDTH,
                (bounds.getHeight() - 80) / DESIGN_HEIGHT));

        contentPane = new Pane();
        contentPane.setPrefSize(DESIGN_WIDTH, DESIGN_HEIGHT);
        contentPane.setMinSize(DESIGN_WIDTH, DESIGN_HEIGHT);
        contentPane.setMaxSize(DESIGN_WIDTH, DESIGN_HEIGHT);
        contentPane.resize(DESIGN_WIDTH, DESIGN_HEIGHT);

        setRoot("home");

        Group scaledContent = new Group(contentPane);
        scaledContent.getTransforms().add(
                new Scale(scale, scale, 0, 0));

        scene = new Scene(new Group(scaledContent),
                DESIGN_WIDTH * scale,
                DESIGN_HEIGHT * scale);

        stage.setScene(scene);
        stage.setResizable(false);
        stage.show();
        stage.centerOnScreen();
    }

    /**
     * Returns the shared relief system facade.
     *
     * @return the shared ReliefSystem instance
     */
    public static ReliefSystem getReliefSystem() {
        return reliefSystem;
    }

    /**
     * Opens a screen and remembers the previous screen
     */
    public static void setRoot(String fxml) throws IOException {
        if (fxml.equals(currentScreen)) {
            return;
        }

        String previousScreen = currentScreen;
        showScreen(fxml);

        if (previousScreen != null) {
            screenHistory.push(previousScreen);
        }
    }

    /**
     * Returns to the previous screen, or Home when history is empty
     */
    public static void goBack() throws IOException {
        if (screenHistory.isEmpty()) {
            if (!"home".equals(currentScreen)) {
                showScreen("home");
            }
            return;
        }

        String previousScreen = screenHistory.peek();
        showScreen(previousScreen);
        screenHistory.pop();
    }

    /**
     * Opens a screen with a fresh navigation history
     * Use after successful login so Back skips the login screens
     */
    public static void resetNavigation(String fxml) throws IOException {
        showScreen(fxml);
        screenHistory.clear();
    }

    /**
     * Opens details for an assignment belonging to the current volunteer
     */
    public static void showAssignmentDetails(ReliefAssignment assignment)
            throws IOException {
        if (assignment == null || !reliefSystem.getMyAssignments().contains(assignment)) {
            throw new IllegalArgumentException("Select one of your own assignments.");
        }

        ReliefAssignment previousSelection = selectedAssignment;
        selectedAssignment = assignment;

        try {
            setRoot("assignmentdetails");
        } catch (IOException | RuntimeException e) {
            selectedAssignment = previousSelection;
            throw e;
        }
    }

    /**
     * Returns the assignment selected for the details screen
     */
    public static ReliefAssignment getSelectedAssignment() {
        return selectedAssignment;
    }

    /**
     * Opens the details of an available relief request.
     *
     * @param request the selected relief request
     * @throws IOException if the screen cannot be loaded
     */
    public static void showReliefRequestDetails(ReliefRequest request)
            throws IOException {

        if (request == null) {
            throw new IllegalArgumentException("Select a relief request.");
        }

        ReliefRequest availableRequest =
                reliefSystem.getOpenReliefRequest(request.getRequestId());

        if (availableRequest == null) {
            throw new IllegalArgumentException(
                    "This relief request is no longer available.");
        }

        ReliefRequest previousSelection = selectedReliefRequest;
        selectedReliefRequest = availableRequest;

        try {
            setRoot("requestdetails");
        } catch (IOException | RuntimeException exception) {
            selectedReliefRequest = previousSelection;
            throw exception;
        }
    }

    /**
     * Returns the relief request selected for the details screen.
     *
     * @return the selected relief request
     */
    public static ReliefRequest getSelectedReliefRequest() {
        return selectedReliefRequest;
    }



    /**
     * Opens the issue form for one of the current volunteers assignments
     */
    public static void showIssueReport(ReliefAssignment assignment)
            throws IOException {
        if (assignment == null
                || !reliefSystem.getMyAssignments().contains(assignment)) {
            throw new IllegalArgumentException(
                    "Select one of your own assignments.");
        }

        ReliefAssignment previousSelection = issueReportAssignment;
        issueReportAssignment = assignment;

        try {
            setRoot("reportissue");
        } catch (IOException | RuntimeException exception) {
            issueReportAssignment = previousSelection;
            throw exception;
        }
    }

    /**
     * Returns the assignment selected for the issue form
     */
    public static ReliefAssignment getIssueReportAssignment() {
        return issueReportAssignment;
    }

    /**
     * Loads and displays a screen without adding navigation history
     */
    private static void showScreen(String fxml) throws IOException {
        Parent root = loadFXML(fxml);
        root.setManaged(false);
        root.resize(DESIGN_WIDTH, DESIGN_HEIGHT);

        contentPane.getChildren().setAll(root);
        currentScreen = fxml;
    }

    private static Parent loadFXML(String fxml) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(App.class.getResource(fxml + ".fxml"));
        return fxmlLoader.load();
    }

    public static void main(String[] args) {
        launch();
    }

    /**
     * Opens the official National Hurricane Center site in your browser
     */
    public static void openOfficialHurricaneAlerts() {
        if (runningApplication == null) {
            throw new IllegalStateException("The application has not started.");
        }
        runningApplication.getHostServices().showDocument("https://www.nhc.noaa.gov/");
    }
}