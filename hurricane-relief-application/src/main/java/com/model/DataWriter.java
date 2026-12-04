package com.model;

import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.UUID;

import org.json.simple.JSONArray;
import org.json.simple.JSONObject;

import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

import java.io.FileReader;
import org.json.simple.parser.JSONParser;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

/**
 * Saves application data to the appropriate data files.
 *
 * @author Muhammad Yaqub
 * @author paterson tia
 * @author Myra Walker
 */
public class DataWriter {

        /**
         * Saves reports using a temporary file before replacing stored data
         *
         * @param reports the reports to save
         * @throws IOException if the reports cannot be saved
         */
        @SuppressWarnings("unchecked")
        public static void saveIssueReports(
                ArrayList<IssueReport> reports) throws IOException {
                if (reports == null) {
                throw new IllegalArgumentException(
                        "The report list is required.");
                }

                JSONArray reportArray = new JSONArray();

                for (IssueReport report : reports) {
                if (report == null) {
                        throw new IllegalArgumentException(
                                "The report list contains a missing report.");
                }

                JSONObject json = new JSONObject();

                json.put(DataConstants.ISSUE_REPORT_ID,
                        report.getReportId().toString());
                json.put(DataConstants.ISSUE_REPORT_ASSIGNMENT_ID,
                        report.getAssignmentId().toString());
                json.put(DataConstants.ISSUE_REPORT_REPORTER_ID,
                        report.getReporterUserId().toString());
                json.put(DataConstants.ISSUE_REPORT_TYPE,
                        report.getIssueType().name());
                json.put(DataConstants.ISSUE_REPORT_DESCRIPTION,
                        report.getDescription());
                json.put(DataConstants.ISSUE_REPORT_CREATED_AT,
                        report.getCreatedAt().toString());

                reportArray.add(json);
                }

                Path destination = Path.of(
                        DataConstants.ISSUE_REPORT_FILE_NAME).toAbsolutePath();

                Path temporary = Files.createTempFile(
                        destination.getParent(), "issue-reports-", ".tmp");

                try {
                Files.writeString(temporary, reportArray.toJSONString(),
                        StandardCharsets.UTF_8);

                try {
                        Files.move(temporary, destination,
                                StandardCopyOption.ATOMIC_MOVE,
                                StandardCopyOption.REPLACE_EXISTING);
                } catch (AtomicMoveNotSupportedException exception) {
                        Files.move(temporary, destination,
                                StandardCopyOption.REPLACE_EXISTING);
                }
                } finally {
                Files.deleteIfExists(temporary);
                }
        }

