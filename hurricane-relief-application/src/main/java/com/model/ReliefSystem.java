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
        return null;
    }

    /**
     * Gets the relief requests associated with the current user.
     *
     * @return a list of the current user's relief requests
     */
    public ArrayList<ReliefRequest> getMyReliefRequests() {
        return new ArrayList<ReliefRequest>();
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