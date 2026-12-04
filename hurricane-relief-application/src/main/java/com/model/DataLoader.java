package com.model;

import java.io.FileReader;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.UUID;
import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Loads application data from the appropriate JSON files.
 *
 * @author paterson
 * @author Myra Walker
 * @author Muhammad Yaqub
 *
 * Updates after JUnit testing (Myra Walker):
 * Added validation for negative shelter capacities and resource
 * quantities. Invalid JSON records are skipped individually so
 * valid records can continue loading. Hurricane file loading now
 * throws an IllegalStateException if the file cannot be loaded.
 *
 * These changes address GitHub issues #105, #106, and #107
 * and are covered by tests in DataLoaderJUnitTest.
 */
public class DataLoader {

    /**
     * Loads saved issue reports
     * Loading failures are reported so existing data is not overwritten
     *
     * @return the saved reports
     * @throws IOException if the file or a report cannot be read
     */
    public ArrayList<IssueReport> getIssueReports() throws IOException {
        ArrayList<IssueReport> reports = new ArrayList<>();

        Path path = Path.of(DataConstants.ISSUE_REPORT_FILE_NAME);

        try (java.io.Reader reader =
                Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            Object parsed = new JSONParser().parse(reader);

            if (!(parsed instanceof JSONArray)) {
                throw new IOException(
                        "The issue report file must contain a JSON array.");
            }

            for (Object entry : (JSONArray) parsed) {
                JSONObject json = (JSONObject) entry;

                IssueReport report = new IssueReport(
                        UUID.fromString((String) json.get(
                                DataConstants.ISSUE_REPORT_ID)),
                        UUID.fromString((String) json.get(
                                DataConstants.ISSUE_REPORT_ASSIGNMENT_ID)),
                        UUID.fromString((String) json.get(
                                DataConstants.ISSUE_REPORT_REPORTER_ID)),
                        IssueType.valueOf((String) json.get(
                                DataConstants.ISSUE_REPORT_TYPE)),
                        (String) json.get(
                                DataConstants.ISSUE_REPORT_DESCRIPTION),
                        LocalDateTime.parse((String) json.get(
                                DataConstants.ISSUE_REPORT_CREATED_AT)));

                reports.add(report);
            }
        } catch (org.json.simple.parser.ParseException
                | RuntimeException exception) {
            throw new IOException(
                    "The issue report file contains invalid data.",
                    exception);
        }

        return reports;
    }

    private String userFileName;
    private String shelterFileName;
    private String resourceFileName;
    private String reliefRequestFileName;
    private String assignmentFileName;
    private String hurricaneEventFileName;

    /**
     * Creates a DataLoader using the default JSON files,
     * selecting the test user file during JUnit testing.
     */
    public DataLoader() {
        this.userFileName = DataConstants.isJUnitTest()
        ? DataConstants.USER_TEMP_FILE_NAME
        : DataConstants.USER_FILE_NAME;

        this.shelterFileName = DataConstants.SHELTER_FILE_NAME;
        this.resourceFileName = DataConstants.RESSOURCE_FILE_NAME;
        this.reliefRequestFileName = DataConstants.RELIEF_REQUEST_FILE_NAME;
        this.assignmentFileName = DataConstants.ASSIGNMENT_FILE_NAME;
        this.hurricaneEventFileName = DataConstants.HURRICANE_EVENT_FILE_NAME;
    }

    /**
     * Creates a DataLoader using a specified user JSON file.
     * Uses the default paths for the other JSON files.
     *
     * @param userFileName path to the user JSON file
     */
    public DataLoader(String userFileName) {
        this();
        this.userFileName = userFileName;
    }

    /**
     * Sets the path to the shelter JSON file.
     * Useful for testing with separate shelter data.
     *
     * @param shelterFileName path to the shelter JSON file
     */
    public void setShelterFileName(String shelterFileName) {
        this.shelterFileName = shelterFileName;
    }

    /**
     * Sets the path to the resource JSON file.
     * Useful for testing with separate resource data.
     *
     * @param resourceFileName path to the resource JSON file
     */
    public void setResourceFileName(String resourceFileName) {
        this.resourceFileName = resourceFileName;
    }

