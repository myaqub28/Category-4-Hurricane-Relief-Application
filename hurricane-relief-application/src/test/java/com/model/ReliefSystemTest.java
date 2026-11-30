package com.model;

import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

import com.hurricanerelief.App;

public class ReliefSystemTest {

    @Test
    public void testGetAllResourcesNotNull() {
        ReliefSystem reliefSystem = new ReliefSystem();

        ArrayList<ReliefResource> resources = reliefSystem.getAllResources();

        assertNotNull(resources);
    }

    @Test
    public void testGetResourceWithNullId() {
        ReliefSystem reliefSystem = new ReliefSystem();

        ReliefResource resource = reliefSystem.getResource(null);

        assertNull(resource);
    }

    @Test
    public void testGetResourceWithValidId() {
        ReliefSystem reliefSystem = new ReliefSystem();

        ArrayList<ReliefResource> resources = reliefSystem.getAllResources();

        assertFalse(resources.isEmpty());

        ReliefResource expectedResource = resources.get(0);

        ReliefResource actualResource =
                reliefSystem.getResource(expectedResource.getResourceId());

        assertSame(expectedResource, actualResource);
    }

    @Test
    public void testGetResourcesByTypeWater() {
        ReliefSystem reliefSystem = new ReliefSystem();

        ArrayList<ReliefResource> waterResources =
                reliefSystem.getResourcesByType(ResourceType.WATER);

        assertNotNull(waterResources);
        assertFalse(waterResources.isEmpty());

        for (ReliefResource resource : waterResources) {
            assertEquals(ResourceType.WATER, resource.getResourceType());
        }
    }

    @Test
    public void testGetResourcesByTypeNull() {
        ReliefSystem reliefSystem = new ReliefSystem();

        ArrayList<ReliefResource> resources =
                reliefSystem.getResourcesByType(null);

        assertNotNull(resources);
        assertTrue(resources.isEmpty());
    }

    @Test
    public void testAddResourceWithEmptyName() {
        ReliefSystem reliefSystem = new ReliefSystem();

        int initialSize = reliefSystem.getAllResources().size();

        boolean added = reliefSystem.addResource("", ResourceType.WATER, 10);

        assertFalse(added);
        assertEquals(initialSize, reliefSystem.getAllResources().size());
    }

    @Test
    public void testAddValidResource() {
        ReliefSystem reliefSystem = new ReliefSystem();

        ArrayList<ReliefResource> resources = reliefSystem.getAllResources();
        int initialSize = resources.size();

        try {
            boolean added = reliefSystem.addResource(
                    "Test Water", ResourceType.WATER, 50);

            assertTrue(added);
            assertEquals(initialSize + 1, resources.size());

            ReliefResource newResource = resources.get(resources.size() - 1);

            assertEquals("Test Water", newResource.getName());
            assertEquals(ResourceType.WATER, newResource.getResourceType());
            assertEquals(50, newResource.getQuantity());
        } finally {
            while (resources.size() > initialSize) {
                resources.remove(resources.size() - 1);
            }
        }
    }


    @Test
    public void testSharedReliefSystem() {
        assertSame(App.getReliefSystem(), App.getReliefSystem());
    }

    @Test
    public void testGetCurrentUserBeforeLogin() {
        ReliefSystem system = new ReliefSystem();

        assertNull(system.getCurrentUser());
    }

    @Test
    public void testGetCurrentUserAfterLogin() {
        ReliefSystem system = new ReliefSystem();

        String username = "login_test_"
                + java.util.UUID.randomUUID();

        User createdUser = system.signUp(
                "Login", "Test", username, UserType.VOLUNTEER);

        assertNotNull(createdUser);

        User loggedInUser = system.login(username);

        assertSame(createdUser, loggedInUser);
        assertSame(loggedInUser, system.getCurrentUser());
    }
}
