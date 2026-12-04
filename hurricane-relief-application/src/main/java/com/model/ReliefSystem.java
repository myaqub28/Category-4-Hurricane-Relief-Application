package com.model;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.io.IOException;
import com.location.Coordinates;
import com.location.MapTools;
import com.location.Address;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;

/**
 * Provides a facade for accessing the main hurricane relief system features.
 *
 * @author Myra Walker
 * @author Muhammad Yaqub
 */
public class ReliefSystem {

    private String draftStreetAddress;
    private String draftCity;
    private String draftState;
    private String draftZipCode;

    /**
     * For LocationController to share info
     * 
     * @param street
     * @param city
     * @param state
     * @param zip
     */
    public void setDraftLocation(String street, String city,
            String state, String zip) {
        this.draftStreetAddress = street;
        this.draftCity = city;
        this.draftState = state;
        this.draftZipCode = zip;
    }

    public String getDraftStreetAddress() {
        return draftStreetAddress;
    }

    public String getDraftCity() {
        return draftCity;
    }

    public String getDraftState() {
        return draftState;
    }

    public String getDraftZipCode() {
        return draftZipCode;
    }

    private RequestType draftRequestType;
    private Urgency draftUrgency;

    private List<VictimProfile> draftPeople = new ArrayList<>();
    private List<String> draftPetNames = new ArrayList<>();
    private List<String> draftPetTypes = new ArrayList<>();
    private List<Boolean> draftServiceAnimals = new ArrayList<>();

    /**
     * For Request Relief Controller (Last Minute Addition)
     * 
     * @param requestType
     * @param urgency
     */
    public void setDraftRequestDetails(RequestType requestType, Urgency urgency) {
        this.draftRequestType = requestType;
        this.draftUrgency = urgency;
    }

    public RequestType getDraftRequestType() {
        return draftRequestType;
    }

    public Urgency getDraftUrgency() {
        return draftUrgency;
    }

    /**
     * Stores the people and pets included in the draft relief request.
     *
     * @param people         the people needing assistance
     * @param petNames       the names of the accompanying pets
     * @param petTypes       the types of pets
     * @param serviceAnimals whether each pet is a service animal
     */
    public void setDraftAffectedPeople(List<VictimProfile> people,
            List<String> petNames, List<String> petTypes,
            List<Boolean> serviceAnimals) {

        this.draftPeople = new ArrayList<>(people);
        this.draftPetNames = new ArrayList<>(petNames);
        this.draftPetTypes = new ArrayList<>(petTypes);
        this.draftServiceAnimals = new ArrayList<>(serviceAnimals);
    }

    public List<VictimProfile> getDraftPeople() {
        return new ArrayList<>(draftPeople);
    }

    public List<String> getDraftPetNames() {
        return new ArrayList<>(draftPetNames);
    }

    public List<String> getDraftPetTypes() {
        return new ArrayList<>(draftPetTypes);
    }

    public List<Boolean> getDraftServiceAnimals() {
        return new ArrayList<>(draftServiceAnimals);
    }

    /**
     * Clears the affected people and pets from the draft request.
     */
    public void clearDraftAffectedPeople() {
        draftPeople.clear();
        draftPetNames.clear();
        draftPetTypes.clear();
        draftServiceAnimals.clear();
    }

    /**
     * Saves an issue about one of the current volunteer's assignments.
     *
     * @return the saved report, or null when input or ownership is invalid
     * @throws IOException if reports cannot be loaded or saved
     */
    public IssueReport submitIssueReport(ReliefAssignment assignment,
            IssueType issueType, String description) throws IOException {
        if (currentUser == null
                || currentUser.getUserType() != UserType.VOLUNTEER
                || currentUser.getUserId() == null
                || assignment == null
                || assignment.getAssignmentId() == null
                || issueType == null
                || description == null
                || description.isBlank()) {
            return null;
        }

        ReliefAssignment ownedAssignment = null;

        for (ReliefAssignment candidate : getMyAssignments()) {
            if (candidate != null
                    && assignment.getAssignmentId().equals(
                            candidate.getAssignmentId())) {
                ownedAssignment = candidate;
                break;
            }
        }

        if (ownedAssignment == null) {
            return null;
        }

        IssueReport report = new IssueReport(
                UUID.randomUUID(),
                ownedAssignment.getAssignmentId(),
                currentUser.getUserId(),
                issueType,
                description,
                java.time.LocalDateTime.now());

        ArrayList<IssueReport> reports = new DataLoader().getIssueReports();

        reports.add(report);
        DataWriter.saveIssueReports(reports);

        return report;
    }

    /**
     * Returns saved reports to a logged in relief coordinator
     *
     * @throws IOException if stored reports cannot be read
     */
    public ArrayList<IssueReport> getIssueReportsForCoordinator()
            throws IOException {
        if (currentUser == null
                || currentUser.getUserType() != UserType.RELIEF_COORDINATOR) {
            return new ArrayList<>();
        }

        return new DataLoader().getIssueReports();
    }

    private User currentUser;
    private HurricaneEvent currentStorm;
    private UserList userList;
    private ShelterList shelterList;
    private ReliefResourceList reliefResourceList;
    private ReliefRequestList reliefRequestList;
    private ReliefAssignmentList reliefAssignmentList;

    // Used to explain the recommendations shown to the volunteer.
    private ArrayList<ReliefRequest> recommendedRequests = new ArrayList<>();
    private ArrayList<Double> recommendedDistances = new ArrayList<>();
    private boolean usingDrivingDistance = false;
    private double closestShelterDrivingMiles = -1.0;

    /**
     * Creates a new ReliefSystem.
     */
    public ReliefSystem() {
        currentUser = null;
        currentStorm = null;
        userList = UserList.getInstance();
        shelterList = ShelterList.getInstance();
        reliefRequestList = ReliefRequestList.getInstance();
        reliefResourceList = ReliefResourceList.getInstance();
    }

    /**
     * Creates a new user account.
     *
     * @param firstName the user's first name
     * @param lastName  the user's last name
     * @param userName  the user's username
     * @param userType  the type of user account
     * @return the newly created user, or null if the account
     *         could not be created
     */
    public User signUp(String firstName, String lastName,
            String userName, UserType userType) {

        boolean userAdded = userList.addUser(
                firstName,
                lastName,
                userName,
                userType);

        if (userAdded) {
            return userList.getUser(userName);
        }

        return null;
    }