    /**
     * Sets the path to the relief request JSON file.
     * Useful for testing with separate relief request data.
     *
     * @param reliefRequestFileName path to the relief request JSON file
     */
    public void setReliefRequestFileName(String reliefRequestFileName) {
        this.reliefRequestFileName = reliefRequestFileName;
    }

    /**
     * Sets the path to the assignment JSON file.
     * Useful for testing with separate assignment data.
     *
     * @param assignmentFileName path to the assignment JSON file
     */
    public void setAssignmentFileName(String assignmentFileName) {
        this.assignmentFileName = assignmentFileName;
    }

    /**
     * Sets the path to the hurricane event JSON file.
     * Useful for testing with separate hurricane data.
     *
     * @param hurricaneEventFileName path to the hurricane event JSON file
     */
    public void setHurricaneEventFileName(String hurricaneEventFileName) {
        this.hurricaneEventFileName = hurricaneEventFileName;
    }

    /**
     * Loads and returns the list of users.
     *
     * @return the list of users
     */
    public ArrayList<User> getUsers() {

        ArrayList<User> users = new ArrayList<>();

        try (FileReader reader = new FileReader(userFileName)) {
            JSONParser parser = new JSONParser();
            JSONArray useArray = (JSONArray) parser.parse(reader);

            for (Object object : useArray) {
                try {
                    JSONObject userJSON = (JSONObject) object;

                    // Convert the JSON object into a user using the helper method
                    User user = getUser(userJSON);

                    users.add(user);
                }
                catch (Exception e) {
                    // Skip invalid users and continue loading valid records.
                    System.out.println("Skipping invalid user: " + e.getMessage());
                }
            }
        }
        catch (Exception e) {
            e.printStackTrace();
        }

        return users;
    }

    /**
     * Loads and returns the list of shelters
     *
     * @return the list of shelters
     */
    public ArrayList<Shelter> getShelters() {

        ArrayList<Shelter> shelters = new ArrayList<>();

        try (FileReader reader = new FileReader(shelterFileName)) {
            JSONParser parser = new JSONParser();
            JSONArray shelterArray = (JSONArray) parser.parse(reader);

            for (Object object : shelterArray) {
                try {
                    JSONObject shelterJSON = (JSONObject) object;
                    Shelter shelter = getShelter(shelterJSON);

                    shelters.add(shelter);
                }
                catch (Exception e) {
                    System.out.println("Skipping invalid shelter: " + e.getMessage());
                }
            }
        }
        catch (Exception e) {
            e.printStackTrace();
        }

        return shelters;
    }

    /**
     * Loads and returns the list of relief resources
     *
     * @return the list of relief resources
     */
    public ArrayList<ReliefResource> getResources() {

        ArrayList<ReliefResource> resources = new ArrayList<>();
        ArrayList<Shelter> shelters = getShelters();

        try (FileReader reader = new FileReader(resourceFileName)) {
            JSONParser parser = new JSONParser();
            JSONArray  reliefResources = (JSONArray) parser.parse(reader);

            for (Object object : reliefResources) {
                try {
                    JSONObject resourceJSON = (JSONObject) object;
                    ReliefResource resource = getResource(resourceJSON, shelters);

                    resources.add(resource);
                }
                catch (Exception e) {
                    System.out.println("Skipping invalid resource: " + e.getMessage());
                }
            }
        }
        catch(Exception e) {
            e.printStackTrace();
        }

        return resources;
    }

    /**
     * Loads and returns the list of relief requests
     * @return the list of relief requests
     */
    public ArrayList<ReliefRequest> getReliefRequests() {

        ArrayList<ReliefRequest> requests = new ArrayList<>();
        ArrayList<User> users = getUsers();

        try (FileReader reader = new FileReader(reliefRequestFileName)){
            JSONParser parser = new JSONParser();
            JSONArray reliefRequests = (JSONArray) parser.parse(reader);

            for (Object object : reliefRequests) {
                try {
                    JSONObject reliefRequestJSON = (JSONObject) object;

                    ReliefRequest request = getReliefRequest(reliefRequestJSON, users);

                    requests.add(request);
                }
                catch (Exception e) {
                    // Skip invalid requests and continue loading valid records.
                    System.out.println("Skipping invalid relief request: " + e.getMessage());
                }
            }
        }
        catch (Exception e) {
            e.printStackTrace();
        }

        return requests;
    }

