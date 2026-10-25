package com.model;

import java.util.ArrayList;

/**
 * Provides a facade for accessing the main hurricane relief system features.
 *
 * @author Myra Walker
 */
public class ReliefSystem {

    private User currentUser;
    private HurricaneEvent currentStorm;
    private UserList userList;
    private ShelterList shelterList;
    private ReliefResourceList reliefResourceList;
    private ReliefRequestList reliefRequestList;
    private ReliefAssignmentList reliefAssignmentList;

    /**
     * Creates a new ReliefSystem.
     */
    public ReliefSystem() {
        currentUser = null;
        currentStorm = null;
        userList = UserList.getInstance();
        shelterList = ShelterList.getInstance();
        reliefRequestList = ReliefRequestList.getInstance();
    }

    /**
     * Creates a new user account.
     *
     * @param firstName the user's first name
     * @param lastName the user's last name
     * @param userName the user's username
     * @param userType the type of user account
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
     * Logs the current user out of the relief system.
     */
    public void logout() {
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
     * Adds a shelter through the application facade.
     *
     * @param name the shelter name
     * @param status the shelter status
     * @param petFriendly whether pets are accepted
     * @param location the shelter location
     * @param accessibilitySupport whether accessibility support is available
     * @param availableServices the services offered
     * @param capacity the shelter capacity
     * @param occupancyCount the occupied spaces
     * @param lastUpdated the time of the most recent update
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
     * Saves users through UserList. User persistence is still unfinished
     * until DataWriter.saveUsers() is implemented by the team.
     *
     * @return true when the users were successfully saved
     */
    public boolean saveUsers() {
        return userList.save();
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
     * @param requestType the type of relief being requested
     * @param urgency the urgency of the request
     * @param animalAssistanceNeeded whether animal assistance is needed
     * @param user the user associated with the request
     * @param location the location of the relief request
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
     * Gets the relief assignments associated with the current user.
     *
     * @return a list of the current user's relief assignments
     */
    public ArrayList<ReliefAssignment> getMyAssignments() {
        return new ArrayList<ReliefAssignment>();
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
        return new ArrayList<ReliefRequest>();
    }

    /**
     * Creates a relief assignment for a relief request.
     *
     * @param request the relief request being assigned
     * @return the newly created relief assignment
     */
    public ReliefAssignment createAssignment(ReliefRequest request) {
        return null;
    }

    /**
     * Assigns a volunteer to a relief assignment.
     *
     * @param assignment the relief assignment
     * @param volunteer the volunteer being assigned
     */
    public void assignVolunteer(ReliefAssignment assignment,
            VolunteerProfile volunteer) {

    }
}