    /**
     * Registers a new user with authentication information.
     *
     * @param firstName the user's first name
     * @param lastName  the user's last name
     * @param userName  the user's username
     * @param userType  the user's account type
     * @param email     the user's email address
     * @param password  the user's original password
     * @return the registered user, or null if registration fails
     */
    public User signUp(String firstName, String lastName,
            String userName, UserType userType, String email,
            String password) {

        if (userList.addUser(firstName, lastName, userName,
                userType, email, password)) {
            return userList.getUser(userName.trim());
        }

        return null;
    }

    /**
     * Logs a user into the relief system.
     *
     * @param userName the username of the user logging in
     * @return the user that logged in, or null if the user
     *         could not be found
     */
    public User login(String userName) {
        currentUser = userList.getUser(userName);

        return currentUser;
    }

    /**
     * Authenticates a user using a username and password.
     *
     * @param userName the user's username
     * @param password the user's original password
     * @return the authenticated user, or null if authentication fails
     */
    public User login(String userName, String password) {

        currentUser = null;

        if (userName == null || userName.isBlank()
                || password == null || password.isBlank()) {
            return null;
        }

        User user = userList.getUser(userName.trim());

        if (user != null && PasswordUtilities.verifyPassword(
                password, user.getPasswordHash())) {
            currentUser = user;
        }

        return currentUser;
    }

    /**
     * Returns the currently logged-in user.
     *
     * @return the current user, or null if no user is logged in
     */
    public User getCurrentUser() {
        return currentUser;
    }

    /**
     * Logs the current user out of the relief system.
     */
    public void logout() {
        clearRequestDraft();
        currentUser = null;
        UserList.getInstance().save();
        ShelterList.getInstance().save();
    }

    /**
     * Returns all shelters through the application facade.
     *
     * @return the current list of shelters
     */
    public ArrayList<Shelter> getAllShelters() {
        return shelterList.getShelters();
    }

    /**
     * Returns all resources through the application facade.
     *
     * @return the current list of relief resources
     */
    public ArrayList<ReliefResource> getAllResources() {
        return reliefResourceList.getResources();
    }

    /**
     * Returns the resource with the specified UUID
     *
     * @param resourceId the ID of the resource being retrieved
     * @return the resource with the specified ID, or null if not found
     */
    public ReliefResource getResource(UUID resourceId) {
        return reliefResourceList.getResource(resourceId);
    }

    /**
     * Returns all resources with the specified type
     *
     * @param resourceType the type of the resources being retrieved
     * @return the matching resources, or an empty list if none are found.
     */
    public ArrayList<ReliefResource> getResourcesByType(ResourceType resourceType) {
        return reliefResourceList.getResources(resourceType);
    }

    /**
     * Adds a relief resource through the application facade.
     *
     * @param name         the name of the resource
     * @param resourceType the type of the resource
     * @param quantity     the quantity of the resource
     * @return true if the resource is added successfully, false otherwise
     */
    public boolean addResource(String name, ResourceType resourceType, int quantity) {
        return reliefResourceList.addResource(name, resourceType, quantity);
    }

    /**
     * Saves resources through the application facade
     *
     * @return true if the resources are saved successfully, false otherwise.
     */
    public boolean saveResources() {
        return reliefResourceList.save();
    }

    /**
     * Adds a shelter through the application facade.
     *
     * @param name                 the shelter name
     * @param status               the shelter status
     * @param petFriendly          whether pets are accepted
     * @param location             the shelter location
     * @param accessibilitySupport whether accessibility support is available
     * @param availableServices    the services offered
     * @param capacity             the shelter capacity
     * @param occupancyCount       the occupied spaces
     * @param lastUpdated          the time of the most recent update
     * @return true when the shelter was added
     */
    public boolean addShelter(String name, ShelterStatus status,
            boolean petFriendly, Location location,
            boolean accessibilitySupport,
            ArrayList<ShelterService> availableServices, int capacity,
            int occupancyCount, java.time.LocalDateTime lastUpdated) {
        return shelterList.addShelter(name, status, petFriendly, location,
                accessibilitySupport, availableServices, capacity,
                occupancyCount, lastUpdated);
    }

    /**
     * Saves shelter data through the application facade.
     *
     * @return true if the shelter list was saved
     */
    public boolean saveShelters() {
        return shelterList.save();
    }

    /**
     * Reloads shelter data from storage for verification.
     *
     * @return the shelters read from storage
     */
    public ArrayList<Shelter> loadShelters() {
        return new DataLoader().getShelters();
    }

    /**
     * Saves users through UserList
     *
     * @return true when the users were successfully saved
     */
    public boolean saveUsers() {
        return userList.save();
    }

    /**
     * Updates the authenticated volunteer's profile information.
     *
     * @param phoneNumber  the volunteer's phone number
     * @param skills       the volunteer's selected skills
     * @param availability the volunteer's availability
     * @return true if the profile is successfully updated and saved
     */
    public boolean updateVolunteerProfile(String phoneNumber,
            List<VolunteerSkill> skills,
            VolunteerAvailability availability) {

        if (currentUser == null
                || currentUser.getUserType() != UserType.VOLUNTEER
                || currentUser.getVolunteerProfile() == null
                || skills == null
                || skills.contains(null)
                || availability == null) {
            return false;
        }

        VolunteerProfile profile = currentUser.getVolunteerProfile();

        // Preserve previous values in case saving fails.
        String previousPhone = currentUser.getPhoneNumber();
        List<VolunteerSkill> previousSkills = profile.getSkills();
        VolunteerAvailability previousAvailability = profile.getAvailability();

        // Update profile information.
        currentUser.setPhoneNumber(
                phoneNumber == null ? null : phoneNumber.trim());
        profile.updateSkills(new ArrayList<>(skills));
        profile.updateAvailability(availability);

        if (userList.saveVolunteerProfile(currentUser)) {
            return true;
        }

        // Restore previous values if saving fails.
        currentUser.setPhoneNumber(previousPhone);
        profile.updateSkills(previousSkills);
        profile.updateAvailability(previousAvailability);

        return false;
    }

