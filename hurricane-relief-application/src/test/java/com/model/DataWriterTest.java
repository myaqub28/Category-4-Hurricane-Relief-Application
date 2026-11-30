package com.model;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.UUID;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Unit tests for DataWriter
 *
 * @author Muhammad Yaqub
 */
public class DataWriterTest {
    private Path usersFile;
    private Path sheltersFile;
    private Path resourcesFile;
    private Path hurricaneEventsFile;
    private Path assignmentsFile;
    private Path reliefRequestsFile;
    private Map<Path, byte[]> originalFileContents;

    /**
     * Backs up each JSON data file before a test can modify it
     */
    @BeforeEach
    public void setUp() throws IOException {
        usersFile = Path.of(DataConstants.USER_TEMP_FILE_NAME);
        sheltersFile = Path.of(DataConstants.SHELTER_FILE_NAME);
        resourcesFile = Path.of(DataConstants.RESSOURCE_FILE_NAME);
        hurricaneEventsFile = Path.of(
                DataConstants.HURRICANE_EVENT_FILE_NAME);
        assignmentsFile = Path.of(DataConstants.ASSIGNMENT_FILE_NAME);
        reliefRequestsFile = Path.of(
                DataConstants.RELIEF_REQUEST_FILE_NAME);

        originalFileContents = new HashMap<Path, byte[]>();

        backupFile(usersFile);
        backupFile(sheltersFile);
        backupFile(resourcesFile);
        backupFile(hurricaneEventsFile);
        backupFile(assignmentsFile);
        backupFile(reliefRequestsFile);
    }

    /**
     * Restores the original JSON data after each test
     */
    @AfterEach
    public void tearDown() throws IOException {
        for (Map.Entry<Path, byte[]> entry
                : originalFileContents.entrySet()) {
            Files.write(entry.getKey(), entry.getValue());
        }
    }

    /**
     * Saves a files current contents so the test can restore it afterward
     *
     * @param file the JSON file to back up
     * @throws IOException if the file cannot be read
     */
    private void backupFile(Path file) throws IOException {
        originalFileContents.put(file, Files.readAllBytes(file));
    }

    @Test
    public void saveUsersReturnsFalseForNullList() {
        assertFalse(DataWriter.saveUsers(null));
    }

    @Test
    public void saveSheltersReturnsFalseForNullList() {
        assertFalse(DataWriter.saveShelters(null));
    }

    @Test
    public void saveResourcesReturnsFalseForNullList() {
        assertFalse(DataWriter.saveResources(null));
    }

    @Test
    public void saveHurricaneEventsReturnsFalseForNullList() {
        assertFalse(DataWriter.saveHurricaneEvents(null));
    }

    @Test
    public void saveAssignmentsReturnsFalseForNullList() {
        assertFalse(DataWriter.saveAssignments(null));
    }

    @Test
    public void saveReliefRequestsReturnsFalseForNullList() {
        assertFalse(DataWriter.saveReliefRequests(null));
    }

    @Test
    public void saveUsersReturnsFalseForUserWithoutId() {
        ArrayList<User> users = new ArrayList<User>();
        users.add(new User(null, "Test", "User",
                "testuser", UserType.VICTIM));

        assertFalse(DataWriter.saveUsers(users));
    }

    @Test
    public void saveSheltersReturnsFalseForShelterWithoutId() {
        ArrayList<ShelterService> services =
                new ArrayList<ShelterService>();
        services.add(ShelterService.FOOD_AND_WATER);

        Shelter shelter = new Shelter(null, "Test Shelter",
                ShelterStatus.OPEN, true,
                new Location(0, 0, "Test Street", "SC", "Test Zone"),
                true, services, 50, 10, LocalDateTime.now());

        ArrayList<Shelter> shelters = new ArrayList<Shelter>();
        shelters.add(shelter);

        assertFalse(DataWriter.saveShelters(shelters));
    }

