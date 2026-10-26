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
 * @author Myra Walker
 */
public class DataLoader {

    /**
     * Loads and returns the list of users.
     * Work in progress
     *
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
                String firstName = (String) userJSON.get(DataConstants.USER_FIRST_NAME);
                String lastName = (String) userJSON.get(DataConstants.USER_LAST_NAME);
                String userName = (String) userJSON.get(DataConstants.USER_USER_NAME);
                UserType userType = UserType.valueOf((String) userJSON.get(DataConstants.USER_USER_TYPE));
                boolean locationPermissionGranted = (boolean) userJSON.get(DataConstants.USER_LOCATION_PERMISSION_GRANTED);

                User user = new User(userId, firstName, lastName, userName, userType);
                user.setLocationPermissionGranted(locationPermissionGranted);

                JSONObject victimProfileJSON = (JSONObject) userJSON.get(DataConstants.USER_VICTIM_PROFILE);

                if (victimProfileJSON != null) {

                    int age = ((Number) victimProfileJSON.get(DataConstants.VICTIM_PROFILE_AGE)).intValue();
                    boolean hasPet = (boolean) victimProfileJSON.get(DataConstants.VICTIM_PROFILE_HAS_PET);
                    boolean hasServiceAnimal = (boolean) victimProfileJSON.get(DataConstants.VICTIM_PROFILE_HAS_SERVICE_ANIMAL);

                    VictimProfile victimProfile = new VictimProfile(
                        firstName, lastName, age, hasPet, hasServiceAnimal);

                    user.setVictimProfile(victimProfile);
                }

                JSONArray victimsArray = (JSONArray) userJSON.get(DataConstants.USER_VICTIMS);

                if (victimsArray != null) {
                    for (Object victimsObject: victimsArray) {

                        JSONObject victimsJSON = (JSONObject) victimsObject;

                        String victimFirstName = (String) victimsJSON.get(DataConstants.VICTIMS_FIRST_NAME);
                        String victimLastName = (String) victimsJSON.get(DataConstants.VICTIMS_LAST_NAME);
                        int victimAge = ((Number) victimsJSON.get(DataConstants.VICTIMS_AGE)).intValue();
                        boolean victimHasPet = (boolean) victimsJSON.get(DataConstants.VICTIMS_HAS_PET);
                        boolean victimHasServiceAnimal = (boolean) victimsJSON.get(DataConstants.VICTIMS_HAS_SERVICE_ANIMAL);

                        user.addVictim(victimFirstName, victimLastName, victimAge, victimHasPet, victimHasServiceAnimal);
                    }
                }

                JSONObject volunteerProfileJSON = (JSONObject) userJSON.get(DataConstants.USER_VOLUNTEER_PROFILE);

                if (volunteerProfileJSON != null) {

                    JSONArray skillsArray = (JSONArray) volunteerProfileJSON.get(DataConstants.VOLUNTEER_PROFILE_SKILLS);
                    VolunteerAvailability availability = VolunteerAvailability.valueOf(
                        (String) volunteerProfileJSON.get(DataConstants.VOLUNTEER_PROFILE_AVAILABILITY));
                    boolean reliefCoordinator = (boolean) volunteerProfileJSON.get(DataConstants.VOLUNTEER_PROFILE_RELIEF_COORDINATOR);

                    ArrayList<VolunteerSkill> skills = new ArrayList<>();

                    for (Object skillObject : skillsArray) {

                        String skillOption = (String) skillObject;
                        VolunteerSkill skill = VolunteerSkill.valueOf(skillOption);
                        skills.add(skill);
                    }

                    VolunteerProfile volunteerProfile = new VolunteerProfile(skills, availability, reliefCoordinator);

                    user.setVolunteerProfile(volunteerProfile);
                }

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
     *
     * @return the list of relief resources
     */
    public ArrayList<ReliefResource> getResources() {

        ArrayList<ReliefResource> resources = new ArrayList<>();
        ArrayList<Shelter> shelters = getShelters();

        try (FileReader reader = new FileReader(DataConstants.RESSOURCE_FILE_NAME)) {
            JSONParser parser = new JSONParser();
            JSONArray  reliefResources = (JSONArray) parser.parse(reader);

            for (Object object : reliefResources) {

                JSONObject resourceJSON = (JSONObject) object;

                UUID resourceId = UUID.fromString((String) resourceJSON.get(DataConstants.RESOURCE_ID));
                String name = (String) resourceJSON.get(DataConstants.RESOURCE_NAME);
                ResourceType resourceType = ResourceType.valueOf((String) resourceJSON.get(DataConstants.RESOURCE_TYPE));
                int quantity = ((Number) resourceJSON.get(DataConstants.RESOURCE_QUANTITY)).intValue();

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

                resources.add(resource);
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

        try (FileReader reader = new FileReader(DataConstants.RELIEF_REQUEST_FILE_NAME)){
            JSONParser parser = new JSONParser();
            JSONArray reliefRequests = (JSONArray) parser.parse(reader);

            for (Object object : reliefRequests) {

                JSONObject reliefRequestJSON = (JSONObject) object;

                UUID requestId = UUID.fromString((String) reliefRequestJSON.get(DataConstants.RELIEF_REQUEST_ID));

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

                RequestType requestType = RequestType.valueOf((String) reliefRequestJSON.get(DataConstants.RELIEF_REQUEST_TYPE));
                Urgency requestUrgency = Urgency.valueOf((String) reliefRequestJSON.get(DataConstants.RELIEF_REQUEST_URGENCY));
                boolean animalAssistanceNeeded = (boolean) reliefRequestJSON.get(DataConstants.RELIEF_REQUEST_ANIMAL_ASSISTANCE_NEEDED);
                RequestStatus requestStatus = RequestStatus.valueOf((String) reliefRequestJSON.get(DataConstants.RELIEF_REQUEST_STATUS));
                LocalDateTime requestCreatedAt = LocalDateTime.parse((String) reliefRequestJSON.get(DataConstants.RELIEF_REQUEST_CREATED_AT));
                String arrivalText = (String) reliefRequestJSON.get(
                        DataConstants.RELIEF_REQUEST_ESTIMATED_ARRIVAL);
                LocalDateTime requestEstimatedArrival = null;
                if (arrivalText != null) {
                    requestEstimatedArrival = LocalDateTime.parse(arrivalText);
                }

                Location requestLocation = getLocation((JSONObject) reliefRequestJSON.get(DataConstants.RELIEF_REQUEST_LOCATION));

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
                        (String) reliefRequestJSON.get(DataConstants.RELIEF_REQUEST_PET_TYPE));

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

                        // Read old "hasPetOrServiceAnimal" values when needed.
                        Object petValue = victimJSON.get(DataConstants.VICTIMS_HAS_PET);
                        if (petValue == null) {
                            petValue = victimJSON.get("hasPetOrServiceAnimal");
                        }
                        boolean hasPet = Boolean.TRUE.equals(petValue);
                        boolean hasServiceAnimal = Boolean.TRUE.equals(
                                victimJSON.get(DataConstants.VICTIMS_HAS_SERVICE_ANIMAL));

                        victims.add(new VictimProfile(firstName, lastName,
                                age, hasPet, hasServiceAnimal));
                    }
                    request.setVictims(victims);
                }

                requests.add(request);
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

        try (FileReader reader = new FileReader(DataConstants.ASSIGNMENT_FILE_NAME)) {
            JSONParser parser = new JSONParser();
            JSONArray AssignmentArray = (JSONArray) parser.parse(reader);

            for (Object object : AssignmentArray) {

                JSONObject assignmentJSON = (JSONObject) object;

                UUID assignmentId = UUID.fromString((String) assignmentJSON.get(DataConstants.ASSIGNMENT_ID));


                // Find the request associated with the assignment
                String requestString = (String) assignmentJSON.get(DataConstants.ASSIGNMENT_REQUEST_ID);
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

                AssignmentStatus status = AssignmentStatus.valueOf((String) assignmentJSON.get(DataConstants.ASSIGNMENT_STATUS));

                String arrivalText = (String) assignmentJSON.get(
                    DataConstants.ASSIGNMENT_REQUEST_ESTIMATED_ARRIVAL);

                LocalDateTime assignmentEstimatedArrivalTime = null;

                if (arrivalText != null) {
                    assignmentEstimatedArrivalTime = LocalDateTime.parse(arrivalText);
                }

                String completedAtString = (String) assignmentJSON.get(DataConstants.ASSIGNMENT_COMPLETED_AT);

                LocalDateTime assignmentCompletedAt = null;
                if (completedAtString != null) {
                    assignmentCompletedAt = LocalDateTime.parse(completedAtString);
                }

                ReliefAssignment assignment = new ReliefAssignment(
                    assignmentId,
                    assignmentRequest,
                    status,
                    assignmentEstimatedArrivalTime,
                    assignmentCompletedAt);

                // Find the volunteer associated with this assignment
                String volunteerIdString = (String) assignmentJSON.get(DataConstants.ASSIGNMENT_VOLUNTEER_USER_ID);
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

                // Restore the shelter selected for this assignment.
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

                assignments.add(assignment);
            }
        }
        catch(Exception e) {
            e.printStackTrace();
        }
        return assignments;
    }

    /**
     * Loads and returns the list of hurricanes events
     * @return the list of hurricane events
     */
    public ArrayList<HurricaneEvent> getHurricaneEvents() {

        ArrayList<HurricaneEvent> stormEvents = new ArrayList<>();

        try (FileReader reader = new FileReader(DataConstants.HURRICANE_EVENT_FILE_NAME)) {
            JSONParser parser = new JSONParser();
            JSONArray stormArray = (JSONArray) parser.parse(reader);

            for (Object object : stormArray) {

                JSONObject stormJSON = (JSONObject) object;

                UUID stormId = UUID.fromString((String) stormJSON.get(DataConstants.STORM_ID));
                String name = (String) stormJSON.get(DataConstants.STORM_NAME);
                int category = ((Number) stormJSON.get(DataConstants.STORM_CATEGORY)).intValue();
                StormType stormType = StormType.valueOf((String) stormJSON.get(DataConstants.STORM_TYPE));

                Location stormLocation = getLocation((JSONObject) stormJSON.get(DataConstants.STORM_LOCATION));

                HurricaneEvent hurricaneEvent = new HurricaneEvent(
                    stormId,
                    name,
                    category,
                    stormType,
                    stormLocation
                );

                stormEvents.add(hurricaneEvent);
            }
        }
        catch (Exception e) {
            e.printStackTrace();
        }

        return stormEvents;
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
}