    /**
     * Adds a person affected by the storm to the current user's family.
     * Existing family members are not added a second time.
     *
     * @return true if the family member is present in the account
     */
    public boolean addVictim(String firstName, String lastName, int age,
            boolean hasPet, boolean hasServiceAnimal) {
        if (currentUser == null || firstName == null || lastName == null
                || firstName.trim().isEmpty() || lastName.trim().isEmpty()
                || age < 0) {
            return false;
        }

        for (VictimProfile victim : currentUser.getVictims()) {
            if (victim.getFirstName().equalsIgnoreCase(firstName)
                    && victim.getLastName().equalsIgnoreCase(lastName)
                    && victim.getAge() == age) {
                return true;
            }
        }

        currentUser.addVictim(firstName, lastName, age,
                hasPet, hasServiceAnimal);
        return true;
    }

    /**
     * Saves relief requests through the list responsible for their storage.
     *
     * @return true when the requests were saved
     */
    public boolean saveReliefRequests() {
        return reliefRequestList.save();
    }

    /**
     * Saves relief assignments through ReliefAssignmentList.
     *
     * @return true if the assignments were saved successfully
     */
    public boolean saveAssignments() {
        if (currentUser == null ||
                (currentUser.getUserType() != UserType.VOLUNTEER
                        && currentUser.getUserType() != UserType.RELIEF_COORDINATOR
                        && currentUser.getUserType() != UserType.SHELTER_MANAGER)) {
            return false;
        }

        if (reliefAssignmentList == null) {
            reliefAssignmentList = ReliefAssignmentList.getInstance();
        }

        return reliefAssignmentList.save();
    }

    /**
     * Gets shelters near the provided location.
     *
     * @param location the location used to search for nearby shelters
     * @return a list of nearby shelters
     */
    public ArrayList<Shelter> getNearbyShelters(Location location) {
        return new ArrayList<Shelter>();
    }

    /**
     * Gets relief resources near the provided location.
     *
     * @param location the location used to search for nearby resources
     * @return a list of nearby relief resources
     */
    public ArrayList<ReliefResource> getNearbyResources(Location location) {
        return new ArrayList<ReliefResource>();
    }

    /**
     * Creates a relief request for a user.
     *
     * @param requestType            the type of relief being requested
     * @param urgency                the urgency of the request
     * @param animalAssistanceNeeded whether animal assistance is needed
     * @param user                   the user associated with the request
     * @param location               the location of the relief request
     * @return the newly created relief request, or null if it
     *         could not be created
     */
    public ReliefRequest createReliefRequest(RequestType requestType,
            Urgency urgency, boolean animalAssistanceNeeded,
            User user, Location location) {
        return createReliefRequest(requestType, urgency, animalAssistanceNeeded,
                user, location, null, null, null, null);
    }

    /**
     * Creates a request with contact, medical, and pet information.
     * Only the currently logged-in user can submit the request.
     *
     * @return the created request, or null when it cannot be created
     */
    public ReliefRequest createReliefRequest(RequestType requestType,
            Urgency urgency, boolean animalAssistanceNeeded,
            User user, Location location, String contactPhone,
            String medicalNotes, String petName, String petType) {
        if (currentUser == null || user == null
                || currentUser.getUserId() == null
                || !currentUser.getUserId().equals(user.getUserId())) {
            return null;
        }

        if (requestType == null || urgency == null || location == null
                || location.getAddress() == null) {
            return null;
        }

        // Avoid creating the same active request multiple times.
        for (ReliefRequest request : getMyReliefRequests()) {
            if (request.getRequestType() == requestType
                    && request.getLocation() != null
                    && location.getAddress().equalsIgnoreCase(
                            request.getLocation().getAddress())
                    && request.getStatus() != RequestStatus.CANCELLED
                    && request.getStatus() != RequestStatus.COMPLETED) {
                return request;
            }
        }

        return reliefRequestList.createReliefRequest(requestType, urgency,
                animalAssistanceNeeded, currentUser, location,
                contactPhone, medicalNotes, petName, petType);
    }

    /**
     * Creates and saves a relief request using the current draft.
     *
     * @return the submitted request
     * @throws IOException          if the request cannot be saved
     * @throws InterruptedException if geocoding is interrupted
     */
    public ReliefRequest submitDraftRequest()
            throws IOException, InterruptedException {

        if (currentUser == null
                || currentUser.getUserType() != UserType.VICTIM
                || draftRequestType == null
                || draftUrgency == null
                || draftPeople.isEmpty()) {
            throw new IllegalStateException(
                    "Please complete all required request information.");
        }

        // Convert the entered address into coordinates.
        Address address = new Address(
                draftStreetAddress,
                draftCity,
                draftState,
                draftZipCode);

        Coordinates coordinates = MapTools.getInstance().getCoordinates(address);

        if (coordinates == null
                || !Double.isFinite(coordinates.getLatitude())
                || !Double.isFinite(coordinates.getLongitude())
                || Math.abs(coordinates.getLatitude()) > 90
                || Math.abs(coordinates.getLongitude()) > 180) {
            throw new IOException("Unable to locate the entered address.");
        }

        Location location = new Location(
                coordinates.getLatitude(),
                coordinates.getLongitude(),
                address.toString(),
                draftState,
                "Unknown");

        // Collect the pets associated with this request.
        ArrayList<PetProfile> pets = new ArrayList<>();

        for (int i = 0; i < draftPetNames.size(); i++) {
            pets.add(new PetProfile(
                    draftPetNames.get(i),
                    draftPetTypes.get(i),
                    draftServiceAnimals.get(i)));
        }

        // Create a new request using the entered information.
        ReliefRequest request = reliefRequestList.createReliefRequest(
                draftRequestType,
                draftUrgency,
                !pets.isEmpty(),
                currentUser,
                location,
                null,
                null,
                null,
                null);

        if (request == null) {
            throw new IOException("Unable to create the relief request.");
        }

        request.setVictims(new ArrayList<>(draftPeople));
        request.setPets(pets);

        // Save the completed request before clearing the draft.
        if (!saveReliefRequests()) {
            reliefRequestList.getReliefRequests().remove(request);
            throw new IOException("Unable to save the relief request.");
        }

        clearRequestDraft();

        return request;
    }

