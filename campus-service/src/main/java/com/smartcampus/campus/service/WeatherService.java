package com.smartcampus.campus.service;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.Map;

/**
 * SERVICE EXTERNE : appel de l'API météo "WeatherAPI.com" publiée sur RapidAPI
 * (https://rapidapi.com/weatherapi/api/weatherapi-com) via un client REST (RestTemplate).
 */
@Service
public class WeatherService {

    private final RestTemplate restTemplate;

    @Value("${rapidapi.key}")
    private String apiKey;

    @Value("${rapidapi.host}")
    private String apiHost;

    @Value("${rapidapi.url}")
    private String apiUrl;

    public WeatherService(RestTemplateBuilder builder) {
        this.restTemplate = builder.build();
    }

    @CircuitBreaker(name = "weatherApi", fallbackMethod = "weatherFallback")
    public Map<String, Object> getWeather(String city) {
        // RapidAPI demande 2 en-têtes : la clé et le host
        HttpHeaders headers = new HttpHeaders();
        headers.set("X-RapidAPI-Key", apiKey);
        headers.set("X-RapidAPI-Host", apiHost);

        Map<?, ?> response = restTemplate.exchange(
                apiUrl + "?q=" + city,
                HttpMethod.GET,
                new HttpEntity<>(headers),
                Map.class).getBody();

        // On ne garde que les informations utiles
        Map<?, ?> location = (Map<?, ?>) response.get("location");
        Map<?, ?> current = (Map<?, ?>) response.get("current");
        Map<?, ?> condition = (Map<?, ?>) current.get("condition");

        Map<String, Object> result = new HashMap<>();
        result.put("city", location.get("name"));
        result.put("country", location.get("country"));
        result.put("temperatureC", current.get("temp_c"));
        result.put("condition", condition.get("text"));
        result.put("source", "RapidAPI - WeatherAPI.com");
        return result;
    }

    // Méthode de secours appelée si l'API externe est en panne (ou si la clé est absente)
    public Map<String, Object> weatherFallback(String city, Throwable error) {
        Map<String, Object> result = new HashMap<>();
        result.put("city", city);
        result.put("message", "Service météo indisponible pour le moment, réessayez plus tard.");
        result.put("error", error.getClass().getSimpleName());
        return result;
    }
}
