

import java.util.UUID;
import java.util.ArrayList;

/**
 * 
 * User.java
 * This will represent all the User types which will fall
 * under Victim, Relief Coordinator or Volunteer
 */

public class User {

    private UUID userId;
    private String firstName;
    private String lastName;
    private String userName;
    private UserType userType;
    private boolean locationPermissionGranted;
    private VictimProfile victimProfile;
    private VolunteerProfile volunteerProfile;
    private ReliefCoordinatorProfile reliefCoordinatorProfile;


    /**
     * Creates user with ID and info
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
     * adds a victim to the list
     * @param firstName
     * @param lastName
     * @param age
     * @param hasPetOrServiceAnimal
     */
    public void addVictim(String firstName, String lastName, int age, boolean hasPetOrServiceAnimal){
        Victim victim = new Victim("Williams", "Brice", 34, false);
        victims.add(victim);
    }

    /**
     * returns the victim list
     * @return
     */
    public ArrayList<Victim> getVictims(){
        return victims;
    }

}
