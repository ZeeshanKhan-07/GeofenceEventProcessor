package com.thrugreen.GeofenceEventProcessor.service;

import com.thrugreen.GeofenceEventProcessor.config.GeofenceConfig.Geofence;
import com.thrugreen.GeofenceEventProcessor.model.GeofenceStatus;
import com.thrugreen.GeofenceEventProcessor.model.LocationEvent;
import org.springframework.stereotype.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.util.concurrent.ConcurrentHashMap;
import java.util.Map;

@Service
public class GeofenceService {

    private static final Logger log = LoggerFactory.getLogger(GeofenceService.class);

    private final Map<String, GeofenceStatus> vehicleStatusMap = new ConcurrentHashMap<>();

    private final Map<String, Geofence> geofenceDefinitions;

    public GeofenceService(Map<String, Geofence> geofenceDefinitions) {
        this.geofenceDefinitions = geofenceDefinitions;
        log.info("GeofenceService initialized with {} defined zones.", geofenceDefinitions.size());
    }

    public void processLocationEvent(LocationEvent event) {
        GeofenceStatus status = vehicleStatusMap.computeIfAbsent(event.getVehicleId(), GeofenceStatus::new);
        String previousZone = status.getCurrentZone();

        String newZone = getZoneForCoordinates(event.getLatitude(), event.getLongitude());

        if (!newZone.equals(previousZone)) {
            String eventType;
            if (newZone.equals("OUTSIDE_ALL")) {
                eventType = "EXIT";
                log.info("EVENT DETECTED: Vehicle {} has {} zone {} at ({}, {})",
                        event.getVehicleId(), eventType, previousZone, event.getLatitude(), event.getLongitude());
            } else {
                eventType = "ENTER";
                log.info("EVENT DETECTED: Vehicle {} has {} zone {} (from {}) at ({}, {})",
                        event.getVehicleId(), eventType, newZone, previousZone, event.getLatitude(),
                        event.getLongitude());
            }

            status.setCurrentZone(newZone);
            status.setLastEventType(eventType);
            status.setLastLatitude(event.getLatitude());
            status.setLastLongitude(event.getLongitude());
        } else {
            log.debug("No zone change for Vehicle {} (still in {})", event.getVehicleId(), newZone);
        }
    }

    public GeofenceStatus getVehicleStatus(String vehicleId) {
        return vehicleStatusMap.getOrDefault(vehicleId, new GeofenceStatus(vehicleId));
    }

    private String getZoneForCoordinates(double lat, double lng) {
        for (Map.Entry<String, Geofence> entry : geofenceDefinitions.entrySet()) {
            if (isInside(lat, lng, entry.getValue())) {
                return entry.getKey();
            }
        }
        return "OUTSIDE_ALL";
    }

    private boolean isInside(double lat1, double lng1, Geofence fence) {
        double R = 6371;

        double dLat = Math.toRadians(fence.centerLat() - lat1);
        double dLng = Math.toRadians(fence.centerLng() - lng1);

        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2) +
                Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(fence.centerLat())) *
                        Math.sin(dLng / 2) * Math.sin(dLng / 2);

        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));

        double distance = R * c;

        return distance < fence.radiusKm();
    }
}