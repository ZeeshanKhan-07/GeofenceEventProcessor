package com.thrugreen.GeofenceEventProcessor.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import java.util.Map;

@Configuration
public class GeofenceConfig {

    public record Geofence(double centerLat, double centerLng, double radiusKm) {
    }

    @Bean
    public Map<String, Geofence> geofenceDefinitions() {
        return Map.of(
                "DOWNTOWN_HUB", new Geofence(40.7128, -74.0060, 0.5), // Center Lat/Lng, 0.5 km radius
                "AIRPORT_ZONE", new Geofence(40.6413, -73.7781, 1.0), // Center Lat/Lng, 1.0 km radius
                "UPTOWN_BUSINESS", new Geofence(40.7580, -73.9855, 0.7) // Center Lat/Lng, 0.7 km radius
        );
    }
}