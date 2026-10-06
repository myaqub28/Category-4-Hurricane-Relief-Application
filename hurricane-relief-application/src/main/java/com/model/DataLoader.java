package com.model;

import java.io.FileReader;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.UUID;
import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;

/**
 * Loads application data from the appropriate
 * data files
 * @author paterson
 */
public class DataLoader {

    /**
     * Loads and returns the list of users
     * @return the list of users
     */
    public ArrayList<User> getUsers() {
        return null;
    }

    /**
     * Loads and returns the list of shelters
     * @return the list of sheters
     */
    public ArrayList<Shelter> getShelters() {

        ArrayList<Shelter> shelters = new ArrayList<>();

        try (FileReader reader = new FileReader(DataConstants.SHELTER_FILE_NAME)) {
            JSONParser parser = new JSONParser();
            JSONArray shelterArray = (JSONArray) parser.parse(reader);

            for (Object object : shelterArray) {

                JSONObject shelterJSON = (JSONObject) object;
                Shelter shelter = getShelter(shelterJSON);
                
                shelters.add(shelter);
            }
        }
        catch (Exception e) {
            e.printStackTrace();
        }

        return shelters;
    }

    /**
     * Loads and returns the list of relief resources
     * @return the list of relief resources
     */
    public ArrayList<ReliefResource> getResources() {
        return null;
    }

    /**
     * Loads and returns the list of relief requests
     * @return the list of relief requests
     */
    public ArrayList<ReliefRequest> getReliefRequests() {
        return null;
    }

    /**
     * Loads and returns the list of relief assignments
     * @return the list of relief assignments
     */
    public ArrayList<ReliefAssignment> getAssignments() {
        return null;
    }

    /**
     * Loads and returns the list of hurricanes events
     * @return the list of hurricane events
     */
    public ArrayList<HurricaneEvent> getHurricaneEvents() {
        return null;
    }

    // HELPER METHODS

    private Location getLocation(JSONObject locationJSON) {

        double latitude = ((Number) locationJSON.get("latitude")).doubleValue();
        double longitude = ((Number) locationJSON.get("longitude")).doubleValue();
        String address = (String) locationJSON.get("address");
        String region = (String) locationJSON.get("region");
        String evacuationZone = (String) locationJSON.get("evacuationZone");

        return new Location(latitude, longitude, address, region, evacuationZone);
    }

    private ArrayList<ShelterService> getShelterServices(JSONArray servicesJSON) {

        ArrayList<ShelterService> availableShelterServices = new ArrayList<>();

        for (Object service : servicesJSON) {
            availableShelterServices.add(ShelterService.valueOf((String) service));
        }

        return availableShelterServices;
    }

    private Shelter getShelter(JSONObject shelterJSON) {

        UUID shelterId = UUID.fromString((String) shelterJSON.get("shelterId"));
        String name = (String) shelterJSON.get("name");
        ShelterStatus status = ShelterStatus.valueOf((String) shelterJSON.get("status"));
        boolean petFriendly = (Boolean) shelterJSON.get("petFriendly");
        boolean accessibilitySupport = (Boolean) shelterJSON.get("accessibilitySupport");

                
        //Call helper method getLocation
        Location location = getLocation((JSONObject) shelterJSON.get("location"));

        //Call helper method getShelterServices
        ArrayList<ShelterService> availableServices = 
        getShelterServices((JSONArray) shelterJSON.get("availableServices"));

        int capacity = ((Number) shelterJSON.get("capacity")).intValue();
        int occupancyCount = ((Number) shelterJSON.get("occupancyCount")).intValue();

        LocalDateTime lastUpdated = LocalDateTime.parse((String) shelterJSON.get("lastUpdated"));

        Shelter shelter = new Shelter(
            shelterId,
            name,
            status,
            petFriendly,
            location,
            accessibilitySupport,
            availableServices,
            capacity,
            occupancyCount,
            lastUpdated
        );

        return shelter;
    }
}
