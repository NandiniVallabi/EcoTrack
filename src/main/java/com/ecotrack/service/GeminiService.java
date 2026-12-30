package com.ecotrack.service;

import java.util.List;
import java.util.Map;

import lombok.extern.slf4j.Slf4j;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

/**
 * Service for communicating with the Google Gemini AI API.
 *
 * Generates personalized carbon footprint recommendations based on
 * user activity data. Falls back to a static recommendation if the
 * API is unavailable (rate limit, network error, invalid key).
 */
@Slf4j
@Service
public class GeminiService {

    @Value("${gemini.api.key}")
    private String apiKey;

    private final RestTemplate restTemplate;

    public GeminiService(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    private static final String GEMINI_API_URL =
            "https://generativelanguage.googleapis.com/v1beta/models/gemini-2.0-flash:generateContent?key=";

    /**
     * Calls the Gemini API to generate a sustainability recommendation.
     *
     * @param userName         the user's display name
     * @param electricityUnits monthly electricity consumption in kWh units
     * @param vehicleType      mode of transport (CAR, BUS, BIKE, TRAIN, BICYCLE, WALK)
     * @param foodType         dietary preference (VEG, NONVEG, VEGAN)
     * @return AI-generated recommendation text, or fallback if API fails
     */
    @SuppressWarnings("unchecked")
    public String getRecommendation(
            String userName,
            Integer electricityUnits,
            String vehicleType,
            String foodType) {

        String prompt = """
                You are an environmental sustainability expert.

                Analyze this user's carbon footprint data.

                User Name: %s
                Electricity Units: %d kWh
                Vehicle Type: %s
                Food Type: %s

                Provide a concise analysis with:
                1. Carbon Footprint Summary
                2. Top Emission Sources
                3. Personalized Recommendations (3-5 bullet points)
                4. Estimated Carbon Reduction Potential

                Keep response under 200 words. Be encouraging and actionable.
                """
                .formatted(userName, electricityUnits, vehicleType, foodType);

        String url = GEMINI_API_URL + apiKey;

        Map<String, Object> requestBody = Map.of(
                "contents", List.of(
                        Map.of("parts", List.of(
                                Map.of("text", prompt)))));

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(requestBody, headers);

        try {
            log.debug("Calling Gemini API for user: {}", userName);

            ResponseEntity<Map<String, Object>> response = restTemplate.exchange(
                    url,
                    HttpMethod.POST,
                    entity,
                    new ParameterizedTypeReference<>() {});

            Map<String, Object> body = response.getBody();

            if (body == null) {
                log.warn("Gemini API returned null body");
                return getFallbackRecommendation();
            }

            List<?> candidates = (List<?>) body.get("candidates");

            if (candidates == null || candidates.isEmpty()) {
                log.warn("Gemini API returned no candidates");
                return getFallbackRecommendation();
            }

            Map<String, Object> firstCandidate = (Map<String, Object>) candidates.get(0);
            Map<String, Object> content = (Map<String, Object>) firstCandidate.get("content");
            List<?> parts = (List<?>) content.get("parts");
            Map<String, Object> firstPart = (Map<String, Object>) parts.get(0);

            String result = firstPart.get("text").toString();

            log.debug("Gemini API response received for user: {}", userName);

            return result;

        } catch (Exception e) {
            log.error("Gemini API call failed for user: {} — reason: {}", userName, e.getMessage());
            return getFallbackRecommendation();
        }
    }

    /**
     * Returns a static fallback recommendation when the Gemini API is unavailable.
     */
    private String getFallbackRecommendation() {
        return """
                Carbon Footprint Summary

                Your carbon footprint is moderate. Here are some evidence-based
                tips to help you reduce your environmental impact:

                Top Emission Sources:
                • Electricity consumption
                • Transportation usage
                • Food choices

                Personalized Recommendations:
                • Switch to LED lighting and unplug devices on standby.
                • Use public transport, cycling, or walking where possible.
                • Reduce red meat consumption — opt for plant-based meals 3x/week.
                • Install a smart thermostat to optimize home energy use.
                • Track your monthly carbon footprint to spot trends.

                Estimated Carbon Reduction: 15% – 25% reduction is achievable
                with consistent lifestyle changes over 3 months.

                (Offline recommendation — AI service currently unavailable.)
                """;
    }
}
