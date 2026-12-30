package com.ecotrack.service;

import java.util.List;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ecotrack.entity.Activity;
import com.ecotrack.repository.ActivityRepository;

/**
 * Service for carbon footprint activity calculations and persistence.
 *
 * Carbon emission factors (kg CO₂ per unit):
 * - Electricity: 0.82 kg/kWh (India grid average)
 * - Car: 0.12 kg/km, Bus: 0.04 kg/km, Bike: 0.02 kg/km, Train: 0.03 kg/km
 * - Food: NONVEG 50kg/month, VEG 20kg/month, VEGAN 10kg/month
 *
 * Carbon Score: 0-100 scale (100 = minimal footprint)
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ActivityService {

    private final ActivityRepository repository;

    /**
     * Saves a carbon footprint activity, computing emission and score.
     *
     * @param activity the incoming activity data
     * @return the saved Activity with carbonEmission and carbonScore populated
     */
    @Transactional
    public Activity saveActivity(Activity activity) {

        if (activity == null) {
            throw new IllegalArgumentException("Activity data is missing");
        }

        if (activity.getUserName() == null || activity.getUserName().trim().isEmpty()) {
            throw new IllegalArgumentException("User Name is required");
        }

        // Normalize and sanitize inputs
        activity.setUserName(activity.getUserName().trim());

        activity.setVehicleType(
                activity.getVehicleType() == null || activity.getVehicleType().trim().isEmpty()
                        ? "CAR"
                        : activity.getVehicleType().trim().toUpperCase());

        activity.setFoodType(
                activity.getFoodType() == null || activity.getFoodType().trim().isEmpty()
                        ? "VEG"
                        : activity.getFoodType().trim().toUpperCase());

        if (activity.getElectricityUnits() == null || activity.getElectricityUnits() < 0) {
            activity.setElectricityUnits(0);
        }

        if (activity.getDistanceTravelled() == null || activity.getDistanceTravelled() < 0) {
            activity.setDistanceTravelled(0.0);
        }

        // Compute emissions
        double electricityEmission = activity.getElectricityUnits() * 0.82;

        double transportFactor = switch (activity.getVehicleType()) {
            case "BUS"                  -> 0.04;
            case "BIKE"                 -> 0.02;
            case "TRAIN"                -> 0.03;
            case "BICYCLE", "WALK"      -> 0.00;
            default                     -> 0.12; // CAR
        };

        double transportEmission = activity.getDistanceTravelled() * transportFactor;

        double foodEmission = switch (activity.getFoodType()) {
            case "NONVEG"   -> 50.0;
            case "VEGAN"    -> 10.0;
            default         -> 20.0; // VEG
        };

        double totalEmission = electricityEmission + transportEmission + foodEmission;
        totalEmission = Math.round(totalEmission * 100.0) / 100.0;

        // Score: 100 (best) to 0 (worst), capped at both ends
        int score = (int) Math.max(0, Math.min(100, 100 - (totalEmission / 10.0)));

        activity.setCarbonEmission(totalEmission);
        activity.setCarbonScore(score);

        log.debug("Calculated for {}: emission={}kg CO2, score={}",
                activity.getUserName(), totalEmission, score);

        return repository.save(activity);
    }

    /**
     * Retrieves all activity history for a given user, ordered by creation time.
     *
     * @param userName the user to query
     * @return list of Activity records
     */
    @Transactional(readOnly = true)
    public List<Activity> getHistory(String userName) {

        if (userName == null || userName.trim().isEmpty()) {
            throw new IllegalArgumentException("User Name is required");
        }

        return repository.findByUserName(userName.trim());
    }
}