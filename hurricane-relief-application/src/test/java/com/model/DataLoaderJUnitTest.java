package com.model;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.UUID;

/**
 * Tests the DataLoader class using separate JSON test files.
 * Tests also verify that invalid records are skipped without
 * preventing valid records from loading. A missing hurricane
 * JSON file is expected to throw an IllegalStateException.
 * 
 * =================================================
 * getUsers() Tests
 * ==================================================
 * 
 * Test | Reasoning
 * 
 * testGetUsersSize           | Check that DataLoader reads one user
 *                            | from the test JSON file.
 * testGetUserFirstName       | Check that the first user's first
 *                            | name is loaded correctly.
 * testGetUserFirstUserName   | Check that the first user's username
 *                            | is loaded correctly.
 * testGetUsersSizeZero       | Check that DataLoader returns zero users
 *                            | when the test JSON array is empty.
 * testGetUserLocationPermission | Check that the first user's
 *                               | location permission is true.
 * testGetUserVictimProfileNotNull | Check that the user's victim
 *                                 | profile is loaded correctly.
 * testGetUserVictimsSize         | Check that the user has one
 *                                | victim in the victims list.
 * testGetUserVolunteerProfileNull | Check that a user without a
 *                                 | volunteer profile has a null value.
 * testGetVictimFirstName | Check that DataLoader correctly loads
 *                        | the first victim's first name.
 * testGetUsersInvalidUUID | Check that only one corrupted UUID does not
 *                           | prevent the remaining accounts from loading 
 * testGetUsersMissingUserType | Check that one incomplete user record does not
 *                             | prevent the valid records from loading.
 * 
 * ==================================================
 * getShelters() Tests
 * ==================================================
 *
 * Test | Reasoning
 *
 * testGetSheltersSize    | Check that two shelters are loaded
 *                        | from the test JSON file
 * testGetShelterName     | Check the shelter's name.
 * testGetShelterStatus         | Check the second shelter's status.
 * testGetShelterPetFriendly    | Check both pet-friendly values.
 * testGetShelterCapacity       | Check the shelters' capacities.
 * testGetShelterLocation       | Check that the location is loaded.
 * testGetShelterServices       | Check the available services.
 * testGetShelterOccupantsAndPets | Check saved occupants and pets.
 * testGetSheltersSizeZero      | Check that an empty JSON array
 *                              | returns zero shelters.
 * testGetSheltersInvalidCapacity | Check that one invalid shelter capacity does
 *                                | not prevent the valid shelter records from loading.
 *                                | The invalid shelter should not also be loaded.
 * 
 * ==================================================
 * getResources() Tests
 * ==================================================
 * 
 * Test | Reasoning
 *
 * testGetResourcesSize       | Check that two resources are loaded
 *                            | from the test JSON file.
 * testGetResourceName        | Check the first resource's name.
 * testGetResourceType        | Check that resource types are loaded.
 * testGetResourceQuantity    | Check the resources' quantities.
 * testGetResourceId          | Check that the resource UUID is loaded.
 * testGetResourceShelter     | Check that the resource is connected
 *                            | to the correct shelter.
 * testGetResourceShelterNull | Check that a resource without a shelter
 *                            | has a null shelter value.
 * testGetResourcesSizeZero   | Check that an empty JSON array
 *                            | returns zero resources.
 * testGetResourcesInvalidQuantity | Check that an invalid resource quantity does
*                                  | not prevent valid resources from loading.
*                                  | The invalid resource should not be loaded.
 * 
 * ==================================================
 * getReliefRequests() Tests
 * ==================================================
 * 
 * Test | Reasoning
 *
 * testGetReliefRequestsSize      | Check that two relief requests
 *                                | are loaded from the test JSON file.
 * testGetReliefRequestId         | Check that the request UUID is loaded.
 * testGetReliefRequestType       | Check the request type.
 * testGetReliefRequestUrgency    | Check the request urgency.
 * testGetReliefRequestStatus     | Check the request status.
 * testGetReliefRequestAnimalAssistance | Check the animal assistance flag.
 * testGetReliefRequestCreatedAt  | Check the creation date and time.
 * testGetReliefRequestEstimatedArrival | Check the estimated arrival time.
 * testGetReliefRequestArrivalNull | Check a missing estimated arrival.
 * testGetReliefRequestUser       | Check the associated user.
 * testGetReliefRequestUserNull   | Check a request without a user.
 * testGetReliefRequestLocation   | Check the request location.
 * testGetReliefRequestVictims    | Check the victims loaded from JSON.
 * testGetReliefRequestPetDetails | Check the saved pet information.
 * testGetReliefRequestMedicalNotes | Check the saved medical notes.
 * testGetReliefRequestsSizeZero  | Check that an empty JSON array
 *                                | returns zero relief requests.
 * testGetReliefRequestsInvalidUUID | Check that one invalid relief request id does
 *                                  | not prevent valid emergency requests from loading.
 *                                  | The invalid relief request should not be loaded.
 * 
 * ==================================================
 * getAssignments() Tests
 * ==================================================
 * 
 * Test | Reasoning
 *
 * testGetAssignmentsSize           | Check that two assignments are loaded.
 * testGetAssignmentId              | Check that the assignment UUID is correct.
 * testGetAssignmentStatus          | Check that the saved status is restored.
 * testGetAssignmentEstimatedArrival| Check the estimated arrival date and time.
 * testGetAssignmentArrivalNull      | Check a null estimated arrival.
 * testGetAssignmentCompletedAtNull  | Check a null completion date.
 * testGetAssignmentReliefRequest    | Check the associated relief request.
 * testGetAssignmentRequestNull      | Check an assignment without a request.
 * testGetAssignmentVolunteer        | Check the associated volunteer.
 * testGetAssignmentVolunteerNull    | Check an assignment without a volunteer.
 * testGetAssignmentSelectedShelter  | Check the selected shelter.
 * testGetAssignmentShelterNull      | Check an assignment without a shelter.
 * testGetAssignmentVictims          | Check victims from the relief request.
 * testGetAssignmentStatusPreserved  | Check that assigning a volunteer
 *                                   | does not overwrite the saved status.
 * testGetAssignmentsSizeZero        | Check that an empty JSON file
 *                                   | returns zero assignments.
 * testGetAssignmentsInvalidUUID | Check that one invalid assignment id does 
 *                               | not prevent valid volunteer assignments from loading.
 *                               | The invalid assignment should not be loaded.
 * 
 * ==================================================
 * getHurricaneEvents() Tests
 * ==================================================
 * 
 * Test | Reasoning
 *
 * testGetHurricaneEventsSize     | Check that two hurricanes are loaded.
 * testGetHurricaneStormId        | Check that the storm UUID is correct.
 * testGetHurricaneName           | Check that the storm name is loaded.
 * testGetHurricaneCategory       | Check that the storm category is correct.
 * testGetHurricaneStormType      | Check that the storm type is correct.
 * testGetHurricaneLocation       | Check that the storm location is loaded.
 * testGetHurricaneAddress        | Check the storm location address.
 * testGetHurricaneSecondStorm    | Check the second storm's information.
 * testGetHurricaneEventsSizeZero | Check that an empty JSON file
 *                                | returns zero hurricane events.
 * testGetHurricaneEventsInvalidUUID | Check that an invalid storm
 *                                  | does not prevent valid storms from loading.
 * testGetHurricaneMissingCategory | Check whether missing category
 *                                 | prevents later storms from loading.
 * testGetHurricaneInvalidStormType | Check whether invalid storm type
 *                                 | prevents later storms from loading.
 * testGetHurricaneMissingLocation  | Check whether missing location
 *                                 | prevents later storms from loading.
 * testGetHurricaneMissingFile     | Check that a missing hurricane JSON
 *                                 | file throws an IllegalStateException.
 * testGetHurricaneInvalidCategory | Check whether a category stored
 *                                 | as text prevents later storms from loading.
 */
