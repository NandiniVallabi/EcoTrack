package com.ecotrack.controller;

import java.util.List;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.ecotrack.entity.Activity;
import com.ecotrack.service.ActivityService;

/**
 * REST controller for carbon footprint activity operations.
 *
 * Handles saving new activities and retrieving activity history.
 * Note: @CrossOrigin removed — handled globally via CorsConfig.
 */
@Slf4j
@RestController
@RequestMapping("/api/activity")
@RequiredArgsConstructor
public class ActivityController {

    private final ActivityService service;

    /**
     * Saves a new carbon footprint activity and computes carbon score.
     * POST /api/activity
     *
     * @param activity validated Activity entity from request body
     * @return 201 Created with the saved Activity (including computed score)
     */
    @PostMapping
    public ResponseEntity<Activity> saveActivity(
            @Valid @RequestBody Activity activity) {

        log.info("Activity save request — user: {}, electricity: {}kWh, vehicle: {}, distance: {}km",
                activity.getUserName(),
                activity.getElectricityUnits(),
                activity.getVehicleType(),
                activity.getDistanceTravelled());

        Activity saved = service.saveActivity(activity);

        log.info("Activity saved — ID: {}, score: {}, emission: {}kg CO2",
                saved.getId(),
                saved.getCarbonScore(),
                saved.getCarbonEmission());

        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    /**
     * Retrieves the activity history for a given user.
     * GET /api/activity/history/{userName}
     *
     * @param userName the username to fetch history for
     * @return 200 OK with list of Activity records
     */
    @GetMapping("/history/{userName}")
    public ResponseEntity<List<Activity>> getHistory(
            @PathVariable String userName) {

        log.info("History request — user: {}", userName);

        List<Activity> history = service.getHistory(userName);

        log.info("Returning {} history records for user: {}", history.size(), userName);

        return ResponseEntity.ok(history);
    }
}