    /**
     * Loads and returns the list of relief assignments
     * @return the list of relief assignments
     */
    public ArrayList<ReliefAssignment> getAssignments() {

        ArrayList<ReliefAssignment> assignments = new ArrayList<>();
        ArrayList<ReliefRequest> requests = getReliefRequests();
        ArrayList<User> users = getUsers();
        ArrayList<Shelter> shelters = getShelters();

        try (FileReader reader = new FileReader(assignmentFileName)) {
            JSONParser parser = new JSONParser();
            JSONArray assignmentArray = (JSONArray) parser.parse(reader);

            for (Object object : assignmentArray) {
                try {
                    JSONObject assignmentJSON = (JSONObject) object;

                    ReliefAssignment assignment = getAssignment(assignmentJSON, requests, users, shelters);

                    assignments.add(assignment);
                }
                catch (Exception e) {
                    // Skip invalid assignments and continue loading valid records.
                    System.out.println("Skipping invalid assignment: " + e.getMessage());
                }
            }
        }
        catch(Exception e) {
            e.printStackTrace();
        }
        return assignments;
    }

    /**
     * Loads hurricane events, skipping invalid individual records.
     * Throws an exception if the JSON file cannot be loaded.
     *
     * @return the list of valid hurricane events
     * @throws IllegalStateException if the file cannot be loaded
     */
    public ArrayList<HurricaneEvent> getHurricaneEvents() {

        ArrayList<HurricaneEvent> stormEvents = new ArrayList<>();

        try (FileReader reader = new FileReader(hurricaneEventFileName)) {
            JSONParser parser = new JSONParser();
            JSONArray stormArray = (JSONArray) parser.parse(reader);

            for (Object object : stormArray) {
                try {
                    JSONObject stormJSON = (JSONObject) object;

                    HurricaneEvent hurricaneEvent = getHurricaneEvent(stormJSON);

                    stormEvents.add(hurricaneEvent);
                }
                catch (Exception e) {
                    // Skip invalid hurricane events and continue loading valid records.
                    System.out.println("Skipping invalid hurricane event: " + e.getMessage());
                }
            }
        }
        catch (Exception e) {
            // Report file loading errors instead of returning an empty list.
            throw new IllegalStateException(
                "Failed to load hurricane events from: " + hurricaneEventFileName, e);
        }

        return stormEvents;
    }

    // HELPER METHODS------------------------------------

    /**
     * Creates a Location object from the provided JSON data.
     *
     * @param locationJSON the JSON object containing location information
     * @return the Location object created from the JSON data
     */
    private Location getLocation(JSONObject locationJSON) {

        double latitude = ((Number) locationJSON.get(DataConstants.LOCATION_LATITUDE)).doubleValue();
        double longitude = ((Number) locationJSON.get(DataConstants.LOCATION_LONGITUDE)).doubleValue();
        String address = (String) locationJSON.get(DataConstants.LOCATION_ADDRESS);
        String region = (String) locationJSON.get(DataConstants.LOCATION_REGION);
        String evacuationZone = (String) locationJSON.get(DataConstants.LOCATION_EVACUATION_ZONE);

        return new Location(latitude, longitude, address, region, evacuationZone);
    }

    /**
     * Converts a JSON array of shelter services into a list of ShelterService values.
     *
     * @param servicesJSON the JSON array containing shelter services
     * @return the list of available shelter services
     */
    private ArrayList<ShelterService> getShelterServices(JSONArray servicesJSON) {

        ArrayList<ShelterService> availableShelterServices = new ArrayList<>();

        for (Object service : servicesJSON) {
            availableShelterServices.add(ShelterService.valueOf((String) service));
        }

        return availableShelterServices;
    }

