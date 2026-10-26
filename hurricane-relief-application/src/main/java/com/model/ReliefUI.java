package com.model;

import java.time.LocalDateTime;
import java.util.ArrayList;

import com.location.Address;

/**
 * Runs test scenarios for the Hurricane Relief application.
 * Tests application operations through the ReliefSystem facade.
 *
 * @author Myra Walker
 */
public class ReliefUI {

    private ReliefSystem reliefSystem;

    /**
     * Creates the UI and initializes the ReliefSystem facade.
     */
    public ReliefUI() {
        reliefSystem = new ReliefSystem();
    }

    /**
     * Runs the user and shelter scenarios through the ReliefSystem facade.
     */
    public void run() {
        scenarioCreateAccountAndLogin();
        scenarioExistingUserLogin();
        scenarioGetAllShelters();
        scenarioSaveShelters();
        scenarioCarterFamilyReliefRequest();
        scenarioMatchRosaWithRequest();
        scenarioFindShelterAndAssign();
    }

    /**
     * Tests creating a new account and logging into
     * the newly created account.
     */
    public void scenarioCreateAccountAndLogin() {
        System.out.println();
        System.out.println("Scenario 1: Create Account and Login");

        // Reuse Jamie's account after it has been saved to users.json.
        User newUser = reliefSystem.login("jcarter");
        if (newUser == null) {
            newUser = reliefSystem.signUp(
                    "Jamie", "Carter", "jcarter", UserType.VICTIM);
            if (newUser == null) {
                System.out.println("Account was not successfully created.");
                return;
            }
            System.out.println("Account was successfully created.");
        } else {
            System.out.println("Account already exists.");
        }

        User loggedInUser = reliefSystem.login("jcarter");

        if (loggedInUser == null) {
            System.out.println("User was not successfully logged in.");
            return;
        }

        System.out.println("User was successfully logged in.");
        reliefSystem.logout();
    }

    /**
     * Tests logging in with an existing user account.
     */
    public void scenarioExistingUserLogin() {
        System.out.println();
        System.out.println("Scenario 2: Existing User Login");

        User loggedInUser = reliefSystem.login("abrooks");

        if (loggedInUser == null) {
            System.out.println("Existing user was not successfully logged in.");
            return;
        }
        System.out.println("Existing user was successfully logged in.");
        
    }

    /**
     * Tests loading and displaying all shelters from the JSON file.
     */
    public void scenarioGetAllShelters() {
        System.out.println();
        System.out.println("Scenario 3: Get All Shelters");

        ArrayList<Shelter> shelters = reliefSystem.getAllShelters();

        if (shelters == null || shelters.isEmpty()) {
            System.out.println("No shelters were loaded.");
            return;
        }

        System.out.println("Number of shelters: " + shelters.size());
        for (Shelter shelter : shelters) {
            if (shelter != null) {
                System.out.println(shelter);
            }
        }
    }

    /**
     * Tests adding a shelter, saving the list, and loading it again.
     * Avoids adding the same sample shelter every time the UI runs.
     */
    public void scenarioSaveShelters() {
        System.out.println();
        System.out.println("Scenario 4: Add and Save Shelter");

        ArrayList<Shelter> shelters = reliefSystem.getAllShelters();
        if (shelters == null) {
            System.out.println("Shelter list could not be loaded.");
            return;
        }

        String testName = "ReliefUI Test Shelter";
        boolean alreadyExists = false;
        for (Shelter shelter : shelters) {
            if (shelter != null && testName.equals(shelter.getName())) {
                alreadyExists = true;
                break;
            }
        }

        if (!alreadyExists) {
            ArrayList<ShelterService> services = new ArrayList<>();
            services.add(ShelterService.FOOD_AND_WATER);

            Location location = new Location(34.0000, -81.0000,
                    "123 Test Street", "SC", "Test Zone");

            boolean added = reliefSystem.addShelter(testName,
                    ShelterStatus.OPEN, true, location, true,
                    services, 50, 10, LocalDateTime.now());

            if (!added) {
                System.out.println("Test shelter could not be added.");
                return;
            }
            System.out.println("Test shelter added to the list.");
        } else {
            System.out.println("Test shelter already exists. Skipping duplicate.");
        }

        if (!reliefSystem.saveShelters()) {
            System.out.println("Shelters were not successfully saved.");
            return;
        }
        System.out.println("Shelters were saved to the JSON file.");

        ArrayList<Shelter> reloaded = reliefSystem.loadShelters();
        boolean found = false;
        if (reloaded != null) {
            for (Shelter shelter : reloaded) {
                if (shelter != null && testName.equals(shelter.getName())) {
                    found = true;
                    break;
                }
            }
        }

        if (found) {
            System.out.println("Verified: test shelter was loaded from the saved file.");
        } else {
            System.out.println("Verification failed: test shelter was not found after saving.");
        }
    }

