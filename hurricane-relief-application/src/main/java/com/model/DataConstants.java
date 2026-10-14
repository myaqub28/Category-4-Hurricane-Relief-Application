package com.model;

/**
 * Contains the file names used to store
 * the application
 * @author paterson
 */
public class DataConstants {

    /**File name for user data*/
    public static final String USER_FILE_NAME = "hurricane-relief-application/src/main/java/com/model/json/users.json";
    /** users JSON field names*/
    public static final String USER_ID = "userId";
    public static final String USER_FIRST_NAME = "firstName";
    public static final String USER_LAST_NAME = "lastName";
    public static final String USER_USER_NAME = "userName";
    public static final String USER_USER_TYPE = "userType";
    public static final String USER_LOCATION_PERMISSION_GRANTED = "locationPermissionGranted";
    public static final String USER_VICTIM_PROFILE = "victimProfile";
    public static final String USER_VICTIMS = "victims";
    public static final String USER_VOLUNTEER_PROFILE = "volunteerProfile";
    public static final String USER_RELIEF_COORDINATOR_PROFILE = "reliefCoordinatorProfile";
    /** VictimProfile JSON field names */
    public static final String VICTIM_PROFILE_HAS_PET_OR_SERVICE_ANIMAL = "hasPetOrServiceAnimal";
    /** Victims JSON field names */
    public static final String VICTIMS_FIRST_NAME = "firstName";
    public static final String VICTIMS_LAST_NAME = "lastName";
    public static final String VICTIMS_AGE = "age";
    public static final String VICTIMS_HAS_PET_OR_SERVICE_ANIMAL = "hasPetOrServiceAnimal";
    /** VounteerProfile JSON field names */
    public static final String VOLUNTEER_PROFILE_SKILLS = "skills";
    public static final String VOLUNTEER_PROFILE_AVAILABILITY = "availability";

    /** File name for shelter data*/
    public static final String SHELTER_FILE_NAME = "hurricane-relief-application/src/main/java/com/model/json/shelters.json";
    /**Test File */
    public static final String SHELTER_TEMP_FILE_NAME = "hurricane-relief-application/src/main/java/com/model/json/shelters_temp.json";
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
    public static final String RELIEF_REQUEST_FILE_NAME = "hurricane-relief-application/src/main/java/com/model/json/relief-requests.json";
    /** request json fields name */
    public static final String RELIEF_REQUEST_ID = "requestId";
    public static final String RELIEF_REQUEST_TYPE = "requestType";
    public static final String RELIEF_REQUEST_URGENCY = "urgency";
    public static final String RELIEF_REQUEST_ANIMAL_ASSISTANCE_NEEDED = "animalAssistanceNeeded";
    public static final String RELIEF_REQUEST_STATUS = "status";
    public static final String RELIEF_REQUEST_CREATED_AT = "createdAt";
    public static final String RELIEF_REQUEST_ESTIMATED_ARRIVAL = "estimatedArrival";
    public static final String RELIEF_REQUEST_VICTIMS = "victims";
    public static final String RELIEF_REQUEST_LOCATION = "location";
    

    /**File name for assignment data*/
    private String ASSIGNMENT_FILE_NAME;
    /**File name for hurricane event data*/
    private String HURRICANE_EVENT_FILE_NAME;
}