    @Test
    public void saveResourcesReturnsFalseForNegativeQuantity() {
        ArrayList<ReliefResource> resources =
                new ArrayList<ReliefResource>();

        resources.add(new ReliefResource(UUID.randomUUID(),
                "Water", ResourceType.WATER, -1));

        assertFalse(DataWriter.saveResources(resources));
    }

    @Test
    public void saveHurricaneEventsReturnsFalseForNegativeCategory() {
        ArrayList<HurricaneEvent> events =
                new ArrayList<HurricaneEvent>();

        events.add(new HurricaneEvent(UUID.randomUUID(),
                "Test Storm", -1, StormType.HURRICANE,
                new Location(0, 0, "Ocean", "SC", "Offshore")));

        assertFalse(DataWriter.saveHurricaneEvents(events));
    }

    @Test
    public void saveAssignmentsReturnsFalseForAssignmentWithoutRequest() {
        ReliefAssignment assignment = new ReliefAssignment(
                UUID.randomUUID(), null, AssignmentStatus.AVAILABLE,
                null, null);

        ArrayList<ReliefAssignment> assignments =
                new ArrayList<ReliefAssignment>();
        assignments.add(assignment);

        assertFalse(DataWriter.saveAssignments(assignments));
    }

    @Test
    public void saveReliefRequestsReturnsFalseForRequestWithoutLocation() {
        ReliefRequest request = new ReliefRequest(
                RequestType.TRANSPORTATION, Urgency.HIGH,
                false, null, null);

        ArrayList<ReliefRequest> requests =
                new ArrayList<ReliefRequest>();
        requests.add(request);

        assertFalse(DataWriter.saveReliefRequests(requests));
    }

    @Test
    public void saveSheltersWritesValidShelterToJsonFile()
            throws IOException {
        ArrayList<ShelterService> services =
                new ArrayList<ShelterService>();
        services.add(ShelterService.FOOD_AND_WATER);

        Shelter shelter = new Shelter(UUID.randomUUID(),
                "Writer Test Shelter", ShelterStatus.OPEN, true,
                new Location(0, 0, "Writer Test Street",
                        "SC", "Test Zone"),
                true, services, 25, 0,
                LocalDateTime.of(2026, 10, 31, 12, 0));

        ArrayList<Shelter> shelters = new ArrayList<Shelter>();
        shelters.add(shelter);

        boolean saved = DataWriter.saveShelters(shelters);

        String savedJson = Files.readString(sheltersFile);

        assertTrue(saved);
        assertTrue(savedJson.contains("Writer Test Shelter"));
    }

    @Test
    public void saveUsersWritesValidUserToJsonFile() throws IOException {
        ArrayList<User> users = new ArrayList<User>();
        users.add(new User(UUID.randomUUID(), "Writer", "User",
                "writer_user_987", UserType.VICTIM));

        boolean saved = DataWriter.saveUsers(users);

        String savedJson = Files.readString(usersFile);

        assertTrue(saved);
        assertTrue(savedJson.contains("writer_user_987"));
    }

    @Test
    public void saveResourcesWritesValidResourceToJsonFile()
            throws IOException {
        ArrayList<ReliefResource> resources =
                new ArrayList<ReliefResource>();
        resources.add(new ReliefResource(UUID.randomUUID(),
                "Writer Test Water", ResourceType.WATER, 25));

        boolean saved = DataWriter.saveResources(resources);

        String savedJson = Files.readString(resourcesFile);

        assertTrue(saved);
        assertTrue(savedJson.contains("Writer Test Water"));
    }

    @Test
    public void saveHurricaneEventsWritesValidEventToJsonFile()
            throws IOException {
        ArrayList<HurricaneEvent> events =
                new ArrayList<HurricaneEvent>();
        events.add(new HurricaneEvent(UUID.randomUUID(),
                "Writer Test Storm", 2, StormType.HURRICANE,
                new Location(0, 0, "Test Ocean", "SC", "Offshore")));

        boolean saved = DataWriter.saveHurricaneEvents(events);

        String savedJson = Files.readString(hurricaneEventsFile);

        assertTrue(saved);
        assertTrue(savedJson.contains("Writer Test Storm"));
    }

