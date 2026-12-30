package com.ecotrack.controller;

import java.util.HashMap;
import java.util.Map;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.ecotrack.service.GeminiService;

/**
 * REST controller for AI-powered carbon footprint recommendations.
 *
 * Delegates to GeminiService for Gemini API calls.
 * Note: @CrossOrigin removed — handled globally via CorsConfig.
 */
@Slf4j
@RestController
@RequestMapping("/api/ai")
@RequiredArgsConstructor
public class AiController {

    private final GeminiService geminiService;

    /**
     * Generates a personalized carbon footprint recommendation using Gemini AI.
     * POST /api/ai/recommend
     *
     * @param request map containing userName, electricityUnits, vehicleType, foodType
     * @return 200 OK with recommendation text
     */
    @PostMapping("/recommend")
    public ResponseEntity<Map<String, String>> recommend(
            @RequestBody Map<String, Object> request) {

        String userName = String.valueOf(
                request.getOrDefault("userName", "User"));

        // Safe integer parsing — falls back to 0 if value is null or malformed
        int electricityUnits = parseIntSafely(
                request.getOrDefault("electricityUnits", 0));

        String vehicleType = String.valueOf(
                request.getOrDefault("vehicleType", "CAR"));

        String foodType = String.valueOf(
                request.getOrDefault("foodType", "NONVEG"));

        log.info("AI recommendation request — user: {}, electricity: {}, vehicle: {}, food: {}",
                userName, electricityUnits, vehicleType, foodType);

        String recommendation = geminiService.getRecommendation(
                userName, electricityUnits, vehicleType, foodType);

        Map<String, String> response = new HashMap<>();
        response.put("recommendation", recommendation);

        return ResponseEntity.ok(response);
    }

    /**
     * Safely parses an Object value to int.
     * Handles Integer, Double (from JSON), and String representations.
     * Returns 0 if the value is null or cannot be parsed.
     */
    private int parseIntSafely(Object value) {
        if (value == null) return 0;
        try {
            if (value instanceof Integer i) return i;
            if (value instanceof Double d) return d.intValue();
            return Integer.parseInt(value.toString().trim());
        } catch (NumberFormatException e) {
            log.warn("Could not parse electricityUnits value '{}', defaulting to 0", value);
            return 0;
        }
    }
}