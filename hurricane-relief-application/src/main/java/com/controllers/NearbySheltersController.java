package com.controllers;

import java.io.IOException;
import java.util.List;

import com.hurricanerelief.App;
import com.model.ReliefResource;
import com.model.Shelter;
import com.model.ShelterViewData;
import com.model.User;

import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.scene.layout.Region;

/** Scene 23: cards come from the existing shelter and resource lists. */
public class NearbySheltersController extends ShelterNavigationController {
    @FXML private VBox shelterCards;
    @FXML private Label shelterCount;
    @FXML private Label countDescription;
    @FXML private Label scopeLabel;
    @FXML private Button viewMapButton;
    private List<Shelter> listed;

    @FXML
    private void initialize() {
        listed = ShelterScreenState.refresh();
        User user = App.getReliefSystem().getCurrentUser();
        boolean nearby = user != null && ShelterViewData.hasCoordinates(user.getLocation());
        shelterCount.setText(Integer.toString(listed.size()));
        countDescription.setText(nearby ? "Nearby Shelters" : "Listed Shelters");
        scopeLabel.setText(nearby ? "Within 25 miles of your saved location"
                : "All saved shelters");
        List<ReliefResource> resources = App.getReliefSystem().getAllResources();
        boolean hasMapLocation = false;
        for (Shelter shelter : listed) {
            VBox card = new VBox(7);
            card.getStyleClass().add("shelter-card");
            card.setMinHeight(Region.USE_PREF_SIZE);
            Label name = new Label(shelter.getName());
            name.setWrapText(true);
            name.setMinHeight(Region.USE_PREF_SIZE);
            name.getStyleClass().add("shelter-name");
            Label status = new Label("Open Status: " + ShelterViewData.statusText(shelter));
            Label beds = new Label("Beds Available: " + ShelterViewData.availableBeds(shelter));
            Label supplies = new Label("Supplies: " + ShelterViewData.suppliesStatus(shelter, resources));
            for (Label detail : List.of(status, beds, supplies)) {
                detail.getStyleClass().add("shelter-detail");
                detail.setStyle("-fx-text-fill: #333333; -fx-font-size: 12px;");
                detail.setWrapText(true);
                detail.setMinHeight(Region.USE_PREF_SIZE);
            }
            Hyperlink show = new Hyperlink("View shelter on map >");
            show.getStyleClass().add("shelter-link");
            show.setMinHeight(Region.USE_PREF_SIZE);
            boolean mappable = ShelterViewData.hasCoordinates(shelter.getLocation());
            hasMapLocation |= mappable;
            show.setDisable(!mappable);
            show.setAccessibleText("View " + shelter.getName() + " on map");
            show.setOnAction(event -> openMap(shelter));
            card.getChildren().addAll(name, status, beds, supplies, show);
            if (!mappable) {
                card.getChildren().add(new Label("Location not recorded"));
            }
            shelterCards.getChildren().add(card);
        }
        if (listed.isEmpty()) {
            Label empty = new Label(nearby ? "No saved shelters within 25 miles of your saved location."
                    : "No shelters have been saved yet.");
            empty.setWrapText(true);
            shelterCards.getChildren().add(empty);
        }
        viewMapButton.setDisable(!hasMapLocation);
    }

    private void openMap(Shelter selected) {
        try {
            ShelterScreenState.openMap(listed, selected);
        } catch (IOException | RuntimeException exception) {
            new Alert(Alert.AlertType.ERROR, "The shelter map could not open. Please try again.").showAndWait();
        }
    }

    @FXML
    private void viewAllOnMap() {
        openMap(null);
    }

    @FXML
    private void goBack() throws IOException {
        App.goBack();
    }
}
