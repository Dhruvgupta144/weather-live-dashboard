package com.dhruv.weather.service;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class WeatherServiceTest {

    private final WeatherService weatherService = new WeatherService(
            null,
            "https://example.com/geocoding",
            "https://example.com/forecast"
    );

    @Test
    void mapsCommonWeatherCodesToReadableDescriptions() {
        assertEquals("Clear sky", weatherService.describeWeather(0));
        assertEquals("Cloudy", weatherService.describeWeather(3));
        assertEquals("Rain", weatherService.describeWeather(63));
        assertEquals("Thunderstorm", weatherService.describeWeather(95));
    }
}