    /**
     * Creates a Shelter object from the provided JSON data.
     *
     * Restores the shelter's location, services, occupants,
     * and accompanying pets.
     *
     * @param shelterJSON the JSON object containing shelter information
     * @return the Shelter object created from the JSON data
     */
    private Shelter getShelter(JSONObject shelterJSON) {

        UUID shelterId = UUID.fromString((String) shelterJSON.get(DataConstants.SHELTER_ID));
        String name = (String) shelterJSON.get(DataConstants.SHELTER_NAME);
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
        if (capacity < 0) {
            throw new IllegalArgumentException("Shelter capacity cannot be negative.");
        }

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

    ArrayList<VictimProfile> occupants = new ArrayList<VictimProfile>();
    JSONArray occupantsJSON = (JSONArray) shelterJSON.get( DataConstants.SHELTER_OCCUPANTS);
    if (occupantsJSON != null) {
        for (Object occupantObject : occupantsJSON) {
            JSONObject occupantJSON = (JSONObject) occupantObject;
            String firstName = (String) occupantJSON.get( DataConstants.VICTIMS_FIRST_NAME);
            String lastName = (String) occupantJSON.get( DataConstants.VICTIMS_LAST_NAME);
            int age = ((Number) occupantJSON.get( DataConstants.VICTIMS_AGE)).intValue();
            boolean hasPet = (Boolean) occupantJSON.get( DataConstants.VICTIMS_HAS_PET);
            boolean hasServiceAnimal = (Boolean) occupantJSON.get( DataConstants.VICTIMS_HAS_SERVICE_ANIMAL);
            occupants.add(new VictimProfile(firstName, lastName, age, hasPet, hasServiceAnimal));
        }
    }
    ArrayList<String> accompanyingPets = new ArrayList<String>();
    JSONArray petsJSON = (JSONArray) shelterJSON.get( DataConstants.SHELTER_ACCOMPANYING_PETS);
    if (petsJSON != null) {
        for (Object petObject : petsJSON) {
            accompanyingPets.add((String) petObject);
        }
    }
    shelter.loadCheckInData(occupants, accompanyingPets);
    return shelter;
    }


    /**
     * Creates a User object from the provided JSON data.
     *
     * Restores the user's victim and volunteer profiles when available.
     *
     * @param userJSON the JSON object containing user information
     * @return the User object created from the JSON data
     */
    private User getUser(JSONObject userJSON) {

        UUID userId = UUID.fromString((String) userJSON.get(DataConstants.USER_ID));
        String firstName = (String) userJSON.get(DataConstants.USER_FIRST_NAME);
        String lastName = (String) userJSON.get(DataConstants.USER_LAST_NAME);
        String userName = (String) userJSON.get(DataConstants.USER_USER_NAME);
        String email = (String) userJSON.get(DataConstants.USER_EMAIL);
        String passwordHash = (String) userJSON.get(DataConstants.USER_PASSWORD_HASH);
        UserType userType = UserType.valueOf((String) userJSON.get(DataConstants.USER_USER_TYPE));
        boolean locationPermissionGranted =
            (boolean) userJSON.get(DataConstants.USER_LOCATION_PERMISSION_GRANTED);

        User user = new User(userId, firstName, lastName,
            userName, userType, email, passwordHash);

        user.setPhoneNumber(
            (String) userJSON.get(DataConstants.USER_PHONE_NUMBER));

        user.setLocationPermissionGranted(locationPermissionGranted);

        JSONObject victimProfileJSON =
            (JSONObject) userJSON.get(DataConstants.USER_VICTIM_PROFILE);

        if (victimProfileJSON != null) {
            int age = ((Number) victimProfileJSON.get(DataConstants.VICTIM_PROFILE_AGE)).intValue();
            boolean hasPet = (boolean) victimProfileJSON.get(DataConstants.VICTIM_PROFILE_HAS_PET);
            boolean hasServiceAnimal =
                (boolean) victimProfileJSON.get(DataConstants.VICTIM_PROFILE_HAS_SERVICE_ANIMAL);

            VictimProfile victimProfile =
                new VictimProfile(firstName, lastName, age, hasPet, hasServiceAnimal);

            user.setVictimProfile(victimProfile);
        }

        JSONArray victimsArray = (JSONArray) userJSON.get(DataConstants.USER_VICTIMS);

        if (victimsArray != null) {
            for (Object victimsObject : victimsArray) {
                JSONObject victimsJSON = (JSONObject) victimsObject;

                String victimFirstName = (String) victimsJSON.get(DataConstants.VICTIMS_FIRST_NAME);
                String victimLastName = (String) victimsJSON.get(DataConstants.VICTIMS_LAST_NAME);
                int victimAge = ((Number) victimsJSON.get(DataConstants.VICTIMS_AGE)).intValue();
                boolean victimHasPet = (boolean) victimsJSON.get(DataConstants.VICTIMS_HAS_PET);
                boolean victimHasServiceAnimal =
                    (boolean) victimsJSON.get(DataConstants.VICTIMS_HAS_SERVICE_ANIMAL);

                user.addVictim(victimFirstName, victimLastName, victimAge,
                    victimHasPet, victimHasServiceAnimal);
            }
        }

        JSONObject volunteerProfileJSON =
            (JSONObject) userJSON.get(DataConstants.USER_VOLUNTEER_PROFILE);

        if (volunteerProfileJSON != null) {
            JSONArray skillsArray =
                (JSONArray) volunteerProfileJSON.get(DataConstants.VOLUNTEER_PROFILE_SKILLS);

            VolunteerAvailability availability = VolunteerAvailability.valueOf(
                (String) volunteerProfileJSON.get(DataConstants.VOLUNTEER_PROFILE_AVAILABILITY));

            boolean reliefCoordinator =
                (boolean) volunteerProfileJSON.get(DataConstants.VOLUNTEER_PROFILE_RELIEF_COORDINATOR);

            ArrayList<VolunteerSkill> skills = new ArrayList<>();

            for (Object skillObject : skillsArray) {
                String skillOption = (String) skillObject;
                VolunteerSkill skill = VolunteerSkill.valueOf(skillOption);
                skills.add(skill);
            }

            VolunteerProfile volunteerProfile =
                new VolunteerProfile(skills, availability, reliefCoordinator);

            user.setVolunteerProfile(volunteerProfile);
        }

        return user;
    }