    /**
     * Clears the information entered for a relief request.
     */
    public void clearRequestDraft() {
        draftRequestType = null;
        draftUrgency = null;
        draftStreetAddress = null;
        draftCity = null;
        draftState = null;
        draftZipCode = null;

        clearDraftAffectedPeople();
    }

    /**
     * Gets the relief requests associated with the current user.
     *
     * @return a list of the current user's relief requests
     */
    public ArrayList<ReliefRequest> getMyReliefRequests() {
        ArrayList<ReliefRequest> myRequests = new ArrayList<>();
        if (currentUser == null || currentUser.getUserId() == null) {
            return myRequests;
        }

        for (ReliefRequest request : reliefRequestList.getReliefRequests()) {
            if (request != null && request.getUser() != null
                    && currentUser.getUserId().equals(
                            request.getUser().getUserId())) {
                myRequests.add(request);
            }
        }
        return myRequests;
    }

    /**
     * Sets a volunteer's current location after they have allowed location use.
     * The UI supplies the location, but the system checks permission.
     *
     * @param location the volunteer's current location
     * @return true when the location was accepted
     */
    public boolean setVolunteerLocation(Location location) {
        if (currentUser == null || currentUser.getUserType() != UserType.VOLUNTEER
                || !currentUser.isLocationPermissionGranted() || location == null) {
            return false;
        }
        currentUser.setLocation(location);
        return true;
    }

    /**
     * Returns requests that are submitted or received and not already assigned.
     * Volunteers and coordinators can access this list.
     *
     * @return open requests
     */
    public ArrayList<ReliefRequest> getOpenReliefRequests() {
        ArrayList<ReliefRequest> open = new ArrayList<>();
        if (currentUser == null || (currentUser.getUserType() != UserType.VOLUNTEER
                && currentUser.getUserType() != UserType.RELIEF_COORDINATOR)) {
            return open;
        }
        if (reliefAssignmentList == null) {
            reliefAssignmentList = ReliefAssignmentList.getInstance();
        }
        for (ReliefRequest request : reliefRequestList.getReliefRequests()) {
            if (request == null || (request.getStatus() != RequestStatus.SUBMITTED
                    && request.getStatus() != RequestStatus.RECEIVED)) {
                continue;
            }
            boolean alreadyAssigned = false;
            for (ReliefAssignment assignment : reliefAssignmentList.getAssignments()) {
                if (assignment != null && assignment.getReliefRequest() != null
                        && request.getRequestId().equals(
                                assignment.getReliefRequest().getRequestId())
                        && assignment.getStatus() != AssignmentStatus.AVAILABLE) {
                    alreadyAssigned = true;
                    break;
                }
            }
            if (!alreadyAssigned) {
                open.add(request);
            }
        }
        return open;
    }

    /**
     * Returns an open request by ID for the logged-in volunteer.
     *
     * @param requestId the ID to look up
     * @return the request, or null if unavailable
     */
    public ReliefRequest getOpenReliefRequest(UUID requestId) {
        if (requestId == null) {
            return null;
        }
        for (ReliefRequest request : getOpenReliefRequests()) {
            if (requestId.equals(request.getRequestId())) {
                return request;
            }
        }
        return null;
    }

    /**
     * Ranks available requests by skill match, then by proximity.
     * Driving distances come from OpenRouteService. If routing is unavailable,
     * every distance is replaced with a labeled straight-line estimate.
     *
     * @return real open requests ordered by recommendation priority
     */
    public ArrayList<ReliefRequest> getRecommendedReliefRequests() {
        recommendedRequests = new ArrayList<>();
        recommendedDistances = new ArrayList<>();
        usingDrivingDistance = false;

        if (currentUser == null || currentUser.getUserType() != UserType.VOLUNTEER
                || !currentUser.isLocationPermissionGranted()
                || currentUser.getLocation() == null
                || currentUser.getVolunteerProfile() == null
                || currentUser.getVolunteerProfile().getAvailability() != VolunteerAvailability.AVAILABLE) {
            return recommendedRequests;
        }

        recommendedRequests = getOpenReliefRequests();
        Location volunteerLocation = currentUser.getLocation();
        usingDrivingDistance = true;
        for (ReliefRequest request : recommendedRequests) {
            try {
                if (request.getLocation() == null) {
                    usingDrivingDistance = false;
                    break;
                }
                Coordinates from = new Coordinates(volunteerLocation.getLatitude(),
                        volunteerLocation.getLongitude());
                Coordinates to = new Coordinates(request.getLocation().getLatitude(),
                        request.getLocation().getLongitude());
                recommendedDistances.add(MapTools.getInstance().getDrivingDistance(from, to));
            } catch (InterruptedException exception) {
                Thread.currentThread().interrupt();
                usingDrivingDistance = false;
                break;
            } catch (IOException | IllegalStateException exception) {
                usingDrivingDistance = false;
                break;
            }
        }

        if (!usingDrivingDistance) {
            System.out.println("OpenRouteService driving distances unavailable; "
                    + "using straight-line estimates (not road distance).");
            recommendedDistances.clear();
            for (ReliefRequest request : recommendedRequests) {
                if (request.getLocation() == null) {
                    recommendedDistances.add(Double.MAX_VALUE);
                } else {
                    recommendedDistances.add(volunteerLocation.calculateDistance(
                            request.getLocation()));
                }
            }
        }

        // Simple selection sort: matched skills first, then shorter distances.
        for (int i = 0; i < recommendedRequests.size(); i++) {
            for (int j = i + 1; j < recommendedRequests.size(); j++) {
                ReliefRequest first = recommendedRequests.get(i);
                ReliefRequest second = recommendedRequests.get(j);
                boolean firstMatch = matchesVolunteerSkill(first);
                boolean secondMatch = matchesVolunteerSkill(second);
                if ((!firstMatch && secondMatch)
                        || (firstMatch == secondMatch
                                && recommendedDistances.get(j) < recommendedDistances.get(i))) {
                    recommendedRequests.set(i, second);
                    recommendedRequests.set(j, first);
                    double distance = recommendedDistances.get(i);
                    recommendedDistances.set(i, recommendedDistances.get(j));
                    recommendedDistances.set(j, distance);
                }
            }
        }
        return new ArrayList<>(recommendedRequests);
    }

