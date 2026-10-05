package com.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.UUID;

/**
 * Stores and manages shelters in the app
 * 
 * @author Muhammad Yaqub
 */
public class ShelterList {
    private static ShelterList shelterList;
    private ArrayList<Shelter> shelters;

    /**
     * Creates an empty shelter list
     */
    private ShelterList() {
        shelters = new ArrayList<Shelter>();
    }

    /**
     * Returns the single ShelterList instance
     * 
     * @return the ShelterList instance
     */
    public static ShelterList getInstance() {
        if (shelterList == null) {
            shelterList = new ShelterList();
        }

        return shelterList;
    }

    /**
     * Returns all shelters
     * 
     * @return the shelters
     */
    public ArrayList<Shelter> getShelters() {
        return shelters;
    }

    /**
     * Finds a shelter by ID
     * 
     * @param shelterId the shelter ID
     * @return the matching shelter
     */
    public Shelter getShelter(UUID shelterId) {
        return null;
    }

    /**
     * Finds shelters near a location
     * 
     * @param location the location to search near
     * @return nearby shelters
     */
    public ArrayList<Shelter> getNearbyShelters(Location location) {
        return new ArrayList<Shelter>();
    }

    /**
     * Adds a shelter to the list
     * 
     * @param name the shelter name
     * @param status the shelter status
     * @param petFriendly whether pets are accepted
     * @param location the shelter location
     * @param accessibilitySupport whether accessibility support is available
     * @param availableServices the services provided
     * @param capacity the shelter capacity
     * @param occupancyCount the current occupancy
     * @param lastUpdated when the shelter was last updated
     * @return false untill this method is implemented
     */
    public boolean addShelter(String name, ShelterStatus status,
            boolean petFriendly, Location location,
            boolean accessibilitySupport,
            ArrayList<ShelterService> availableServices, int capacity,
            int occupancyCount, LocalDateTime lastUpdated) {
                return false;
            }

            /**
             * Saves shelters to storage
             * 
             * @return false until this method is implemented
             */
            public boolean save() {
                return false;
            }
}