    /**
     * Creates a ReliefResource object from the provided JSON data.
     *
     * Finds the shelter associated with the resource when available.
     *
     * @param resourceJSON the JSON object containing resource information
     * @param shelters the list of shelters used to find the associated shelter
     * @return the ReliefResource object created from the JSON data
     */
    private ReliefResource getResource(JSONObject resourceJSON, ArrayList<Shelter> shelters) {

        UUID resourceId = UUID.fromString((String) resourceJSON.get(DataConstants.RESOURCE_ID));
        String name = (String) resourceJSON.get(DataConstants.RESOURCE_NAME);
        ResourceType resourceType = ResourceType.valueOf(
            (String) resourceJSON.get(DataConstants.RESOURCE_TYPE));
        int quantity = ((Number) resourceJSON.get(DataConstants.RESOURCE_QUANTITY)).intValue();
        if (quantity < 0) {
            throw new IllegalArgumentException("Resource quantity cannot be negative.");
        }

        String shelterString = (String) resourceJSON.get(DataConstants.RESOURCE_SHELTER);

        Shelter shelter = null;

        if (shelterString != null) {
            UUID shelterId = UUID.fromString(shelterString);

            for (Shelter s : shelters) {
                if (s.getShelterId().equals(shelterId)) {
                    shelter = s;
                    break;
                }
            }
        }

        ReliefResource resource = new ReliefResource(
            resourceId,
            name,
            resourceType,
            quantity,
            shelter
        );

        return resource;
    }

    /**
     * Creates a ReliefRequest object from the provided JSON data.
     *
     * Finds the associated user and restores the request details
     * and victim profiles when available.
     *
     * @param reliefRequestJSON the JSON object containing relief request information
     * @param users the list of users used to find the associated user
     * @return the ReliefRequest object created from the JSON data
     */

