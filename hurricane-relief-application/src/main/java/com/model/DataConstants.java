package com.model;

/**
 * Contains the file names used to store
 * the application
 * @author paterson
 */
public class DataConstants {
    /**File name for user data*/
    private String USER_FILE_NAME;

    /** File name for shelter data*/
    public static final String SHELTER_FILE_NAME = "json/shelters.json";
    /** Shelter JSON field names*/
    public static final String SHELTER_ID = "shelterId";
    public static final String SHELTER_NAME = "name";
    public static final String SHELTER_STATUS = "status";
    public static final String SHELTER_PET_FRIENDLY = "petFriendly";
    public static final String SHELTER_LOCATION = "location";
    public static final String SHELTER_ACCESSIBILITY_SUPPORT = "accessibilitySupport";
    public static final String SHELTER_AVAILABLE_SERVICES = "availableServices";
    public static final String SHELTER_CAPACITY = "capacity";
    public static final String SHELTER_OCCUPANCY_COUNT = "occupancyCount";
    public static final String SHELTER_LAST_UPDATED = "lastUpdated";
    /** Location JSON field names */
    public static final String LOCATION_LATITUDE = "latitude";
    public static final String LOCATION_LONGITUDE = "longitude";
    public static final String LOCATION_ADDRESS = "address";
    public static final String LOCATION_REGION = "region";
    public static final String LOCATION_EVACUATION_ZONE = "evacuationZone";

    /**File name for reief resource data*/
    private String RESSOURCE_FILE_NAME;
    /**File name for reief request data*/
    private String RELIEF_REQUEST_FILE_NAME;
    /**File name for assignment data*/
    private String ASSIGNMENT_FILE_NAME;
    /**File name for hurricane event data*/
    private String HURRICANE_EVENT_FILE_NAME;
}