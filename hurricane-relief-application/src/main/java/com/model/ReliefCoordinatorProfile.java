package com.model;
import java.util.List;

/**
 * The Relief Coordinator's profile and allows them to view relief requests,
 * create and update assignments and assign volunteers 
 * ReliefCoordinatorProfile
 * @author Dylan Patel
 */
public class ReliefCoordinatorProfile {
    
    /**
     * Creates the profile
     */
    public ReliefCoordinatorProfile(){
        System.out.println("Profile Created");
    }

    /**
     * returns the relief requests, allowing the coordinator to see them
     * @return
     */
    public List<ReliefRequest> viewReliefRequest() {
        return ReliefRequest.getInstance().getReliefRequests();
    }

    /**
     * Allows the creation of assignments for volunteers
     * @param request
     * @return
     */
    public ReliefAssignment createAssignment(ReliefRequest request){
        ReliefAssignment assignment = new ReliefAssignment(request)
    }

    /**
     * Assigns volunteers to assignments
     * @param assignment
     * @param volunteer
     */
    public void assignVolunteer(ReliefAssignment assignment, VolunteerProfile volunteer){
        System.out.println("Assigned volunteer");
    }

    /**
     * Updates assignments
     * @param assignment
     */
    public void updateAssignment(ReliefAssignment assignment){
        System.out.println("Updated assignment");
    }
}
