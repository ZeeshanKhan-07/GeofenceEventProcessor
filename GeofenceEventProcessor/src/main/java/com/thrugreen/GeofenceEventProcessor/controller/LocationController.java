package com.thrugreen.GeofenceEventProcessor.controller;

import com.thrugreen.GeofenceEventProcessor.model.LocationEvent;
import com.thrugreen.GeofenceEventProcessor.model.GeofenceStatus;
import com.thrugreen.GeofenceEventProcessor.service.GeofenceService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@RestController
@RequestMapping("/api/v1/location")
public class LocationController {

    private static final Logger log = LoggerFactory.getLogger(LocationController.class);

    private final GeofenceService geofenceService;

    public LocationController(GeofenceService geofenceService) {
        this.geofenceService = geofenceService;
    }

    @PostMapping("/event")
    public ResponseEntity<Void> receiveLocationEvent(@RequestBody LocationEvent event) {
        if (event == null || event.getVehicleId() == null) {
            log.warn("Received invalid location event: {}", event);
            return ResponseEntity.badRequest().build();
        }

        log.info("Received event for Vehicle {}: ({}, {})",
                 event.getVehicleId(), event.getLatitude(), event.getLongitude());

        try {
            geofenceService.processLocationEvent(event);
        } catch (Exception e) {
            log.error("Error processing location event for vehicle {}", event.getVehicleId(), e);
        }

        return ResponseEntity.accepted().build(); 
    }

    @GetMapping("/status/{vehicleId}")
    public GeofenceStatus getVehicleStatus(@PathVariable String vehicleId) {
        log.info("Querying status for Vehicle {}", vehicleId);
        return geofenceService.getVehicleStatus(vehicleId);
    }
}