    @Test
    public void saveReliefRequestsWritesValidRequestToJsonFile()
            throws IOException {
        ReliefRequest request = new ReliefRequest(
                RequestType.TRANSPORTATION, Urgency.HIGH,
                false, null,
                new Location(0, 0, "Writer Request Address",
                        "SC", "Test Zone"));

        ArrayList<ReliefRequest> requests =
                new ArrayList<ReliefRequest>();
        requests.add(request);

        boolean saved = DataWriter.saveReliefRequests(requests);

        String savedJson = Files.readString(reliefRequestsFile);

        assertTrue(saved);
        assertTrue(savedJson.contains("Writer Request Address"));
    }

    @Test
    public void saveAssignmentsWritesValidAssignmentToJsonFile()
            throws IOException {
        ReliefRequest request = new ReliefRequest(
                RequestType.TRANSPORTATION, Urgency.HIGH,
                false, null,
                new Location(0, 0, "Assignment Test Address",
                        "SC", "Test Zone"));

        ReliefAssignment assignment = new ReliefAssignment(
                UUID.randomUUID(), request, AssignmentStatus.AVAILABLE,
                null, null);

        ArrayList<ReliefAssignment> assignments =
                new ArrayList<ReliefAssignment>();
        assignments.add(assignment);

        boolean saved = DataWriter.saveAssignments(assignments);

        String savedJson = Files.readString(assignmentsFile);

        assertTrue(saved);
        assertTrue(savedJson.contains(
                assignment.getAssignmentId().toString()));
    }

    @Test
    public void saveSheltersReturnsFalseWhenServicesContainNull() {
        ArrayList<ShelterService> services =
                new ArrayList<ShelterService>();
        services.add(null);

        Shelter shelter = new Shelter(UUID.randomUUID(),
                "Test Shelter", ShelterStatus.OPEN, true,
                new Location(0, 0, "Test Street", "SC", "Test Zone"),
                true, services, 50, 10, LocalDateTime.now());

        ArrayList<Shelter> shelters = new ArrayList<Shelter>();
        shelters.add(shelter);

        assertFalse(DataWriter.saveShelters(shelters));
    }

    @Test
    public void saveResourcesReturnsFalseForBlankResourceName() {
        ArrayList<ReliefResource> resources =
                new ArrayList<ReliefResource>();

        resources.add(new ReliefResource(UUID.randomUUID(),
                "   ", ResourceType.WATER, 10));

        assertFalse(DataWriter.saveResources(resources));
    }

    @Test
    public void saveHurricaneEventsReturnsFalseForBlankEventName() {
        ArrayList<HurricaneEvent> events =
                new ArrayList<HurricaneEvent>();

        events.add(new HurricaneEvent(UUID.randomUUID(),
                "   ", 2, StormType.HURRICANE,
                new Location(0, 0, "Ocean", "SC", "Offshore")));

        assertFalse(DataWriter.saveHurricaneEvents(events));
    }

    @Test
    public void saveSheltersWritesOccupantsAndPetsToJsonFile()
            throws IOException {
        ArrayList<ShelterService> services =
                new ArrayList<ShelterService>();
        services.add(ShelterService.FOOD_AND_WATER);

        Shelter shelter = new Shelter(UUID.randomUUID(),
                "Occupied Test Shelter", ShelterStatus.OPEN, true,
                new Location(0, 0, "Occupied Test Street",
                        "SC", "Test Zone"),
                true, services, 25, 0,
                LocalDateTime.of(2026, 10, 31, 12, 0));

        ArrayList<VictimProfile> occupants =
                new ArrayList<VictimProfile>();
        occupants.add(new VictimProfile("Avery", "Smith",
                30, false, false));

        shelter.checkIn(occupants, "Buddy");

        ArrayList<Shelter> shelters = new ArrayList<Shelter>();
        shelters.add(shelter);

        boolean saved = DataWriter.saveShelters(shelters);

        String savedJson = Files.readString(sheltersFile);

        assertTrue(saved);
        assertTrue(savedJson.contains("Avery"));
        assertTrue(savedJson.contains("Buddy"));
    }

