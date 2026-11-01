package com.model;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.assertNull;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.UUID;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

/**
 * Unit tests for ShelterList
 *
 * @author Muhammad Yaqub
 */
public class ShelterListTest {
    private ShelterList shelterList;
    private ArrayList<Shelter> originalShelters;
    private ArrayList<ShelterService> services;
    private Location testLocation;
    private LocalDateTime testTime;

    /**
     * Saves the singletons existing shelters and creates a clean test fixture
     */
    @Before
    public void setUp() {
        shelterList = ShelterList.getInstance();

        originalShelters = new ArrayList<Shelter>(
                shelterList.getShelters());

        shelterList.getShelters().clear();

        services = new ArrayList<ShelterService>();
        services.add(ShelterService.FOOD_AND_WATER);

        testLocation = new Location(0, 0, "123 Test Street",
                "SC", "Test Zone");

        testTime = LocalDateTime.of(2026, 10, 31, 12, 0);
    }

    /**
     * Restores the singletons original shelters after each test
     */
    @After
    public void tearDown() {
        shelterList.getShelters().clear();
        shelterList.getShelters().addAll(originalShelters);
    }

    @Test
    public void addShelterAddsValidShelter() {
        boolean added = shelterList.addShelter("Test Shelter",
                ShelterStatus.OPEN, true, testLocation, true,
                services, 50, 10, testTime);

        assertTrue(added);
        assertEquals(1, shelterList.getShelters().size());
    }

    @Test
    public void addShelterRejectsBlankName() {
        boolean added = shelterList.addShelter("   ",
                ShelterStatus.OPEN, true, testLocation, true,
                services, 50, 10, testTime);

        assertFalse(added);
        assertEquals(0, shelterList.getShelters().size());
    }

    @Test
    public void getShelterReturnsShelterWithMatchingId() {
        shelterList.addShelter("Test Shelter",
                ShelterStatus.OPEN, true, testLocation, true,
                services, 50, 10, testTime);

        Shelter addedShelter = shelterList.getShelters().get(0);

        Shelter foundShelter = shelterList.getShelter(
                addedShelter.getShelterId());

        assertSame(addedShelter, foundShelter);
    }

    @Test
    public void getShelterReturnsNullForUnknownId() {
        Shelter foundShelter = shelterList.getShelter(UUID.randomUUID());

        assertNull(foundShelter);
    }

    @Test
    public void getNearbySheltersReturnsEmptyListForNullLocation() {
        ArrayList<Shelter> nearbyShelters =
                shelterList.getNearbyShelters(null);

        assertTrue(nearbyShelters.isEmpty());
    }

    @Test
    public void getNearbySheltersIncludesShelterWithinTwentyFiveMiles() {
        shelterList.addShelter("Nearby Shelter",
                ShelterStatus.OPEN, true, testLocation, true,
                services, 50, 10, testTime);

        ArrayList<Shelter> nearbyShelters =
                shelterList.getNearbyShelters(testLocation);

        assertEquals(1, nearbyShelters.size());
    }

    @Test
    public void getShelterReturnsNullForNullId() {
        Shelter foundShelter = shelterList.getShelter(null);

        assertNull(foundShelter);
    }

    @Test
    public void getNearbySheltersExcludesShelterBeyondTwentyFiveMiles() {
        Location farLocation = new Location(0.5, 0,
                "Far Street", "SC", "Far Zone");

        shelterList.addShelter("Far Shelter",
                ShelterStatus.OPEN, true, farLocation, true,
                services, 50, 10, testTime);

        ArrayList<Shelter> nearbyShelters =
                shelterList.getNearbyShelters(testLocation);

        assertTrue(nearbyShelters.isEmpty());
    }

    @Test
    public void addShelterRejectsOccupancyGreaterThanCapacity() {
        boolean added = shelterList.addShelter("Over Capacity Shelter",
                ShelterStatus.OPEN, true, testLocation, true,
                services, 10, 11, testTime);

        assertFalse(added);
    }
    @Test
    public void addShelterRejectsNullName() {
        boolean added = shelterList.addShelter(null,
                ShelterStatus.OPEN, true, testLocation, true,
                services, 50, 10, testTime);

        assertFalse(added);
    }

    @Test
    public void addShelterRejectsNullStatus() {
        boolean added = shelterList.addShelter("Test Shelter",
                null, true, testLocation, true,
                services, 50, 10, testTime);

        assertFalse(added);
    }

    @Test
    public void addShelterRejectsNullLocation() {
        boolean added = shelterList.addShelter("Test Shelter",
                ShelterStatus.OPEN, true, null, true,
                services, 50, 10, testTime);

        assertFalse(added);
    }

    @Test
    public void addShelterRejectsNullServices() {
        boolean added = shelterList.addShelter("Test Shelter",
                ShelterStatus.OPEN, true, testLocation, true,
                null, 50, 10, testTime);

        assertFalse(added);
    }

    @Test
    public void addShelterRejectsNegativeCapacity() {
        boolean added = shelterList.addShelter("Test Shelter",
                ShelterStatus.OPEN, true, testLocation, true,
                services, -1, 0, testTime);

        assertFalse(added);
    }

    @Test
    public void addShelterRejectsNegativeOccupancy() {
        boolean added = shelterList.addShelter("Test Shelter",
                ShelterStatus.OPEN, true, testLocation, true,
                services, 50, -1, testTime);

        assertFalse(added);
    }

    @Test
    public void addShelterRejectsNullLastUpdatedTime() {
        boolean added = shelterList.addShelter("Test Shelter",
                ShelterStatus.OPEN, true, testLocation, true,
                services, 50, 10, null);

        assertFalse(added);
    }

    @Test
    public void addShelterRejectsServicesListContainingNull() {
        ArrayList<ShelterService> invalidServices =
                new ArrayList<ShelterService>();
        invalidServices.add(null);

        boolean added = shelterList.addShelter("Invalid Service Shelter",
                ShelterStatus.OPEN, true, testLocation, true,
                invalidServices, 50, 10, testTime);

        assertFalse(added);
    }
}