var map = null;
var markers = [];

function createMap() {
    if (map !== null) {
        return;
    }

    map = L.map("map").setView([34.0007, -81.0348], 12);

    L.tileLayer(
        "https://tile.openstreetmap.org/{z}/{x}/{y}.png",
        {
            maxZoom: 19,
            attribution: "&copy; OpenStreetMap contributors"
        }
    ).addTo(map);
}

window.showLocations = function(locations) {
    createMap();

    markers.forEach(function(marker) {
        marker.remove();
    });

    markers = [];

    var bounds = L.latLngBounds();

    locations.forEach(function(location) {
        var position = [location.latitude, location.longitude];

        var marker = L.marker(position)
            .addTo(map)
            .bindPopup(location.address)
            .openPopup();

        markers.push(marker);
        bounds.extend(position);
    });

    if (locations.length === 1) {
        map.setView(
            [locations[0].latitude, locations[0].longitude],
            14
        );
    } else {
        map.fitBounds(bounds, { padding: [40, 40] });
    }
};