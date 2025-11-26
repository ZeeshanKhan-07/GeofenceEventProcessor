package com.thrugreen.GeofenceEventProcessor.model;

import lombok.Data;

@Data
public class GeofenceStatus {

    private final String vehicleId;
    private String currentZone = "OUTSIDE_ALL";
    private String lastEventType = "INITIAL_STATE";

    private double lastLatitude;
    private double lastLongitude;
    
    public GeofenceStatus(String vehicleId) {
        this.vehicleId = vehicleId;
    }
}