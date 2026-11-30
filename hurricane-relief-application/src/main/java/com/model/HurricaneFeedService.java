package com.model;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

/** Reads current Atlantic cyclone positions from the official NHC status feed. */
public final class HurricaneFeedService {
    private static final URI FEED = URI.create("https://www.nhc.noaa.gov/CurrentStorms.json");
    private static final ObjectMapper JSON = new ObjectMapper();
    private static final Pattern COORDINATE = Pattern.compile(
            "^([+-]?\\d+(?:\\.\\d+)?)\\s*([NSEW])?$", Pattern.CASE_INSENSITIVE);
    private final HttpClient client = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(8))
            .followRedirects(HttpClient.Redirect.NORMAL)
            .build();

    /** Call from a background thread. A failed request never means zero storms. */
    public Snapshot fetch() throws IOException, InterruptedException {
        HttpRequest request = HttpRequest.newBuilder(FEED)
                .timeout(Duration.ofSeconds(20))
                .header("Accept", "application/json")
                .header("Cache-Control", "no-cache")
                .header("User-Agent", "HurricaneReliefStudentApplication/1.0")
                .GET().build();

        HttpResponse<String> response = client.send(request,
                HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
        if (response.statusCode() != 200) {
            throw new IOException("NHC returned HTTP " + response.statusCode());
        }
        return parseResponse(response.body(), Instant.now());
    }

    // Kept separate from HTTP so schema and failure behavior can be tested offline.
    static Snapshot parseResponse(String body, Instant checkedAt) throws IOException {
        JsonNode root = JSON.readTree(body);
        if (root == null || !root.isObject() || !root.path("activeStorms").isArray()) {
            throw new IOException("NHC response is missing the activeStorms array.");
        }

        List<Storm> storms = new ArrayList<>();
        for (JsonNode row : root.path("activeStorms")) {
            String id = row.path("id").asText("").toLowerCase(Locale.ROOT);
            if (!row.isObject() || !id.matches("[a-z]{2}\\d{6}")) {
                throw new IOException("NHC response contains an invalid storm identifier.");
            }
            // This South Carolina screen covers the Atlantic basin, including the Gulf.
            if (!id.startsWith("al")) {
                continue;
            }

            double latitude = coordinate(row, "latitude", 90);
            double longitude = coordinate(row, "longitude", 180);
            storms.add(new Storm(id, row.path("name").asText(id),
                    row.path("classification").asText("Not supplied"),
                    row.path("intensity").asText("Not supplied"),
                    row.path("lastUpdate").asText("Not supplied"), latitude, longitude));
        }
        return new Snapshot(storms, checkedAt);
    }

    private static double coordinate(JsonNode row, String name, double limit)
            throws IOException {
        JsonNode value = row.get(name + "Numeric");
        if (value == null || value.isNull()) {
            value = row.get(name + "_numeric");
        }
        if (value == null || value.isNull()) {
            value = row.get(name);
        }
        if (value == null || (!value.isNumber() && !value.isTextual())) {
            throw new IOException("NHC storm is missing " + name + ".");
        }
        if (value.isNumber()) {
            double numeric = value.asDouble();
            if (!Double.isFinite(numeric) || Math.abs(numeric) > limit) {
                throw new IOException("NHC " + name + " is out of range.");
            }
            return numeric;
        }

        Matcher match = COORDINATE.matcher(value.asText().trim());
        if (!match.matches()) {
            throw new IOException("Invalid NHC " + name + ".");
        }
        double result;
        try {
            result = Double.parseDouble(match.group(1));
        } catch (NumberFormatException exception) {
            throw new IOException("Invalid NHC " + name + ".", exception);
        }
        String hemisphere = match.group(2);
        if (hemisphere != null) {
            hemisphere = hemisphere.toUpperCase(Locale.ROOT);
            boolean latitudeAxis = "latitude".equals(name);
            if ((latitudeAxis && !"N".equals(hemisphere) && !"S".equals(hemisphere))
                    || (!latitudeAxis && !"E".equals(hemisphere) && !"W".equals(hemisphere))) {
                throw new IOException("NHC coordinate hemisphere uses the wrong axis.");
            }
            result = Math.abs(result)
                    * (("S".equals(hemisphere) || "W".equals(hemisphere)) ? -1 : 1);
        }
        if (!Double.isFinite(result) || Math.abs(result) > limit) {
            throw new IOException("NHC " + name + " is out of range.");
        }
        return result;
    }

    /** Immutable result, with retrieval time distinct from each NHC advisory time. */
    public static final class Snapshot {
        private final List<Storm> storms;
        private final Instant checkedAt;

        private Snapshot(List<Storm> storms, Instant checkedAt) {
            this.storms = List.copyOf(storms);
            this.checkedAt = Objects.requireNonNull(checkedAt);
        }

        public List<Storm> getStorms() {
            return storms;
        }

        public Instant getCheckedAt() {
            return checkedAt;
        }

        /** Uses standard maps so Jackson needs no reflective access to model classes. */
        public Map<String, Object> asMap() {
            Map<String, Object> result = new LinkedHashMap<>();
            result.put("checkedAt", checkedAt.toString());
            List<Map<String, Object>> entries = new ArrayList<>();
            for (Storm storm : storms) {
                entries.add(storm.asMap());
            }
            result.put("storms", entries);
            return result;
        }
    }

    public static final class Storm {
        private final String id;
        private final String name;
        private final String classification;
        private final String windKnots;
        private final String sourceTime;
        private final double latitude;
        private final double longitude;

        private Storm(String id, String name, String classification, String windKnots,
                String sourceTime, double latitude, double longitude) {
            this.id = id;
            this.name = name;
            this.classification = classification;
            this.windKnots = windKnots;
            this.sourceTime = sourceTime;
            this.latitude = latitude;
            this.longitude = longitude;
        }

        public String getId() { return id; }
        public String getName() { return name; }
        public String getClassification() { return classification; }
        public String getWindKnots() { return windKnots; }
        public String getSourceTime() { return sourceTime; }
        public double getLatitude() { return latitude; }
        public double getLongitude() { return longitude; }

        private Map<String, Object> asMap() {
            Map<String, Object> result = new LinkedHashMap<>();
            result.put("id", id);
            result.put("name", name);
            result.put("classification", classification);
            result.put("windKnots", windKnots);
            result.put("sourceTime", sourceTime);
            result.put("latitude", latitude);
            result.put("longitude", longitude);
            return result;
        }
    }
}
