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

    }

    /**
     * Creates a new user account.
     *
     * @param firstName the user's first name
     * @param lastName the user's last name
     * @param userName the user's username
     * @param userType the type of user account
     * @return the newly created user
     */
    public User signUp(String firstName, String lastName,
            String userName, UserType userType) {
        return null;
    }

    /**
     * Logs a user into the relief system.
     *
     * @param userName the username of the user logging in
     * @return the user that logged in
     */
    public User login(String userName) {
        return null;
    }

    /**
     * Logs the current user out of the relief system.
     */
    public void logout() {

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
     * Creates a new relief request.
     *
     * @param requestType the type of relief being requested
     * @param urgency the urgency of the request
     * @param animalAssistanceNeeded whether animal assistance is needed
     * @param victims the victims associated with the request
     * @param location the location of the relief request
     * @return the newly created relief request
     */
    public ReliefRequest createReliefRequest(RequestType requestType,
            Urgency urgency, boolean animalAssistanceNeeded,
            ArrayList<Victim> victims, Location location) {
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
        return null;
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