public class DataLoaderJUnitTest {

    private DataLoader loader;
    private ArrayList<User> userList;

    private DataLoader shelterLoader;
    private ArrayList<Shelter> shelterList;

    private DataLoader resourceLoader;
    private ArrayList<ReliefResource> resourceList;

    private DataLoader requestLoader;
    private ArrayList<ReliefRequest> requestList;

    private DataLoader assignmentLoader;
    private ArrayList<ReliefAssignment> assignmentList;

    private DataLoader hurricaneLoader;
    private ArrayList<HurricaneEvent> hurricaneList;

    @BeforeEach
    public void setup() {
        // Setup for getUsers() tests
        loader = new DataLoader("src/test/resources/users_test.json");
        userList = loader.getUsers();

        // Setup for getShelters() tests
        shelterLoader = new DataLoader();
        shelterLoader.setShelterFileName(
            "src/test/resources/shelters_test.json"
        );
        shelterList = shelterLoader.getShelters();

        // Setup for getResources() tests
        resourceLoader = new DataLoader();

        resourceLoader.setShelterFileName(
            "src/test/resources/shelters_test.json"
        );

        resourceLoader.setResourceFileName(
            "src/test/resources/resources_test.json"
        );

        resourceList = resourceLoader.getResources();

        // Setup for getReliefRequests() tests
        requestLoader = new DataLoader(
            "src/test/resources/users_test.json"
        );

        requestLoader.setReliefRequestFileName(
            "src/test/resources/relief_requests_test.json"
        );

        requestList = requestLoader.getReliefRequests();

        // Setup for getAssignments() tests
        assignmentLoader = new DataLoader(
            "src/test/resources/users_assignments_test.json"
        );

        assignmentLoader.setReliefRequestFileName(
            "src/test/resources/relief_requests_test.json"
        );

        assignmentLoader.setShelterFileName(
            "src/test/resources/shelters_test.json"
        );

        assignmentLoader.setAssignmentFileName(
            "src/test/resources/assignments_test.json"
        );

        assignmentList = assignmentLoader.getAssignments();

        // Setup for getHurricaneEvents() tests
        hurricaneLoader = new DataLoader();

        hurricaneLoader.setHurricaneEventFileName(
            "src/test/resources/hurricane_events_test.json"
        );

        hurricaneList = hurricaneLoader.getHurricaneEvents();
    }

