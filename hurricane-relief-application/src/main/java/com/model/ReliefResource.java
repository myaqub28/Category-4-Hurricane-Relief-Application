package com.model;

import java.util.UUID;

/**
 * Stores information about a relief resource.
 *
 * @author Myra Walker
 */
public class ReliefResource {

    private UUID resourceId;
    private String name;
    private ResourceType resourceType;
    private int quantity;

    public ReliefResource(UUID resourceId, String name,
            ResourceType resourceType, int quantity) {

        this.resourceId = resourceId;
        this.name = name;
        this.resourceType = resourceType;
        this.quantity = quantity;
    }

    public void updateQuantity(int quantity) {

    }

    public boolean isAvailable() {
        return false;
    }
}