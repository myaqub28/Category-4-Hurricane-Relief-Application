package com.model;

import org.junit.Test;
import java.util.UUID;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Unit test for Relief Resource List
 * @author: Dylan Patel
 * ReliefResourceListTest
 *
 *
 * 
 *
 * +----------------------------------------------------------+------------------------------------------------------------+
 * | Test                                                     | Reasoning                                                  |
 * +----------------------------------------------------------+------------------------------------------------------------+
 * | getInstance() - getInstanceReliefResource()              | Testing for a return on ReliefResource Instance            |
 * | getResources() - getResourcesInfo()                      | Checks to make sure all resource info is returned          |
 * | getResources(UUID) - getResourcesUUID()                  | Checks to see if resource matches with its UUID            |
 * | getResources(UUID) - getResourcesNullUUID()              | Checks to see if a null return if UUID doesn't match       |
 * | getResources(UUID) - getResourcesDupeUUID()              | Checks to see if a resource can have the same UUID         |
 * | getResources(ResourceType) - getResourceTypeTest()       | Checks to see if correct resource type is returned         |
 * | getResources(ResourceType) - getResourcesTypeNullTest()  | Checks to see if empty list is returned if resource        |
 * |                                                          | doesn't exist                                              |
 * | addResource() - addResourcetoListTest()                  | Checks if resource with all info is added to list          |
 * | addResource() - addNullResourceListTest()                | Checks if null returns if one of the inputs is missing     |
 * | addResource() - addResourceEmptySpace()                  | Checks to see if an empty "" is accepted                   |
 * | addResource() - addResourceDupeTest()                    | Checks if duplicate resources can be put in                |
 * +----------------------------------------------------------+------------------------------------------------------------+
 */

public class ReliefResourceListTest {

    @Test
    public void getInstanceReliefResource() {
        ReliefResourceList list = ReliefResourceList.getInstance();

        assertTrue(list == ReliefResourceList.getInstance());
    }

    @Test
    public void getResourcesInfo() {
        ReliefResourceList list = ReliefResourceList.getInstance();
        list.addResource("Bottled Water", ResourceType.WATER, 100);
        ReliefResource added = list.getResources().get(list.getResources().size() - 1);

        assertEquals("Bottled Water", added.getName());
    }

    @Test
    public void getResourcesUUID() {
        ReliefResourceList list = ReliefResourceList.getInstance();
        list.addResource("Bottled Water", ResourceType.WATER, 100);
        ReliefResource added = list.getResources().get(list.getResources().size() - 1);

        assertTrue(list.getResource(added.getResourceId()) == added);
    }

    @Test
    public void getResourcesNullUUID() {
        ReliefResourceList list = ReliefResourceList.getInstance();

        assertTrue(list.getResource(UUID.randomUUID()) == null);
    }

    @Test
public void getResourcesDupeUUID() {
    ReliefResourceList list = ReliefResourceList.getInstance();
    list.addResource("Bottled Water", ResourceType.WATER, 100);
    list.addResource("Canned Food", ResourceType.FOOD, 50);
    ReliefResource first = list.getResources().get(list.getResources().size() - 2);
    ReliefResource second = list.getResources().get(list.getResources().size() - 1);

    assertFalse(first.getResourceId().equals(second.getResourceId()));
    }

    @Test
    public void getResourceTypeTest() {
        ReliefResourceList list = ReliefResourceList.getInstance();
        list.addResource("Bottled Water", ResourceType.WATER, 100);
        ReliefResource added = list.getResources().get(list.getResources().size() - 1);

        assertTrue(list.getResources(ResourceType.WATER).contains(added));
    }

    @Test
    public void getResourcesTypeNullTest() {
        ReliefResourceList list = ReliefResourceList.getInstance();

        assertTrue(list.getResources(null).isEmpty());
    }

    @Test
    public void addResourcetoListTest() {
        ReliefResourceList list = ReliefResourceList.getInstance();

        assertTrue(list.addResource("Bottled Water", ResourceType.WATER, 100));
    }

    @Test
    public void addNullResourceListTest() {
        ReliefResourceList list = ReliefResourceList.getInstance();

        assertFalse(list.addResource(null, ResourceType.WATER, 100));
    }

    @Test
    public void addResourceEmptySpace() {
        ReliefResourceList list = ReliefResourceList.getInstance();

        assertFalse(list.addResource("", ResourceType.WATER, 100));
    }

    @Test
public void addResourceDupeTest() {
    ReliefResourceList list = ReliefResourceList.getInstance();
    list.addResource("Bottled Water", ResourceType.WATER, 100);

    assertFalse(list.addResource("Bottled Water", ResourceType.WATER, 100));
}


}

