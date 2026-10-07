package com.model;

/**
 * shows the location of the other things such as the hurricane, shelters, etc
 * Location
 * @author: Dylan Patel
 */
public class Location {

    private double latitude;
    private double longitude;
    private String address;
    private String region;
    private String evacuationZone;

    /**
     * Creates the exact location of whatever is needed
     * @param latitude
     * @param longitude
     * @param address
     * @param region
     * @param evacuationZone
     */
    public Location(double latitude, double longitude, String address, String region, String evacuationZone){
        this.latitude = latitude;
        this.longitude = longitude;
        this.address = address;
        this.region = region;
        this.evacuationZone = evacuationZone;
    }

    /**
     * returns the distance between locations
     * @param location
     * @return
     */
    public double calculateDistance(Location location){
        return 1.0;
    }

    /**
     * returns the evacuation zone for location specified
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
}
