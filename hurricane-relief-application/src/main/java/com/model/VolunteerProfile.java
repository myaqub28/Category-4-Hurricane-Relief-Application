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

    private UUID userId;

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
     * @param request
     * @return
     */
    public ReliefAssignment createAssignment(ReliefRequest request){
        if(ReliefCoordinator){
            return new ReliefAssignment(UUID.randomUUID(), request, AssignmentStatus.AVAILABLE, request.getEstimatedArrival(), null);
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
            assignment.assignVolunteer(volunteer);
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
     * Adds victims to shelters along with checking if a victim has a pet and if its pet friendly
     * also increases occupancy count
     * @param shelter
     * @param victim
     * @return
     */
    public boolean addVictimToShelter(Shelter shelter, VictimProfile victim){
        if(ReliefCoordinator){
            if(victim.gethasPet() && !shelter.isPetFriendly()){
                System.out.println("Shelter does not accept pets");
                return false;
            }
            int count = shelter.getOccupancyCount()+1;
            if(count > shelter.getCapacity()){
                System.out.println("Not Enough Space in Shelter");
                return false;
            }
            shelter.updateOccupancy(count);
            return true;
        }
        System.out.println("Must be a Relief Coordinator to add people to Shelters");
        return false;
    }
    public boolean Pet(VictimProfile victim, boolean hasPet){
        if(ReliefCoordinator){
            victim.setPet(hasPet);
            return true;
        }
        System.out.println("Must be a Relief Coordinator to Set Pets");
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

    public UUID getUserId(){
        return userId;
    }

    /**
     * Sets the User's ID
     * @param userId
     */
    public void setUserId(UUID userId){
        this.userId = userId;
    }
}