        /**
         * Saves user information to a test JSON file.
         * Validates users and family members before saving.
         * Returns false if a user or family member is null.
         * NOTE: This does not overwrite the original users.json.
         *
         * @param users the users to save
         * @return true if the users were saved successfully, false otherwise
         */
        public static boolean saveUsers(ArrayList<User> users) {
                if (users == null) {
                        return false;
                }

                JSONArray userArray = new JSONArray();

                for (User user : users) {
                        if (user == null || user.getUserId() == null
                                        || user.getUserType() == null) {
                                return false;
                        }

                        JSONObject userJSON = new JSONObject();
                        userJSON.put(DataConstants.USER_ID, user.getUserId().toString());
                        userJSON.put(DataConstants.USER_FIRST_NAME, user.getFirstName());
                        userJSON.put(DataConstants.USER_LAST_NAME, user.getLastName());
                        userJSON.put(DataConstants.USER_USER_NAME, user.getUserName());
                        userJSON.put(DataConstants.USER_EMAIL, user.getEmail());
                        userJSON.put(DataConstants.USER_PHONE_NUMBER, user.getPhoneNumber());
                        userJSON.put(DataConstants.USER_PASSWORD_HASH, user.getPasswordHash());
                        userJSON.put(DataConstants.USER_USER_TYPE, user.getUserType().name());
                        userJSON.put(DataConstants.USER_LOCATION_PERMISSION_GRANTED,
                                        user.isLocationPermissionGranted());

                        JSONObject victimProfileJSON = null;
                        if (user.getVictimProfile() != null) {
                                VictimProfile profile = user.getVictimProfile();
                                victimProfileJSON = new JSONObject();
                                victimProfileJSON.put(DataConstants.VICTIM_PROFILE_AGE,
                                                profile.getAge());
                                victimProfileJSON.put(DataConstants.VICTIM_PROFILE_HAS_PET,
                                                profile.gethasPet());
                                victimProfileJSON.put(DataConstants.VICTIM_PROFILE_HAS_SERVICE_ANIMAL,
                                                profile.gethasServiceAnimal());
                        }
                        userJSON.put(DataConstants.USER_VICTIM_PROFILE, victimProfileJSON);

                        // Check that the user's family member list is not null.
                        if (user.getVictims() == null) {
                                return false;
                        }

                        JSONArray victimsJSON = new JSONArray();

                        for (VictimProfile victim : user.getVictims()) {
                                // Reject null family members to prevent a NullPointerException.
                                if (victim == null) {
                                        return false;
                                }

                                JSONObject victimJSON = new JSONObject();
                                victimJSON.put(DataConstants.VICTIMS_FIRST_NAME, victim.getFirstName());
                                victimJSON.put(DataConstants.VICTIMS_LAST_NAME, victim.getLastName());
                                victimJSON.put(DataConstants.VICTIMS_AGE, victim.getAge());
                                victimJSON.put(DataConstants.VICTIMS_HAS_PET, victim.gethasPet());
                                victimJSON.put(DataConstants.VICTIMS_HAS_SERVICE_ANIMAL,
                                                victim.gethasServiceAnimal());

                                victimsJSON.add(victimJSON);
                        }

                        userJSON.put(DataConstants.USER_VICTIMS, victimsJSON);

                        // Keep existing volunteer information when saving users for this test.
                        JSONObject volunteerJSON = null;
                        if (user.getVolunteerProfile() != null) {
                                VolunteerProfile profile = user.getVolunteerProfile();

                                // Reject volunteers with null availability to prevent a NullPointerException.
                                if (profile.getAvailability() == null) {
                                        return false;
                                }

                                volunteerJSON = new JSONObject();
                                JSONArray skillsJSON = new JSONArray();
                                for (VolunteerSkill skill : profile.getSkills()) {
                                        skillsJSON.add(skill.name());
                                }
                                volunteerJSON.put(DataConstants.VOLUNTEER_PROFILE_SKILLS, skillsJSON);
                                volunteerJSON.put(DataConstants.VOLUNTEER_PROFILE_AVAILABILITY,
                                                profile.getAvailability().name());
                                volunteerJSON.put(DataConstants.VOLUNTEER_PROFILE_RELIEF_COORDINATOR,
                                                profile.getReliefCoordinator());
                        }
                        userJSON.put(DataConstants.USER_VOLUNTEER_PROFILE, volunteerJSON);
                        // userJSON.put(DataConstants.USER_RELIEF_COORDINATOR_PROFILE, null);

                        userArray.add(userJSON);
                }

                // Select the appropriate file based on the execution environment.
                String fileName = DataConstants.isJUnitTest()
                        ? DataConstants.USER_TEMP_FILE_NAME
                        : DataConstants.USER_FILE_NAME;

                try (FileWriter fileWriter = new FileWriter(fileName)) {
                        fileWriter.write(userArray.toJSONString());
                        return true;
                } catch (IOException exception) {
                        System.out.println("Could not save users: " + exception.getMessage());
                        return false;
                }
        }

        /**
         * Saves the volunteer's editable profile information without
         * changing other stored user information.
         *
         * @param user the volunteer whose profile is being saved
         * @return true if the profile was successfully saved
         */
        static boolean saveVolunteerProfile(User user) {
        if (user == null || user.getUserId() == null
                || user.getVolunteerProfile() == null) {
                return false;
        }

        String fileName = DataConstants.isJUnitTest()
                ? DataConstants.USER_TEMP_FILE_NAME
                : DataConstants.USER_FILE_NAME;

        VolunteerProfile profile = user.getVolunteerProfile();

        try {
                JSONArray users;

                try (FileReader reader = new FileReader(fileName)) {
                users = (JSONArray) new JSONParser().parse(reader);
                }

                for (Object object : users) {
                JSONObject userJSON = (JSONObject) object;

                if (!user.getUserId().toString().equals(
                        userJSON.get(DataConstants.USER_ID))) {
                        continue;
                }

                JSONObject volunteerJSON = (JSONObject)
                        userJSON.get(DataConstants.USER_VOLUNTEER_PROFILE);

                if (volunteerJSON == null) {
                        return false;
                }

                JSONArray skillsJSON = new JSONArray();

                for (VolunteerSkill skill : profile.getSkills()) {
                        skillsJSON.add(skill.name());
                }

                userJSON.put(DataConstants.USER_PHONE_NUMBER,
                        user.getPhoneNumber());

                volunteerJSON.put(DataConstants.VOLUNTEER_PROFILE_SKILLS,
                        skillsJSON);

                volunteerJSON.put(DataConstants.VOLUNTEER_PROFILE_AVAILABILITY,
                        profile.getAvailability().name());

                Path original = Path.of(fileName);
                Path temporary = Files.createTempFile(
                        original.toAbsolutePath().getParent(), "users-", ".tmp");

                try {
                        Files.writeString(temporary, users.toJSONString());

                        Files.move(temporary, original,
                                StandardCopyOption.ATOMIC_MOVE,
                                StandardCopyOption.REPLACE_EXISTING);

                        return true;
                } finally {
                        Files.deleteIfExists(temporary);
                }
                }
        } catch (Exception exception) {
                System.out.println("Could not save volunteer profile: "
                        + exception.getMessage());
        }

        return false;
        }

