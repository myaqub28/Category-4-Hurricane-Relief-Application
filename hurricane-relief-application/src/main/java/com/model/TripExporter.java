package com.model;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;

import com.location.Address;
import com.location.MapTools;

/**
 * Exports printable trip information for a relief transportation assignment
 * 
 * @author Muhammad Yaqub
 */

public class TripExporter {
    /**
     * Exports a formatted text file containing family, shelter, and route data
     * 
     * @param outputFileName the file to create
     * @param family the family members being transported
     * @param petName the pet name, or null if there is no pet
     * @param petType the pet type, or null if unknown
     * @param contactInfo the familys contact information
     * @param medicalNote the familys medical assistance note
     * @param rosaAddress Rosas starting address
     * @param pickupAddress the familys pickup address
     * @param shelterName the shelters name
     * @param shelterAddress the shelter address
     * @return true if the trip information was exported successfully
     */
    public static boolean exportTripInformation(String outputFileName,
            ArrayList<VictimProfile> family, String petName, String petType,
            String contactInfo, String medicalNote, Address rosaAddress,
            Address pickupAddress, String shelterName, Address shelterAddress) {
        if (outputFileName == null || outputFileName.trim().isEmpty()
                || family == null || family.isEmpty() || contactInfo == null || contactInfo.trim().isEmpty()
                || medicalNote == null || medicalNote.trim().isEmpty()
                || rosaAddress == null || pickupAddress == null
                || shelterName == null || shelterName.trim().isEmpty()
                || shelterAddress == null) {
            return false;
        }

        for (VictimProfile person : family) {
            if (person == null) {
                return false;
            }
        }

        try {
            String[] rosaToFamily = MapTools.getInstance().getDrivingDirections(rosaAddress, pickupAddress);
            String[] familyToShelter = MapTools.getInstance().getDrivingDirections(pickupAddress, shelterAddress);

            StringBuilder tripInfo = new StringBuilder();
            tripInfo.append("HURRICANE RELIEF TRIP INFORMATION\n");
            tripInfo.append("==================================\n\n");

            tripInfo.append("FAMILY MEMBERS\n");
            for (VictimProfile person : family) {
                tripInfo.append("- ").append(person.getFirstName()).append(" ")
                        .append(person.getLastName()).append(", age ")
                        .append(person.getAge()).append("\n");
            }

            if (petName != null && !petName.trim().isEmpty()) {
                tripInfo.append("- ").append(petName.trim());
                if (petType != null && !petType.trim().isEmpty()) {
                    tripInfo.append(" (").append(petType.trim()).append(")");
                }
                tripInfo.append("\n");
            }

            tripInfo.append("\nCONTACT INFORMATION\n");
            tripInfo.append(contactInfo.trim()).append("\n");

            tripInfo.append("\nPICKUP ADDRESS\n");
            tripInfo.append(pickupAddress).append("\n");

            tripInfo.append("\nMEDICAL NOTE\n");
            tripInfo.append(medicalNote.trim()).append("\n");

            tripInfo.append("\nDIRECTIONS: ROSA TO CARTER FAMILY\n");
            addDirections(tripInfo, rosaToFamily);

            tripInfo.append("\nDIRECTIONS: CARTER FAMILY TO SHELTER\n");
            addDirections(tripInfo, familyToShelter);

            tripInfo.append("\nSHELTER\n");
            tripInfo.append(shelterName.trim()).append("\n");
            tripInfo.append(shelterAddress).append("\n");

            Path outputPath = Path.of(outputFileName);
            Path parentFolder = outputPath.getParent();

            if (parentFolder != null) {
                Files.createDirectories(parentFolder);
            }

            Files.writeString(outputPath, tripInfo.toString(), StandardCharsets.UTF_8);
            return true;
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            System.out.println("Could not export trip information: " + exception.getMessage());
            return false;
        } catch (IOException exception) {
            System.out.println("Could not export trip information: " + exception.getMessage());
            return false;
        }
    }

    /**
     * Adds numbered directions to the trip information text
     *
     * @param tripInfo the text being built
     * @param directions the route directions to add
     */
    private static void addDirections(StringBuilder tripInfo,
            String[] directions) {
        for (int index = 0; index < directions.length; index++) {
            tripInfo.append(index + 1).append(". ").append(directions[index]).append("\n");
        }
    }
}
