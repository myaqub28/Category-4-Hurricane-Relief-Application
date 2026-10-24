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
     * Loads relief resources from storage
     */
    private ReliefResourceList() {
        resources = new DataLoader().getResources();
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
     * @return the matching resource or null if not found
     */
    public ReliefResource getResource(UUID resourceId) {
        if (resourceId == null) {
            return null;
        }

        for (ReliefResource resource : resources) {
            if (resource != null && resourceId.equals(resource.getResourceId())) {
                return resource;
            }
        }
        return null;
    }

    /**
     * Returns the resources with a specified type
     * 
     * @param resourceType the resource type
     * @return resources with that type
     */
    public ArrayList<ReliefResource> getResources(ResourceType resourceType) {
        ArrayList<ReliefResource> matchingResources = new ArrayList<ReliefResource>();
        if (resourceType == null) {
            return matchingResources;
        }

        for (ReliefResource resource : resources) {
            if (resource != null && resourceType == resource.getResourceType()) {
                matchingResources.add(resource);
            }
        }
        return matchingResources;
    }

    /**
     * Adds a relief resource to the list
     * 
     * @param name the resource name
     * @param resourceType the resource type
     * @param quantity the available quantity
     * @return true if the resource is added otherwise false
     */
    public boolean addResource(String name, ResourceType resourceType, int quantity) {
        if (name == null || name.trim().isEmpty() || resourceType == null || quantity < 0) {
            return false;
        }

        ReliefResource resource = new ReliefResource(UUID.randomUUID(), name, resourceType, quantity);
        resources.add(resource);
        return true;
    }

    /**
     * Saves resources to storage
     * 
     * @return true if resources are saved successfully; otherwise false
     */
    public boolean save() {
        return DataWriter.saveResources(resources);
    }

    /**
     * Tests adding a resource in memory
     * 
     * @param args command line arguments
     */
    public static void main(String[] args) {
        ReliefResourceList list = ReliefResourceList.getInstance();
        System.out.println("Loaded resources: " + list.getResources().size());
        int before = list.getResources().size();
        boolean added = list.addResource("Bottled Water", ResourceType.WATER, 120);
        boolean invalidAdded = list.addResource("", ResourceType.WATER, 10);
        System.out.println("Valid resource added: " + added);
        System.out.println("Empty name rejected: " + !invalidAdded);
        System.out.println("Count increased by one: " + (list.getResources().size() == before + 1));
        if (added) {
            ReliefResource created = list.getResources().get(list.getResources().size() -1);
            System.out.println("Resource found by ID: " + (list.getResource(created.getResourceId()) == created));
            System.out.println("Water search contains resource: " + list.getResources(ResourceType.WATER).contains(created));
        }
        System.out.println("Null ID returns null: " + (list.getResource(null) == null));
        System.out.println("Unknown ID returns null: " + (list.getResource(UUID.randomUUID()) == null));
        System.out.println("No food resources found: " + list.getResources(ResourceType.FOOD).isEmpty());
        System.out.println("Null type returns empty list: " + list.getResources(null).isEmpty());
    }
}
