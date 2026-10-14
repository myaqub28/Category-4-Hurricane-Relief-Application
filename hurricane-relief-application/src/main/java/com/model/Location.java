package com.model;

/**
 * shows the location of the other things such as the hurricane, shelters, etc
 * Location
 * 
 * @author: Dylan Patel
 * @author: Myra Walker
 */
public class Location {

    private double latitude;
    private double longitude;
    private String address;
    private String region;
    private String evacuationZone;

    /**
     * Creates the exact location of whatever is needed
     * 
     * @param latitude
     * @param longitude
     * @param address
     * @param region
     * @param evacuationZone
     */
    public Location(double latitude, double longitude, String address, String region, String evacuationZone) {
        this.latitude = latitude;
        this.longitude = longitude;
        this.address = address;
        this.region = region;
        this.evacuationZone = evacuationZone;
    }

    /**
     * Calculates the distance between this location and another
     * location using the Haversine formula.
     *
     * @param location the other location to compare
     * @return the distance between the two locations in miles
     */
    public double calculateDistance(Location location) {
        if (location == null) {
            return -1.0;
        }

        // Earth's approximate radius in miles
        double earthRadius = 3958.8;

        // Convert latitude and longitude differences to radians
        double latitudeDifference = Math.toRadians(
                location.getLatitude() - this.latitude);
        double longitudeDifference = Math.toRadians(
                location.getLongitude() - this.longitude);

        // Convert both latitudes to radians
        double latitude1 = Math.toRadians(this.latitude);
        double latitude2 = Math.toRadians(location.getLatitude());

        // Apply the Haversine formula
        double a = Math.pow(Math.sin(latitudeDifference / 2), 2)
                + Math.cos(latitude1) * Math.cos(latitude2)
                        * Math.pow(Math.sin(longitudeDifference / 2), 2);

        double c = 2 * Math.atan2(Math.sqrt(a),
                Math.sqrt(Math.max(0, 1 - a)));

        return earthRadius * c;
    }

    /**
     * returns the evacuation zone for location specified
     * 
     * @return
     */
    public String getEvacuationZone() {
        return evacuationZone;
    }

    /**
     * Returns the latitude
     *
     * @return the latitude
     */
    public double getLatitude() {
        return latitude;
    }

    /**
     * Returns the longitude
     *
     * @return the longitude
     */
    public double getLongitude() {
        return longitude;
    }

    /**
     * Return the address
     *
     * @return the address
     */
    public String getAddress() {
        return address;
    }

    /**
     * Returns the region
     *
     * @return the region
     */
    public String getRegion() {
        return region;
    }


    /****************************** TEMPORARY TEST SCENARIOS ******************************/

    /**
     * Runs the test scenarios for calculateDistance().
     */
    public static void runTests() {
        scenario1();
        scenario2();
        scenario3();
        scenario4();
    }

    /**
     * Tests the distance between two different locations.
     */
    public static void scenario1() {
        System.out.println();
        System.out.println("Scenario 1: Different Locations");

        Location location1 = new Location(
                34.0000, -81.0000, "Location A", "SC", "Zone A");

        Location location2 = new Location(
                34.1000, -81.0000, "Location B", "SC", "Zone B");

        double distance = location1.calculateDistance(location2);

        System.out.printf("Distance: %.2f miles%n", distance);

        if (Math.abs(distance - 6.91) < 0.01) {
            System.out.println("Test passed.");
        } else {
            System.out.println("Test failed.");
        }
    }

    /**
     * Tests the distance between locations with identical coordinates.
     */
    public static void scenario2() {
        System.out.println();
        System.out.println("Scenario 2: Same Coordinates");

        Location location1 = new Location(
                34.0000, -81.0000, "Location A", "SC", "Zone A");

        Location location2 = new Location(
                34.0000, -81.0000, "Location B", "SC", "Zone B");

        double distance = location1.calculateDistance(location2);

        System.out.printf("Distance: %.2f miles%n", distance);

        if (Math.abs(distance) < 0.000001) {
            System.out.println("Test passed.");
        } else {
            System.out.println("Test failed.");
        }
    }

    /**
     * Tests whether calculating distance works in both directions.
     */
    public static void scenario3() {
        System.out.println();
        System.out.println("Scenario 3: Reverse Locations");

        Location location1 = new Location(
                34.0000, -81.0000, "Location A", "SC", "Zone A");

        Location location2 = new Location(
                34.1000, -81.0000, "Location B", "SC", "Zone B");

        double distance1 = location1.calculateDistance(location2);
        double distance2 = location2.calculateDistance(location1);

        System.out.printf("Distance A to B: %.2f miles%n", distance1);
        System.out.printf("Distance B to A: %.2f miles%n", distance2);

        if (Math.abs(distance1 - distance2) < 0.000001) {
            System.out.println("Test passed.");
        } else {
            System.out.println("Test failed.");
        }
    }

    /**
     * Tests how calculateDistance() handles a null location.
     */
    public static void scenario4() {
        System.out.println();
        System.out.println("Scenario 4: Null Location");

        Location location = new Location(
                34.0000, -81.0000, "Location A", "SC", "Zone A");

        double distance = location.calculateDistance(null);

        System.out.println("Distance: " + distance);

        if (distance == -1.0) {
            System.out.println("Test passed.");
        } else {
            System.out.println("Test failed.");
        }
    }

    /**
     * Starts the Location test scenarios.
     *
     * @param args command-line arguments
     */
    public static void main(String[] args) {
        runTests();
    }
}

