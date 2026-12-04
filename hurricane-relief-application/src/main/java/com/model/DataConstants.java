package com.model;

/**
 * Contains the file names used to store
 * the application
 * @author paterson
 * @author Myra Walker
 * @author Muhammad Yaqub
 */
public class DataConstants {


  /**
   * Issue report storage and JSON field names
  */
  public static final String ISSUE_REPORT_FILE_NAME = "src/main/java/com/model/json/issue-reports.json";
  public static final String ISSUE_REPORT_ID = "reportId";
  public static final String ISSUE_REPORT_ASSIGNMENT_ID = "assignmentId";
  public static final String ISSUE_REPORT_REPORTER_ID = "reporterUserId";
  public static final String ISSUE_REPORT_TYPE = "issueType";
  public static final String ISSUE_REPORT_DESCRIPTION = "description";
  public static final String ISSUE_REPORT_CREATED_AT = "createdAt";

  /**
   * File name for user data
   */
    public static final String USER_FILE_NAME = "src/main/java/com/model/json/users.json";
    /**
     * users JSON field names
     */
    public static final String USER_ID = "userId";
    public static final String USER_FIRST_NAME = "firstName";
    public static final String USER_LAST_NAME = "lastName";
    public static final String USER_USER_NAME = "userName";
    public static final String USER_USER_TYPE = "userType";
    public static final String USER_EMAIL = "email";
    public static final String USER_PHONE_NUMBER = "phoneNumber";
    public static final String USER_PASSWORD_HASH = "passwordHash";
    public static final String USER_LOCATION_PERMISSION_GRANTED = "locationPermissionGranted";
    public static final String USER_VICTIM_PROFILE = "victimProfile";
    public static final String USER_VICTIMS = "victims";
    public static final String USER_VOLUNTEER_PROFILE = "volunteerProfile";
    //public static final String USER_RELIEF_COORDINATOR_PROFILE = "reliefCoordinatorProfile";

    /**
     * VictimProfile JSON field names
     */
    //public static final String VICTIM_PROFILE_HAS_PET_OR_SERVICE_ANIMAL = "hasPetOrServiceAnimal";
    public static final String VICTIM_PROFILE_AGE = "age";
    public static final String VICTIM_PROFILE_HAS_PET = "hasPet";
    public static final String VICTIM_PROFILE_HAS_SERVICE_ANIMAL = "hasServiceAnimal";

    /**
     * Victims JSON field names
     */
    public static final String VICTIMS_FIRST_NAME = "firstName";
    public static final String VICTIMS_LAST_NAME = "lastName";
    public static final String VICTIMS_AGE = "age";
    //public static final String VICTIMS_HAS_PET_OR_SERVICE_ANIMAL = "hasPetOrServiceAnimal";
    public static final String VICTIMS_HAS_PET = "hasPet";
    public static final String VICTIMS_HAS_SERVICE_ANIMAL = "hasServiceAnimal";

    /**
     * VolunteerProfile JSON field names
     */
    public static final String VOLUNTEER_PROFILE_SKILLS = "skills";
    public static final String VOLUNTEER_PROFILE_AVAILABILITY = "availability";
    public static final String VOLUNTEER_PROFILE_RELIEF_COORDINATOR = "reliefCoordinator";

    /**
     * File name for shelter data
     */
    public static final String SHELTER_FILE_NAME = "src/main/java/com/model/json/shelters.json";
    /**
     * Test Files
     */
    public static final String SHELTER_TEMP_FILE_NAME = "src/main/java/com/model/json/shelters_temp.json";
    public static final String USER_TEMP_FILE_NAME = "src/main/java/com/model/json/users_temp.json";
    /**
     * Shelter JSON field names
     */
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
    public static final String SHELTER_OCCUPANTS = "occupants";
    public static final String SHELTER_ACCOMPANYING_PETS = "accompanyingPets";
    /**
     * Location JSON field names
     */
    public static final String LOCATION_LATITUDE = "latitude";
    public static final String LOCATION_LONGITUDE = "longitude";
    public static final String LOCATION_ADDRESS = "address";
    public static final String LOCATION_REGION = "region";
    public static final String LOCATION_EVACUATION_ZONE = "evacuationZone";


