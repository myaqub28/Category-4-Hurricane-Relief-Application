package com.model;

import java.util.UUID;

/**
 * Stores information about a resource available for hurricane relief.
 *
 * @author Myra Walker
 */
public class ReliefResource {

    private UUID resourceId;
    private String name;
    private ResourceType resourceType;
    private int quantity;
    private Shelter shelter;

    /**
     * Creates a relief resource.
     *
     * @param resourceId the unique identifier for the resource
     * @param name the name of the resource
     * @param resourceType the type of relief resource
     * @param quantity the quantity of the resource available
     */
    public ReliefResource(UUID resourceId, String name,
            ResourceType resourceType, int quantity) {

        this.resourceId = resourceId;
        this.name = name;
        this.resourceType = resourceType;
        this.quantity = quantity;
    }

    /**
     * 
     * Creates a relief resource assocated with a shelter 
     * 
     * @param resourceId the unique identifier for the resource
     * @param name the name of the resource
     * @param resourceType the type of relief resource
     * @param quantity the quantity of the resource available
     * @param shelter the associated shelter or null
     */
    public ReliefResource(UUID resourceId, String name,
            ResourceType resourceType, int quantity, Shelter shelter) {

        this(resourceId, name, resourceType, quantity);
        this.shelter = shelter;
    }

    /**
     * Returns the shelter associate with this resource
     * @return teh shelter, or null if none
     */
    public Shelter getShelter() {
        return shelter;
    }

    /**
     * Returns the resource ID
     * 
     * @return the resource id
     */
    public UUID getResourceId() {
        return resourceId;
    }

    /**
     * Returns the resource type
     * 
     * @return the resource type
     */
    public ResourceType getResourceType() {
        return resourceType;
    }
    
    /**
     * Returns the resource name
     * 
     * @return the resource name
     */
    public String getName() {
        return name;
    }

    /**
     * Returns the available quantity
     * 
     * @return the quantity
     */
    public int getQuantity() {
        return quantity;
    }

    /**
     * Updates the quantity of the relief resource.
     *
     * @param quantity the updated resource quantity
     */
    public void updateQuantity(int quantity) {

    }

    /**
     * Determines whether the relief resource is available.
     *
     * @return true if the resource is available, otherwise false
     */
    public boolean isAvailable() {
        return false;
    }
}