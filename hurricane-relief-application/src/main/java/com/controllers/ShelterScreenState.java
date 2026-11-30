package com.controllers;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import com.hurricanerelief.App;
import com.model.Location;
import com.model.Shelter;
import com.model.ShelterViewData;
import com.model.User;

/** Keeps the same shelter collection when moving between scenes 23 and 24. */
final class ShelterScreenState {
    private static List<Shelter> shelters;
    private static UUID selectedId;

    private ShelterScreenState() { }

    static List<Shelter> refresh() {
        User user = App.getReliefSystem().getCurrentUser();
        Location origin = user == null ? null : user.getLocation();
        shelters = ShelterViewData.listedShelters(App.getReliefSystem().getAllShelters(), origin);
        selectedId = null;
        return new ArrayList<>(shelters);
    }

    static List<Shelter> current() {
        if (shelters == null) {
            refresh();
        }
        return new ArrayList<>(shelters);
    }

    static UUID selectedId() {
        return selectedId;
    }

    static void openMap(List<Shelter> listed, Shelter selected) throws IOException {
        List<Shelter> previous = shelters;
        UUID previousId = selectedId;
        shelters = new ArrayList<>(listed);
        selectedId = selected == null ? null : selected.getShelterId();
        try {
            App.setRoot("map");
        } catch (IOException | RuntimeException exception) {
            shelters = previous;
            selectedId = previousId;
            throw exception;
        }
    }
}
