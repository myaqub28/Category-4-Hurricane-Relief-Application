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
     * Loads and returns the list of users.
     * Work in progress: Currently loads basic user information only.
     * Waiting for updated UML and JSON to be completed
     * @return the list of users
     */
    public ArrayList<User> getUsers() {
        
        ArrayList<User> users = new ArrayList<>();

        try (FileReader reader = new FileReader(DataConstants.USER_FILE_NAME)) {
            JSONParser parser = new JSONParser();
            JSONArray useArray = (JSONArray) parser.parse(reader);

            for (Object object : useArray) {

                JSONObject userJSON = (JSONObject) object;

                UUID userId = UUID.fromString((String) userJSON.get(DataConstants.USER_ID));
                String firstname = (String) userJSON.get(DataConstants.USER_FIRST_NAME);
                String lastName = (String) userJSON.get(DataConstants.USER_LAST_NAME);

                //For temporary test----------------------------------------------
                System.out.println("User Name: " + firstname + " " + lastName);
                //----------------------------------------------------------------

                String userName = (String) userJSON.get(DataConstants.USER_USER_NAME);
                UserType userType = UserType.valueOf((String) userJSON.get(DataConstants.USER_USER_TYPE));
                boolean locationPermissionGranted = (boolean) userJSON.get(DataConstants.USER_LOCATION_PERMISSION_GRANTED);

                User user = new User(userId, firstname, lastName, userName, userType);
                user.setLocationPermissionGranted(locationPermissionGranted);

                users.add(user);
            }
        }
        catch (Exception e) {
            e.printStackTrace();
        }

        return users;
    }

    /**
     * Loads and returns the list of shelters
     * @return the list of shelters
     */
    public ArrayList<Shelter> getShelters() {

        ArrayList<Shelter> shelters = new ArrayList<>();

        try (FileReader reader = new FileReader(DataConstants.SHELTER_TEMP_FILE_NAME)) {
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

        double latitude = ((Number) locationJSON.get(DataConstants.LOCATION_LATITUDE)).doubleValue();
        double longitude = ((Number) locationJSON.get(DataConstants.LOCATION_LONGITUDE)).doubleValue();
        String address = (String) locationJSON.get(DataConstants.LOCATION_ADDRESS);
        String region = (String) locationJSON.get(DataConstants.LOCATION_REGION);
        String evacuationZone = (String) locationJSON.get(DataConstants.LOCATION_EVACUATION_ZONE);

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

        UUID shelterId = UUID.fromString((String) shelterJSON.get(DataConstants.SHELTER_ID));
        String name = (String) shelterJSON.get(DataConstants.SHELTER_NAME);

        //For temporary test----------------------------------------------
        System.out.println("Shelter Name: " + name);
        //----------------------------------------------------------------
        

        ShelterStatus status = ShelterStatus.valueOf((String) shelterJSON.get(DataConstants.SHELTER_STATUS));
        boolean petFriendly = (Boolean) shelterJSON.get(DataConstants.SHELTER_PET_FRIENDLY);
        boolean accessibilitySupport = (Boolean) shelterJSON.get(DataConstants.SHELTER_ACCESSIBILITY_SUPPORT);

                
        //Call helper method getLocation
        Location location = getLocation((JSONObject) shelterJSON.get(DataConstants.SHELTER_LOCATION));

        //Call helper method getShelterServices
        ArrayList<ShelterService> availableServices = 
        getShelterServices((JSONArray) shelterJSON.get(DataConstants.SHELTER_AVAILABLE_SERVICES));

        int capacity = ((Number) shelterJSON.get(DataConstants.SHELTER_CAPACITY)).intValue();
        int occupancyCount = ((Number) shelterJSON.get(DataConstants.SHELTER_OCCUPANCY_COUNT)).intValue();

        LocalDateTime lastUpdated = LocalDateTime.parse((String) shelterJSON.get(DataConstants.SHELTER_LAST_UPDATED));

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
