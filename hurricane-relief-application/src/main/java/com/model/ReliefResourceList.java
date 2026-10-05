package com.model;

import java.util.ArrayList;
import java.util.UUID;

/**
 * Stores and manages relief resource in the app
 * 
 * @author Muhammad Yaqub
 */
public class ReliefResourceList {
    private static ReliefResourceList resourceList;
    private ArrayList<ReliefResource> resources;

    /**
     * Creates an empty relief resource list
     */
    private ReliefResourceList() {
        resources = new ArrayList<ReliefResource>();
    }

    /**
     * Returns the single ReliefResourceList instance
     * 
     * @return the ReliefResourceList instance
     */
    public static ReliefResourceList getInstance() {
        if (resourceList == null) {
            resourceList = new ReliefResourceList();
        }

        return resourceList;
    }

    /**
     * Returns all relief resources
     * 
     * @return the relief resources
     */
    public ArrayList<ReliefResource> getResources() {
        return resources;
    }

    /**
     * Finds a resource by ID
     * 
     * @param resourceId the resource ID
     * @return the matching resource
     */
    public ReliefResource getResource(UUID resourceId) {
        return null;
    }

    /**
     * Returns the resources with a specified type
     * 
     * @param resourceType the resource type
     * @return resources with that type
     */
    public ArrayList<ReliefResource> getResources(ResourceType resourceType) {
        return new ArrayList<ReliefResource>();
    }

    /**
     * Adds a relief resource to the list
     * 
     * @param name the resource name
     * @param resourceType the resource type
     * @param quantity the available quantity
     * @return false until this method is implemented
     */
    public boolean addResource(String name, ResourceType resourceType, int quantity) {
        return false;
    }

    /**
     * Saves resources to storage
     * 
     * @return false until this method is implemented
     */
    public boolean save() {
        return false;
    }
}
