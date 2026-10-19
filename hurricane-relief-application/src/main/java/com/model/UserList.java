package com.model;

import java.util.ArrayList;
import java.util.UUID;

/**
 * Stores and manages the users in the Hurricane Relief app
 * 
 * @author Muhammad Yaqub
 * @author Myra Walker
 */
public class UserList {
    private static UserList userList;
    private ArrayList<User> users;

    /**
     * Hard coded users for testing, to be deleted
     * @return
     */
    private void userCheck(){
        addUser("Williams", "Brice", "WBRICE", UserType.VICTIM);
        addUser("Close", "Hipp", "CHIPP", UserType.VOLUNTEER);

    }
    /**
     * Creates an empty user list
     */
    private UserList() {
        //users = new ArrayList<User>();
        //userCheck();
        users = (new DataLoader()).getUsers();
    }
    

    /**
     * Returns the single UserList instance
     * 
     * @return the UserList instance
     */
    public static UserList getInstance() {
        if (userList == null) {
            userList = new UserList();
        }

        return userList;
    }

    /**
     * Finds a user by ID
     * 
     * @param userId the user ID
     * @return the matching user
     */
    public User getUser(UUID userId) {
        if(userId == null){
            return null;
        }
        for(User user: users){
            if(user.getUserId().equals(userId)){
                return user;
            }
        }
        return null;
    }

    /**
     * Finds a user by username
     * 
     * @param userName the username
     * @return the matching user
     */
    public User getUser(String userName) {
        if(userName == null){
            return null;
        }
        for(User user: users){
            if(user.getUserName().equalsIgnoreCase(userName)){
                return user;
            }
        }
        return null;
    }

    /**
     * Returns the volunteer users
     * 
     * @return the volunteer users
     */
    public ArrayList<User> getVolunteers() {
        ArrayList<User> volunteers = new ArrayList<User>();
        for(User user: users){
            if(user.getUserType() == UserType.VOLUNTEER){
                volunteers.add(user);
            }
        }
        return volunteers;
    }

    /**
     * Adds a user to the list
     * 
     * @param firstName the users first name
     * @param lastName the users last name
     * @param userName the users username
     * @param userType the users type
     * @return false until this method is implemented
     */
    public boolean addUser(String firstName, String lastName,
            String userName, UserType userType) {
            if(firstName == null || lastName == null || userName == null || userType == null || userName == null){
                return false;
            }
            if (getUser(userName) != null) {
                return false;
            }
            users.add(new User(UUID.randomUUID(), firstName, lastName, userName, userType));
            return true;
           }

           /**
            * Saves users to storage (DaterWriter)
            * 
            * @return false until this method is implemented
            */
           public boolean save() {
            return DataWriter.saveUsers(users);
           }
}