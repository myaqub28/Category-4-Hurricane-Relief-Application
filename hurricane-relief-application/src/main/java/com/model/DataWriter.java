package com.model;

import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;

import org.json.simple.JSONArray;
import org.json.simple.JSONObject;


/**
 * Saves application data to the appropriate data files.
 *
 * @author Muhammad Yaqub
 * @author paterson tia
 */
public class DataWriter {

    /**
     * Saves the list of users
     *
     * @param users the users to save
     * @return false until this method is implemented
     */
    public static boolean saveUsers(ArrayList<User> users) {
        return false;
    }

    /**
     * Saves the list of shelters
     *
     * @param shelters the shelters to save
     * @return true if shelters are saved successfully,
     * false otherwise
     */
    public static boolean saveShelters(ArrayList<Shelter> shelters) {
        if (shelters == null) {
            return false;
        }

        JSONArray shelterArray = new JSONArray();

        for (Shelter shelter : shelters) {
            if (shelter == null) {
                return false;
            }

            shelterArray.add(getShelterJSON(shelter));
        }

        try (FileWriter fileWriter =
                new FileWriter(DataConstants.SHELTER_FILE_NAME)) {
            fileWriter.write(shelterArray.toJSONString());
            return true;
        } catch (IOException exception) {
            return false;
        }
    }

    /**
     * Saves the list of relief resources
     *
     * @param resources the resources to save
     * @return false until this method is implemented
     */
    public static boolean saveResources(ArrayList<ReliefResource> resources) {
        return false;
    }

    /**
     * Saves the list of hurricane events
     *
     * @param events the events to save
     * @return false until this method is implemented
     */
    public static boolean saveHurricaneEvents(
            ArrayList<HurricaneEvent> events) {
        return false;
    }

    /**
     * Saves the list of relief assignments
     *
     * @param assignments the assignments to save
     * @return false until this method is implemented
     */
    public static boolean saveAssignments(
            ArrayList<ReliefAssignment> assignments) {
        return false;
    }

    /**
     * Saves the list of relief requests
     *
     * @param requests the requests to save
     * @return false until this method is implemented
     */
    public static boolean saveReliefRequests(
            ArrayList<ReliefRequest> requests) {
        return false;
    }

    /**
     * Converts a shelter to a JSON object
     *
     * @param shelter the shelter to convert
     * @return the shelter JSON object
     */
    private static JSONObject getShelterJSON(Shelter shelter) {
        JSONObject shelterJSON = new JSONObject();

        shelterJSON.put(DataConstants.SHELTER_ID,
                shelter.getShelterId().toString());
        shelterJSON.put(DataConstants.SHELTER_NAME, shelter.getName());
        shelterJSON.put(DataConstants.SHELTER_STATUS,
                shelter.getStatus().name());
        shelterJSON.put(DataConstants.SHELTER_PET_FRIENDLY,
                shelter.isPetFriendly());
        shelterJSON.put(DataConstants.SHELTER_LOCATION,
                getLocationJSON(shelter.getLocation()));
        shelterJSON.put(DataConstants.SHELTER_ACCESSIBILITY_SUPPORT,
                shelter.hasAccessibilitySupport());

        JSONArray servicesJSON = new JSONArray();
        for (ShelterService service : shelter.getAvailableServices()) {
            servicesJSON.add(service.name());
        }

        shelterJSON.put(DataConstants.SHELTER_AVAILABLE_SERVICES,
                servicesJSON);
        shelterJSON.put(DataConstants.SHELTER_CAPACITY,
                shelter.getCapacity());
        shelterJSON.put(DataConstants.SHELTER_OCCUPANCY_COUNT,
                shelter.getOccupancyCount());
        shelterJSON.put(DataConstants.SHELTER_LAST_UPDATED,
                shelter.getLastUpdated().toString());

        return shelterJSON;
    }

    /**
     * Converts a location to a JSON object
     *
     * @param location the location to convert
     * @return the location JSON object
     */
    private static JSONObject getLocationJSON(Location location) {
        JSONObject locationJSON = new JSONObject();

        locationJSON.put(DataConstants.LOCATION_LATITUDE,
                location.getLatitude());
        locationJSON.put(DataConstants.LOCATION_LONGITUDE,
                 location.getLongitude());
        locationJSON.put(DataConstants.LOCATION_ADDRESS,
                 location.getAddress());
        locationJSON.put(DataConstants.LOCATION_REGION,
                 location.getRegion());
        locationJSON.put(DataConstants.LOCATION_EVACUATION_ZONE,
                 location.getEvacuationZone());

        return locationJSON;
    }
}