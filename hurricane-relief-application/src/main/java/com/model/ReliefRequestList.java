package com.model;

import java.util.ArrayList;
import java.util.UUID;

/**
 * Stores and manages relief requests in the app
 * 
 * @author Muhammad Yaqub
 */
public class ReliefRequestList {
    private static ReliefRequestList reliefRequestList;
    private ArrayList<ReliefRequest> reliefRequests;

    /**
     * Creates an empty relief request list
     */
    private ReliefRequestList() {
        reliefRequests = new ArrayList<ReliefRequest>();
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
     * @return the matching relief request
     */
    public ReliefRequest getReliefRequest(UUID requestId) {
        return null;
    }

    /**
     * Adds a relief request to the list
     * 
     * @param requestType the type of request
     * @param urgency the request urgency
     * @param animalAssistanceNeeded whether animal assistance is needed
     * @param victims the victims included in the request
     * @param location the request location
     * @return false until this method is implemented
     */
    public boolean addReliefRequest(RequestType requestType, Urgency urgency,
            boolean animalAssistanceNeeded, ArrayList<Victim> victims,
            Location location) {
                return false;
            }

            /**
             * Saves relief requests to storage
             * 
             * @return false until this method is implemented
             */
            public boolean save() {
                return false;
            }
}
