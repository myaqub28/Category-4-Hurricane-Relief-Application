/* Shared project map: existing showLocations API plus optional NHC overlays. */
(function () {
    "use strict";
    var map = null;
    var markers = [];
    var routeLayer = null;
    var routeStart = null;
    var storms = null;
    var queuedLocations = null;
    var queuedOptions = null;
    var stormPayload = null;
    var mapMode = "shelter";
    var stormViewEstablished = false;
    var resizeQueued = false;
    var loadedTiles = 0;
    var providerNotice = "";
    var weatherNotice = "Checking NHC storm activity...";
    var notice = document.getElementById("map-notice");

    function updateNotice() {
        var hurricane = mapMode === "hurricane";
        notice.style.display = hurricane || providerNotice ? "block" : "none";
        notice.textContent = (providerNotice ? providerNotice + " " : "")
            + (hurricane ? weatherNotice : "");
    }

    function validPosition(item) {
        return item && typeof item.latitude === "number" && isFinite(item.latitude)
            && Math.abs(item.latitude) <= 90 && typeof item.longitude === "number"
            && isFinite(item.longitude) && Math.abs(item.longitude) <= 180;
    }

    function resizeMap() {
        if (!map || resizeQueued) { return; }
        resizeQueued = true;
        var frame = window.requestAnimationFrame || function (callback) { window.setTimeout(callback, 0); };
        frame(function () {
            resizeQueued = false;
            var container = map.getContainer();
            if (container.clientWidth > 0 && container.clientHeight > 0) {
                map.invalidateSize({ pan: false, animate: false, debounceMoveend: true });
            }
        });
    }

    function showLocations(locations, options) {
        queuedLocations = Array.isArray(locations) ? locations : [];
        queuedOptions = options || {};
        if (!map) { return; }

        markers.forEach(function (marker) { marker.remove(); });
        markers = [];
        var bounds = [];
        var selectedMarker = null;
        var selectedPosition = null;
        queuedLocations.forEach(function (location) {
            if (!validPosition(location)) { return; }
            var position = [location.latitude, location.longitude];
            var popup = document.createElement("div");
            popup.className = "shelter-popup";
            popup.textContent = String(location.address || "Map location");
            // Leaflet's default popup width can exceed this phone-sized WebView.
            var popupWidth = Math.max(100, Math.min(240, map.getContainer().clientWidth - 80));
            var marker = L.marker(position).addTo(map).bindPopup(popup, {
                minWidth: 100, maxWidth: popupWidth, maxHeight: 160,
                autoPan: true, autoPanPadding: [12, 12]
            });
            markers.push(marker);
            bounds.push(position);
            if (queuedOptions.selectedId && String(location.id) === String(queuedOptions.selectedId)) {
                selectedMarker = marker;
                selectedPosition = position;
            }
        });

        var preserve = queuedOptions.preserveStormView && stormViewEstablished;
        if (selectedPosition) {
            map.setView(selectedPosition, 14, { animate: false });
        } else if (!preserve && bounds.length === 1) {
            map.setView(bounds[0], 14, { animate: false });
        } else if (!preserve && bounds.length > 1) {
            map.fitBounds(bounds, { padding: [40, 40], animate: false });
        }
        if (queuedOptions.openPopup !== false && markers.length > 0) {
            (selectedMarker || markers[markers.length - 1]).openPopup();
        }
        resizeMap();
    }

    function updateStorms(payload) {
        stormPayload = payload || {};
        if (!map) { return; }
        storms.clearLayers();
        var state = stormPayload.state || "loading";
        var rows = Array.isArray(stormPayload.storms) ? stormPayload.storms : [];
        var bounds = [];
        if (state === "ok" || state === "stale") {
            rows.forEach(function (storm) {
                if (!validPosition(storm)) { return; }
                var point = [storm.latitude, storm.longitude];
                var popup = document.createElement("div");
                popup.className = "storm-popup";
                popup.textContent = String(storm.name || storm.id || "NHC system")
                    + "\nClassification: " + String(storm.classification || "Not supplied")
                    + "\nWind (knots): " + String(storm.windKnots || "Not supplied")
                    + "\nNHC observation: " + String(storm.sourceTime || "Not supplied")
                    + (state === "stale" ? "\nEarlier data: latest refresh failed" : "");
                L.circleMarker(point, {
                    radius: 7, weight: 2, color: "#174fbb", fillColor: "#3167ff",
                    fillOpacity: 0.85, bubblingMouseEvents: false
                }).addTo(storms).bindPopup(popup);
                bounds.push(point);
            });
        }
        if (state === "ok") {
            weatherNotice = rows.length === 0 ? "NHC: no active Atlantic systems reported."
                : "NHC Atlantic systems - select a storm marker for details.";
        } else if (state === "stale") {
            weatherNotice = "Refresh failed. Showing earlier NHC data.";
        } else if (state === "unavailable") {
            weatherNotice = "NHC connection unavailable. Storm activity is unknown.";
        } else {
            weatherNotice = "Checking NHC storm activity...";
        }
        if (state === "ok" && !stormViewEstablished && bounds.length > 0) {
            map.fitBounds(bounds, { padding: [28, 28], maxZoom: 7, animate: false });
            stormViewEstablished = true;
        }
        updateNotice();
        resizeMap();
    }

    function clearRoute() {
        if (routeLayer) { routeLayer.remove(); routeLayer = null; }
        if (routeStart) { routeStart.remove(); routeStart = null; }
    }

    function showRoute(points) {
        if (!map) { throw new Error("Map is not ready."); }
        if (!Array.isArray(points) || points.length < 2 || !points.every(validPosition)) {
            throw new Error("A route needs at least two valid positions.");
        }
        var path = points.map(function (point) { return [point.latitude, point.longitude]; });
        clearRoute();
        if (map.closePopup) { map.closePopup(); }
        routeLayer = L.polyline(path, { color: "#2455db", weight: 5, opacity: 0.85 }).addTo(map);
        var label = document.createElement("div");
        label.textContent = "Route start (from the address you entered)";
        routeStart = L.marker(path[0]).addTo(map).bindPopup(label);
        map.fitBounds(path, { padding: [24, 24], maxZoom: 15, animate: false });
        resizeMap();
    }

    window.showLocations = showLocations;
    window.reliefMapApi = {
        ready: false, failed: false,
        setMode: function (mode) {
            var next = mode === "hurricane" ? "hurricane" : "shelter";
            if (next !== mapMode) { mapMode = next; updateNotice(); }
        },
        updateStorms: updateStorms,
        showRoute: showRoute,
        clearRoute: clearRoute,
        resize: resizeMap
    };

    function createMap() {
        if (map || typeof L === "undefined") { return; }
        try {
            map = L.map("map", {
                zoomAnimation: false, fadeAnimation: false, markerZoomAnimation: false,
                inertia: false, zoomControl: true, scrollWheelZoom: true
            }).setView([34.0007, -81.0348], 12, { animate: false });
            storms = L.layerGroup().addTo(map);
            var tiles = L.tileLayer("https://tile.openstreetmap.org/{z}/{x}/{y}.png", {
                tileSize: 256, maxZoom: 19, detectRetina: false,
                updateWhenIdle: false, updateWhenZooming: false, keepBuffer: 2,
                attribution: '&copy; <a href="https://www.openstreetmap.org/copyright">OpenStreetMap contributors</a>'
            });
            tiles.on("tileload", function () {
                loadedTiles++;
                providerNotice = "";
                updateNotice();
            });
            tiles.on("tileerror", function () {
                providerNotice = loadedTiles === 0 ? "Map tiles unavailable; check your connection."
                    : "Some map tiles could not load.";
                updateNotice();
            });
            tiles.addTo(map);
            window.reliefMapApi.ready = true;
            window.reliefMapApi.failed = false;
            if (queuedLocations !== null) { showLocations(queuedLocations, queuedOptions); }
            if (stormPayload !== null) { updateStorms(stormPayload); }
            resizeMap();
            window.addEventListener("resize", resizeMap);
        } catch (error) {
            window.reliefMapApi.ready = false;
            window.reliefMapApi.failed = true;
            providerNotice = "Map could not start. Reload the screen to retry.";
            updateNotice();
        }
    }

    function loadLeaflet(fallback) {
        var base = fallback ? "https://cdn.jsdelivr.net/npm/leaflet@1.8.0/dist/"
            : "https://unpkg.com/leaflet@1.8.0/dist/";
        if (fallback) { document.getElementById("leaflet-style").href = base + "leaflet.css"; }
        var script = document.createElement("script");
        script.src = base + "leaflet.js";
        script.onload = createMap;
        script.onerror = function () {
            if (!fallback) { loadLeaflet(true); }
            else {
                window.reliefMapApi.failed = true;
                providerNotice = "Map library unavailable. Check your connection.";
                updateNotice();
            }
        };
        document.head.appendChild(script);
    }

    var stylesheet = document.getElementById("leaflet-style");
    stylesheet.onerror = function () {
        stylesheet.onerror = null;
        stylesheet.href = "https://cdn.jsdelivr.net/npm/leaflet@1.8.0/dist/leaflet.css";
    };
    // Also set this here before loading Leaflet for callers that embed map.js directly.
    window.L_DISABLE_3D = true;
    updateNotice();
    loadLeaflet(false);
}());