    private ReliefRequest getReliefRequest(
            JSONObject reliefRequestJSON,
            ArrayList<User> users) {

        UUID requestId = UUID.fromString(
            (String) reliefRequestJSON.get(DataConstants.RELIEF_REQUEST_ID));

        // Find the user associated with the request
        String userString = (String) reliefRequestJSON.get(DataConstants.RELIEF_REQUEST_USER_ID);
        User requestUser = null;

        if (userString != null) {
            UUID userId = UUID.fromString(userString);

            for (User user : users) {
                if (user.getUserId().equals(userId)) {
                    requestUser = user;
                    break;
                }
            }
        }

        RequestType requestType = RequestType.valueOf(
            (String) reliefRequestJSON.get(DataConstants.RELIEF_REQUEST_TYPE));

        Urgency requestUrgency = Urgency.valueOf(
            (String) reliefRequestJSON.get(DataConstants.RELIEF_REQUEST_URGENCY));

        boolean animalAssistanceNeeded = (boolean) reliefRequestJSON.get(
            DataConstants.RELIEF_REQUEST_ANIMAL_ASSISTANCE_NEEDED);

        RequestStatus requestStatus = RequestStatus.valueOf(
            (String) reliefRequestJSON.get(DataConstants.RELIEF_REQUEST_STATUS));

        LocalDateTime requestCreatedAt = LocalDateTime.parse(
            (String) reliefRequestJSON.get(DataConstants.RELIEF_REQUEST_CREATED_AT));

        String arrivalText = (String) reliefRequestJSON.get(
            DataConstants.RELIEF_REQUEST_ESTIMATED_ARRIVAL);

        LocalDateTime requestEstimatedArrival = null;

        if (arrivalText != null) {
            requestEstimatedArrival = LocalDateTime.parse(arrivalText);
        }

        Location requestLocation = getLocation(
            (JSONObject) reliefRequestJSON.get(DataConstants.RELIEF_REQUEST_LOCATION));

        ReliefRequest request = new ReliefRequest(
            requestId,
            requestType,
            requestUrgency,
            animalAssistanceNeeded,
            requestStatus,
            requestCreatedAt,
            requestUser,
            requestEstimatedArrival,
            requestLocation
        );

        request.setRequestDetails(
            (String) reliefRequestJSON.get(DataConstants.RELIEF_REQUEST_CONTACT_PHONE),
            (String) reliefRequestJSON.get(DataConstants.RELIEF_REQUEST_MEDICAL_NOTES),
            (String) reliefRequestJSON.get(DataConstants.RELIEF_REQUEST_PET_NAME),
            (String) reliefRequestJSON.get(DataConstants.RELIEF_REQUEST_PET_TYPE)
        );

        // Load multiple pets when the saved request includes them.
        JSONArray petsJSON = (JSONArray) reliefRequestJSON.get(
                DataConstants.RELIEF_REQUEST_PETS);

        if (petsJSON != null) {
            ArrayList<PetProfile> pets = new ArrayList<>();

            for (Object petObject : petsJSON) {
                JSONObject petJSON = (JSONObject) petObject;

                String name = (String) petJSON.get(DataConstants.PET_NAME);
                String type = (String) petJSON.get(DataConstants.PET_TYPE);
                boolean serviceAnimal = Boolean.TRUE.equals(
                        petJSON.get(DataConstants.PET_SERVICE_ANIMAL));

                pets.add(new PetProfile(name, type, serviceAnimal));
            }

            request.setPets(pets);
        }

        JSONArray victimsJSON = (JSONArray) reliefRequestJSON.get(
            DataConstants.RELIEF_REQUEST_VICTIMS);

        if (victimsJSON != null) {
            ArrayList<VictimProfile> victims = new ArrayList<>();

            for (Object victimObject : victimsJSON) {
                JSONObject victimJSON = (JSONObject) victimObject;

                String firstName = (String) victimJSON.get(
                    DataConstants.VICTIMS_FIRST_NAME);

                String lastName = (String) victimJSON.get(
                    DataConstants.VICTIMS_LAST_NAME);

                int age = ((Number) victimJSON.get(
                    DataConstants.VICTIMS_AGE)).intValue();

                // Support older JSON files
                Object petValue = victimJSON.get(DataConstants.VICTIMS_HAS_PET);

                if (petValue == null) {
                    petValue = victimJSON.get("hasPetOrServiceAnimal");
                }

                boolean hasPet = Boolean.TRUE.equals(petValue);

                boolean hasServiceAnimal = Boolean.TRUE.equals(
                    victimJSON.get(DataConstants.VICTIMS_HAS_SERVICE_ANIMAL));

                victims.add(new VictimProfile(
                    firstName, lastName, age, hasPet, hasServiceAnimal));
            }

            request.setVictims(victims);
        }

        return request;
    }

    /**
     * Creates a ReliefAssignment object from the provided JSON data.
     *
     * Finds the associated relief request, restores the assigned
     * volunteer, and restores the selected shelter when available.
     *
     * @param assignmentJSON the JSON object containing assignment information
     * @param requests the list of relief requests used to find the associated request
     * @param users the list of users used to find the assigned volunteer
     * @param shelters the list of shelters used to find the selected shelter
     * @return the ReliefAssignment object created from the JSON data
     */

