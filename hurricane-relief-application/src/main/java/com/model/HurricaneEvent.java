package com.model;

import java.util.UUID;

/**
 * Stores information about a hurricane event.
 *
 * @author Myra Walker
 */
public class HurricaneEvent {

    private UUID stormId;
    private String name;
    private int category;
    private StormType stormType;
    private Location location;

    public HurricaneEvent(UUID stormId, String name, int category,
            StormType stormType, Location location) {

    }

    public String getStormInformation() {
        return "";
    }

    public void updateStormInformation(int category, Location location) {

    }
}