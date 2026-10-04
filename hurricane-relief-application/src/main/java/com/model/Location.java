package com.model;

/**
 * shows the location of the other things such as the hurricane, shelters, etc
 * Location
 * @author: Dylan Patel
 */
public class Location {
    
    private double latitude;
    private double longtitude;
    private String address;
    private String region;
    private String evacuationZone;

    /**
     * Creates the exact location of whatever is needed 
     * @param latitude
     * @param longtitude
     * @param address
     * @param region
     * @param evacuationZone
     */
    public Location(double latitude, double longtitude, String address, String region, String evacuationZone){
        this.latitude = latitude;
        this.longtitude = longtitude;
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
}