        /**
         * Saves the list of shelters
         *
         * @param shelters the shelters to save
         * @return true if shelters are saved successfully,
         *         false otherwise
         */
        public static boolean saveShelters(ArrayList<Shelter> shelters) {
                return saveSheltersToFile(shelters, DataConstants.SHELTER_FILE_NAME);
        }

        /**
         * Saves shelters to the specified JSON file.
         * Checks for missing required information, negative shelter capacity,
         * and null shelter services before saving.
         *
         * @param shelters the shelters to save
         * @param fileName the destination file name
         * @return true if shelters are saved successfully; otherwise false
         */
        private static boolean saveSheltersToFile(ArrayList<Shelter> shelters,
                        String fileName) {
                if (shelters == null || fileName == null) {
                        return false;
                }

                JSONArray shelterArray = new JSONArray();

                for (Shelter shelter : shelters) {
                        // Reject shelters with missing required information or invalid capacity.
                        if (shelter == null || shelter.getShelterId() == null
                                        || shelter.getStatus() == null || shelter.getLocation() == null
                                        || shelter.getAvailableServices() == null || shelter.getLastUpdated() == null
                                        || shelter.getCapacity() < 0) {
                                return false;
                        }

                        for (ShelterService service : shelter.getAvailableServices()) {
                                if (service == null) {
                                        return false;
                                }
                        }
                        shelterArray.add(getShelterJSON(shelter));
                }

                try (FileWriter fileWriter = new FileWriter(fileName)) {
                        fileWriter.write(shelterArray.toJSONString());
                        return true;
                } catch (IOException exception) {
                        return false;
                }
        }

        /**
         * Saves the list of relief resources
         *
         * @param resources the resources to save
         * @return true if resources are saved successfully otherwise false
         */
        public static boolean saveResources(ArrayList<ReliefResource> resources) {
                return saveResourcesToFile(resources, DataConstants.RESSOURCE_FILE_NAME);
        }

        /**
         * Saves resources to the JSON file
         *
         * @param resources the resources to save
         * @param fileName  the destination file
         * @return true if resources are saved successfully otherwise false
         */
        private static boolean saveResourcesToFile(ArrayList<ReliefResource> resources, String fileName) {
                if (resources == null || fileName == null) {
                        return false;
                }
                JSONArray resourceArray = new JSONArray();
                for (ReliefResource resource : resources) {
                        if (resource == null || resource.getResourceId() == null
                                        || resource.getName() == null || resource.getName().trim().isEmpty()
                                        || resource.getResourceType() == null || resource.getQuantity() < 0
                                        || (resource.getShelter() != null
                                                        && resource.getShelter().getShelterId() == null)) {
                                return false;
                        }
                        JSONObject resourceJSON = new JSONObject();
                        resourceJSON.put(DataConstants.RESOURCE_ID, resource.getResourceId().toString());
                        resourceJSON.put(DataConstants.RESOURCE_NAME, resource.getName());
                        resourceJSON.put(DataConstants.RESOURCE_TYPE, resource.getResourceType().name());
                        resourceJSON.put(DataConstants.RESOURCE_QUANTITY, resource.getQuantity());
                        resourceJSON.put(DataConstants.RESOURCE_SHELTER,
                                        resource.getShelter() == null ? null
                                                        : resource.getShelter().getShelterId().toString());
                        resourceArray.add(resourceJSON);
                }
                try (FileWriter fileWriter = new FileWriter(fileName)) {
                        fileWriter.write(resourceArray.toJSONString());
                        return true;
                } catch (IOException exception) {
                        return false;
                }
        }

