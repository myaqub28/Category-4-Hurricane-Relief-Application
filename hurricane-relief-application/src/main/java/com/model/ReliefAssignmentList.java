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
     * Creates an empty relief assignment list
     */
    private ReliefAssignmentList() {
        assignments = new ArrayList<ReliefAssignment>();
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
     * @return the matching relief assignment
     */
    public ReliefAssignment getAssignment(UUID assignmentId) {
        return null;
    }

    /**
     * Adds a relief assignment to the list
     * 
     * @param reliefRequest the related relief request
     * @param status the assignment status
     * @param estimatedArrival the estimated arrival time
     * @param completedAt when the assignment was completed
     * @return false until this method is implemented
     */
    public boolean addAssignment(ReliefRequest reliefRequest,
            AssignmentStatus status, LocalDateTime estimatedArrival,
            LocalDateTime completedAt) {
                return false;
            }

            /**
             * Saves relief assignments to storage
             * 
             * @return false until this method is implemented
             */
            public boolean save() {
                return false;
            }
}