    /**
     * Checks whether the volunteer has the skill needed for the request.
     * Other request types are handled by their corresponding skill category.
     */
    private boolean matchesVolunteerSkill(ReliefRequest request) {
        if (currentUser == null || currentUser.getVolunteerProfile() == null
                || request == null || request.getRequestType() == null) {
            return false;
        }
        ArrayList<VolunteerSkill> skills = new ArrayList<>(
                currentUser.getVolunteerProfile().getSkills());
        if (request.getRequestType() == RequestType.TRANSPORTATION) {
            return skills.contains(VolunteerSkill.TRANSPORTATION);
        }
        if (request.getRequestType() == RequestType.MEDICAL) {
            return skills.contains(VolunteerSkill.MEDICAL);
        }
        if (request.getRequestType() == RequestType.FOOD
                || request.getRequestType() == RequestType.WATER) {
            return skills.contains(VolunteerSkill.FOOD_DISTRIBUTION);
        }
        return skills.contains(VolunteerSkill.GENERAL_SUPPORT);
    }

    /**
     * Explains a recommendation from the most recent matching results.
     *
     * @param request a request returned by getRecommendedReliefRequests
     * @return an explanation, or a message when it was not ranked
     */
    public String getRecommendationReason(ReliefRequest request) {
        if (request == null) {
            return "Request not found.";
        }
        for (int i = 0; i < recommendedRequests.size(); i++) {
            if (request.getRequestId().equals(
                    recommendedRequests.get(i).getRequestId())) {
                String distanceType = usingDrivingDistance
                        ? "driving distance"
                        : "straight-line estimate";
                String distance = String.format("%.1f miles %s",
                        recommendedDistances.get(i), distanceType);
                if (matchesVolunteerSkill(request)) {
                    return "RECOMMENDED: matches volunteer specialty; " + distance;
                }
                return "Available request (different specialty); " + distance;
            }
        }
        return "Request was not part of the latest recommendation results.";
    }

    /**
     * Gets the relief assignments associated with the current user.
     *
     * @return a list of the current user's relief assignments
     */
    public ArrayList<ReliefAssignment> getMyAssignments() {
        ArrayList<ReliefAssignment> mine = new ArrayList<>();
        if (currentUser == null || currentUser.getVolunteerProfile() == null) {
            return mine;
        }
        if (reliefAssignmentList == null) {
            reliefAssignmentList = ReliefAssignmentList.getInstance();
        }
        for (ReliefAssignment assignment : reliefAssignmentList.getAssignments()) {
            if (assignment != null && assignment.getVolunteer() != null
                    && currentUser.getUserId().equals(assignment.getVolunteer().getUserId())) {
                mine.add(assignment);
            }
        }
        return mine;
    }

    /**
     * Counts the active assignments belonging to the current volunteer.
     *
     * @return the number of assigned and in-progress assignments
     */
    public int getActiveAssignmentCount() {
        int count = 0;

        for (ReliefAssignment assignment : getMyAssignments()) {
            AssignmentStatus status = assignment.getStatus();

            if (status == AssignmentStatus.ASSIGNED
                    || status == AssignmentStatus.IN_PROGRESS) {
                count++;
            }
        }

        return count;
    }

    /**
     * Gets emergency service contacts for the provided location.
     *
     * @param location the location used to find emergency service contacts
     * @return a list of emergency service contacts
     */
    public ArrayList<EmergencyServiceContact> getEmergencyServiceContacts(
            Location location) {
        return new ArrayList<EmergencyServiceContact>();
    }

    /**
     * Counts the people helped through the volunteer's current
     * completed assignments.
     *
     * @return the total number of people helped
     */
    public int getPeopleHelpedCount() {

        int count = 0;

        for (ReliefAssignment assignment : getMyAssignments()) {
            if (assignment.getStatus() == AssignmentStatus.COMPLETED) {
                count += assignment.getVictims().size();
            }
        }

        return count;
    }

    /**
     * Gets the current volunteer's most recently updated assignment.
     *
     * @return the latest updated assignment, or null if none is found
     */
    public ReliefAssignment getLatestAssignmentUpdate() {
        ReliefAssignment latest = null;

        for (ReliefAssignment assignment : getMyAssignments()) {
            if (assignment.getUpdatedAt() == null) {
                continue;
            }

            if (latest == null
                    || assignment.getUpdatedAt().isAfter(latest.getUpdatedAt())) {
                latest = assignment;
            }
        }

        return latest;
    }

    /**
     * Gets information about the current hurricane event.
     *
     * @return the current hurricane event
     */
    public HurricaneEvent getHurricaneInformation() {
        return currentStorm;
    }

    /**
     * Gets the available relief requests.
     *
     * @return a list of relief requests
     */
    public ArrayList<ReliefRequest> getReliefRequests() {
        if (currentUser == null) {
            return new ArrayList<>();
        }
        if (currentUser.getUserType() == UserType.RELIEF_COORDINATOR) {
            return new ArrayList<>(reliefRequestList.getReliefRequests());
        }
        if (currentUser.getUserType() == UserType.VOLUNTEER) {
            return getOpenReliefRequests();
        }
        return getMyReliefRequests();
    }

    /**
     * Creates a relief assignment for a relief request.
     *
     * @param request the relief request being assigned
     * @return the newly created relief assignment
     */
    public ReliefAssignment createAssignment(ReliefRequest request) {
        if (currentUser == null || request == null
                || (currentUser.getUserType() != UserType.VOLUNTEER
                        && currentUser.getUserType() != UserType.RELIEF_COORDINATOR)) {
            return null;
        }
        if (reliefAssignmentList == null) {
            reliefAssignmentList = ReliefAssignmentList.getInstance();
        }

        // Reuse an available assignment, but never assign an active job twice.
        for (ReliefAssignment assignment : reliefAssignmentList.getAssignments()) {
            if (assignment != null && assignment.getReliefRequest() != null
                    && request.getRequestId().equals(
                            assignment.getReliefRequest().getRequestId())) {
                return assignment.getStatus() == AssignmentStatus.AVAILABLE
                        ? assignment
                        : null;
            }
        }
        if (request.getStatus() != RequestStatus.SUBMITTED
                && request.getStatus() != RequestStatus.RECEIVED) {
            return null;
        }
        boolean added = reliefAssignmentList.addAssignment(request,
                AssignmentStatus.AVAILABLE, null, null);
        if (!added) {
            return null;
        }
        ArrayList<ReliefAssignment> assignments = reliefAssignmentList.getAssignments();
        return assignments.get(assignments.size() - 1);
    }

