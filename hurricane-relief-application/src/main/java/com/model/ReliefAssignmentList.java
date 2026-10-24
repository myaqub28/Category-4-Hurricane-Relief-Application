package com.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.UUID;

/**
 * Stores and manages relief assignments in the app
 * 
 * @author Muhammad Yaqub
 */
public class ReliefAssignmentList {
    private static ReliefAssignmentList assignmentList;
    private ArrayList<ReliefAssignment> assignments;

    /**
     * Loads relief assignments from storage
     */
    private ReliefAssignmentList() {
        assignments = new DataLoader().getAssignments();
    }

    /**
     * Returns the single ReliefAssignmentList instance
     * 
     * @return the ReliefAssignmentList instance
     */
    public static ReliefAssignmentList getInstance() {
        if (assignmentList == null) {
            assignmentList = new ReliefAssignmentList();
        }

        return assignmentList;
    }

    /**
     * Returns all relief assignments
     * 
     * @return the relief assignments
     */
    public ArrayList<ReliefAssignment> getAssignments() {
        return assignments;
    }

    /**
     * Finds a relief assignment by ID
     * 
     * @param assignmentId the assignment ID
     * @return the matching relief assignment or null if not found
     */
    public ReliefAssignment getAssignment(UUID assignmentId) {
        if (assignmentId == null) {
            return null;
        }

        for (ReliefAssignment assignment : assignments) {
            if (assignment != null && assignmentId.equals(assignment.getAssignmentId())) {
                return assignment;
            }
        }

        return null;
    }
    
    /**
     * Adds a relief assignment to the list
     * 
     * @param reliefRequest the related relief request
     * @param status the assignment status
     * @param estimatedArrival the estimated arrival time or null if unknown
     * @param completedAt the time its completed at or null if not completed
     * @return true if the assignment is added and false if the request or status is null
     */
    public boolean addAssignment(ReliefRequest reliefRequest,
            AssignmentStatus status, LocalDateTime estimatedArrival,
            LocalDateTime completedAt) {
        if (reliefRequest == null || status == null) {
            return false;
        }

        ReliefAssignment assignment = new ReliefAssignment(UUID.randomUUID(),
                reliefRequest, status, estimatedArrival, completedAt);
        assignments.add(assignment);
        return true;
    }

            /**
             * Saves relief assignments to storage
             * 
             * @return true if assignments are saved successfully; otherwise false
             */
            public boolean save() {
                return DataWriter.saveAssignments(assignments);
            }
    
    /**
     * Tests adding assignments and rejecting missing required information
     * Uses in memory data only and doesnt write JSON files
     * 
     * @param args command line arguments
     */
    public static void main(String[] args) {
        ReliefAssignmentList list = ReliefAssignmentList.getInstance();
        System.out.println("Loaded assignments: " + list.getAssignments().size());
        User user = new User(UUID.randomUUID(), "Test", "User", "testuser", UserType.VICTIM);
        Location location = new Location(10, 20, "789 Test Street", "SC", "Test Zone");
        ReliefRequest request = new ReliefRequest(UUID.randomUUID(), RequestType.FOOD,
               Urgency.MEDIUM, false, RequestStatus.SUBMITTED, LocalDateTime.now(),
               user, null, location);
        int before = list.getAssignments().size();
        boolean added = list.addAssignment(request, AssignmentStatus.AVAILABLE, null, null);
        System.out.println("Assignments before add: " + before);
        System.out.println("Valid assignment added: " + added);
        System.out.println("Assignments after add: " + list.getAssignments().size());
        System.out.println("Count increased by one: " + (list.getAssignments().size() == before + 1));
        if (added) {
            ReliefAssignment created = list.getAssignments().get(list.getAssignments().size() - 1);
            System.out.println("Assignment found by ID: " + (list.getAssignment(created.getAssignmentId()) == created));
        }
        System.out.println("Null ID returns null: " + (list.getAssignment(null) == null));
        System.out.println("Unknown ID returns null: " + (list.getAssignment(UUID.randomUUID()) == null));
        int afterValidAdd = list.getAssignments().size();
        boolean nullRequestAdded = list.addAssignment(null, AssignmentStatus.AVAILABLE, null, null);
        boolean nullStatusAdded = list.addAssignment(request, null, null, null);
        System.out.println("Null request rejected: " + !nullRequestAdded);
        System.out.println("Null status rejected: " + !nullStatusAdded);
        System.out.println("Count unchanged after invalid attempts: " + (list.getAssignments().size() == afterValidAdd));
    }
}