    @AfterEach
    public void tearDown() {
        userList.clear();
        shelterList.clear();
        resourceList.clear();
        requestList.clear();
        assignmentList.clear();
        hurricaneList.clear();
    }

    // ==================================================
    // getUsers() Tests
    // ==================================================

    @Test
    public void testGetUsersSize() {
        assertEquals(1, userList.size());
    }

    @Test
    public void testGetUserFirstName() {
        assertEquals("John", userList.get(0).getFirstName());
    }

    @Test
    public void testGetUserFirstUserName() {
        assertEquals("jsmith", userList.get(0).getUserName());
    }

    @Test
    public void testGetUsersSizeZero() {
        DataLoader emptyLoader = new DataLoader(
            "src/test/resources/users_empty_test.json"
        );

        ArrayList<User> emptyUsers = emptyLoader.getUsers();

        assertEquals(0, emptyUsers.size());
    }

    @Test
    public void testGetUserLocationPermission() {
        assertTrue(userList.get(0).isLocationPermissionGranted());
    }

    @Test
    public void testGetUserVictimProfileNotNull() {
        assertNotNull(userList.get(0).getVictimProfile());
    }

    @Test
    public void testGetUserVictimsSize() {
        assertEquals(1, userList.get(0).getVictims().size());
    }

    @Test
    public void testGetUserVolunteerProfileNull() {
        assertNull(userList.get(0).getVolunteerProfile());
    }

    @Test
    public void testGetVictimFirstName() {
        assertEquals("Marcus", userList.get(0).getVictims().get(0).getFirstName());
    }

    @Test
    public void testGetUsersInvalidUUID() {
        DataLoader invalidLoader = new DataLoader(
            "src/test/resources/users_invalid_uuid_test.json"
        );

        ArrayList<User> users = invalidLoader.getUsers();

        assertEquals(2, users.size());
        assertEquals("John", users.get(0).getFirstName());
        assertEquals("Jane", users.get(1).getFirstName());
    }

    @Test
    public void testGetUsersMissingUserType() {
        DataLoader invalidLoader = new DataLoader(
            "src/test/resources/users_missing_type_test.json"
        );

        ArrayList<User> users = invalidLoader.getUsers();

        assertEquals(2, users.size());
    }

    // ==================================================
    // getShelters() Tests
    // ==================================================

    @Test
    public void testGetSheltersSize() {
        assertEquals(2, shelterList.size());
    }