    /**
     * Tests a family submitting a transportation request after a hurricane.
     * Business operations go through ReliefSystem, not the data classes.
     */
    public void scenarioCarterFamilyReliefRequest() {
        System.out.println();
        System.out.println("Scenario 5: Carter Family Relief Request");

        User father = reliefSystem.login("jcarter");
        if (father == null) {
            father = reliefSystem.signUp("Jamie", "Carter", "jcarter",
                    UserType.VICTIM);
            if (father != null) {
                father = reliefSystem.login("jcarter");
            }
        }
        if (father == null) {
            System.out.println("Jamie Carter could not log in.");
            return;
        }

        boolean fatherAdded = reliefSystem.addVictim(
                "Jamie", "Carter", 38, true, false);
        boolean motherAdded = reliefSystem.addVictim(
                "Morgan", "Carter", 36, false, false);
        boolean sophieAdded = reliefSystem.addVictim(
                "Sophie", "Carter", 9, false, false);

        if (!fatherAdded || !motherAdded || !sophieAdded) {
            System.out.println("Family information could not be added.");
            reliefSystem.logout();
            return;
        }

        Location home = new Location(32.7820, -79.9310,
                "42 Harbor View Lane, Charleston, SC 29401",
                "Charleston, SC", "Zone A");

        ReliefRequest request = reliefSystem.createReliefRequest(
                RequestType.TRANSPORTATION, Urgency.URGENT, true,
                father, home, "843-555-0147",
                "Sophie has asthma symptoms and needs medical staff.",
                "Buddy", "Dog");

        if (request == null) {
            System.out.println("Relief request could not be created.");
            reliefSystem.logout();
            return;
        }

        System.out.println("Request ID: " + request.getRequestId());
        System.out.println("Request Type: " + request.getRequestType());
        System.out.println("Urgency: " + request.getUrgency());
        System.out.println("Status: " + request.getStatus());
        System.out.println("Pickup: " + request.getLocation().getAddress());
        System.out.println("Contact: " + request.getContactPhone());
        System.out.println("People needing help: " + request.getVictims().size());
        for (VictimProfile victim : request.getVictims()) {
            System.out.println(" - " + victim.getFirstName() + " "
                    + victim.getLastName() + ", age " + victim.getAge());
        }
        System.out.println("Medical needs: " + request.getMedicalNotes());
        System.out.println("Pet: " + request.getPetName()
                + " (" + request.getPetType() + ")");
        System.out.println("Animal assistance: "
                + request.isAnimalAssistanceNeeded());

        boolean usersSaved = reliefSystem.saveUsers();
        boolean requestsSaved = reliefSystem.saveReliefRequests();
        System.out.println("Users saved to JSON: " + usersSaved);
        System.out.println("Requests saved to JSON: " + requestsSaved);
        reliefSystem.logout();
    }

    /**
     * Scenario 2 from the additional scenarios assignment: Rosa sees and opens recommended requests.
     * The six additional requests are loaded from the JSON test data.
     */
    public void scenarioMatchRosaWithRequest() {
        System.out.println();
        System.out.println("Scenario 6: Match Rosa With the Carter Request");

        User rosa = reliefSystem.login("rdelgado");
        if (rosa == null) {
            System.out.println("Rosa's test account was not loaded. "
                    + "Check the Scenario 2 JSON setup instructions.");
            return;
        }

        // Rosa has granted location permission in the test user data.
        Location rosaLocation = new Location(32.7835, -79.9335,
                "Rosa's location, Charleston, SC 29401",
                "Charleston, SC", "Zone A");
        if (!reliefSystem.setVolunteerLocation(rosaLocation)) {
            System.out.println("Rosa's location or volunteer permissions could not be set.");
            reliefSystem.logout();
            return;
        }

        System.out.println("Volunteer: " + rosa.getFirstName() + " "
                + rosa.getLastName());
        System.out.println("Skills: " + rosa.getVolunteerProfile().getSkills());

        ArrayList<ReliefRequest> recommendations =
                reliefSystem.getRecommendedReliefRequests();
        System.out.println("Open requests: " + recommendations.size());
        if (recommendations.size() != 7) {
            System.out.println("Scenario requires 7 open requests. "
                    + "Check the fixture records and assignment data.");
        }
        if (recommendations.isEmpty()) {
            reliefSystem.logout();
            return;
        }

        for (int i = 0; i < recommendations.size(); i++) {
            ReliefRequest request = recommendations.get(i);
            System.out.println((i + 1) + ". " + request.getRequestType()
                    + " - " + request.getLocation().getAddress());
            System.out.println("   " + reliefSystem.getRecommendationReason(request));
        }

        // Retrieve the Carter request by ID through the facade.
        ReliefRequest carter = null;
        for (ReliefRequest request : recommendations) {
            if (request.getUser() != null
                    && "jcarter".equalsIgnoreCase(
                            request.getUser().getUserName())) {
                carter = reliefSystem.getOpenReliefRequest(request.getRequestId());
                break;
            }
        }
        if (carter == null) {
            System.out.println("Carter family request not found.");
            reliefSystem.logout();
            return;
        }

        System.out.println("Rosa opened request: " + carter.getRequestId());
        System.out.println("Transportation for " + carter.getVictims().size()
                + " people:");
        for (VictimProfile person : carter.getVictims()) {
            System.out.println(" - " + person.getFirstName() + " "
                    + person.getLastName() + ", age " + person.getAge());
        }
        System.out.println("Pet: " + carter.getPetName() + " ("
                + carter.getPetType() + ")");
        System.out.println("Medical assistance: " + carter.getMedicalNotes());
        reliefSystem.logout();
    }

