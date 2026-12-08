package com.dhruv.weather.dto;

import java.util.List;

public record WeatherResponse(
        String city,
        String country,
        double latitude,
        double longitude,
        String timezone,
        CurrentWeather current,
        List<DailyForecast> forecast
) {
    public record CurrentWeather(
            String time,
            double temperature,
            double apparentTemperature,
            int relativeHumidity,
            double windSpeed,
            int weatherCode,
            String condition,
            boolean isDay
    ) {}

    public record DailyForecast(
            String date,
            double maxTemperature,
            double minTemperature,
            int weatherCode,
            String condition,
            double precipitationProbability
    ) {}
}