        /**
         * Saves the list of hurricane events
         *
         * @param events the events to save
         * @return true if hurricane events are saved successfully otherwise false
         */
        public static boolean saveHurricaneEvents(
                        ArrayList<HurricaneEvent> events) {
                return saveHurricaneEventsToFile(events, DataConstants.HURRICANE_EVENT_FILE_NAME);
        }

        /**
         * Saves hurricane events to the specified JSON file.
         *
         * @param events   the hurricane events to save
         * @param fileName the destination file
         * @return true if hurricane events are saved successfully otherwise false
         */
        private static boolean saveHurricaneEventsToFile(ArrayList<HurricaneEvent> events, String fileName) {
                if (events == null || fileName == null) {
                        return false;
                }
                JSONArray eventArray = new JSONArray();
                for (HurricaneEvent event : events) {
                        if (event == null || event.getStormId() == null
                                        || event.getName() == null || event.getName().trim().isEmpty()
                                        || event.getCategory() < 0 || event.getStormType() == null
                                        || event.getLocation() == null) {
                                return false;
                        }
                        JSONObject eventJSON = new JSONObject();
                        eventJSON.put(DataConstants.STORM_ID,
                                        event.getStormId().toString());
                        eventJSON.put(DataConstants.STORM_NAME, event.getName());
                        eventJSON.put(DataConstants.STORM_CATEGORY,
                                        event.getCategory());
                        eventJSON.put(DataConstants.STORM_TYPE,
                                        event.getStormType().name());
                        eventJSON.put(DataConstants.STORM_LOCATION,
                                        getLocationJSON(event.getLocation()));
                        eventArray.add(eventJSON);
                }
                try (FileWriter fileWriter = new FileWriter(fileName)) {
                        fileWriter.write(eventArray.toJSONString());
                        return true;
                } catch (IOException exception) {
                        return false;
                }
        }

        /**
         * Saves the list of relief assignments
         *
         * @param assignments the assignments to save
         * @return true if assignments are saved successfully, otherwise false
         */
        public static boolean saveAssignments(
                        ArrayList<ReliefAssignment> assignments) {
                return saveAssignmentsToFile(assignments, DataConstants.ASSIGNMENT_FILE_NAME);
        }

        /**
         * Saves relief assignments to the specified JSON file.
         * Validates assignment information, including selected shelter IDs,
         * before saving to prevent null errors.
         *
         * @param assignments the assignments to save
         * @param fileName    the destination file
         * @return true if assignments are saved successfully, otherwise false
         */
        static boolean saveAssignmentsToFile(
                        ArrayList<ReliefAssignment> assignments, String fileName) {
                if (assignments == null || fileName == null) {
                        return false;
                }
                JSONArray assignmentArray = new JSONArray();
                for (ReliefAssignment assignment : assignments) {
                        // Validate assignment information before saving to prevent null errors.
                        if (assignment == null || assignment.getAssignmentId() == null
                                        || assignment.getReliefRequest() == null
                                        || assignment.getReliefRequest().getRequestId() == null
                                        || assignment.getStatus() == null
                                        || (assignment.getVolunteer() != null
                                                        && assignment.getVolunteer().getUserId() == null)
                                        || (assignment.getSelectedShelter() != null
                                                        && assignment.getSelectedShelter().getShelterId() == null)) {
                                return false;
                        }
                        JSONObject assignmentJSON = new JSONObject();
                        assignmentJSON.put(DataConstants.ASSIGNMENT_ID, assignment.getAssignmentId().toString());
                        assignmentJSON.put(DataConstants.ASSIGNMENT_REQUEST_ID,
                                        assignment.getReliefRequest().getRequestId().toString());
                        assignmentJSON.put(DataConstants.ASSIGNMENT_STATUS, assignment.getStatus().name());
                        assignmentJSON.put(DataConstants.ASSIGNMENT_REQUEST_ESTIMATED_ARRIVAL,
                                        assignment.getEstimatedArrival() == null ? null
                                                        : assignment.getEstimatedArrival().toString());
                        assignmentJSON.put(DataConstants.ASSIGNMENT_COMPLETED_AT,
                                        assignment.getCompletedAt() == null ? null
                                                        : assignment.getCompletedAt().toString());
                        assignmentJSON.put(DataConstants.ASSIGNMENT_UPDATED_AT,
                                        assignment.getUpdatedAt() == null ? null
                                                        : assignment.getUpdatedAt().toString());
                        assignmentJSON.put(DataConstants.ASSIGNMENT_VOLUNTEER_USER_ID,
                                        assignment.getVolunteer() == null ? null
                                                        : assignment.getVolunteer().getUserId().toString());
                        assignmentJSON.put(DataConstants.ASSIGNMENT_SELECTED_SHELTER_ID,
                                        assignment.getSelectedShelter() == null ? null
                                                        : assignment.getSelectedShelter().getShelterId().toString());
                        assignmentArray.add(assignmentJSON);
                }
                try (FileWriter fileWriter = new FileWriter(fileName)) {
                        fileWriter.write(assignmentArray.toJSONString());
                        return true;
                } catch (IOException exception) {
                        return false;
                }
        }

