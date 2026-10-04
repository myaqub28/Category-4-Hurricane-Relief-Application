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
    private ArrayList<Victim> victims;
    private LocalDateTime estimatedArrival;
    private Location location;

    public ReliefRequest(
        UUID requestId, 
        RequestType requestType,
        Urgency urgency, 
        boolean animalAssistanceNeeded,
        RequestStatus status, 
        LocalDateTime createdAt,
        ArrayList<Victim> victims, 
        LocalDateTime estimatedArrival,
        Location location) {

        this.requestId = requestId;
        this.requestType = requestType;
        this.urgency = urgency;
        this.animalAssistanceNeeded = animalAssistanceNeeded;
        this.status = status;
        this.createdAt = createdAt;
        this.victims = victims;
        this.estimatedArrival = estimatedArrival;
        this.location = location;
    }

    public ReliefRequest(
        RequestType requestType, 
        Urgency urgency,
        boolean animalAssistanceNeeded,
        ArrayList<Victim> victims, 
        Location location) {

        this.requestType = requestType;
        this.urgency = urgency;
        this.animalAssistanceNeeded = animalAssistanceNeeded;
        this.victims = victims;
        this.location = location;
    }

    public void updateStatus(RequestStatus status) {

    }

    private boolean isDuplicate() {
        return false;
    }
}