    @Test
    public void saveUsersWritesProfilesAndFamilyMembersToJsonFile()
            throws IOException {
        User user = new User(UUID.randomUUID(), "Profile", "User",
                "profile_user_987", UserType.VOLUNTEER);

        user.setVictimProfile(new VictimProfile("Profile", "User",
                30, true, false));
        user.addVictim("Family", "Member", 12, false, false);

        ArrayList<VolunteerSkill> skills =
                new ArrayList<VolunteerSkill>();
        skills.add(VolunteerSkill.TRANSPORTATION);

        user.setVolunteerProfile(new VolunteerProfile(skills,
                VolunteerAvailability.AVAILABLE, false));

        ArrayList<User> users = new ArrayList<User>();
        users.add(user);

        boolean saved = DataWriter.saveUsers(users);

        String savedJson = Files.readString(usersFile);

        assertTrue(saved);
        assertTrue(savedJson.contains("Family"));
        assertTrue(savedJson.contains("TRANSPORTATION"));
    }

    @Test
    public void saveReliefRequestsWritesFamilyAndDetailsToJsonFile()
            throws IOException {
        User user = new User(UUID.randomUUID(), "Request", "User",
                "request_user_987", UserType.VICTIM);
        user.addVictim("Family", "Member", 12, false, false);

        ReliefRequest request = new ReliefRequest(UUID.randomUUID(),
                RequestType.TRANSPORTATION, Urgency.HIGH, true,
                RequestStatus.SUBMITTED,
                LocalDateTime.of(2026, 10, 31, 12, 0), user,
                LocalDateTime.of(2026, 10, 31, 13, 0),
                new Location(0, 0, "Detailed Request Address",
                        "SC", "Test Zone"));

        request.setRequestDetails("803-555-1234",
                "Needs medical support", "Buddy", "Dog");

        ArrayList<ReliefRequest> requests =
                new ArrayList<ReliefRequest>();
        requests.add(request);

        boolean saved = DataWriter.saveReliefRequests(requests);

        String savedJson = Files.readString(reliefRequestsFile);

        assertTrue(saved);
        assertTrue(savedJson.contains("Family"));
        assertTrue(savedJson.contains("Buddy"));
    }

    @Test
    public void saveAssignmentsWritesVolunteerAndShelterToJsonFile()
            throws IOException {
        User volunteer = new User(UUID.randomUUID(), "Volunteer",
                "User", "volunteer_user_987", UserType.VOLUNTEER);

        ArrayList<VolunteerSkill> skills =
                new ArrayList<VolunteerSkill>();
        skills.add(VolunteerSkill.TRANSPORTATION);

        VolunteerProfile volunteerProfile = new VolunteerProfile(
                skills, VolunteerAvailability.AVAILABLE, false);
        volunteer.setVolunteerProfile(volunteerProfile);

        ReliefRequest request = new ReliefRequest(
                RequestType.TRANSPORTATION, Urgency.HIGH, false,
                null, new Location(0, 0, "Assignment Address",
                        "SC", "Test Zone"));

        ReliefAssignment assignment = new ReliefAssignment(
                UUID.randomUUID(), request, AssignmentStatus.AVAILABLE,
                null, null);
        assignment.assignVolunteer(volunteerProfile);

        ArrayList<ShelterService> services =
                new ArrayList<ShelterService>();
        services.add(ShelterService.FOOD_AND_WATER);

        Shelter shelter = new Shelter(UUID.randomUUID(),
                "Assignment Shelter", ShelterStatus.OPEN, true,
                new Location(0, 0, "Shelter Address",
                        "SC", "Test Zone"),
                true, services, 50, 0,
                LocalDateTime.of(2026, 10, 31, 12, 0));

        assignment.setSelectedShelter(shelter);

        ArrayList<ReliefAssignment> assignments =
                new ArrayList<ReliefAssignment>();
        assignments.add(assignment);

        boolean saved = DataWriter.saveAssignments(assignments);

        String savedJson = Files.readString(assignmentsFile);

        assertTrue(saved);
        assertTrue(savedJson.contains(
                volunteer.getUserId().toString()));
        assertTrue(savedJson.contains(
                shelter.getShelterId().toString()));
    }