        /**
         * Saves relief requests to a temporary JSON file.
         *
         * @param requests the requests to save
         * @return true if the requests were saved successfully; otherwise false
         */
        public static boolean saveReliefRequests(
                        ArrayList<ReliefRequest> requests) {
                return saveReliefRequestsToFile(requests,
                                DataConstants.RELIEF_REQUEST_FILE_NAME);
        }

        /**
         * Saves relief requests to the specified JSON file.
         * Validates each request and its victims before saving.
         * Returns false if a request contains invalid data,
         * including a null victim.
         *
         * @param requests the requests to save
         * @param fileName the destination file
         * @return true if the requests were saved successfully;
         *         false otherwise
         */
        private static boolean saveReliefRequestsToFile(
                        ArrayList<ReliefRequest> requests, String fileName) {
                if (requests == null || fileName == null) {
                        return false;
                }

                JSONArray requestArray = new JSONArray();

                for (ReliefRequest request : requests) {
                        if (request == null || request.getRequestId() == null
                                        || (request.getUser() != null
                                                        && request.getUser().getUserId() == null)
                                        || request.getRequestType() == null
                                        || request.getUrgency() == null
                                        || request.getStatus() == null
                                        || request.getCreatedAt() == null
                                        || request.getLocation() == null) {
                                return false;
                        }

                        JSONObject requestJSON = new JSONObject();
                        requestJSON.put(DataConstants.RELIEF_REQUEST_ID,
                                        request.getRequestId().toString());
                        requestJSON.put(DataConstants.RELIEF_REQUEST_USER_ID,
                                        request.getUser() == null ? null
                                                        : request.getUser().getUserId().toString());
                        requestJSON.put(DataConstants.RELIEF_REQUEST_TYPE,
                                        request.getRequestType().name());
                        requestJSON.put(DataConstants.RELIEF_REQUEST_URGENCY,
                                        request.getUrgency().name());
                        requestJSON.put(DataConstants.RELIEF_REQUEST_ANIMAL_ASSISTANCE_NEEDED,
                                        request.isAnimalAssistanceNeeded());
                        requestJSON.put(DataConstants.RELIEF_REQUEST_STATUS,
                                        request.getStatus().name());
                        requestJSON.put(DataConstants.RELIEF_REQUEST_CREATED_AT,
                                        request.getCreatedAt().toString());
                        requestJSON.put(DataConstants.RELIEF_REQUEST_ESTIMATED_ARRIVAL,
                                        request.getEstimatedArrival() == null
                                                        ? null
                                                        : request.getEstimatedArrival().toString());
                        requestJSON.put(DataConstants.RELIEF_REQUEST_LOCATION,
                                        getLocationJSON(request.getLocation()));
                        requestJSON.put(DataConstants.RELIEF_REQUEST_CONTACT_PHONE,
                                        request.getContactPhone());
                        requestJSON.put(DataConstants.RELIEF_REQUEST_MEDICAL_NOTES,
                                        request.getMedicalNotes());
                        requestJSON.put(DataConstants.RELIEF_REQUEST_PET_NAME,
                                        request.getPetName());
                        requestJSON.put(DataConstants.RELIEF_REQUEST_PET_TYPE,
                                        request.getPetType());
                        
                        // Save all pets included in the relief request.
                        JSONArray petsJSON = new JSONArray();

                        for (PetProfile pet : request.getPets()) {
                                if (pet == null) {
                                        return false;
                                }

                                JSONObject petJSON = new JSONObject();
                                petJSON.put(DataConstants.PET_NAME, pet.getName());
                                petJSON.put(DataConstants.PET_TYPE, pet.getType());
                                petJSON.put(DataConstants.PET_SERVICE_ANIMAL,
                                        pet.isServiceAnimal());

                                petsJSON.add(petJSON);
                        }

                        requestJSON.put(DataConstants.RELIEF_REQUEST_PETS, petsJSON);

                        JSONArray victimsJSON = new JSONArray();

                        // Reject requests containing null victims before saving.
                        if (request.getVictims() == null) {
                                return false;
                        }

                        for (VictimProfile victim : request.getVictims()) {
                                if (victim == null) {
                                        return false;
                                }

                                JSONObject victimJSON = new JSONObject();
                                victimJSON.put(DataConstants.VICTIMS_FIRST_NAME, victim.getFirstName());
                                victimJSON.put(DataConstants.VICTIMS_LAST_NAME, victim.getLastName());
                                victimJSON.put(DataConstants.VICTIMS_AGE, victim.getAge());
                                victimJSON.put(DataConstants.VICTIMS_HAS_PET, victim.gethasPet());
                                victimJSON.put(DataConstants.VICTIMS_HAS_SERVICE_ANIMAL,
                                                victim.gethasServiceAnimal());
                                victimsJSON.add(victimJSON);
                        }
                        requestJSON.put(DataConstants.RELIEF_REQUEST_VICTIMS, victimsJSON);

                        requestArray.add(requestJSON);
                }

                try (FileWriter fileWriter = new FileWriter(fileName)) {
                        fileWriter.write(requestArray.toJSONString());
                        return true;
                } catch (IOException exception) {
                        return false;
                }
        }

