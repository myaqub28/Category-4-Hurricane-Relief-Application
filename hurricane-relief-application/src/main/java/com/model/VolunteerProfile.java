package com.model;
import java.util.List;
import java.util.UUID;
import java.util.ArrayList;

/**
 * This is the volunteers profile and shows skills and availability
 * VolunteerProfile
 * @author Dylan Patel
 */
public class VolunteerProfile {
    
    private List<VolunteerSkill> skills;
    private VolunteerAvailability availability;
    private List<ReliefAssignment> assignments;
    private boolean ReliefCoordinator;
    private boolean status;

    /**
     * Creates the profile with the skills and availability that the volunteer has
     * and if a Volunteer is a Relief Coordinator
     * @param skills
     * @param availability
     * @param ReliefCoordinator
     */
    public VolunteerProfile(List<VolunteerSkill> skills, VolunteerAvailability availability, boolean ReliefCoordinator){
        this.skills = skills;
        this.availability = availability;
        this.assignments = new ArrayList<ReliefAssignment>();
        this.ReliefCoordinator = ReliefCoordinator;
    }

    /**
     * updates volunteers skills
     * @param skills
     */
    public void updateSkills(List<VolunteerSkill> skills){
        this.skills = skills;
    }

    /**
     * updates volunteers availability
     * @param availability
     */
    public void updateAvailability(VolunteerAvailability availability){
        this.availability = availability;
    }
    /**
     * returns and shows the volunteers assignments
     * @return
     */
    public List<ReliefAssignment> viewAssignments(){
        return assignments;
    }

    /**
     * Sets if a Volunteer if a Relief Coordinator
     * which allows certain things such as creating and updating assignments
     * @param ReliefCoordinator
     */
    public void setReliefCoordinator(boolean ReliefCoordinator){
        this.ReliefCoordinator = ReliefCoordinator;
        
    }

    /**
     * returns the relief requests list, allowing the coordinator to see them
     * @return
     */
    public List<ReliefRequest> viewReliefRequests(){
        if(ReliefCoordinator){
            return ReliefRequestList.getInstance().getReliefRequests();
        }
        System.out.println("Must be a ReliefCoordinator to see Relief Requests");
        return null;
    }

    /**
     * Allows the creation of assignments for volunteers
     *  WIP for UUID, ETA and completedAt
     * @param request
     * @return
     */
    public ReliefAssignment createAssignment(ReliefRequest request){
        if(ReliefCoordinator){
            return new ReliefAssignment(null, request, AssignmentStatus.AVAILABLE, null, null);
        }
        System.out.println("Must be a Relief Coordinator to create Assignments");
        return null;
    }

    /**
     * Assigns volunteers to assignments
     * @param assignment
     * @param volunteer
     */
    public boolean assignVolunteer(ReliefAssignment assignment, VolunteerProfile volunteer){
        if(ReliefCoordinator){
            volunteer.assignments.add(assignment);
            return true;
        }
        return false;
    }
    
    /**
     *  Updates assignments (also checks if there is an assignment)
     * @param assignment
     * @param status
     * @return
     */
     
    public boolean updateAssignment(ReliefAssignment assignment, AssignmentStatus status){
        if(ReliefCoordinator){
            if(assignment == null){
                System.out.println("No Assignments Currently");
                return false;
            }
            assignment.updateStatus(status);
            return ReliefAssignmentList.getInstance().save();
        }
        System.out.println("Must be a Relief Coordinator to update Assignments");
        return false;
    }

    /**
     * Accessors
     * @return
     */
    public List<VolunteerSkill> getSkills(){
        return skills;
    }

    public VolunteerAvailability getAvailability(){
        return availability;
    }

    public boolean getReliefCoordinator(){
        return ReliefCoordinator;
    }
}