    @Test
    public void testGetShelterName() {
        assertEquals("Midlands Community Shelter",
            shelterList.get(0).getName());
    }

    @Test
    public void testGetShelterStatus() {
        assertEquals(ShelterStatus.FULL,
            shelterList.get(1).getStatus());
    }

    @Test
    public void testGetShelterPetFriendly() {
        assertTrue(shelterList.get(0).isPetFriendly());
        assertFalse(shelterList.get(1).isPetFriendly());
    }

    @Test
    public void testGetShelterCapacity() {
        assertEquals(150, shelterList.get(0).getCapacity());
        assertEquals(200, shelterList.get(1).getCapacity());
    }

    @Test
    public void testGetShelterLocation() {
        assertNotNull(shelterList.get(0).getLocation());
    }

    @Test
    public void testGetShelterServices() {
        assertEquals(3, shelterList.get(0).getAvailableServices().size());

        assertTrue(shelterList.get(0).getAvailableServices()
            .contains(ShelterService.MEDICAL_AID));
    }

    @Test
    public void testGetShelterOccupantsAndPets() {
        assertEquals(1, shelterList.get(0).getOccupants().size());

        assertEquals("Marcus",
            shelterList.get(0).getOccupants().get(0).getFirstName());

        assertEquals("Buddy",
            shelterList.get(0).getAccompanyingPets().get(0));
    }

    @Test
    public void testGetSheltersSizeZero() {
        DataLoader emptyLoader = new DataLoader();

        emptyLoader.setShelterFileName(
            "src/test/resources/shelters_empty_test.json"
        );

        ArrayList<Shelter> emptyShelters = emptyLoader.getShelters();

        assertEquals(0, emptyShelters.size());
    }

    @Test
    public void testGetSheltersInvalidCapacity() {
        DataLoader invalidLoader = new DataLoader();
        invalidLoader.setShelterFileName(
            "src/test/resources/shelters_invalid_capacity_test.json"
        );

        ArrayList<Shelter> shelters = invalidLoader.getShelters();

        assertEquals(1, shelters.size());
        assertEquals("Coastal Support Center", shelters.get(0).getName());
    }
    
    // ==================================================
    // getResources() Tests
    // ==================================================

    @Test
    public void testGetResourcesSize() {
        assertEquals(2, resourceList.size());
    }

    @Test
    public void testGetResourceName() {
        assertEquals("Bottled Water",
            resourceList.get(0).getName());
    }

    @Test
    public void testGetResourceType() {
        assertEquals(ResourceType.WATER,
            resourceList.get(0).getResourceType());

        assertEquals(ResourceType.MEDICAL,
            resourceList.get(1).getResourceType());
    }

    @Test
    public void testGetResourceQuantity() {
        assertEquals(120, resourceList.get(0).getQuantity());
        assertEquals(45, resourceList.get(1).getQuantity());
    }

    @Test
    public void testGetResourceId() {
        assertEquals(
            UUID.fromString("7eb9c4c4-b42d-44de-a745-d9a30069e057"),
            resourceList.get(0).getResourceId()
        );
    }

    @Test
    public void testGetResourceShelter() {
        assertNotNull(resourceList.get(0).getShelter());

        assertEquals("Midlands Community Shelter",
            resourceList.get(0).getShelter().getName());
    }

    @Test
    public void testGetResourceShelterNull() {
        assertNull(resourceList.get(1).getShelter());
    }

    @Test
    public void testGetResourcesSizeZero() {
        DataLoader emptyLoader = new DataLoader();

        emptyLoader.setShelterFileName(
            "src/test/resources/shelters_test.json"
        );

        emptyLoader.setResourceFileName(
            "src/test/resources/resources_empty_test.json"
        );

        ArrayList<ReliefResource> emptyResources =
            emptyLoader.getResources();

        assertEquals(0, emptyResources.size());
    }

    @Test
    public void testGetResourcesInvalidQuantity() {
        DataLoader invalidLoader = new DataLoader();

        invalidLoader.setResourceFileName(
            "src/test/resources/resources_invalid_quantity_test.json"
        );

        ArrayList<ReliefResource> resources = invalidLoader.getResources();

        assertEquals(1, resources.size());
        assertEquals("First Aid Kits", resources.get(0).getName());
    }