        /**
         * Converts a shelter to a JSON object
         *
         * @param shelter the shelter to convert
         * @return the shelter JSON object
         */
        private static JSONObject getShelterJSON(Shelter shelter) {
                JSONObject shelterJSON = new JSONObject();

                shelterJSON.put(DataConstants.SHELTER_ID,
                                shelter.getShelterId().toString());
                shelterJSON.put(DataConstants.SHELTER_NAME, shelter.getName());
                shelterJSON.put(DataConstants.SHELTER_STATUS,
                                shelter.getStatus().name());
                shelterJSON.put(DataConstants.SHELTER_PET_FRIENDLY,
                                shelter.isPetFriendly());
                shelterJSON.put(DataConstants.SHELTER_LOCATION,
                                getLocationJSON(shelter.getLocation()));
                shelterJSON.put(DataConstants.SHELTER_ACCESSIBILITY_SUPPORT,
                                shelter.hasAccessibilitySupport());

                JSONArray servicesJSON = new JSONArray();
                for (ShelterService service : shelter.getAvailableServices()) {
                        servicesJSON.add(service.name());
                }

                shelterJSON.put(DataConstants.SHELTER_AVAILABLE_SERVICES,
                                servicesJSON);
                shelterJSON.put(DataConstants.SHELTER_CAPACITY,
                                shelter.getCapacity());
                shelterJSON.put(DataConstants.SHELTER_OCCUPANCY_COUNT,
                                shelter.getOccupancyCount());
                shelterJSON.put(DataConstants.SHELTER_LAST_UPDATED,
                                shelter.getLastUpdated().toString());
                JSONArray occupantsJSON = new JSONArray();
                for (VictimProfile occupant : shelter.getOccupants()) {
                        JSONObject occupantJSON = new JSONObject();
                        occupantJSON.put(DataConstants.VICTIMS_FIRST_NAME, occupant.getFirstName());
                        occupantJSON.put(DataConstants.VICTIMS_LAST_NAME, occupant.getLastName());
                        occupantJSON.put(DataConstants.VICTIMS_AGE, occupant.getAge());
                        occupantJSON.put(DataConstants.VICTIMS_HAS_PET, occupant.gethasPet());
                        occupantJSON.put(DataConstants.VICTIMS_HAS_SERVICE_ANIMAL, occupant.gethasServiceAnimal());
                        occupantsJSON.add(occupantJSON);
                }
                shelterJSON.put(DataConstants.SHELTER_OCCUPANTS, occupantsJSON);
                JSONArray petsJSON = new JSONArray();
                petsJSON.addAll(shelter.getAccompanyingPets());
                shelterJSON.put(DataConstants.SHELTER_ACCOMPANYING_PETS, petsJSON);

                return shelterJSON;
        }

