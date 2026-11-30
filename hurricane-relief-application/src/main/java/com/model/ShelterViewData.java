package com.model;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

/** Read-only rules shared by the shelter list and map. */
public final class ShelterViewData {
    public static final double NEARBY_MILES = 25.0;

    private ShelterViewData() { }

    public static boolean hasCoordinates(Location location) {
        return location != null && Double.isFinite(location.getLatitude())
                && Double.isFinite(location.getLongitude())
                && Math.abs(location.getLatitude()) <= 90
                && Math.abs(location.getLongitude()) <= 180;
    }

    /** Uses the existing 25-mile nearby rule; without an origin, lists saved shelters. */
    public static List<Shelter> listedShelters(List<Shelter> shelters, Location origin) {
        List<Shelter> result = new ArrayList<>();
        boolean nearby = hasCoordinates(origin);
        if (shelters == null) {
            return result;
        }
        for (Shelter shelter : shelters) {
            if (shelter == null) {
                continue;
            }
            if (!nearby || (hasCoordinates(shelter.getLocation())
                    && origin.calculateDistance(shelter.getLocation()) <= NEARBY_MILES)) {
                result.add(shelter);
            }
        }
        if (nearby) {
            result.sort(Comparator.comparingDouble(s -> origin.calculateDistance(s.getLocation())));
        }
        return result;
    }

    public static int availableBeds(Shelter shelter) {
        return shelter != null && shelter.getStatus() == ShelterStatus.OPEN
                ? Math.max(0, shelter.getAvailableSpaces()) : 0;
    }

    public static boolean acceptsArrivals(Shelter shelter) {
        return availableBeds(shelter) > 0;
    }

    /** Missing inventory is unknown, rather than evidence that a shelter is out. */
    public static String suppliesStatus(Shelter shelter, List<ReliefResource> resources) {
        if (shelter == null || shelter.getShelterId() == null || resources == null) {
            return "Not recorded";
        }
        boolean recorded = false;
        for (ReliefResource resource : resources) {
            if (resource == null || resource.getShelter() == null) {
                continue;
            }
            UUID id = resource.getShelter().getShelterId();
            if (!shelter.getShelterId().equals(id)) {
                continue;
            }
            recorded = true;
            if (resource.getQuantity() > 0) {
                return "Available";
            }
        }
        return recorded ? "Out" : "Not recorded";
    }

    public static String statusText(Shelter shelter) {
        if (shelter == null || shelter.getStatus() == null) {
            return "Unknown";
        }
        String status = shelter.getStatus().name();
        return status.charAt(0) + status.substring(1).toLowerCase(java.util.Locale.ROOT);
    }
}