    // ==================================================
    // getReliefRequests() Test
    // ==================================================

    @Test
    public void testGetReliefRequestsSize() {
        assertEquals(2, requestList.size());
    }

    @Test
    public void testGetReliefRequestId() {
        assertEquals(
            UUID.fromString("a7867377-660d-4072-a2d0-3e67b65adb0f"),
            requestList.get(0).getRequestId()
        );
    }

    @Test
    public void testGetReliefRequestType() {
        assertEquals(RequestType.TRANSPORTATION,
            requestList.get(0).getRequestType());
    }

    @Test
    public void testGetReliefRequestUrgency() {
        assertEquals(Urgency.HIGH,
            requestList.get(0).getUrgency());
    }

    @Test
    public void testGetReliefRequestStatus() {
        assertEquals(RequestStatus.SUBMITTED,
            requestList.get(0).getStatus());
    }

    @Test
    public void testGetReliefRequestAnimalAssistance() {
        assertTrue(requestList.get(0).isAnimalAssistanceNeeded());
        assertFalse(requestList.get(1).isAnimalAssistanceNeeded());
    }

    @Test
    public void testGetReliefRequestCreatedAt() {
        assertEquals(
            LocalDateTime.parse("2026-10-03T09:15:00"),
            requestList.get(0).getCreatedAt()
        );
    }

    @Test
    public void testGetReliefRequestEstimatedArrival() {
        assertEquals(
            LocalDateTime.parse("2026-10-03T12:30:00"),
            requestList.get(0).getEstimatedArrival()
        );
    }

    @Test
    public void testGetReliefRequestArrivalNull() {
        assertNull(requestList.get(1).getEstimatedArrival());
    }

    @Test
    public void testGetReliefRequestUser() {
        assertNotNull(requestList.get(0).getUser());

        assertEquals("John",
            requestList.get(0).getUser().getFirstName());
    }

    @Test
    public void testGetReliefRequestUserNull() {
        assertNull(requestList.get(1).getUser());
    }

    @Test
    public void testGetReliefRequestLocation() {
        assertNotNull(requestList.get(0).getLocation());

        assertEquals("410 Pine Street",
            requestList.get(0).getLocation().getAddress());
    }

    @Test
    public void testGetReliefRequestVictims() {
        assertEquals(2, requestList.get(0).getVictims().size());

        assertEquals("Marcus",
            requestList.get(0).getVictims().get(0).getFirstName());

        assertEquals("Denise",
            requestList.get(0).getVictims().get(1).getFirstName());
    }

    @Test
    public void testGetReliefRequestPetDetails() {
        assertEquals("Buddy",
            requestList.get(0).getPetName());

        assertEquals("Dog",
            requestList.get(0).getPetType());
    }

    @Test
    public void testGetReliefRequestMedicalNotes() {
        assertEquals("Needs assistance walking",
            requestList.get(0).getMedicalNotes());
    }

    @Test
    public void testGetReliefRequestsSizeZero() {
        DataLoader emptyLoader = new DataLoader(
            "src/test/resources/users_test.json"
        );

        emptyLoader.setReliefRequestFileName(
            "src/test/resources/relief_requests_empty_test.json"
        );

        ArrayList<ReliefRequest> emptyRequests =
            emptyLoader.getReliefRequests();

        assertEquals(0, emptyRequests.size());
    }

    @Test
    public void testGetReliefRequestsInvalidUUID() {
        DataLoader invalidLoader = new DataLoader();

        invalidLoader.setReliefRequestFileName(
            "src/test/resources/relief_requests_invalid_uuid_test.json"
        );

        ArrayList<ReliefRequest> requests =
            invalidLoader.getReliefRequests();

        assertEquals(1, requests.size());
        assertEquals(
            UUID.fromString("663db850-44fa-5681-9834-d0db19f558d9"),
            requests.get(0).getRequestId()
        );
    }

    //==================================================
    // getAssignments() Tests
    //==================================================

    @Test
    public void testGetAssignmentsSize() {
        assertEquals(2, assignmentList.size());
    }

    @Test
    public void testGetAssignmentId() {
        assertEquals(
            UUID.fromString("439c02ef-0ec0-4096-9292-4925caed924c"),
            assignmentList.get(0).getAssignmentId()
        );
    }

