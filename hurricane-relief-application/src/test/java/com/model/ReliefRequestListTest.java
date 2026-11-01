package com.model;

import org.junit.Test;
import java.util.UUID;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Unit test for Relief Request List
 * @author: Dylan Patel
 * ReliefRequestListTest
 *
 *
 * 
 *
 * +------------------------------------------------------+-------------------------------------------------------------+
 * | Test                                                     | Reasoning                                               |
 * +------------------------------------------------------+-------------------------------------------------------------+
 * | getInstance() - getInstanceReliefRequest()               | Testing for a return on ReliefRequest Instance          |
 * | getReliefRequests() - getReliefRequestReturn()           | Checking to return values and not null                  |
 * | getReliefRequests() - getReliefRequestNull()             | Checking to return null if no request                   |
 * | getReliefRequest(UUID) - getReliefRequestUUID()          | Checking to see if a request can be found with UUID     |
 * | getReliefRequest(UUID) - getReliefRequestNullUUID()      | Checking to see if null returns if requested UUID isn't |
 * |                                                          | found                                                   |
 * | addReliefRequest(...) - addReliefRequestInfo()           | Checks to see if relief request info is returned to the |
 * |                                                          | list                                                    |
 * | addReliefRequest(...) - addReliefRequestNullInfo()       | Checks to see if null returns when not entering all the |
 * |                                                          | info                                                    |
 * | addReliefRequest(...) - addReliefRequestDupe()           | Checks to see if a duplicate Relief Request is being    |
 * |                                                          | entered                                                 |
 * | createReliefRequest(...) - createReliefRequestInfo()     | Checks to see that all info is returned                 |
 * | createReliefRequest(...) - createReliefRequestNullInfo() | Checks to make sure that null is returned if info is    |
 * |                                                          | missing                                                 |
 * +------------------------------------------------------+-------------------------------------------------------------+
 */

public class ReliefRequestListTest {
    
    @Test
    public void getInstanceReliefRequest() {
        ReliefRequestList list = ReliefRequestList.getInstance();

        assertTrue(list == ReliefRequestList.getInstance());
    }


    @Test
    public void getReliefRequestReturn() {
        ReliefRequestList list = ReliefRequestList.getInstance();
        User user = new User(UUID.randomUUID(), "Test", "User", "TUser", UserType.VICTIM);
        Location location = new Location(10, 20, "123 Playground St", "SC", "Test Zone");
        ReliefRequest request = list.createReliefRequest(RequestType.FOOD, Urgency.MEDIUM,
        false, user, location, null, null, null, null);

        assertTrue(list.getReliefRequests().contains(request));
    }


    @Test
    public void getReliefRequestNull() {
        ReliefRequestList list = ReliefRequestList.getInstance();

        assertTrue(list.getReliefRequests() != null);
    }


    @Test
    public void getReliefRequestUUID() {
        ReliefRequestList list = ReliefRequestList.getInstance();
        User user = new User(UUID.randomUUID(), "Test", "User", "TUser", UserType.VICTIM);
        Location location = new Location(10, 20, "123 Playground St", "SC", "Test Zone");
        ReliefRequest request = list.createReliefRequest(RequestType.FOOD, Urgency.MEDIUM,
        false, user, location, null, null, null, null);

        assertTrue(list.getReliefRequest(request.getRequestId()) == request);
    }


    @Test
    public void getReliefRequestNullUUID() {
        ReliefRequestList list = ReliefRequestList.getInstance();

        assertTrue(list.getReliefRequest(UUID.randomUUID()) == null);
    }


    @Test
    public void addReliefRequestInfo() {
        ReliefRequestList list = ReliefRequestList.getInstance();
        User user = new User(UUID.randomUUID(), "Test", "User", "TUser", UserType.VICTIM);
        Location location = new Location(10, 20, "123 Playground St", "SC", "Test Zone");

        assertTrue(list.addReliefRequest(RequestType.FOOD, Urgency.MEDIUM, false, user, location));
    }


    @Test
    public void addReliefRequestNullInfo() {
        ReliefRequestList list = ReliefRequestList.getInstance();
        Location location = new Location(10, 20, "123 Playground St", "SC", "Test Zone");

        assertFalse(list.addReliefRequest(RequestType.FOOD, Urgency.MEDIUM, false, null, location));
    }


    @Test
    public void addReliefRequestDupe() {
        ReliefRequestList list = ReliefRequestList.getInstance();
        User user = new User(UUID.randomUUID(), "Test", "User", "TUser", UserType.VICTIM);
        Location location = new Location(10, 20, "123 Playground St", "SC", "Test Zone");
        list.addReliefRequest(RequestType.FOOD, Urgency.MEDIUM, false, user, location);

        assertFalse(list.addReliefRequest(RequestType.FOOD, Urgency.MEDIUM, false, user, location));
    }


    @Test
    public void createReliefRequestInfo() {
        ReliefRequestList list = ReliefRequestList.getInstance();
        User user = new User(UUID.randomUUID(), "Test", "User", "TUser", UserType.VICTIM);
        Location location = new Location(10, 20, "123 Playground St", "SC", "Test Zone");
        ReliefRequest request = list.createReliefRequest(RequestType.FOOD, Urgency.MEDIUM,
        false, user, location, null, null, null, null);

        assertEquals(RequestType.FOOD, request.getRequestType());
    }


    @Test
    public void createReliefRequestNullInfo() {
        ReliefRequestList list = ReliefRequestList.getInstance();
        User user = new User(UUID.randomUUID(), "Test", "User", "TUser", UserType.VICTIM);
        Location location = new Location(10, 20, "123 Playground St", "SC", "Test Zone");

        assertTrue(list.createReliefRequest(RequestType.FOOD, null,
        false, user, location, null, null, null, null) == null);
    }
}
