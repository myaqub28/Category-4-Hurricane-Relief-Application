package com.model;

import java.util.ArrayList;

/**
 * Saves application data to the appropiate data files.
 * @author paterson tia
 */
public class DataWriter {

    /**
     * Saves the list of users 
     * @param users the users to save
     * @return true if users are saved successfuly,
     * false otherwise
     */
    public boolean saveUsers(ArrayList<User> users) {
        return false;
    }

    /**
     * Saves the list of shelters 
     * @param shelters the shelters to save
     * @return true if shelters are saved successfuly,
     * false otherwise
     */
    public boolean saveShelters(ArrayList<Shelter> shelters) {
        return false;
    }

    /**
     * Saves the list of reief resources 
     * @param resources the resources to save
     * @return true if resources are save successfuly,
     * false otherwise
     */
    public boolean saveResources(ArrayList<ReliefResource> resources) {
        return false;
    }

    /**
     * Saves the list of hurricane events 
     * @param events the events to save
     * @return true if hurricane events are save successfuly,
     * false otherwise
     */
    public boolean saveHurricaneEvents(ArrayList<HurricaneEvent> events) {
        return false;
    }

    /**
     * Saves the list of relief assignments
     * @param assignments the assignments to save
     * @return true if relief assignments are save successfuly,
     * false otherwise
     */
    public boolean saveAssignments(ArrayList<ReliefAssignment> assignments) {
        return false;
    }

    /**
     * Saves the list of relief requests
     * @param requests the requests to save
     * @return true if relief requests are save successfuly,
     * false otherwise
     */
    public boolean saveReliefRequests(ArrayList<ReliefRequest> requests) {
        return false;
    }
}