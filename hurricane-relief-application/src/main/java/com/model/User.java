package com.model;

import java.util.UUID;
import java.util.ArrayList;

/**
 * 
 * User.java
 * This will represent all the User types which will fall
 * under Victim, Relief Coordinator or Volunteer
 * @author Dylan Patel
 */

public class User {

    private UUID userId;
    private String firstName;
    private String lastName;
    private String userName;
    private UserType userType;
    private Location location;
    private boolean locationPermissionGranted;
    private VictimProfile victimProfile;
    private VolunteerProfile volunteerProfile;
    private ReliefCoordinatorProfile reliefCoordinatorProfile;
    private ArrayList<VictimProfile> victims = new ArrayList<VictimProfile>();


    /**
     * Creates user with ID and puts them in the list, location is automatically set to false 
     * @param userId
     * @param firstName
     * @param lastName
     * @param userName
     * @param userType
     */
    public User(UUID userId, String firstName, String lastName, String userName, UserType userType){
        this.userId = userId;
        this.firstName = firstName; 
        this.lastName = lastName;
        this.userName = userName;
        this.userType = userType;
        this.locationPermissionGranted = false;
        this.victims = new ArrayList<VictimProfile>();

    }

    /**
     * Creates a basic user with there info
     * @param firstName
     * @param lastName
     * @param userName
     * @param userType
     */
    public User(String firstName, String lastName, String userName, UserType userType){
        this.firstName = firstName; 
        this.lastName = lastName;
        this.userName = userName;
        this.userType = userType;

    }

    /**
     * Changes user type
     * @param userType
     */
    public void switchUserType(UserType userType){
        this.userType = userType;
    }

    /**
     * Sets it so user can allow location
     * @param locationPermissionGranted
     */
    public void setLocationPermissionGranted(boolean locationPermissionGranted){
        this.locationPermissionGranted = locationPermissionGranted;
    }

    /**
     * adds a victim to the list and connects to VictimProfile
     * @param firstName
     * @param lastName
     * @param age
     * @param hasPetOrServiceAnimal
     */
    public void addVictim(String firstName, String lastName, int age, boolean hasPet, boolean hasServiceAnimal){
        VictimProfile victim = new VictimProfile(firstName, lastName, age, hasPet, hasServiceAnimal);
        victims.add(victim);
    }

    public void setLocation(Location location){
        this.location = location;
    }

    /**    (non-Javadoc)
     * temporary toString for testing
     * @see java.lang.Object#toString()
     */
    public String toString(){
        return "User: "+ firstName + " "+ lastName + "\n" + "Username: "+ userName + "\n"
        + "UUID: "+ userId + "\n" + "Location Permission: " + locationPermissionGranted  + "\n"
        + "Location: "+ location + "\n" + "Amount of Victims: "+ victims.size();
    }

    /**
     * Accessor methods
     * @return
     */
    public ArrayList<VictimProfile> getVictims(){
        return victims;
    }

    public UUID getUserId(){
        return userId;
    }

    public String getFirstName(){
        return firstName;
    }

    public String getLastName(){
        return lastName;
    } 

    public String getUserName(){
        return userName;
    }

    public UserType getUserType(){
        return userType;
    }

    public boolean isLocationPermissionGranted(){
        return locationPermissionGranted;
    }

    public VictimProfile getVictimProfile(){
        return victimProfile;
    }

    public VolunteerProfile getVolunteerProfile(){
        return volunteerProfile;
    }

    public ReliefCoordinatorProfile getReliefCoordinatorProfile(){
        return reliefCoordinatorProfile;
    }

    public Location getLocation(){
        return location;
    }

    /**
     * sets victim profile
     * @param victimProfile
     */
    public void setVictimProfile(VictimProfile victimProfile){
        this.victimProfile = victimProfile;
    }
    /**
     * sets volunteer profile
     * @param volunteerProfile
     */
    public void setVolunteerProfile(VolunteerProfile volunteerProfile){
        this.volunteerProfile = volunteerProfile;
        volunteerProfile.setUserId(userId);
    }
}