package com.model;

import java.util.UUID;
import java.time.LocalDateTime;

/**
 * Stores information about a relief assignment.
 *
 * @author Myra Walker
 */
public class ReliefAssignment {

    private UUID assignmentId;
    private ReliefRequest reliefRequest;
    private AssignmentStatus status;
    private LocalDateTime estimatedArrival;
    private LocalDateTime completedAt;
    private VolunteerProfile volunteer;

    public ReliefAssignment(UUID assignmentId,
            ReliefRequest reliefRequest,
            AssignmentStatus status,
            LocalDateTime estimatedArrival,
            LocalDateTime completedAt) {

        this.assignmentId = assignmentId;
        this.reliefRequest = reliefRequest;
        this.status = status;
        this.estimatedArrival = estimatedArrival;
        this.completedAt = completedAt;
    }

    public void updateStatus(AssignmentStatus status) {

    }

    public void assignVolunteer(VolunteerProfile volunteer) {

    }

    public void updateEstimateArrival(LocalDateTime arrival) {

    }

    public void completeAssignment() {

    }
}