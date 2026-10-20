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

    // Nearby search radius in miles
    private static final double NEARBY_DISTANCE_MILES = 25.0;

    /**
     * Loads shelters from storage
     */
    private ShelterList() {
        shelters = new DataLoader().getShelters();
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
        if (shelterId == null) {
            return null;
        }

        for (Shelter shelter : shelters) {
            if (shelter != null && shelterId.equals(shelter.getShelterId())) {
                return shelter;
            }
        }

        return null;
    }

    /**
     * Finds shelters near a location
     * 
     * @param location the location to search near
     * @return nearby shelters
     */
    public ArrayList<Shelter> getNearbyShelters(Location location) {
        ArrayList<Shelter> nearbyShelters = new ArrayList<Shelter>();
        if (location == null) {
            return nearbyShelters;
        }
        for (Shelter shelter : shelters) {
            if (shelter != null && shelter.getLocation() != null && location.calculateDistance(shelter.getLocation()) <= NEARBY_DISTANCE_MILES) {
                nearbyShelters.add(shelter);
            }
        }
        return nearbyShelters;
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
     * @return true if the shelter is added successfully; otherwise false
     */
    public boolean addShelter(String name, ShelterStatus status,
            boolean petFriendly, Location location,
            boolean accessibilitySupport,
            ArrayList<ShelterService> availableServices, int capacity,
            int occupancyCount, LocalDateTime lastUpdated) {
                if (name == null || name.trim().isEmpty()
                        || status == null || location == null
                        || availableServices == null || lastUpdated == null
                        || capacity < 0 || occupancyCount < 0
                        || occupancyCount > capacity) {
                    return false;
                }

                Shelter shelter = new Shelter(UUID.randomUUID(), name, status,
                        petFriendly, location, accessibilitySupport,
                        new ArrayList<ShelterService>(availableServices),
                        capacity, occupancyCount, lastUpdated);
                shelters.add(shelter);
                return true;
            }

            /**
             * Saves shelters to storage
             * 
             * @return true if shelters are saved successfully; otherwise false
             */
            public boolean save() {
                return DataWriter.saveShelters(shelters);
            }

            /**
             * Tests loading shelters and adding a shelter in memory
             * 
             * @param args command line arguments
             */
            public static void main(String[] args) {
                ShelterList shelterList = ShelterList.getInstance();
                System.out.println("Loaded shelters: "
                        + shelterList.getShelters().size());
                ArrayList<ShelterService> services = 
                       new ArrayList<ShelterService>();
                services.add(ShelterService.FOOD_AND_WATER);
                boolean added = shelterList.addShelter("Temporary List Test Shelter", 
                        ShelterStatus.OPEN, false, new Location(10, 20, "456 Test Street",
                                                           "SC", "Test Zone"),
                                                    true, services, 50, 10, LocalDateTime.now());
                System.out.println("Test shelter added: " + added);
                System.out.println("Shelters after add: "
                        + shelterList.getShelters().size());
                if (added) {
                    Shelter created = shelterList.getShelters().get(shelterList.getShelters().size() - 1);
                    ArrayList<Shelter> nearby = shelterList.getNearbyShelters( created.getLocation());
                    System.out.println("Nearby search finds test shelter: " + nearby.contains(created));
                }
                System.out.println("Null location returns empty list: " + shelterList.getNearbyShelters(null).isEmpty());
            }
}
