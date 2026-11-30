package com.hurricanerelief;

import java.io.IOException;
import java.util.ArrayDeque;
import java.util.Deque;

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

/**
 * JavaFX App
 */
public class App extends Application {

    private static final double DESIGN_WIDTH = 393;
    private static final double DESIGN_HEIGHT = 852;

    private static Scene scene;
    private static Pane contentPane;
    private static String currentScreen;
    private static final Deque<String> screenHistory = new ArrayDeque<>();

    private static final ReliefSystem reliefSystem = new ReliefSystem();

    @Override
    public void start(Stage stage) throws IOException {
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
}