    @Test
    public void testGetAssignmentStatus() {
        assertEquals(
            AssignmentStatus.ASSIGNED,
            assignmentList.get(0).getStatus()
        );
    }

    @Test
    public void testGetAssignmentEstimatedArrival() {
        assertEquals(
            LocalDateTime.parse("2026-10-03T12:30:00"),
            assignmentList.get(0).getEstimatedArrival()
        );
    }

    @Test
    public void testGetAssignmentArrivalNull() {
        assertNull(assignmentList.get(1).getEstimatedArrival());
    }

    @Test
    public void testGetAssignmentCompletedAtNull() {
        assertNull(assignmentList.get(0).getCompletedAt());
    }

    @Test
    public void testGetAssignmentReliefRequest() {
        assertNotNull(assignmentList.get(0).getReliefRequest());

        assertEquals(
            UUID.fromString("a7867377-660d-4072-a2d0-3e67b65adb0f"),
            assignmentList.get(0).getReliefRequest().getRequestId()
        );
    }

    @Test
    public void testGetAssignmentRequestNull() {
        assertNull(assignmentList.get(1).getReliefRequest());
    }

    @Test
    public void testGetAssignmentVolunteer() {
        assertNotNull(assignmentList.get(0).getVolunteer());
    }

    @Test
    public void testGetAssignmentVolunteerNull() {
        assertNull(assignmentList.get(1).getVolunteer());
    }

    @Test
    public void testGetAssignmentSelectedShelter() {
        assertNotNull(assignmentList.get(0).getSelectedShelter());

        assertEquals(
            UUID.fromString("58466cbc-4420-45a3-a8ba-0d7361d1ccd7"),
            assignmentList.get(0).getSelectedShelter().getShelterId()
        );
    }

    @Test
    public void testGetAssignmentShelterNull() {
        assertNull(assignmentList.get(1).getSelectedShelter());
    }

    @Test
    public void testGetAssignmentVictims() {
        assertEquals(2, assignmentList.get(0).getVictims().size());

        assertEquals(
            "Marcus",
            assignmentList.get(0).getVictims().get(0).getFirstName()
        );
    }

    @Test
    public void testGetAssignmentStatusPreserved() {
        assertEquals(
            AssignmentStatus.ASSIGNED,
            assignmentList.get(0).getStatus()
        );
    }

    @Test
    public void testGetAssignmentsSizeZero() {
        DataLoader emptyLoader = new DataLoader(
            "src/test/resources/users_assignments_test.json"
        );

        emptyLoader.setReliefRequestFileName(
            "src/test/resources/relief_requests_test.json"
        );

        emptyLoader.setShelterFileName(
            "src/test/resources/shelters_test.json"
        );

        emptyLoader.setAssignmentFileName(
            "src/test/resources/assignments_empty_test.json"
        );

        ArrayList<ReliefAssignment> emptyAssignments =
            emptyLoader.getAssignments();

        assertEquals(0, emptyAssignments.size());
    }

    @Test
    public void testGetAssignmentsInvalidUUID() {
        DataLoader invalidLoader = new DataLoader();

        invalidLoader.setAssignmentFileName(
            "src/test/resources/assignments_invalid_uuid_test.json"
        );

        ArrayList<ReliefAssignment> assignments =
            invalidLoader.getAssignments();

        assertEquals(1, assignments.size());

        assertEquals(
            UUID.fromString("2268534d-5e00-48d2-a406-2fa5a724999d"),
            assignments.get(0).getAssignmentId()
        );
    }

    // ==================================================
    // getHurricaneEvents() Tests
    // ==================================================

    @Test
    public void testGetHurricaneEventsSize() {
        assertEquals(2, hurricaneList.size());
    }

    @Test
    public void testGetHurricaneStormId() {
        assertEquals(
            UUID.fromString("5014df20-7979-4540-80aa-be886696d848"),
            hurricaneList.get(0).getStormId()
        );
    }

    @Test
    public void testGetHurricaneName() {
        assertEquals(
            "Hurricane Iris",
            hurricaneList.get(0).getName()
        );
    }

    @Test
    public void testGetHurricaneCategory() {
        assertEquals(
            2,
            hurricaneList.get(0).getCategory()
        );
    }

