package com.model;

import java.util.UUID;
import java.util.ArrayList;
import java.time.LocalDateTime;

/**
 * Stores information about a request for hurricane relief.
 *
 * @author Myra Walker
 */
public class ReliefRequest {

    private UUID requestId;
    private RequestType requestType;
    private Urgency urgency;
    private boolean animalAssistanceNeeded;
    private RequestStatus status;
    private LocalDateTime createdAt;
    private User user;
    private LocalDateTime estimatedArrival;
    private Location location;

    /**
     * Creates a relief request with all saved request information.
     *
     * @param requestId the unique identifier for the request
     * @param requestType the type of relief requested
     * @param urgency the urgency of the request
     * @param animalAssistanceNeeded whether animal assistance is needed
     * @param status the current request status
     * @param createdAt the date and time the request was created
     * @param victims the victims associated with the request
     * @param estimatedArrival the estimated arrival time for assistance
     * @param location the location of the request
     */
    public ReliefRequest(UUID requestId, 
        RequestType requestType,
        Urgency urgency, 
        boolean animalAssistanceNeeded,
        RequestStatus status, 
        LocalDateTime createdAt,
        User user, 
        LocalDateTime estimatedArrival,
        Location location) {

        this.requestId = requestId;
        this.requestType = requestType;
        this.urgency = urgency;
        this.animalAssistanceNeeded = animalAssistanceNeeded;
        this.status = status;
        this.createdAt = createdAt;
        this.user = user;
        this.estimatedArrival = estimatedArrival;
        this.location = location;
    }

    /**
     * Creates a new relief request using the information supplied by a user.
     *
     * @param requestType the type of relief requested
     * @param urgency the urgency of the request
     * @param animalAssistanceNeeded whether animal assistance is needed
     * @param victims the victims associated with the request
     * @param location the location of the request
     */
    public ReliefRequest(RequestType requestType, 
        Urgency urgency,
        boolean animalAssistanceNeeded,
        User user, 
        Location location) {

        this.requestType = requestType;
        this.urgency = urgency;
        this.animalAssistanceNeeded = animalAssistanceNeeded;
        this.user = user;
        this.location = location;
    }

    /**
     * Updates the status of the relief request.
     *
     * @param status the updated request status
     */
    public void updateStatus(RequestStatus status) {

    }

    public ArrayList<VictimProfile> getVictims(){
        return user.getVictims();
    }

    /**
     * Determines whether the relief request is a duplicate.
     *
     * @return true if the request is a duplicate, otherwise false
     */
    private boolean isDuplicate() {
        return false;
    }
}