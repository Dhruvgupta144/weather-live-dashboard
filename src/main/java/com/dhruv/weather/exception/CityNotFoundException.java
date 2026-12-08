package com.dhruv.weather.exception;

public class CityNotFoundException extends RuntimeException {
    public CityNotFoundException(String city) {
        super("We could not find a city named '" + city + "'. Check the spelling and try again.");
    }
}
