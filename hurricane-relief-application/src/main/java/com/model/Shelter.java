package com.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.UUID;

/**
 * Represents an emergency shelter in the Hurricane Relief app
 *
 * @author Muhammad Yaqub
 */
public class Shelter {
    private UUID shelterId;
    private String name;
    private ShelterStatus status;
    private boolean petFriendly;
    private Location location;
    private boolean accessibilitySupport;
    private ArrayList<ShelterService> availableServices;
    private int capacity;
    private int occupancyCount;
    private LocalDateTime lastUpdated;

    /**
     * Creates a shelter with its information
     *
     * @param shelterId the shelter ID
     * @param name the shelter name
     * @param status the shelter status
     * @param petFriendly whether the shelter accepts pets
     * @param location the shelter location
     * @param accessibilitySupport whether accessibility support is available
     * @param availableServices the services offered by the shelter
     * @param capacity the shelter capacity
     * @param occupancyCount the current number of occupants
     * @param lastUpdated when the shelter was last updated
     */
    public Shelter(UUID shelterId, String name, ShelterStatus status,
                     boolean petFriendly, Location location,
                     boolean accessibilitySupport,
                     ArrayList<ShelterService> availableServices, int capacity,
                     int occupancyCount, LocalDateTime lastUpdated) {
        this.shelterId = shelterId;
        this.name = name;
        this.status = status;
        this.petFriendly = petFriendly;
        this.location = location;
        this.accessibilitySupport = accessibilitySupport;
        this.availableServices = availableServices;
        this.capacity = capacity;
        this.occupancyCount = occupancyCount;
        this.lastUpdated = lastUpdated;
    }

    /**
     * Returns formatted shelter information
     *
     * @return the shelter information
     */
    public String getShelterInformation() {
        return name + " - " + status + " (" + occupancyCount + "/" + capacity + ")";
    }

    /**
     * Updates the shelter occupancy count
     *
     * @param count the new occupancy count
     */
    public void updateOccupancy(int count) {
        if (count >= 0 && count <= capacity) {
            occupancyCount = count;
            lastUpdated = LocalDateTime.now();
        }
    }

    /**
     * Returns the shelter ID
     *
     * @return the shelter ID
     */
    public UUID getShelterId() {
        return shelterId;
    }

    /**
     * Returns the shelter name
     *
     * @return the shelter name
     */
    public String getName() {
        return name;
    }

    /**
     * Returns the shelter status
     *
     * @return the shelter status
     */
    public ShelterStatus getStatus() {
        return status;
    }

    /**
     * Returns whether the shelter accepts pets
     *
     * @return true if the shelter accepts pets
     */
    public boolean isPetFriendly() {
        return petFriendly;
    }

    /**
     * Returns the shelter location
     *
     * @return the shelter location
     */
    public Location getLocation() {
        return location;
    }

    /**
     * Returns whether accessibility support is available
     *
     * @return true if accessibility support is available
     */
    public boolean hasAccessibilitySupport() {
        return accessibilitySupport;
    }

    /**
     * Returns the services available at the shelter
     *
     * @return the available services
     */
    public ArrayList<ShelterService> getAvailableServices() {
        return availableServices;
    }

    /**
     * Returns the shelter capacity
     *
     * @return the shelter capacity
     */
    public int getCapacity() {
        return capacity;
    }

    /**
     * Returns the current occupancy count
     *
     * @return the occupancy count
     */
    public int getOccupancyCount() {
        return occupancyCount;
    }

    /**
     * Returns when the shelter was last updated
     *
     * @return the last updated time
     */
    public LocalDateTime getLastUpdated() {
        return lastUpdated;
    }

    /**
     * Returns a short description of the shelter
     *
     * @return the shelter description
     */
    @Override
    public String toString() {
        return getShelterInformation();
    }
}