    @Test
    public void testGetHurricaneStormType() {
        assertEquals(
            StormType.HURRICANE,
            hurricaneList.get(0).getStormType()
        );
    }

    @Test
    public void testGetHurricaneLocation() {
        assertNotNull(hurricaneList.get(0).getLocation());

        assertEquals(
            "South Carolina Coast",
            hurricaneList.get(0).getLocation().getRegion()
        );
    }

    @Test
    public void testGetHurricaneAddress() {
        assertEquals(
            "Atlantic Ocean",
            hurricaneList.get(0).getLocation().getAddress()
        );
    }

    @Test
    public void testGetHurricaneSecondStorm() {
        assertEquals(
            "Hurricane Rowan",
            hurricaneList.get(1).getName()
        );

        assertEquals(
            1,
            hurricaneList.get(1).getCategory()
        );
    }

    @Test
    public void testGetHurricaneEventsSizeZero() {
        DataLoader emptyLoader = new DataLoader();

        emptyLoader.setHurricaneEventFileName(
            "src/test/resources/hurricane_events_empty_test.json"
        );

        ArrayList<HurricaneEvent> emptyHurricanes =
            emptyLoader.getHurricaneEvents();

        assertEquals(0, emptyHurricanes.size());
    }

    @Test
    public void testGetHurricaneEventsInvalidUUID() {
        DataLoader invalidLoader = new DataLoader();

        invalidLoader.setHurricaneEventFileName(
            "src/test/resources/hurricane_events_invalid_test.json"
        );

        ArrayList<HurricaneEvent> hurricanes =
            invalidLoader.getHurricaneEvents();

        // The invalid storm should be skipped.
        // Both valid storms should still be loaded.
        assertEquals(2, hurricanes.size());

        assertEquals("Hurricane Iris",
            hurricanes.get(0).getName());

        assertEquals("Hurricane Rowan",
            hurricanes.get(1).getName());
    }

    @Test
    public void testGetHurricaneMissingCategory() {
        DataLoader invalidLoader = new DataLoader();

        invalidLoader.setHurricaneEventFileName(
            "src/test/resources/hurricane_missing_category_test.json"
        );

        ArrayList<HurricaneEvent> hurricanes =
            invalidLoader.getHurricaneEvents();

        assertEquals(1, hurricanes.size());
        assertEquals("Hurricane Rowan", hurricanes.get(0).getName());
    }

    @Test
    public void testGetHurricaneInvalidStormType() {
        DataLoader invalidLoader = new DataLoader();

        invalidLoader.setHurricaneEventFileName(
            "src/test/resources/hurricane_invalid_type_test.json"
        );

        ArrayList<HurricaneEvent> hurricanes =
            invalidLoader.getHurricaneEvents();

        assertEquals(1, hurricanes.size());
        assertEquals("Hurricane Rowan", hurricanes.get(0).getName());
    }

    @Test
    public void testGetHurricaneMissingLocation() {
        DataLoader invalidLoader = new DataLoader();

        invalidLoader.setHurricaneEventFileName(
            "src/test/resources/hurricane_missing_location_test.json"
        );

        ArrayList<HurricaneEvent> hurricanes =
            invalidLoader.getHurricaneEvents();

        assertEquals(1, hurricanes.size());
        assertEquals("Hurricane Rowan", hurricanes.get(0).getName());
    }

    /**
    * Tests that a missing hurricane data file causes an exception.
    */
    @Test
    public void testGetHurricaneMissingFile() {
        DataLoader invalidLoader = new DataLoader();

        invalidLoader.setHurricaneEventFileName(
            "src/test/resources/file_that_does_not_exist.json"
        );

        // Verify that a missing file causes an exception.
        assertThrows(IllegalStateException.class, () -> {
            invalidLoader.getHurricaneEvents();
        });
    }

    @Test
    public void testGetHurricaneInvalidCategory() {
        DataLoader invalidLoader = new DataLoader();

        invalidLoader.setHurricaneEventFileName(
            "src/test/resources/hurricane_invalid_category_test.json"
        );

        ArrayList<HurricaneEvent> hurricanes =
            invalidLoader.getHurricaneEvents();

        assertEquals(1, hurricanes.size());
        assertEquals("Hurricane Rowan", hurricanes.get(0).getName());
    }
}
