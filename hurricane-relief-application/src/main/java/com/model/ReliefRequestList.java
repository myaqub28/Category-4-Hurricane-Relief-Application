package com.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.UUID;

/**
 * Stores and manages relief requests in the app
 * 
 * @author Muhammad Yaqub
 * @author Myra Walker
 */
public class ReliefRequestList {
    private static ReliefRequestList reliefRequestList;
    private ArrayList<ReliefRequest> reliefRequests;

    /**
     * Loads relief requests from storage
     */
    private ReliefRequestList() {
        reliefRequests = new DataLoader().getReliefRequests();
    }

    /**
     * Returns the single reliefRequestList instance
     * 
     * @return the ReliefRequestList instance
     */
    public static ReliefRequestList getInstance() {
        if (reliefRequestList == null) {
            reliefRequestList = new ReliefRequestList();
        }

        return reliefRequestList;
    }

    /**
     * Returns all relief requests
     * 
     * @return the relief requests
     */
    public ArrayList<ReliefRequest> getReliefRequests() {
        return reliefRequests;
    }

    /**
     * Finds a relief request by ID
     * 
     * @param requestId the request ID
     * @return the matching relief request or null if not found
     */
    public ReliefRequest getReliefRequest(UUID requestId) {
        if(requestId == null) {
            return null;
        }

        for (ReliefRequest request : reliefRequests) {
            if (request != null && requestId.equals(request.getRequestId())) {
                return request;
            }
        }

        return null;
    }

    /**
     * Adds a relief request to the list
     * 
     * @param requestType the type of request
     * @param urgency the request urgency
     * @param animalAssistanceNeeded whether animal assistance is needed
     * @param user the user creating the request
     * @param location the request location
     * @return true if the request is added successfully, otherwise false
     */
    public boolean addReliefRequest(RequestType requestType, Urgency urgency,
            boolean animalAssistanceNeeded, User user, Location location) {
        return createReliefRequest(requestType, urgency,
                animalAssistanceNeeded, user, location,
                null, null, null, null) != null;
    }

    /**
     * Adds a request to the shared list and returns the created request.
     *
     * @return the new request, or null for invalid information
     */
    public ReliefRequest createReliefRequest(RequestType requestType,
            Urgency urgency, boolean animalAssistanceNeeded,
            User user, Location location, String contactPhone,
            String medicalNotes, String petName, String petType) {
        if (requestType == null || urgency == null
                || user == null || location == null) {
            return null;
        }

        ReliefRequest request = new ReliefRequest(requestType, urgency,
                animalAssistanceNeeded, user, location);
        request.setRequestDetails(contactPhone, medicalNotes, petName, petType);
        reliefRequests.add(request);
        return request;
    }

            /**
             * Saves relief requests to storage
             * 
             * @return true if relief requests are saved successfully otherwise false
             */
            public boolean save() {
                return DataWriter.saveReliefRequests(reliefRequests);
            }
    
    /**
     * Tests adding a relief request in memory
     * 
     * @param args command line arguments
     */
    public static void main(String[] args) {
        ReliefRequestList requestList = ReliefRequestList.getInstance();
        System.out.println("Loaded requests: " + requestList.getReliefRequests().size());

        User user = new User(UUID.randomUUID(), "Test", "User", "testuser",
                UserType.VICTIM);
        System.out.println("Requests before add: " 
                + requestList.getReliefRequests().size());
        boolean added = requestList.addReliefRequest(RequestType.FOOD, Urgency.MEDIUM,
                false, user, new Location(10, 20, "789 Test Street",
                                "SC", "Test Zone"));
        System.out.println("Test request added: " + added);
        System.out.println("Requests after add: " 
                + requestList.getReliefRequests().size());
        
        if (added) {
        ReliefRequest created = requestList.getReliefRequests().get(requestList.getReliefRequests().size() - 1);
        System.out.println("Request found by ID: " + (requestList.getReliefRequest(created.getRequestId()) == created));
        }
        System.out.println("Null ID returns null: " + (requestList.getReliefRequest(null) == null));
        System.out.println("Unknown ID returns null: " + (requestList.getReliefRequest(UUID.randomUUID()) == null));
    }
}
