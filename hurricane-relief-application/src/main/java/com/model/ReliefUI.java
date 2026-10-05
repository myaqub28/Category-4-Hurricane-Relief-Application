package com.model;

import java.util.Scanner;

/**
 * Provides the user interface for the Hurricane Relief application.
 * Allows a user to create an account and log into the system.
 *
 * @author Myra Walker
 */
public class ReliefUI {

    /**
     * Runs the Hurricane Relief application user interface.
     * Provides a scenario for creating an account and logging in.
     */
    public void run() {
        Scanner keyboard = new Scanner(System.in);
        ReliefSystem reliefSystem = new ReliefSystem();

        System.out.println("Hurricane Relief Application");
        System.out.println();
        System.out.println("Create Account");

        System.out.print("First name: ");
        String firstName = keyboard.nextLine();

        System.out.print("Last name: ");
        String lastName = keyboard.nextLine();

        System.out.print("Username: ");
        String userName = keyboard.nextLine();

        System.out.println();
        System.out.println("User Types:");
        System.out.println("VOLUNTEER");
        System.out.println("RELIEF_COORDINATOR");
        System.out.println("VICTIM");
        System.out.println("GENERAL");

        System.out.print("User type: ");
        String userTypeInput = keyboard.nextLine().trim().toUpperCase();

        UserType userType;

        try {
            userType = UserType.valueOf(userTypeInput);
        } catch (IllegalArgumentException e) {
            System.out.println("Invalid user type.");
            return;
        }

        User newUser = reliefSystem.signUp(
                firstName,
                lastName,
                userName,
                userType);

        if (newUser != null) {
            System.out.println("Account created successfully.");
        } else {
            System.out.println("Account could not be created.");
        }

        System.out.println();
        System.out.println("Login");

        System.out.print("Username: ");
        String loginUserName = keyboard.nextLine();

        User loggedInUser = reliefSystem.login(loginUserName);

        if (loggedInUser != null) {
            System.out.println("Login successful.");
        } else {
            System.out.println("User not found.");
        }
    }
}