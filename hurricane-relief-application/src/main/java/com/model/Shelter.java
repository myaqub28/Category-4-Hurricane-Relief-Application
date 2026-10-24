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
    private ArrayList<VictimProfile> occupants;
    private ArrayList<String> accompanyingPets;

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
        this.occupants = new ArrayList<VictimProfile>();
        this.accompanyingPets = new ArrayList<String>();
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
     * Checks people and an optional accompanying pet into this shelter
     * 
     * @param people the people checking into the shelter
     * @param petName the pets name, or null when there is no pet
     * @return true if the group was checked in successfully or otherwise false
     */
    public boolean checkIn(ArrayList<VictimProfile> people, String petName) {
        if (people == null || people.isEmpty()) {
            return false;
        }
        if (occupancyCount + people.size() > capacity) {
            return false;
        }
        if (petName != null && (petName.trim().isEmpty() || !petFriendly)) {
            return false;
        }
        for (VictimProfile person : people) {
            if (person == null) {
                return false;
            }
        }
        occupants.addAll(people);
        if (petName != null) {
            accompanyingPets.add(petName.trim());
        }
        updateOccupancy(occupancyCount + people.size());
        return true;
    }

    /**
     * Restores saved occupants and accompanying pets after loading JSON data
     * 
     * @param savedOccupants the occupants loaded from storage
     * @param savedPets the accompanying pets loaded from storage
     */
    void loadCheckInData(ArrayList<VictimProfile> savedOccupants,
        ArrayList<String> savedPets) {
           occupants = new ArrayList<VictimProfile>(savedOccupants);
           accompanyingPets = new ArrayList<String>(savedPets);
        } 

    /**
     * Returns the number of available spaces in the shelter
     * 
     * @return the available spaces
     */
    public int getAvailableSpaces() {
        return capacity - occupancyCount;
    }

    /**
     * Returns the people currently checked into the shelter
     * 
     * @return a copy of the occupant list
     */
    public ArrayList<VictimProfile> getOccupants() {
        return new ArrayList<VictimProfile>(occupants);
    }

    /**
     * Returns the pets currently checked into the shelter
     * 
     * @return a copy of the pets names list
     */
    public ArrayList<String> getAccompanyingPets() {
        return new ArrayList<String>(accompanyingPets); 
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