    /**
     * File name for reief resource data
     */
    public static final String RESSOURCE_FILE_NAME = "src/main/java/com/model/json/resources.json";
    /**
     * Resources JSON field names
     */
    public static final String RESOURCE_ID = "resourceId";
    public static final String RESOURCE_NAME = "name";
    public static final String RESOURCE_TYPE = "resourceType";
    public static final String RESOURCE_QUANTITY = "quantity";
    public static final String RESOURCE_SHELTER = "shelter";


    /**
     * File name for reief request data
     */
    public static final String RELIEF_REQUEST_FILE_NAME = "src/main/java/com/model/json/relief-requests.json";
    /**
     * Request JSON fields names
     */
    public static final String RELIEF_REQUEST_ID = "requestId";
    public static final String RELIEF_REQUEST_USER_ID = "userId";
    public static final String RELIEF_REQUEST_TYPE = "requestType";
    public static final String RELIEF_REQUEST_URGENCY = "urgency";
    public static final String RELIEF_REQUEST_ANIMAL_ASSISTANCE_NEEDED = "animalAssistanceNeeded";
    public static final String RELIEF_REQUEST_STATUS = "status";
    public static final String RELIEF_REQUEST_CREATED_AT = "createdAt";
    public static final String RELIEF_REQUEST_ESTIMATED_ARRIVAL = "estimatedArrival";
    public static final String RELIEF_REQUEST_VICTIMS = "victims";
    public static final String RELIEF_REQUEST_LOCATION = "location";
    // Carter family relief-request details
    public static final String RELIEF_REQUEST_CONTACT_PHONE = "contactPhone";
    public static final String RELIEF_REQUEST_MEDICAL_NOTES = "medicalNotes";
    public static final String RELIEF_REQUEST_PET_NAME = "petName";
    public static final String RELIEF_REQUEST_PET_TYPE = "petType";
    public static final String RELIEF_REQUEST_PETS = "pets";
    public static final String PET_NAME = "name";
    public static final String PET_TYPE = "type";
    public static final String PET_SERVICE_ANIMAL = "serviceAnimal";
    public static final String RELIEF_REQUEST_TEMP_FILE_NAME =
            "src/main/java/com/model/json/relief-requests_temp.json";



    /**
     * File name for assignment data
     */
    public static final String ASSIGNMENT_FILE_NAME = "src/main/java/com/model/json/assignments.json";
    /**
     * Assignment JSON fields names
     */
    public static final String ASSIGNMENT_ID = "assignmentId";
    public static final String ASSIGNMENT_REQUEST_ID = "reliefRequest";
    public static final String ASSIGNMENT_STATUS = "status";
    public static final String ASSIGNMENT_REQUEST_ESTIMATED_ARRIVAL = "estimatedArrival";
    public static final String ASSIGNMENT_COMPLETED_AT = "completedAt";
    public static final String ASSIGNMENT_UPDATED_AT = "updatedAt";
    public static final String ASSIGNMENT_VOLUNTEER_USER_ID = "volunteerUserId";
    public static final String ASSIGNMENT_SELECTED_SHELTER_ID = "selectedShelterId";

    /**
     * File name for hurricane event data
     */
    public static final String HURRICANE_EVENT_FILE_NAME = "src/main/java/com/model/json/hurricane-events.json";
    /**
     * Hurricane events JSON fields names
     */
    public static final String STORM_ID = "stormId";
    public static final String STORM_NAME = "name";
    public static final String STORM_CATEGORY = "category";
    public static final String STORM_TYPE = "stormType";
    public static final String STORM_LOCATION = "location";

    public static boolean isJUnitTest() {
		for (StackTraceElement element : Thread.currentThread().getStackTrace()) {
		  if (element.getClassName().startsWith("org.junit.")) {
			return true;
		  }
		}
		return false;
	  }
}