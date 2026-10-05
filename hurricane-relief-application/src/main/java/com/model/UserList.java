package com.model;

import java.util.ArrayList;
import java.util.UUID;

/**
 * Stores and manages the users in the Hurricane Relief app
 * 
 * @author Muhammad Yaqub
 */
public class UserList {
    private static UserList userList;
    private ArrayList<User> users;

    /**
     * Creates an empty user list
     */
    private UserList() {
        users = new ArrayList<User>();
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
        return null;
    }

    /**
     * Finds a user by username
     * 
     * @param userName the username
     * @return the matching user
     */
    public User getUser(String userName) {
        return null;
    }

    /**
     * Returns the volunteer users
     * 
     * @return the volunteer users
     */
    public ArrayList<User> getVolunteers() {
        return new ArrayList<User>();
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
            return false;
           }

           /**
            * Saves users to storage
            * 
            * @return false until this method is implemented
            */
           public boolean save() {
            return false;
           }
}
