package com.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.UUID;

/**
 * Stores information about a relief assignment.
 *
 * @author Myra Walker
 * @author Dylan Patel
 */
public class ReliefAssignment {

    private UUID assignmentId;
    private ReliefRequest reliefRequest;
    private AssignmentStatus status;
    private LocalDateTime estimatedArrival;
    private LocalDateTime completedAt;
    private LocalDateTime updatedAt;
    private VolunteerProfile volunteer;
    private Shelter selectedShelter;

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
        this.updatedAt = completedAt;
    }
    /**
     * Grabs the Victim array from relief request (which grabs it from User)
     * @return
     */
    public ArrayList<VictimProfile> getVictims(){
        if (reliefRequest == null) {
            return new ArrayList<VictimProfile>();
        }
        return reliefRequest.getVictims();
    }
    /**
     * Updates the status of the relief assignment.
     *
     * @param status the updated assignment status
     */
    public void updateStatus(AssignmentStatus status) {
        if (status != null && this.status != status) {
            this.status = status;
            this.updatedAt = LocalDateTime.now();
        }
    }

    /**
     * Assigns a volunteer to the relief assignment and sets it with the enum
     *
     * @param volunteer the volunteer assigned to the relief assignment
     */
    public void assignVolunteer(VolunteerProfile volunteer) {
        this.volunteer = volunteer;
        updateStatus(AssignmentStatus.ASSIGNED);
    }

    /**
     * Records the shelter selected for this transportation assignment.
     *
     * @param shelter the shelter selected for the trip
     */
    public void setSelectedShelter(Shelter shelter) {
        this.selectedShelter = shelter;
    }

    /**
     * Returns the shelter selected for the trip.
     *
     * @return the shelter, or null if none has been selected
     */
    public Shelter getSelectedShelter() {
        return selectedShelter;
    }

    /**
     * Updates the estimated arrival time for the relief assignment.
     *
     * @param arrival the updated estimated arrival time
     */
    public void updateEstimateArrival(LocalDateTime arrival) {
        this.estimatedArrival = arrival;
    }

    /**
     * Marks the relief assignment as completed.
     *
     * @param completedAt the date and time of completion
     */
    public void completeAssignment(LocalDateTime completedAt) {
        updateStatus(AssignmentStatus.COMPLETED);
        this.completedAt = completedAt;
        this.updatedAt = completedAt;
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
     * Returns the status
     * 
     * @return the assignment status
     */
    public AssignmentStatus getStatus() {
        return status;
    }

    /**
     * Returns the estimated arrival time
     * 
     * @return the estimated arrival time
     */
    public LocalDateTime getEstimatedArrival() {
        return estimatedArrival;
    }

    /**
     * Returns the assignment completion
     * 
     * @return the completed at
     */
    public LocalDateTime getCompletedAt() {
        return completedAt;
    }

    /**
     * Returns the time of the most recent assignment status change.
     *
     * @return the last update time, or null if unknown
     */
    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    /**
     * Restores the saved assignment update timestamp.
     *
     * @param updatedAt the saved update time, or null if unknown
     */
    void restoreUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    /**
     * Restores the previous assignment information
     *
     * @param volunteer the previous volunteer
     * @param status the previous assignment status
     * @param updatedAt the previous update timestamp
     */
    void restoreAssignment(VolunteerProfile volunteer,
            AssignmentStatus status, LocalDateTime updatedAt) {

        this.volunteer = volunteer;
        this.status = status;
        this.updatedAt = updatedAt;
    }

    /**
     * Returns the volunteer
     * 
     * @return the volunteer
     */
    public VolunteerProfile getVolunteer() {
        return volunteer;
    }

    /**
     * returns relief request
     * @return
     */
    public ReliefRequest getReliefRequest(){
        return reliefRequest;
    }
}