        /**
         * Converts a location to a JSON object
         *
         * @param location the location to convert
         * @return the location JSON object
         */
        private static JSONObject getLocationJSON(Location location) {
                JSONObject locationJSON = new JSONObject();

                locationJSON.put(DataConstants.LOCATION_LATITUDE,
                                location.getLatitude());
                locationJSON.put(DataConstants.LOCATION_LONGITUDE,
                                location.getLongitude());
                locationJSON.put(DataConstants.LOCATION_ADDRESS,
                                location.getAddress());
                locationJSON.put(DataConstants.LOCATION_REGION,
                                location.getRegion());
                locationJSON.put(DataConstants.LOCATION_EVACUATION_ZONE,
                                location.getEvacuationZone());

                return locationJSON;
        }

        /**
         * Tests saving sample shelter data to a temporary JSON file
         *
         * @param args command line arguments
         */
        public static void main(String[] args) {
                ArrayList<ShelterService> services = new ArrayList<ShelterService>();
                services.add(ShelterService.FOOD_AND_WATER);
                ArrayList<Shelter> shelters = new ArrayList<Shelter>();
                Shelter shelter = new Shelter(UUID.randomUUID(),
                                "Elementary School Shelter", ShelterStatus.OPEN, true,
                                new Location(1, 2, "123 Anywhere Street", "SC", "Somewhere"),
                                true, services, 10, 3, LocalDateTime.now());
                ArrayList<VictimProfile> carterFamily = new ArrayList<VictimProfile>();
                carterFamily.add(new VictimProfile("David", "Carter", 41, false, false));
                carterFamily.add(new VictimProfile("Elena", "Carter", 39, false, false));
                carterFamily.add(new VictimProfile("Sophie", "Carter", 10, true, false));
                boolean checkedIn = shelter.checkIn(carterFamily, "Buddy");
                System.out.println("Carter family checked in: " + checkedIn);
                shelters.add(shelter);
                boolean saved = saveSheltersToFile(shelters, DataConstants.SHELTER_TEMP_FILE_NAME);
                System.out.println("Shelters saved: " + saved);
                ArrayList<Shelter> reloadedShelters = new DataLoader().getShelters();
                Shelter reloadedShelter = reloadedShelters.get(0);
                System.out.println("Reloaded occupant count: " + reloadedShelter.getOccupants().size());
                System.out.println("Reloaded pet list: " + reloadedShelter.getAccompanyingPets());
                ArrayList<ReliefResource> resources = new ArrayList<ReliefResource>();
                resources.add(new ReliefResource(UUID.randomUUID(), "Test Bottled Water", ResourceType.WATER, 120));
                String resourceTempFile = "src/main/java/com/model/json/resources_temp.json";
                boolean resourcesSaved = saveResourcesToFile(resources, resourceTempFile);
                System.out.println("Resources saved: " + resourcesSaved);
                ArrayList<HurricaneEvent> events = new ArrayList<HurricaneEvent>();
                events.add(new HurricaneEvent(UUID.randomUUID(), "Test Hurricane", 2, StormType.HURRICANE,
                                new Location(30.5, -79.5, "Atlantic Ocean", "South Carolina Coast", "Offshore")));
                String eventTempFile = "src/main/java/com/model/json/hurricane-events_temp.json";
                boolean eventsSaved = saveHurricaneEventsToFile(events, eventTempFile);
                System.out.println("Hurricane events saved: " + eventsSaved);
                ArrayList<ReliefAssignment> assignments = new DataLoader().getAssignments();
                String assignmentTempFile = "src/main/java/com/model/json/assignments_temp.json";
                boolean assignmentsSaved = saveAssignmentsToFile(assignments, assignmentTempFile);
                System.out.println("Assignments saved: " + assignmentsSaved);
                ArrayList<ReliefRequest> requests = new DataLoader().getReliefRequests();
                System.out.println("Requests loaded for writer test: "
                                + requests.size());
                if (!requests.isEmpty()) {
                        System.out.println("Requests loaded successfully for testing.");
                }
        }
}