    private ReliefAssignment getAssignment(
            JSONObject assignmentJSON,
            ArrayList<ReliefRequest> requests,
            ArrayList<User> users,
            ArrayList<Shelter> shelters) {

        UUID assignmentId = UUID.fromString(
            (String) assignmentJSON.get(DataConstants.ASSIGNMENT_ID));

        // Find the request associated with the assignment
        String requestString = (String) assignmentJSON.get(
            DataConstants.ASSIGNMENT_REQUEST_ID);

        ReliefRequest assignmentRequest = null;

        if (requestString != null) {
            UUID requestId = UUID.fromString(requestString);

            for (ReliefRequest request : requests) {
                if (request.getRequestId().equals(requestId)) {
                    assignmentRequest = request;
                    break;
                }
            }
        }

        AssignmentStatus status = AssignmentStatus.valueOf(
            (String) assignmentJSON.get(DataConstants.ASSIGNMENT_STATUS));

        String arrivalText = (String) assignmentJSON.get(
            DataConstants.ASSIGNMENT_REQUEST_ESTIMATED_ARRIVAL);

        LocalDateTime assignmentEstimatedArrivalTime = null;

        if (arrivalText != null) {
            assignmentEstimatedArrivalTime = LocalDateTime.parse(arrivalText);
        }

        String completedAtString = (String) assignmentJSON.get(
            DataConstants.ASSIGNMENT_COMPLETED_AT);

        LocalDateTime assignmentCompletedAt = null;

        if (completedAtString != null) {
            assignmentCompletedAt = LocalDateTime.parse(completedAtString);
        }

        String updatedAtString = (String) assignmentJSON.get(
            DataConstants.ASSIGNMENT_UPDATED_AT);

        LocalDateTime assignmentUpdatedAt = null;

        if (updatedAtString != null) {
            assignmentUpdatedAt = LocalDateTime.parse(updatedAtString);
        } else if (status == AssignmentStatus.COMPLETED) {
            assignmentUpdatedAt = assignmentCompletedAt;
        }

        ReliefAssignment assignment = new ReliefAssignment(
            assignmentId,
            assignmentRequest,
            status,
            assignmentEstimatedArrivalTime,
            assignmentCompletedAt
        );

        // Find the volunteer associated with this assignment
        String volunteerIdString = (String) assignmentJSON.get(
            DataConstants.ASSIGNMENT_VOLUNTEER_USER_ID);

        VolunteerProfile volunteerProfile = null;

        if (volunteerIdString != null) {
            UUID volunteerId = UUID.fromString(volunteerIdString);

            for (User user : users) {
                if (volunteerId.equals(user.getUserId())) {
                    volunteerProfile = user.getVolunteerProfile();
                    break;
                }
            }
        }

        if (volunteerProfile != null) {
            assignment.assignVolunteer(volunteerProfile);
            assignment.updateStatus(status);
        }

        assignment.restoreUpdatedAt(assignmentUpdatedAt);

        // Restore the shelter selected for this assignment
        String shelterIdString = (String) assignmentJSON.get(
            DataConstants.ASSIGNMENT_SELECTED_SHELTER_ID);

        if (shelterIdString != null) {
            UUID shelterId = UUID.fromString(shelterIdString);

            for (Shelter shelter : shelters) {
                if (shelter.getShelterId().equals(shelterId)) {
                    assignment.setSelectedShelter(shelter);
                    break;
                }
            }
        }

        return assignment;
    }

    /**
     * Creates a HurricaneEvent object from the provided JSON data.
     *
     * Restores the hurricane's information and location.
     *
     * @param stormJSON the JSON object containing hurricane information
     * @return the HurricaneEvent object created from the JSON data
     */

    private HurricaneEvent getHurricaneEvent(JSONObject stormJSON) {

        UUID stormId = UUID.fromString(
            (String) stormJSON.get(DataConstants.STORM_ID));

        String name = (String) stormJSON.get(DataConstants.STORM_NAME);

        int category = ((Number) stormJSON.get(
            DataConstants.STORM_CATEGORY)).intValue();

        StormType stormType = StormType.valueOf(
            (String) stormJSON.get(DataConstants.STORM_TYPE));

        Location stormLocation = getLocation(
            (JSONObject) stormJSON.get(DataConstants.STORM_LOCATION));

        return new HurricaneEvent(
            stormId,
            name,
            category,
            stormType,
            stormLocation
        );
    }
}