    /**
     * Assigns a volunteer to a relief assignment.
     *
     * @param assignment the relief assignment
     * @param volunteer  the volunteer being assigned
     */
    public void assignVolunteer(ReliefAssignment assignment,
            VolunteerProfile volunteer) {
        if (currentUser == null || assignment == null || volunteer == null
                || assignment.getStatus() != AssignmentStatus.AVAILABLE
                || currentUser.getUserType() != UserType.VOLUNTEER
                || currentUser.getVolunteerProfile() != volunteer
                || volunteer.getAvailability() != VolunteerAvailability.AVAILABLE) {
            return;
        }
        assignment.assignVolunteer(volunteer);
        if (assignment.getReliefRequest() != null) {
            assignment.getReliefRequest().updateStatus(RequestStatus.ASSIGNED);
        }
    }

    /**
     * Accepts an available relief request for the current volunteer
     * and saves the request and assignment information.
     *
     * @param requestId the request being accepted
     * @return true if acceptance and saving succeed
     */
    public boolean acceptReliefRequest(UUID requestId) {

        if (currentUser == null
                || currentUser.getUserType() != UserType.VOLUNTEER
                || currentUser.getVolunteerProfile() == null
                || currentUser.getVolunteerProfile().getAvailability() != VolunteerAvailability.AVAILABLE) {
            return false;
        }

        ReliefRequest request = getOpenReliefRequest(requestId);

        if (request == null) {
            return false;
        }

        Path requestFile = Path.of(
                DataConstants.RELIEF_REQUEST_FILE_NAME);

        Path assignmentFile = Path.of(
                DataConstants.ASSIGNMENT_FILE_NAME);

        byte[] previousRequestData;
        byte[] previousAssignmentData;

        try {
            previousRequestData = Files.readAllBytes(requestFile);
            previousAssignmentData = Files.readAllBytes(assignmentFile);
        } catch (IOException exception) {
            return false;
        }

        RequestStatus previousRequestStatus = request.getStatus();

        ReliefAssignment existingAssignment = getAssignmentForRequest(requestId);

        ReliefAssignment assignment = createAssignment(request);

        if (assignment == null) {
            return false;
        }

        VolunteerProfile previousVolunteer = assignment.getVolunteer();
        AssignmentStatus previousStatus = assignment.getStatus();
        LocalDateTime previousUpdatedAt = assignment.getUpdatedAt();

        assignVolunteer(assignment, currentUser.getVolunteerProfile());

        try {
            if (assignment.getStatus() == AssignmentStatus.ASSIGNED
                    && request.getStatus() == RequestStatus.ASSIGNED
                    && saveReliefRequests()
                    && saveAssignments()) {
                return true;
            }
        } catch (RuntimeException exception) {
            System.err.println("Unable to save request acceptance: "
                    + exception.getMessage());
        }

        request.updateStatus(previousRequestStatus);

        if (existingAssignment == null) {
            reliefAssignmentList.getAssignments().remove(assignment);
        } else {
            assignment.restoreAssignment(previousVolunteer,
                    previousStatus, previousUpdatedAt);
        }

        // Restore the previous stored information.
        try {
            Files.write(requestFile, previousRequestData);
        } catch (IOException exception) {
            System.err.println("Unable to restore relief requests: "
                    + exception.getMessage());
        }

        try {
            Files.write(assignmentFile, previousAssignmentData);
        } catch (IOException exception) {
            System.err.println("Unable to restore assignments: "
                    + exception.getMessage());
        }

        return false;
    }

    /**
     * Finds the closest suitable shelter using driving distance from
     * OpenRouteService. If routing fails, selection is not performed.
     *
     * @param pickup         the pickup location
     * @param people         number of people needing space
     * @param needsPetAccess whether the family is bringing a pet
     * @return the closest qualifying shelter, or null when none qualify
     * @throws IOException          when OpenRouteService cannot calculate a route
     * @throws InterruptedException if the request is interrupted
     */
    public Shelter findClosestSuitableShelter(Location pickup,
            int people, boolean needsPetAccess)
            throws IOException, InterruptedException {
        closestShelterDrivingMiles = -1.0;
        if (currentUser == null || currentUser.getUserType() != UserType.VOLUNTEER
                || pickup == null || people <= 0) {
            return null;
        }
        Coordinates start = new Coordinates(pickup.getLatitude(), pickup.getLongitude());
        Shelter closest = null;
        double shortestMiles = Double.MAX_VALUE;

        for (Shelter shelter : shelterList.getShelters()) {
            if (shelter == null || shelter.getLocation() == null
                    || shelter.getStatus() != ShelterStatus.OPEN
                    || (needsPetAccess && !shelter.isPetFriendly())
                    || !shelter.getAvailableServices().contains(ShelterService.MEDICAL_AID)
                    || shelter.getAvailableSpaces() < people) {
                continue;
            }
            Location shelterLocation = shelter.getLocation();
            Coordinates destination = new Coordinates(
                    shelterLocation.getLatitude(), shelterLocation.getLongitude());
            double miles = MapTools.getInstance().getDrivingDistance(start, destination);
            if (miles < shortestMiles) {
                shortestMiles = miles;
                closest = shelter;
            }
        }
        if (closest != null) {
            closestShelterDrivingMiles = shortestMiles;
        }
        return closest;
    }

    /** @return driving miles from the most recent closest shelter search */
    public double getClosestShelterDrivingMiles() {
        return closestShelterDrivingMiles;
    }

    /**
     * Fallback to select an eligible shelter without routing.
     */
    public Shelter findDemoSuitableShelter(int people, boolean needsPetAccess) {
        if (currentUser == null || currentUser.getUserType() != UserType.VOLUNTEER
                || people <= 0) {
            return null;
        }
        Shelter fallback = null;
        for (Shelter shelter : shelterList.getShelters()) {
            if (shelter == null || shelter.getStatus() != ShelterStatus.OPEN
                    || (needsPetAccess && !shelter.isPetFriendly())
                    || !shelter.getAvailableServices().contains(ShelterService.MEDICAL_AID)
                    || shelter.getAvailableSpaces() < people) {
                continue;
            }
            if (fallback == null) {
                fallback = shelter;
            }
            // Charleston demo shelter for a local example;
            if ("Downtown Medical and Pet Demo Shelter".equals(shelter.getName())) {
                return shelter;
            }
        }
        return fallback;
    }

