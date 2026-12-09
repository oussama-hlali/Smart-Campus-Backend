package com.smartcampus.campus.controller;

import com.smartcampus.campus.service.WeatherService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/weather")
public class WeatherController {

    private final WeatherService weatherService;

    public WeatherController(WeatherService weatherService) {
        this.weatherService = weatherService;
    }

    // GET /api/weather?city=Tunis
    @GetMapping
    public Map<String, Object> getWeather(@RequestParam(defaultValue = "Tunis") String city) {
        return weatherService.getWeather(city);
    }
}