    @Test
    public void saveReliefRequestsReturnsFalseForRequestWithNullVictim() {
        ReliefRequest request = new ReliefRequest(
                RequestType.TRANSPORTATION, Urgency.HIGH,
                false, null,
                new Location(0, 0, "Null Victim Address",
                        "SC", "Test Zone"));

        ArrayList<VictimProfile> victims =
                new ArrayList<VictimProfile>();
        victims.add(null);
        request.setVictims(victims);

        ArrayList<ReliefRequest> requests =
                new ArrayList<ReliefRequest>();
        requests.add(request);

        assertFalse(DataWriter.saveReliefRequests(requests));
    }

    @Test
    public void saveUsersReturnsFalseForUserWithNullFamilyMember() {
        User user = new User(UUID.randomUUID(), "Test", "User",
                "null_family_user", UserType.VICTIM);

        user.getVictims().add(null);

        ArrayList<User> users = new ArrayList<User>();
        users.add(user);

        assertFalse(DataWriter.saveUsers(users));
    }

    @Test
    public void saveAssignmentsReturnsFalseForShelterWithoutId() {
        ReliefRequest request = new ReliefRequest(
                RequestType.TRANSPORTATION, Urgency.HIGH,
                false, null,
                new Location(0, 0, "Assignment Test Address",
                        "SC", "Test Zone"));

        ReliefAssignment assignment = new ReliefAssignment(
                UUID.randomUUID(), request, AssignmentStatus.AVAILABLE,
                null, null);

        ArrayList<ShelterService> services =
                new ArrayList<ShelterService>();
        services.add(ShelterService.FOOD_AND_WATER);

        Shelter shelter = new Shelter(null, "Invalid Shelter",
                ShelterStatus.OPEN, true,
                new Location(0, 0, "Shelter Address",
                        "SC", "Test Zone"),
                true, services, 50, 0,
                LocalDateTime.of(2026, 10, 31, 12, 0));

        assignment.setSelectedShelter(shelter);

        ArrayList<ReliefAssignment> assignments =
                new ArrayList<ReliefAssignment>();
        assignments.add(assignment);

        assertFalse(DataWriter.saveAssignments(assignments));
    }

    @Test
    public void saveSheltersReturnsFalseForNegativeCapacity() {
        ArrayList<ShelterService> services =
                new ArrayList<ShelterService>();
        services.add(ShelterService.FOOD_AND_WATER);

        Shelter shelter = new Shelter(UUID.randomUUID(),
                "Negative Capacity Shelter", ShelterStatus.OPEN, true,
                new Location(0, 0, "Test Street", "SC", "Test Zone"),
                true, services, -1, 0,
                LocalDateTime.of(2026, 10, 31, 12, 0));

        ArrayList<Shelter> shelters = new ArrayList<Shelter>();
        shelters.add(shelter);

        assertFalse(DataWriter.saveShelters(shelters));
    }

    @Test
    public void saveUsersReturnsFalseForVolunteerWithNullAvailability() {
        User user = new User(UUID.randomUUID(), "Volunteer", "User",
                "null_availability_user", UserType.VOLUNTEER);

        ArrayList<VolunteerSkill> skills =
                new ArrayList<VolunteerSkill>();
        skills.add(VolunteerSkill.TRANSPORTATION);

        VolunteerProfile profile = new VolunteerProfile(skills,
                null, false);
        user.setVolunteerProfile(profile);

        ArrayList<User> users = new ArrayList<User>();
        users.add(user);

        assertFalse(DataWriter.saveUsers(users));
    }
}