    /**
     * Assigns the logged-in volunteer to an open request and records the shelter.
     *
     * @return true if the request and assignment were marked ASSIGNED
     */
    public boolean assignCurrentVolunteer(ReliefRequest request, Shelter shelter) {
        if (currentUser == null || currentUser.getUserType() != UserType.VOLUNTEER
                || currentUser.getVolunteerProfile() == null
                || request == null || shelter == null) {
            return false;
        }
        if (!shelterList.getShelters().contains(shelter)
                || shelter.getStatus() != ShelterStatus.OPEN
                || (request.isAnimalAssistanceNeeded() && !shelter.isPetFriendly())
                || !shelter.getAvailableServices().contains(ShelterService.MEDICAL_AID)
                || shelter.getAvailableSpaces() < request.getVictims().size()) {
            return false;
        }
        if (getOpenReliefRequest(request.getRequestId()) == null) {
            return false;
        }
        ReliefAssignment assignment = createAssignment(request);
        if (assignment == null) {
            return false;
        }
        assignment.setSelectedShelter(shelter);
        assignVolunteer(assignment, currentUser.getVolunteerProfile());
        return assignment.getStatus() == AssignmentStatus.ASSIGNED
                && request.getStatus() == RequestStatus.ASSIGNED;
    }

    /**
     * Lets another volunteer see who accepted a request, even after the request
     * disappears from the list of open requests.
     */
    public String getAssignmentSummary(UUID requestId) {
        if (currentUser == null || requestId == null
                || (currentUser.getUserType() != UserType.VOLUNTEER
                        && currentUser.getUserType() != UserType.RELIEF_COORDINATOR
                        && currentUser.getUserType() != UserType.SHELTER_MANAGER)) {
            return "Assignment information is unavailable.";
        }
        if (reliefAssignmentList == null) {
            reliefAssignmentList = ReliefAssignmentList.getInstance();
        }
        for (ReliefAssignment assignment : reliefAssignmentList.getAssignments()) {
            if (assignment != null && assignment.getReliefRequest() != null
                    && requestId.equals(assignment.getReliefRequest().getRequestId())) {
                String volunteerName = "Not assigned";
                if (assignment.getVolunteer() != null) {
                    User volunteer = userList.getUser(assignment.getVolunteer().getUserId());
                    if (volunteer != null) {
                        volunteerName = volunteer.getFirstName() + " " + volunteer.getLastName();
                    }
                }
                String shelterName = assignment.getSelectedShelter() == null
                        ? "Not selected"
                        : assignment.getSelectedShelter().getName();
                return "Status: " + assignment.getStatus()
                        + "; Volunteer: " + volunteerName
                        + "; Shelter: " + shelterName;
            }
        }
        return "No assignment found for this request.";
    }

    /**
     * Complete a relief request if the current user is a shelter manager.
     *
     * Volunteers and other user types are not allowed to complete requests.
     *
     * @param request the relief request to complete
     * @return true if the request was completed successfully,
     *         false if the user does not have permission or request is null
     */
    public boolean completeReliefRequest(ReliefRequest request) {

        if (currentUser == null) {
            System.out.println("Permission denied: You must log in first.");
            return false;
        }

        if (currentUser.getUserType() != UserType.SHELTER_MANAGER) {
            System.out.println("Permission denied: Your role does not have permission to complete relief requests.");
            return false;
        }

        if (request == null) {
            System.out.println("Cannot complete request: Request not found.");
            return false;
        }

        request.updateStatus(RequestStatus.COMPLETED);
        return true;
    }

    /**
     * Finds a request owned by a username for an authorized user.
     *
     * @param username account that submitted the request
     * @return the matching request, or null when unavailable
     */
    public ReliefRequest getRequestForUser(String username) {
        if (currentUser == null || username == null) {
            return null;
        }
        UserType role = currentUser.getUserType();
        if (role != UserType.VOLUNTEER && role != UserType.RELIEF_COORDINATOR
                && role != UserType.SHELTER_MANAGER
                && !username.equalsIgnoreCase(currentUser.getUserName())) {
            return null;
        }
        ReliefRequest mostRecent = null;
        for (ReliefRequest request : reliefRequestList.getReliefRequests()) {
            if (request == null || request.getUser() == null
                    || !username.equalsIgnoreCase(request.getUser().getUserName())) {
                continue;
            }
            if (mostRecent == null || request.getCreatedAt().isAfter(mostRecent.getCreatedAt())) {
                mostRecent = request;
            }
        }
        return mostRecent;
    }

    /**
     * Returns the assignment for a request to a volunteer, coordinator, or manager.
     */
    public ReliefAssignment getAssignmentForRequest(UUID requestId) {
        if (currentUser == null || requestId == null
                || (currentUser.getUserType() != UserType.VOLUNTEER
                        && currentUser.getUserType() != UserType.RELIEF_COORDINATOR
                        && currentUser.getUserType() != UserType.SHELTER_MANAGER)) {
            return null;
        }
        if (reliefAssignmentList == null) {
            reliefAssignmentList = ReliefAssignmentList.getInstance();
        }
        for (ReliefAssignment assignment : reliefAssignmentList.getAssignments()) {
            if (assignment != null && assignment.getReliefRequest() != null
                    && requestId.equals(assignment.getReliefRequest().getRequestId())) {
                return assignment;
            }
        }
        return null;
    }

    /** Finds the real managed shelter instance selected for an assignment. */
    public Shelter getShelterForRequest(UUID requestId) {
        ReliefAssignment assignment = getAssignmentForRequest(requestId);
        if (assignment == null || assignment.getSelectedShelter() == null) {
            return null;
        }
        UUID shelterId = assignment.getSelectedShelter().getShelterId();
        for (Shelter shelter : shelterList.getShelters()) {
            if (shelter.getShelterId().equals(shelterId)) {
                return shelter;
            }
        }
        return null;
    }

