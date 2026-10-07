package com.model;

/**
 * Provides simple test scenarios for the Hurricane Relief application.
 * Uses the ReliefSystem facade to exercise and verify current features.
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
     * Runs the current Hurricane Relief application test scenarios.
     */
    public void run() {
        scenario1();
        scenario2();
    }

    /**
     * Tests creating a new account and logging into
     * the newly created account.
     */
    public void scenario1() {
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
    public void scenario2() {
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
     * Starts the UI test scenarios.
     *
     * @param args command-line arguments
     */
    public static void main(String[] args) {
        ReliefUI reliefInterface = new ReliefUI();
        reliefInterface.run();
    }
}