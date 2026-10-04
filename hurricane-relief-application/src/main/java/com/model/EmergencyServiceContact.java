package com.model;

import java.util.UUID;

/**
 * Represents an emergency service contact for
 * a specific coverage area
 * @author paterson tia
 */
public class EmergencyServiceContact {

    private UUID serviceId;
    private String serviceName;
    private String phoneNumber;
    private String email;
    private Location coverageArea;

    /**
     * Creates an emergency service contact
     * @param serviceId unique identifier for the emergency service
     * @param serviceName name of the emergency service
     * @param phoneNumber phone number of the emergency service
     * @param email email address of the emergency service
     * @param coverageArea Location covered by the emergency service
     */
    public EmergencyServiceContact(
        UUID serviceId, 
        String serviceName, 
        String phoneNumber, 
        String email, 
        Location coverageArea) {

        this.serviceId = serviceId;
        this.serviceName = serviceName;
        this.phoneNumber = phoneNumber;
        this.email = email;
        this.coverageArea = coverageArea;
    }
        
    /**
    * Update the phone number and email of 
    * the emergency service contact
    * @param phoneNumber the new phone number
    * @param email the new email address
    */
    public void updateContactInformation(String phoneNumber, String email) {
            
    }
}