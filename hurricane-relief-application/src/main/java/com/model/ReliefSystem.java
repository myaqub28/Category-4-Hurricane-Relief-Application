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

    public ReliefSystem() {

    }

    public User signUp(String firstName, String lastName,
            String userName, UserType userType) {
        return null;
    }

    public User login(String userName) {
        return null;
    }

    public void logout() {

    }

    public ArrayList<Shelter> getNearbyShelters(Location location) {
        return new ArrayList<Shelter>();
    }

    public ArrayList<ReliefResource> getNearbyResources(Location location) {
        return new ArrayList<ReliefResource>();
    }

    public ReliefRequest createReliefRequest(RequestType requestType,
            Urgency urgency, boolean animalAssistanceNeeded,
            ArrayList<Victim> victims, Location location) {
        return null;
    }

    public ArrayList<ReliefRequest> getMyReliefRequests() {
        return new ArrayList<ReliefRequest>();
    }

    public ArrayList<ReliefAssignment> getMyAssignments() {
        return new ArrayList<ReliefAssignment>();
    }

    public ArrayList<EmergencyServiceContact> getEmergencyServiceContacts(
            Location location) {
        return new ArrayList<EmergencyServiceContact>();
    }

    public HurricaneEvent getHurricaneInformation() {
        return null;
    }

    public ArrayList<ReliefRequest> getReliefRequests() {
        return new ArrayList<ReliefRequest>();
    }

    public ReliefAssignment createAssignment(ReliefRequest request) {
        return null;
    }

    public void assignVolunteer(ReliefAssignment assignment,
            VolunteerProfile volunteer) {

    }
}