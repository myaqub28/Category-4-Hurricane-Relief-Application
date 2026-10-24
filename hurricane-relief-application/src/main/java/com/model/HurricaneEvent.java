package com.model;

import java.util.UUID;

/**
 * Stores information about a hurricane event and its current conditions.
 *
 * @author Myra Walker
 */
public class HurricaneEvent {

    private UUID stormId;
    private String name;
    private int category;
    private StormType stormType;
    private Location location;

    /**
     * Creates a hurricane event with its identifying and storm information.
     *
     * @param stormId the unique identifier for the storm
     * @param name the name of the storm
     * @param category the category of the storm
     * @param stormType the type of storm
     * @param location the current location of the storm
     */
    public HurricaneEvent(UUID stormId, String name, int category,
            StormType stormType, Location location) {
        this.stormId = stormId;
        this.name = name;
        this.category = category;
        this.stormType = stormType;
        this.location = location;
    }

    /**
     * Returns the storm ID
     *
     * @return the storm ID
     */
    public UUID getStormId() {
        return stormId;
    }

    /**
     * Returns the storm name
     *
     * @return the storm name
     */
    public String getName() {
        return name;
    }

    /**
     * Returns the storm category
     *
     * @return the storm category
     */
    public int getCategory() {
        return category;
    }

    /**
     * Returns the storm type
     *
     * @return the storm type
     */
    public StormType getStormType() {
        return stormType;
    }

    /**
     * Returns the storm location
     *
     * @return the storm location
     */
    public Location getLocation() {
        return location;
    }

    /**
     * Gets information about the hurricane event.
     *
     * @return the storm information
     */
    public String getStormInformation() {
        return "Storm ID: "+ stormId +"\n"+ "Name:"+ name +"\n"+ "Category:"+
        category +"\n"+ "Storm Type:"+ stormType +"\n"+ "Location:"+ location;
    }

    /**
     * Updates the category and location of the storm.
     *
     * @param category the updated storm category
     * @param location the updated storm location
     */
    public void updateStormInformation(int category, Location location) {
        this.category = category;
        this.location = location;
    }
}