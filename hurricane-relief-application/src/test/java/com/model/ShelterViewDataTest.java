package com.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;

/** Offline checks for actual shelter availability, inventory, and nearby filtering. */
public class ShelterViewDataTest {
    private Shelter shelter(UUID id, ShelterStatus status, int capacity, int occupied, Location location) {
        return new Shelter(id, "Test shelter", status, false, location, false,
                new ArrayList<>(), capacity, occupied, LocalDateTime.of(2026, 11, 30, 8, 0));
    }

    private Location location(double latitude, double longitude) {
        return new Location(latitude, longitude, "Test address", "SC", "Test zone");
    }

    @Test
    public void openShelterUsesRemainingSpaces() {
        assertEquals(68, ShelterViewData.availableBeds(
                shelter(UUID.randomUUID(), ShelterStatus.OPEN, 150, 82, null)));
    }

    @Test
    public void closedAndFullSheltersDoNotOfferBeds() {
        for (ShelterStatus status : List.of(ShelterStatus.CLOSED, ShelterStatus.FULL)) {
            Shelter shelter = shelter(UUID.randomUUID(), status, 100, 5, null);
            assertEquals(0, ShelterViewData.availableBeds(shelter));
            assertFalse(ShelterViewData.acceptsArrivals(shelter));
        }
    }

    @Test
    public void negativeAvailabilityIsClamped() {
        assertEquals(0, ShelterViewData.availableBeds(
                shelter(UUID.randomUUID(), ShelterStatus.OPEN, 5, 8, null)));
    }

    @Test
    public void missingInventoryIsNotReportedAsOut() {
        Shelter shelter = shelter(UUID.randomUUID(), ShelterStatus.OPEN, 10, 0, null);
        assertEquals("Not recorded", ShelterViewData.suppliesStatus(shelter, List.of()));
        assertEquals("Not recorded", ShelterViewData.suppliesStatus(shelter, null));
    }

    @Test
    public void resourcesMatchByShelterIdRatherThanObjectIdentity() {
        UUID id = UUID.randomUUID();
        Shelter displayed = shelter(id, ShelterStatus.OPEN, 10, 0, null);
        Shelter loadedSeparately = shelter(id, ShelterStatus.OPEN, 10, 0, null);
        ReliefResource water = new ReliefResource(UUID.randomUUID(), "Water", ResourceType.WATER,
                120, loadedSeparately);
        assertEquals("Available", ShelterViewData.suppliesStatus(displayed, List.of(water)));
    }

    @Test
    public void explicitlyZeroInventoryIsOut() {
        Shelter shelter = shelter(UUID.randomUUID(), ShelterStatus.OPEN, 10, 0, null);
        ReliefResource water = new ReliefResource(UUID.randomUUID(), "Water", ResourceType.WATER, 0, shelter);
        assertEquals("Out", ShelterViewData.suppliesStatus(shelter, List.of(water)));
    }

    @Test
    public void unassignedAndOtherShelterResourcesDoNotCount() {
        Shelter displayed = shelter(UUID.randomUUID(), ShelterStatus.OPEN, 10, 0, null);
        Shelter other = shelter(UUID.randomUUID(), ShelterStatus.OPEN, 10, 0, null);
        ReliefResource unassigned = new ReliefResource(UUID.randomUUID(), "Water", ResourceType.WATER, 120);
        ReliefResource elsewhere = new ReliefResource(UUID.randomUUID(), "Water", ResourceType.WATER, 50, other);
        assertEquals("Not recorded", ShelterViewData.suppliesStatus(displayed, List.of(unassigned, elsewhere)));
    }

    @Test
    public void noOriginListsSavedSheltersWithoutMutatingTheSource() {
        Shelter first = shelter(UUID.randomUUID(), ShelterStatus.OPEN, 10, 0, location(34, -81));
        Shelter second = shelter(UUID.randomUUID(), ShelterStatus.CLOSED, 10, 0, null);
        List<Shelter> original = Arrays.asList(first, null, second);
        List<Shelter> result = ShelterViewData.listedShelters(original, null);
        assertEquals(List.of(first, second), result);
        result.clear();
        assertEquals(3, original.size());
    }

    @Test
    public void nearbyFilterExcludesDistantAndInvalidLocationsAndSortsByDistance() {
        Shelter near = shelter(UUID.randomUUID(), ShelterStatus.OPEN, 10, 0, location(34.01, -81));
        Shelter nearer = shelter(UUID.randomUUID(), ShelterStatus.OPEN, 10, 0, location(34, -81));
        Shelter distant = shelter(UUID.randomUUID(), ShelterStatus.OPEN, 10, 0, location(32.77, -79.93));
        Shelter invalid = shelter(UUID.randomUUID(), ShelterStatus.OPEN, 10, 0, location(Double.NaN, -81));
        assertEquals(List.of(nearer, near), ShelterViewData.listedShelters(
                List.of(distant, near, invalid, nearer), location(34, -81)));
    }

    @Test
    public void nonFiniteAndOutOfRangePositionsAreRejected() {
        assertFalse(ShelterViewData.hasCoordinates(null));
        assertFalse(ShelterViewData.hasCoordinates(location(Double.NaN, -81)));
        assertFalse(ShelterViewData.hasCoordinates(location(34, Double.POSITIVE_INFINITY)));
        assertFalse(ShelterViewData.hasCoordinates(location(91, -81)));
        assertFalse(ShelterViewData.hasCoordinates(location(34, -181)));
        assertTrue(ShelterViewData.hasCoordinates(location(0, 0)));
    }

    @Test
    public void invalidOriginDoesNotPretendToKnowWhatIsNearby() {
        Shelter saved = shelter(UUID.randomUUID(), ShelterStatus.OPEN, 10, 0, location(34, -81));
        assertEquals(List.of(saved), ShelterViewData.listedShelters(
                List.of(saved), location(Double.NaN, -81)));
    }

    @Test
    public void missingShelterAndMissingCollectionAreHandled() {
        assertEquals(0, ShelterViewData.availableBeds(null));
        assertFalse(ShelterViewData.acceptsArrivals(null));
        assertTrue(ShelterViewData.listedShelters(null, null).isEmpty());
        assertEquals("Unknown", ShelterViewData.statusText(null));
    }
}
