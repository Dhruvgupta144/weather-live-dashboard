package com.dhruv.weather.controller;

import com.dhruv.weather.dto.WeatherResponse;
import com.dhruv.weather.service.WeatherService;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/weather")
@Validated
public class WeatherController {

    private final WeatherService weatherService;

    public WeatherController(WeatherService weatherService) {
        this.weatherService = weatherService;
    }

    @GetMapping
    public WeatherResponse getWeather(
            @RequestParam
            @NotBlank(message = "Please enter a city name.")
            @Size(max = 80, message = "City name must not exceed 80 characters.")
            String city) {
        return weatherService.getWeather(city.trim());
    }
}
