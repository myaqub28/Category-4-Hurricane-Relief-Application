package com.model;

import org.junit.Test;
import java.time.LocalDateTime;
import java.util.UUID;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Unit test for Relief Assignment List
 * @author: Dylan Patel
 * ReliefAssignmentListTest
 *
 *
 * 
 *
 * +---------------------------------------------------------------------+---------------------------------------------------------+
 * | Test                                                             | Reasoning                                                  |
 * +---------------------------------------------------------------------+---------------------------------------------------------+
 * | getInstance() - getInstanceListReturn()                          | Testing for a return on ReliefAssignment instance          |
 * | getAssignments() - getAssignmentsReturnAddedAssignments()        | Make sure that relief assignments are correctly stored     |
 * | getAssignments(UUID assignmentId) - getAssignmentsfromUUID()     | Make sure that the relief assignment is returned when      |
 * |                                                                  | using the UUID                                             |
 * | getAssignments(UUID assignmentId) - getAssignmentIdReturnNull()  | Make sure that a relief assignment is not brought up       |
 * |                                                                  | when putting an incorrect UUID                             |
 * | addAssignment() - addAssignmentValid()                           | Make sure that an assignment is added when filling out the |
 * |                                                                  | relief request and status                                  |
 * | addAssignment() - addAssignmentNullRequest()                     | Make sure that a false is returned when not filling out    |
 * |                                                                  | relief request                                             |
 * | addAssignment() - addAssignmentNullStatus()                      | Make sure that a false is returned when not filling out    |
 * |                                                                  | status                                                     |
 * | addAssignment() - addAssignmentStoreValues()                     | Make sure that the method is completed correctly and all   |
 * |                                                                  | the info goes through                                      |
 * | addAssignment() - addAssignmentDupe()                            | Checks if a duplicate assignment can be added              |
 * +--------------------------------------------------------------------+----------------------------------------------------------+
 */

public class ReliefAssignmentListTest {
    
    @Test 
    public void getInstanceListReturn(){
        ReliefAssignmentList list = ReliefAssignmentList.getInstance();
        assertTrue(list == ReliefAssignmentList.getInstance());
    }

    @Test
    public void getAssignmentsReturnsAddedAssignment(){
        ReliefAssignmentList list = ReliefAssignmentList.getInstance();
        User user = new User(UUID.randomUUID(), "User", "One", "UOne", UserType.VICTIM);
        Location location = new Location(10, 20, "123 Playground St", "SC", "Evac Area");
        ReliefRequest request = new ReliefRequest(UUID.randomUUID(), RequestType.FOOD, Urgency.MEDIUM, 
        false, RequestStatus.SUBMITTED, LocalDateTime.now(), user, null, location);

        int before = list.getAssignments().size();
        list.addAssignment(request, AssignmentStatus.AVAILABLE, null, null);
        assertEquals(before+1, list.getAssignments().size());
    }

    @Test
    public void getAssignmentsFromUUID(){
        ReliefAssignmentList list = ReliefAssignmentList.getInstance();
        User user = new User(UUID.randomUUID(), "User", "One", "UOne", UserType.VICTIM);
        Location location = new Location(10, 20, "123 Playground St", "SC", "Evac Area");
        ReliefRequest request = new ReliefRequest(UUID.randomUUID(), RequestType.FOOD, Urgency.MEDIUM, 
        false, RequestStatus.SUBMITTED, LocalDateTime.now(), user, null, location);

        list.addAssignment(request, AssignmentStatus.AVAILABLE, null, null);
        ReliefAssignment added = list.getAssignments().get(list.getAssignments().size() -1);
        assertTrue(list.getAssignment(added.getAssignmentId()) == added);
    }

    @Test 
    public void getAssignmentIdReturnNull(){
        ReliefAssignmentList list = ReliefAssignmentList.getInstance();
        assertTrue(list.getAssignment(UUID.randomUUID())== null);
    }

    @Test 
    public void addAssignmentValid(){
        ReliefAssignmentList list = ReliefAssignmentList.getInstance();
        User user = new User(UUID.randomUUID(), "User", "One", "UOne", UserType.VICTIM);
        Location location = new Location(10, 20, "123 Playground St", "SC", "Evac Area");
        ReliefRequest request = new ReliefRequest(UUID.randomUUID(), RequestType.FOOD, Urgency.MEDIUM, 
        false, RequestStatus.SUBMITTED, LocalDateTime.now(), user, null, location);

        assertTrue(list.addAssignment(request, AssignmentStatus.AVAILABLE, null, null));

    }

    @Test
    public void addAssignmentNullRequest(){
        ReliefAssignmentList list = ReliefAssignmentList.getInstance();

        assertFalse(list.addAssignment(null, AssignmentStatus.AVAILABLE, null, null));

    }

    @Test
    public void addAssignmentNullStatus(){
        ReliefAssignmentList list = ReliefAssignmentList.getInstance();
        User user = new User(UUID.randomUUID(), "User", "One", "UOne", UserType.VICTIM);
        Location location = new Location(10, 20, "123 Playground St", "SC", "Evac Area");
        ReliefRequest request = new ReliefRequest(UUID.randomUUID(), RequestType.FOOD, Urgency.MEDIUM, 
        false, RequestStatus.SUBMITTED, LocalDateTime.now(), user, null, location);

        assertFalse(list.addAssignment(request, null, null, null));

    }

    @Test 
    public void addAssignmentStoreValues(){
        ReliefAssignmentList list = ReliefAssignmentList.getInstance();
        User user = new User(UUID.randomUUID(), "User", "One", "UOne", UserType.VICTIM);
        Location location = new Location(10, 20, "123 Playground St", "SC", "Evac Area");
        ReliefRequest request = new ReliefRequest(UUID.randomUUID(), RequestType.FOOD, Urgency.MEDIUM, 
        false, RequestStatus.SUBMITTED, LocalDateTime.now(), user, null, location);
        LocalDateTime arrival = LocalDateTime.of(2026, 10, 31, 7, 0);
        list.addAssignment(request, AssignmentStatus.ASSIGNED, arrival, null);
        ReliefAssignment added = list.getAssignments().get(list.getAssignments().size() -1);

        assertEquals(AssignmentStatus.ASSIGNED, added.getStatus());
        assertEquals(arrival, added.getEstimatedArrival());
    }

    @Test
public void addAssignmentDuplicateRequest() {
    ReliefAssignmentList list = ReliefAssignmentList.getInstance();
    User user = new User(UUID.randomUUID(), "Test", "User", "TUser", UserType.VICTIM);
    Location location = new Location(10, 20, "123 Playground St", "SC", "Test Zone");
    ReliefRequest request = new ReliefRequest(UUID.randomUUID(), RequestType.FOOD,
            Urgency.MEDIUM, false, RequestStatus.SUBMITTED, LocalDateTime.now(),
            user, null, location);
    list.addAssignment(request, AssignmentStatus.AVAILABLE, null, null);

    assertFalse(list.addAssignment(request, AssignmentStatus.AVAILABLE, null, null));
}

}