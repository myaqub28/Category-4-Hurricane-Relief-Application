package com.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.time.Instant;

import org.junit.jupiter.api.Test;

/** Offline contract tests: a broken feed must never be displayed as zero storms. */
public class HurricaneFeedServiceTest {
    private static final Instant CHECKED = Instant.parse("2026-11-30T12:00:00Z");

    @Test
    public void validEmptyArrayMeansNoActiveAtlanticSystems() throws IOException {
        assertTrue(HurricaneFeedService.parseResponse("{\"activeStorms\":[]}", CHECKED)
                .getStorms().isEmpty());
    }

    @Test
    public void missingStormArrayIsAFailure() {
        assertThrows(IOException.class, () -> HurricaneFeedService.parseResponse("{}", CHECKED));
    }

    @Test
    public void wrongStormArrayTypeIsAFailure() {
        assertThrows(IOException.class, () -> HurricaneFeedService.parseResponse(
                "{\"activeStorms\":null}", CHECKED));
    }

    @Test
    public void malformedResponseIsAFailure() {
        assertThrows(IOException.class, () -> HurricaneFeedService.parseResponse("<html>error</html>", CHECKED));
    }

    @Test
    public void readsCamelCaseCoordinates() throws IOException {
        HurricaneFeedService.Storm storm = HurricaneFeedService.parseResponse(
                "{\"activeStorms\":[{\"id\":\"al012026\",\"name\":\"Test system\","
                + "\"latitudeNumeric\":31.25,\"longitudeNumeric\":-78.9}]}", CHECKED)
                .getStorms().get(0);
        assertEquals(31.25, storm.getLatitude(), 0.00001);
        assertEquals(-78.9, storm.getLongitude(), 0.00001);
    }

    @Test
    public void readsDocumentedHemisphereCoordinates() throws IOException {
        HurricaneFeedService.Storm storm = HurricaneFeedService.parseResponse(
                "{\"activeStorms\":[{\"id\":\"al012026\","
                + "\"latitude\":\"22.9N\",\"longitude\":\"79.9W\"}]}", CHECKED)
                .getStorms().get(0);
        assertEquals(22.9, storm.getLatitude(), 0.00001);
        assertEquals(-79.9, storm.getLongitude(), 0.00001);
    }

    @Test
    public void pacificSystemsAreOutsideThisAtlanticScreen() throws IOException {
        assertTrue(HurricaneFeedService.parseResponse(
                "{\"activeStorms\":[{\"id\":\"ep012026\"}]}", CHECKED)
                .getStorms().isEmpty());
    }

    @Test
    public void outOfRangePositionIsNotSilentlyHidden() {
        assertThrows(IOException.class, () -> HurricaneFeedService.parseResponse(
                "{\"activeStorms\":[{\"id\":\"al012026\","
                + "\"latitudeNumeric\":100,\"longitudeNumeric\":-78}]}", CHECKED));
    }

    @Test
    public void missingPositionIsNotReplacedWithZero() {
        assertThrows(IOException.class, () -> HurricaneFeedService.parseResponse(
                "{\"activeStorms\":[{\"id\":\"al012026\"}]}", CHECKED));
    }

    @Test
    public void preservesSourceTimeSeparatelyFromCheckTime() throws IOException {
        HurricaneFeedService.Snapshot snapshot = HurricaneFeedService.parseResponse(
                "{\"activeStorms\":[{\"id\":\"al012026\","
                + "\"latitude_numeric\":20,\"longitude_numeric\":-70,"
                + "\"lastUpdate\":\"2026-11-30T09:00:00Z\"}]}", CHECKED);
        assertEquals(CHECKED, snapshot.getCheckedAt());
        assertEquals("2026-11-30T09:00:00Z", snapshot.getStorms().get(0).getSourceTime());
        assertEquals(CHECKED.toString(), snapshot.asMap().get("checkedAt"));
        assertThrows(UnsupportedOperationException.class, () -> snapshot.getStorms().clear());
    }
}