    /**
     * Scenario 3 from the assignment: Rosa selects a shelter by driving
     * distance, then accepts the Carter family request herself.
     */
    public void scenarioFindShelterAndAssign() {
        System.out.println();
        System.out.println("Scenario 7: Find Shelter and Assign Carter Request");

        User rosa = reliefSystem.login("rdelgado");
        if (rosa == null) {
            System.out.println("Rosa's account could not be found.");
            return;
        }

        // Only the facade retrieves the open request and chooses a shelter.
        ReliefRequest carter = null;
        for (ReliefRequest request : reliefSystem.getOpenReliefRequests()) {
            if (request.getUser() != null && "jcarter".equalsIgnoreCase(
                    request.getUser().getUserName())) {
                carter = reliefSystem.getOpenReliefRequest(request.getRequestId());
                break;
            }
        }
        if (carter == null) {
            System.out.println("Carter request not found among open requests.");
            reliefSystem.logout();
            return;
        }

        ArrayList<Shelter> shelters = reliefSystem.getAllShelters();
        System.out.println("Shelters in system: " + shelters.size());
        if (shelters.size() != 10) {
            System.out.println("Scenario requires exactly 10 shelters. "
                    + "Check the test shelter JSON before continuing.");
            reliefSystem.logout();
            return;
        }

        try {
            Shelter selected = reliefSystem.findClosestSuitableShelter(
                    carter.getLocation(), carter.getVictims().size(),
                    carter.isAnimalAssistanceNeeded());
            if (selected == null) {
                System.out.println("No shelter meets the family's requirements.");
                reliefSystem.logout();
                return;
            }
            System.out.println("Selected shelter: " + selected.getName());
            System.out.println("Address: " + selected.getLocation().getAddress());
            System.out.printf("Driving distance: %.1f miles%n",
                    reliefSystem.getClosestShelterDrivingMiles());
            System.out.println("Accepts pets: " + selected.isPetFriendly());
            System.out.println("Medical aid available: "
                    + selected.getAvailableServices().contains(ShelterService.MEDICAL_AID));
            System.out.println("Available spaces: " + selected.getAvailableSpaces());

            boolean assigned = reliefSystem.assignCurrentVolunteer(carter, selected);
            System.out.println("Rosa assigned to request: " + assigned);
            System.out.println("Request status: " + carter.getStatus());
            System.out.println("Rosa's assignments: "
                    + reliefSystem.getMyAssignments().size());

            if (assigned) {
                // Save through the ReliefSystem facade before changing users.
                boolean requestsSaved = reliefSystem.saveReliefRequests();
                boolean assignmentsSaved = reliefSystem.saveAssignments();
                System.out.println("Relief requests saved: " + requestsSaved);
                System.out.println("Relief assignments saved: " + assignmentsSaved);

                // Keep the teammate's trip-export demonstration.
                Address rosaAddress = new Address("1 Vendue Range", "Charleston", "SC", "29401");
                Address pickupAddress = new Address("42 Harbor View Lane", "Charleston", "SC", "29401");
                Address shelterAddress = new Address("100 Calhoun Street", "Charleston", "SC", "29401");
                boolean exported = TripExporter.exportTripInformation(
                    "src/main/java/com/model/json/carter-trip-information.txt",
                    carter.getVictims(), carter.getPetName(), carter.getPetType(),
                    carter.getContactPhone(), carter.getMedicalNotes(), rosaAddress,
                    pickupAddress, selected.getName(), shelterAddress);
                System.out.println("Trip information exported: " + exported);
            }
            // A different volunteer can view the assignment
            reliefSystem.login("jlee");
            System.out.println("Other volunteer sees: "
                    + reliefSystem.getAssignmentSummary(carter.getRequestId()));
        } catch (java.io.IOException exception) {
            System.out.println("Driving route unavailable: " + exception.getMessage());
            System.out.println("No shelter was selected or assigned.");
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            System.out.println("Driving route request was interrupted. No assignment created.");
        } catch (IllegalStateException exception) {
            System.out.println("Routing is not configured: " + exception.getMessage());
            System.out.println("No shelter was selected or assigned.");
        }
        reliefSystem.logout();
    }

    /**
     * Starts the UI test scenarios.
     *
     * @param args command-line arguments
     */
    public static void main(String[] args) {
        ReliefUI reliefInterface = new ReliefUI();
        reliefInterface.run();
    }
}
