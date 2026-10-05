package com.model;
import java.util.List;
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

    /**
     * Creates the profile with the skills and availability that the volunteer has
     * @param skills
     * @param availability
     */
    public VolunteerProfile(List<VolunteerSkill> skills, VolunteerAvailability availability){
        this.skills = skills;
        this.availability = availability;
        this.assignments = new ArrayList<ReliefAssignment>();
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
     * Accessors
     * @return
     */
    public List<VolunteerSkill> getSkills(){
        return skills;
    }

    public VolunteerAvailability getAvailability(){
        return availability;
    }
}
