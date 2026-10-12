package com.model;

import java.time.LocalDateTime;
import java.util.ArrayList;

/**
 * Runs test scenarios for the Hurricane Relief application.
 * Tests shelter data and uses the ReliefSystem facade for user accounts.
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
     * Runs the shelter scenarios before the existing account scenarios.
     */
    public void run() {
        scenarioCreateAccountAndLogin();
        scenarioExistingUserLogin();
        scenarioGetAllShelters();
        scenarioSaveShelters();
    }

    /**
     * Tests creating a new account and logging into
     * the newly created account.
     */
    public void scenarioCreateAccountAndLogin() {
        System.out.println();
        System.out.println("Scenario 1: Create Account and Login");

        User newUser = reliefSystem.signUp(
                "Jamie",
                "Carter",
                "jcarter",
                UserType.VICTIM);

        if (newUser == null) {
            System.out.println("Account was not successfully created.");
            return;
        }

        System.out.println("Account was successfully created.");

        User loggedInUser = reliefSystem.login("jcarter");

        if (loggedInUser == null) {
            System.out.println("User was not successfully logged in.");
            return;
        }

        System.out.println("User was successfully logged in.");
    }

    /**
     * Tests logging in with an existing user account.
     */
    public void scenarioExistingUserLogin() {
        System.out.println();
        System.out.println("Scenario 2: Existing User Login");

        User loggedInUser = reliefSystem.login("WBRICE");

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

        DataLoader loader = new DataLoader();
        ArrayList<Shelter> shelters = loader.getShelters();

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

        ShelterList shelterList = ShelterList.getInstance();
        ArrayList<Shelter> shelters = shelterList.getShelters();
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

            boolean added = shelterList.addShelter(testName,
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

        if (!DataWriter.saveShelters(shelters)) {
            System.out.println("Shelters were not successfully saved.");
            return;
        }
        System.out.println("Shelters were saved to the JSON file.");

        ArrayList<Shelter> reloaded = new DataLoader().getShelters();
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
     * Starts the UI test scenarios.
     *
     * @param args command-line arguments
     */
    public static void main(String[] args) {
        ReliefUI reliefInterface = new ReliefUI();
        reliefInterface.run();
    }
}
