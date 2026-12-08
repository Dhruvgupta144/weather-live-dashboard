package com.dhruv.weather.service;

import java.util.List;
import java.util.Map;

import com.dhruv.weather.dto.WeatherResponse;
import com.dhruv.weather.exception.CityNotFoundException;
import com.dhruv.weather.exception.WeatherProviderException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.util.UriComponentsBuilder;

@Service
public class WeatherService {

    private final RestClient restClient;
    private final String geocodingUrl;
    private final String forecastUrl;

    public WeatherService(
            RestClient weatherRestClient,
            @Value("${weather.geocoding-url}") String geocodingUrl,
            @Value("${weather.forecast-url}") String forecastUrl) {
        this.restClient = weatherRestClient;
        this.geocodingUrl = geocodingUrl;
        this.forecastUrl = forecastUrl;
    }

    public WeatherResponse getWeather(String city) {
        try {
            Map<?, ?> locationResponse = restClient.get()
                    .uri(UriComponentsBuilder.fromUriString(geocodingUrl)
                            .queryParam("name", city)
                            .queryParam("count", 1)
                            .queryParam("language", "en")
                            .queryParam("format", "json")
                            .build().encode().toUri())
                    .retrieve()
                    .body(Map.class);

            List<?> results = locationResponse == null ? null : (List<?>) locationResponse.get("results");
            if (results == null || results.isEmpty()) {
                throw new CityNotFoundException(city);
            }

            Map<?, ?> location = (Map<?, ?>) results.get(0);
            double latitude = number(location.get("latitude"));
            double longitude = number(location.get("longitude"));
            String resolvedCity = string(location.get("name"), city);
            String country = string(location.get("country"), "Unknown");

            Map<?, ?> forecast = restClient.get()
                    .uri(UriComponentsBuilder.fromUriString(forecastUrl)
                            .queryParam("latitude", latitude)
                            .queryParam("longitude", longitude)
                            .queryParam("current", "temperature_2m,relative_humidity_2m,apparent_temperature,is_day,precipitation,weather_code,wind_speed_10m")
                            .queryParam("daily", "weather_code,temperature_2m_max,temperature_2m_min,precipitation_probability_max")
                            .queryParam("forecast_days", 5)
                            .queryParam("timezone", "auto")
                            .build().encode().toUri())
                    .retrieve()
                    .body(Map.class);

            if (forecast == null || !(forecast.get("current") instanceof Map)) {
                throw new WeatherProviderException("The weather provider returned an incomplete response.");
            }

            Map<?, ?> current = (Map<?, ?>) forecast.get("current");
            Map<?, ?> daily = (Map<?, ?>) forecast.get("daily");

            WeatherResponse.CurrentWeather currentWeather = new WeatherResponse.CurrentWeather(
                    string(current.get("time"), ""),
                    number(current.get("temperature_2m")),
                    number(current.get("apparent_temperature")),
                    (int) number(current.get("relative_humidity_2m")),
                    number(current.get("wind_speed_10m")),
                    (int) number(current.get("weather_code")),
                    describeWeather((int) number(current.get("weather_code"))),
                    number(current.get("is_day")) == 1
            );

            List<?> dates = list(daily, "time");
            List<?> max = list(daily, "temperature_2m_max");
            List<?> min = list(daily, "temperature_2m_min");
            List<?> codes = list(daily, "weather_code");
            List<?> rain = list(daily, "precipitation_probability_max");

            int count = Math.min(5, dates.size());
            java.util.ArrayList<WeatherResponse.DailyForecast> forecasts = new java.util.ArrayList<>();
            for (int i = 0; i < count; i++) {
                int code = (int) number(codes.get(i));
                forecasts.add(new WeatherResponse.DailyForecast(
                        String.valueOf(dates.get(i)),
                        number(max.get(i)),
                        number(min.get(i)),
                        code,
                        describeWeather(code),
                        rain.size() > i ? number(rain.get(i)) : 0
                ));
            }

            return new WeatherResponse(
                    resolvedCity,
                    country,
                    latitude,
                    longitude,
                    string(forecast.get("timezone"), "Local time"),
                    currentWeather,
                    forecasts
            );
        } catch (CityNotFoundException | WeatherProviderException ex) {
            throw ex;
        } catch (RestClientException | ClassCastException | NullPointerException ex) {
            throw new WeatherProviderException("Unable to retrieve or process weather data.", ex);
        }
    }

    private List<?> list(Map<?, ?> map, String key) {
        Object value = map == null ? null : map.get(key);
        return value instanceof List<?> values ? values : List.of();
    }

    private double number(Object value) {
        if (value instanceof Number number) return number.doubleValue();
        throw new WeatherProviderException("The weather provider returned invalid numeric data.");
    }

    private String string(Object value, String fallback) {
        return value == null ? fallback : String.valueOf(value);
    }

    public String describeWeather(int code) {
        return switch (code) {
            case 0 -> "Clear sky";
            case 1, 2 -> "Mainly clear";
            case 3 -> "Cloudy";
            case 45, 48 -> "Fog";
            case 51, 53, 55 -> "Drizzle";
            case 56, 57 -> "Freezing drizzle";
            case 61, 63, 65 -> "Rain";
            case 66, 67 -> "Freezing rain";
            case 71, 73, 75, 77 -> "Snow";
            case 80, 81, 82 -> "Rain showers";
            case 85, 86 -> "Snow showers";
            case 95, 96, 99 -> "Thunderstorm";
            default -> "Weather conditions unavailable";
        };
    }
}
