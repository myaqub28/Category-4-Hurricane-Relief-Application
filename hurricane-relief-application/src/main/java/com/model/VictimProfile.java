package com.model;

import java.util.ArrayList;

/**
 * Shows the information for the victim has a pet, view nearby resources,
 * create relief requests, updates on them and see nearby shelters
 * @author Dylan Patel
 * VictimProfile
 */
public class VictimProfile {

    private boolean hasPetOrServiceAnimal;


    /**
     * Shows whether a victim has a pet 
     * @param hasPetOrServiceAnimal
     */
    public VictimProfile(boolean hasPetOrServiceAnimal){
        this.hasPetOrServiceAnimal = hasPetOrServiceAnimal;
    }

    /**
     * Allows the user to see nearby resources
     * @return
     */
    public ArrayList<ReliefResource> viewNearbyResources(){
        return new ArrayList<>();
    }

    /**
     * Shows the victim the nearest shelters
     * @return
     */
    public ArrayList<Shelter> viewNearbyShelters(){
        return new ArrayList<>();
    }
    /**
     * Allows the victim to create relief requests to get help
     * @return
     */
    public ReliefRequest createReliefRequest(){
        ReliefRequest request = new ReliefRequest();
        return request;
    }
    
    /**
     * Shows the resources updated on whats available
     */
    public void viewReliefResourceUpdates(){
        System.out.println("Resources Listed");
    }
}
