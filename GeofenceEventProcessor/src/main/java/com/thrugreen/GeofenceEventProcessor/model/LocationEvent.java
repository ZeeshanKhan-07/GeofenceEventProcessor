package com.thrugreen.GeofenceEventProcessor.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.Instant;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class LocationEvent {

    private String vehicleId;
    private double latitude;
    private double longitude;
    private Instant timestamp = Instant.now(); 

}