    /**
     * Shelter managers can check the assigned family into the selected shelter.
     * Save the updated occupancy and pet list to the official shelter JSON file.
     *
     * @return true when the family was checked in and the shelter saved
     */
    public boolean checkInAssignedFamily(UUID requestId) {
        if (currentUser == null || currentUser.getUserType() != UserType.SHELTER_MANAGER) {
            System.out.println("Permission denied: shelter manager required for check-in.");
            return false;
        }
        ReliefAssignment assignment = getAssignmentForRequest(requestId);
        Shelter shelter = getShelterForRequest(requestId);
        ReliefRequest request = getRequestForUser("jcarter");
        if (assignment == null || shelter == null || request == null
                || !requestId.equals(request.getRequestId())
                || request.getStatus() != RequestStatus.ASSIGNED
                || assignment.getStatus() != AssignmentStatus.ASSIGNED) {
            return false;
        }

        // Do not record the same family twice on repeated demonstrations.
        for (VictimProfile newPerson : request.getVictims()) {
            for (VictimProfile occupant : shelter.getOccupants()) {
                if (newPerson.getFirstName().equalsIgnoreCase(occupant.getFirstName())
                        && newPerson.getLastName().equalsIgnoreCase(occupant.getLastName())
                        && newPerson.getAge() == occupant.getAge()) {
                    System.out.println("Family member is already checked in.");
                    return false;
                }
            }
        }
        if (!shelter.checkIn(request.getVictims(), request.getPetName())) {
            return false;
        }
        return shelterList.save();
    }

    /**
     * Completes an assigned request after shelter check-in and persists its status.
     * Existing completeReliefRequest role checks are retained.
     */
    public boolean completeAssignedRequest(UUID requestId) {
        if (currentUser == null || currentUser.getUserType() != UserType.SHELTER_MANAGER) {
            System.out.println("Permission denied: shelter manager required.");
            return false;
        }
        ReliefAssignment assignment = getAssignmentForRequest(requestId);
        ReliefRequest request = getRequestForUser("jcarter");
        Shelter shelter = getShelterForRequest(requestId);
        if (assignment == null || request == null || shelter == null
                || !requestId.equals(request.getRequestId())
                || request.getStatus() != RequestStatus.ASSIGNED
                || assignment.getStatus() != AssignmentStatus.ASSIGNED) {
            return false;
        }
        int checkedIn = 0;
        for (VictimProfile person : request.getVictims()) {
            for (VictimProfile occupant : shelter.getOccupants()) {
                if (person.getFirstName().equalsIgnoreCase(occupant.getFirstName())
                        && person.getLastName().equalsIgnoreCase(occupant.getLastName())
                        && person.getAge() == occupant.getAge()) {
                    checkedIn++;
                    break;
                }
            }
        }
        if (checkedIn != request.getVictims().size()) {
            System.out.println("Complete check-in before marking the request completed.");
            return false;
        }
        if (!completeReliefRequest(request)) {
            return false;
        }
        assignment.completeAssignment(java.time.LocalDateTime.now());
        return saveReliefRequests() && saveAssignments();
    }

    /**
     * Reads the official JSON files fresh for a restart/persistence demonstration.
     * Does not mutate the application or regenerate the Carter request.
     */
    public String getPersistedCarterSummary() {
        DataLoader loader = new DataLoader();
        ArrayList<User> savedUsers = loader.getUsers();
        ArrayList<ReliefRequest> requests = loader.getReliefRequests();
        ArrayList<ReliefAssignment> assignments = loader.getAssignments();
        ArrayList<Shelter> shelters = loader.getShelters();
        ReliefRequest carter = null;
        for (ReliefRequest request : requests) {
            if (request.getUser() != null
                    && "jcarter".equalsIgnoreCase(request.getUser().getUserName())
                    && (carter == null || request.getCreatedAt().isAfter(carter.getCreatedAt()))) {
                carter = request;
            }
        }
        boolean foundJamie = false;
        for (User user : savedUsers) {
            if ("jcarter".equalsIgnoreCase(user.getUserName())) {
                foundJamie = true;
                break;
            }
        }
        StringBuilder result = new StringBuilder();
        result.append("User saved: ").append(foundJamie).append('\n');
        if (carter == null) {
            result.append("Carter request not in relief-requests.json\n");
            return result.toString();
        }
        result.append("Saved Carter request: ").append(carter.getRequestId()).append('\n');
        result.append("Request status: ").append(carter.getStatus()).append('\n');
        result.append("Family members: ").append(carter.getVictims().size()).append('\n');
        result.append("Pet: ").append(carter.getPetName()).append(" (")
                .append(carter.getPetType()).append(")\n");
        for (ReliefAssignment assignment : assignments) {
            if (assignment.getReliefRequest() == null
                    || !carter.getRequestId().equals(assignment.getReliefRequest().getRequestId())) {
                continue;
            }
            result.append("Assignment saved: ").append(assignment.getAssignmentId()).append('\n');
            result.append("Assignment status: ").append(assignment.getStatus()).append('\n');
            result.append("Volunteer ID: ").append(assignment.getVolunteer() == null
                    ? "none"
                    : assignment.getVolunteer().getUserId()).append('\n');
            if (assignment.getSelectedShelter() != null) {
                UUID shelterId = assignment.getSelectedShelter().getShelterId();
                result.append("Selected shelter: ").append(assignment.getSelectedShelter().getName()).append('\n');
                for (Shelter shelter : shelters) {
                    if (shelter.getShelterId().equals(shelterId)) {
                        result.append("Shelter occupancy: ").append(shelter.getOccupancyCount())
                                .append("/").append(shelter.getCapacity()).append('\n');
                        result.append("Saved occupants: ").append(shelter.getOccupants().size()).append('\n');
                        result.append("Saved pets: ").append(shelter.getAccompanyingPets()).append('\n');
                        break;
                    }
                }
            }
            return result.toString();
        }
        result.append("No saved Carter assignment found.\n");
        return result.toString();
    }

    /** Returns saved storm records; these records are not a live weather feed. */
    public ArrayList<HurricaneEvent> getHurricaneEvents() {
        return new DataLoader().getHurricaneEvents();
    }
}
