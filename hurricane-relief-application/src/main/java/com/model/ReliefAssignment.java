package com.model;

import java.time.LocalDateTime;
import java.util.UUID;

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

    /**
     * Creates a relief assignment for a relief request.
     *
     * @param assignmentId the unique identifier for the assignment
     * @param reliefRequest the relief request associated with the assignment
     * @param status the current assignment status
     * @param estimatedArrival the estimated arrival time
     * @param completedAt the date and time the assignment was completed
     */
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

    /**
     * Returns the assignment ID.
     * 
     * @return the assignment ID
     */
    public UUID getAssignmentId() {
        return assignmentId;
    }
    /**
     * Updates the status of the relief assignment.
     *
     * @param status the updated assignment status
     */
    public void updateStatus(AssignmentStatus status) {

    }

    /**
     * Assigns a volunteer to the relief assignment.
     *
     * @param volunteer the volunteer assigned to the relief assignment
     */
    public void assignVolunteer(VolunteerProfile volunteer) {

    }

    /**
     * Updates the estimated arrival time for the relief assignment.
     *
     * @param arrival the updated estimated arrival time
     */
    public void updateEstimateArrival(LocalDateTime arrival) {

    }

    /**
     * Marks the relief assignment as completed.
     */
    public void completeAssignment() {

    }
}