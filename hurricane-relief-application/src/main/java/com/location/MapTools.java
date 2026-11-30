package com.location;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.ArrayList;
import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;


/**
 *
 * MapTools Provides map api tools
 */
public class MapTools {
    private static final String GEOCODING_URL =
        "https://api.heigit.org/pelias/v1/search";

    private static final String DIRECTIONS_URL =
        "https://api.heigit.org/openrouteservice/v2/directions/driving-car";

    private static final String ROUTE_GEOJSON_URL =
        "https://api.heigit.org/openrouteservice/v2/directions/driving-car/geojson";
    private static MapTools mapTools;
    private final String apiKey = System.getenv("MAP_API_KEY");
    private final HttpClient httpClient;
    private final ObjectMapper objectMapper;

    private MapTools() {
        httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(10))
                .build();

        objectMapper = new ObjectMapper();
    }

    public static synchronized MapTools getInstance() {
        if(mapTools == null){
            mapTools = new MapTools();
        }
        return mapTools;
    }

    /**
     * Converts a street address into latitude and longitude.
     * @param address Street address
     * @return Coordinates in latitude and longitude
     * @throws IOException
     * @throws InterruptedException
     */
    public Coordinates getCoordinates(Address address)
            throws IOException, InterruptedException {

        checkForApiKey();

        String encodedAddress = URLEncoder.encode(
                address.toString(),
                StandardCharsets.UTF_8
        );

        URI uri = URI.create(
                GEOCODING_URL
                        + "?api_key=" + apiKey
                        + "&text=" + encodedAddress
                        + "&boundary.country=USA"
                        + "&size=10"
        );

        HttpRequest request = HttpRequest.newBuilder(uri)
                .header("Accept", "application/json")
                .timeout(Duration.ofSeconds(15))
                .GET()
                .build();

        HttpResponse<String> response = httpClient.send(
                request,
                HttpResponse.BodyHandlers.ofString()
        );

        if (response.statusCode() != 200) {
            throw new IOException(
                    "Could not convert: " + address
                            + " (HTTP " + response.statusCode() + ")"
                            + "\n" + response.body()
            );
        }

        JsonNode features = objectMapper
                .readTree(response.body())
                .path("features");

        JsonNode bestResult = findBestResult(features);

        return readCoordinates(bestResult);
    }

    /**
     * Finds the shelter with the shortest driving time.
     * @param startingAddress The address we are driving from
     * @param shelters The list of shelters we are choosing from
     * @return The address of the closest shelter
     * @throws IOException
     * @throws InterruptedException
     */
    public Address findClosestAddress(Address startingAddress, Address[] shelters)
            throws IOException, InterruptedException {

        Coordinates startingCoordinates = getCoordinates(startingAddress);

        Address closestShelter = null;
        double shortestTime = Double.MAX_VALUE;

        for (Address shelter : shelters) {
            Coordinates shelterCoordinates = getCoordinates(shelter);

            double drivingTime = getDrivingTime(
                    startingCoordinates,
                    shelterCoordinates
            );

            if (drivingTime < shortestTime) {
                shortestTime = drivingTime;
                closestShelter = shelter;
            }
        }

        return closestShelter;
    }

    /**
     * Collects the driving directions between two addresses.
     * Each entry includes the instruction and the distance of that step.
     * @param startingAddress The address the route starts at
     * @param endingAddress The address the route ends at
     * @return A string array where each item represents a direction on the route
     * @throws IOException
     * @throws InterruptedException
     */
    public String[] getDrivingDirections(
            Address startingAddress,
            Address endingAddress
    ) throws IOException, InterruptedException {

        Coordinates start = getCoordinates(startingAddress);
        Coordinates end = getCoordinates(endingAddress);

        return getDrivingDirections(start, end);
    }

    /**
     * Collects the driving directions between two coordinates.
     * @param start The coordinates the route starts at
     * @param end The coordinates the route ends at
     * @return A string array where each item represents a direction on the route
     * @throws IOException
     * @throws InterruptedException
     */
    private String[] getDrivingDirections(Coordinates start, Coordinates end)
            throws IOException, InterruptedException {

        JsonNode route = getRoute(start, end);
        JsonNode steps = route.path("segments").path(0).path("steps");

        if (!steps.isArray() || steps.isEmpty()) {
            throw new IOException("No driving directions were found.");
        }

        String[] directions = new String[steps.size()];

        for (int i = 0; i < steps.size(); i++) {
            JsonNode step = steps.get(i);

            String instruction = step.path("instruction").asText();
            double miles = step.path("distance").asDouble() / 1609.344;

            // The final "arrive" step has no distance, so leave it off
            if (miles > 0) {
                directions[i] = String.format("%s (%.1f mi)", instruction, miles);
            } else {
                directions[i] = instruction;
            }
        }

        return directions;
    }

    /**
     * Finds the closest shelter by driving time and returns the directions to it.
     * Geocodes the starting address only once.
     * @param startingAddress The address we are driving from
     * @param shelters The list of shelters we are choosing from
     * @return Directions to the closest shelter
     * @throws IOException
     * @throws InterruptedException
     */
    public String[] getDirectionsToClosestShelter(
            Address startingAddress,
            Address[] shelters
    ) throws IOException, InterruptedException {

        if (shelters == null || shelters.length == 0) {
            throw new IllegalArgumentException("No shelters were provided.");
        }

        Coordinates start = getCoordinates(startingAddress);

        Coordinates closestCoordinates = null;
        double shortestTime = Double.MAX_VALUE;

        for (Address shelter : shelters) {
            Coordinates shelterCoordinates = getCoordinates(shelter);
            double drivingTime = getDrivingTime(start, shelterCoordinates);

            if (drivingTime < shortestTime) {
                shortestTime = drivingTime;
                closestCoordinates = shelterCoordinates;
            }
        }

        return getDrivingDirections(start, closestCoordinates);
    }

    /**
     * Finds the best version of a coordinate. Based on the address we might not
     * be able to find the exact house, but maybe the city
     * @param features The information about the street address
     * @return The node representation of the closest address
     * @throws IOException
     */
    private JsonNode findBestResult(JsonNode features) throws IOException {
        if (!features.isArray() || features.isEmpty()) {
            throw new IOException("No location was found.");
        }

        for (JsonNode result : features) {
            String layer = result.path("properties").path("layer").asText();

            if (layer.equals("address")) {
                return result;
            }
        }

        return features.get(0);
    }

    /**
     * Covert a node into a coordinate object
     * @param result The node representing the location
     * @return The coordinates of the node in latitude and longitude
     * @throws IOException
     */
    private Coordinates readCoordinates(JsonNode result) throws IOException {
        JsonNode coordinates = result.path("geometry").path("coordinates");

        if (!coordinates.isArray() || coordinates.size() < 2) {
            throw new IOException("Coordinates were missing.");
        }

        double longitude = coordinates.get(0).asDouble();
        double latitude = coordinates.get(1).asDouble();

        return new Coordinates(latitude, longitude);
    }

    /**
     * Calculates the driving time in seconds between two coordinates
     * @param start Starting location
     * @param end Ending location
     * @return The number of seconds
     * @throws IOException
     * @throws InterruptedException
     */
    private double getDrivingTime(Coordinates start, Coordinates end)
            throws IOException, InterruptedException {

        JsonNode route = getRoute(start, end);

        return route.path("summary").path("duration").asDouble();
    }

    /**
     * Calculates the driving distance between two coordinates in miles.
     *
     * @param start Starting location
     * @param end Ending location
     * @return Driving distance in miles
     * @throws IOException if the route cannot be found
     * @throws InterruptedException if the request is interrupted
     */
    public double getDrivingDistance(Coordinates start, Coordinates end)
            throws IOException, InterruptedException {

        checkForApiKey();

        if (start == null || end == null) {
            throw new IllegalArgumentException("Coordinates cannot be null.");
        }

        JsonNode route = getRoute(start, end);
        double meters = route.path("summary").path("distance").asDouble(-1);

        if (meters < 0) {
            throw new IOException("Route distance was not provided.");
        }

        return meters / 1609.344;
    }

    /**
     * Calculates the route information from one location to the next
     * @param start Starting location
     * @param end Ending location
     * @return A json node representing the route.
     * @throws IOException
     * @throws InterruptedException
     */
    private JsonNode getRoute(Coordinates start, Coordinates end)
            throws IOException, InterruptedException {

        String requestBody =
                "{ \"coordinates\": [[" +
                        start.getLongitude() + "," + start.getLatitude() +
                        "],[" +
                        end.getLongitude() + "," + end.getLatitude() +
                        "]], \"instructions\": true, \"language\": \"en\" }";

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(DIRECTIONS_URL))
                .header("Authorization", apiKey)
                .header("Content-Type", "application/json")
                .timeout(Duration.ofSeconds(15))
                .POST(HttpRequest.BodyPublishers.ofString(requestBody))
                .build();

        HttpResponse<String> response = httpClient.send(
                request,
                HttpResponse.BodyHandlers.ofString()
        );

        if (response.statusCode() != 200) {
            throw new IOException(
                    "Could not get driving directions (HTTP "
                            + response.statusCode() + ")\n" + response.body());
        }

        JsonNode route = objectMapper
                .readTree(response.body())
                .path("routes")
                .path(0);

        if (route.isMissingNode()) {
            throw new IOException("No route was found between those locations.");
        }

        return route;
    }

    /**
     * Determines the route from one address to another and returns it to show on a map.
     * @param startingAddress   The address the route begins at
     * @param endingAddress The address the route ends on
     * @return The Driving route to be plotted on a map
     * @throws IOException
     * @throws InterruptedException
     */
    public DrivingRoute getDrivingRoute(Address startingAddress, Address endingAddress)
        throws IOException, InterruptedException {

        Coordinates startCoordinates = getCoordinates(startingAddress);
        Coordinates endCoordinates = getCoordinates(endingAddress);

        ArrayList<Coordinates> routePoints = getRoutePoints(
                startCoordinates,
                endCoordinates
        );

        MapLocation startingLocation = new MapLocation(
                startingAddress,
                startCoordinates
        );

        MapLocation endingLocation = new MapLocation(
                endingAddress,
                endCoordinates
        );

        return new DrivingRoute(
                startingLocation,
                endingLocation,
                routePoints
        );
    }

    /**
     * Routes between resolved locations using the existing directions endpoint and key.
     * Shelter destinations retain their saved coordinates, including demo records.
     */
    public DrivingRoute getDrivingRoute(MapLocation start, MapLocation end)
            throws IOException, InterruptedException {
        validateRouteLocation(start);
        validateRouteLocation(end);
        checkForApiKey();
        return new DrivingRoute(start, end,
                getRoutePoints(start.getCoordinates(), end.getCoordinates()));
    }

    private static void validateRouteLocation(MapLocation location) {
        Coordinates coordinates = location == null ? null : location.getCoordinates();
        if (coordinates == null || !Double.isFinite(coordinates.getLatitude())
                || !Double.isFinite(coordinates.getLongitude())
                || Math.abs(coordinates.getLatitude()) > 90
                || Math.abs(coordinates.getLongitude()) > 180) {
            throw new IllegalArgumentException("A valid route location is required.");
        }
    }

    /**
     * Determines all the points to show on the route to be plotted on a map
     * @param start The address to begin on as a coordinate
     * @param end The address to end at as a coordinate
     * @return A list of all points to be put on the route
     * @throws IOException
     * @throws InterruptedException
     */
    private ArrayList<Coordinates> getRoutePoints(Coordinates start,Coordinates end
    ) throws IOException, InterruptedException {

        String requestBody =
                "{ \"coordinates\": [[" +
                        start.getLongitude() + "," + start.getLatitude() +
                        "],[" +
                        end.getLongitude() + "," + end.getLatitude() +
                        "]]}";

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(ROUTE_GEOJSON_URL))
                .header("Authorization", apiKey)
                .header("Content-Type", "application/json")
                .timeout(Duration.ofSeconds(15))
                .POST(HttpRequest.BodyPublishers.ofString(requestBody))
                .build();

        HttpResponse<String> response = httpClient.send(
                request,
                HttpResponse.BodyHandlers.ofString()
        );

        if (response.statusCode() != 200) {
            throw new IOException("Could not get the driving route (HTTP " + response.statusCode() + ").");
        }

        JsonNode points = objectMapper
                .readTree(response.body())
                .path("features")
                .path(0)
                .path("geometry")
                .path("coordinates");

        if (!points.isArray() || points.size() < 2) {
            throw new IOException("No driving route geometry was returned.");
        }
        ArrayList<Coordinates> routePoints = new ArrayList<>();
        for (JsonNode point : points) {
            if (!point.isArray() || point.size() < 2
                    || !point.get(0).isNumber() || !point.get(1).isNumber()) {
                throw new IOException("Invalid driving route geometry.");
            }
            double longitude = point.get(0).asDouble();
            double latitude = point.get(1).asDouble();
            if (!Double.isFinite(latitude) || !Double.isFinite(longitude)
                    || Math.abs(latitude) > 90 || Math.abs(longitude) > 180) {
                throw new IOException("Driving route position is out of range.");
            }
            routePoints.add(new Coordinates(latitude, longitude));
        }

        return routePoints;
    }

    /**
     * Determine if we have a valid API key in our environment variable.
     */
    private void checkForApiKey() {
        if (apiKey == null || apiKey.isBlank()) {
            throw new IllegalStateException(
                    "MAP_API_KEY environment variable has not been set."
            );
        }
    }
}

