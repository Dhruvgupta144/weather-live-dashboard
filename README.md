# Weather Live Dashboard

A full-stack weather dashboard built with **Java 21, Spring Boot, REST APIs, HTML, CSS and JavaScript**.

The application uses the public [Open-Meteo](https://open-meteo.com/) Geocoding API to find a city and its Forecast API to retrieve current conditions and a five-day forecast. No API key is required for normal non-commercial use. Review the provider's terms before using this project commercially.

## Features

- Search weather by city name.
- Current temperature, feels-like temperature, humidity, wind speed and coordinates.
- Five-day forecast with daily high/low temperatures and precipitation probability.
- Weather-code mapping into readable descriptions and icons.
- Responsive interface for desktop and mobile.
- Backend validation for blank and overly long city names.
- Centralized exception handling for invalid cities and upstream service failures.
- Configurable HTTP connection and read timeouts.
- No database required.

## Architecture

```text
Browser (HTML / CSS / JavaScript)
              |
              | GET /api/weather?city=Bhopal
              v
       WeatherController
              |
              v
        WeatherService
          /       \
         v         v
 Open-Meteo     Open-Meteo
 Geocoding      Forecast API
          \       /
              v
       WeatherResponse DTO
              |
              v
     JSON returned to browser
              |
              v
       Dashboard updated
```

## Requirements

- Java 21 or later
- Maven 3.9+
- Internet connection

## Run the application

1. Extract the ZIP file.
2. Open the extracted `weather-live-dashboard` folder in IntelliJ IDEA or another Java IDE.
3. Ensure the project SDK is set to Java 21.
4. Open the Maven panel and reload the project, or run this command in the project root:

   ```bash
   mvn clean spring-boot:run
   ```

5. Open `http://localhost:8080` in your browser.
6. Search for a city such as `Bhopal`, `Mumbai`, `Delhi` or `London`.

## REST endpoint

### Get current weather and five-day forecast

```http
GET http://localhost:8080/api/weather?city=Bhopal
```

Successful response contains:
- `city`, `country`, `latitude`, `longitude`, `timezone`
- `current`: time, temperature, feels-like temperature, humidity, wind speed, weather code, readable condition and day/night indicator
- `forecast`: up to five daily forecast entries

Example error response:

```json
{
  "timestamp": "2026-12-02T08:00:00Z",
  "status": 404,
  "error": "Not Found",
  "message": "We could not find a city named 'NotARealCity'. Check the spelling and try again."
}
```

The timestamp above is illustrative; actual responses use the server's current time.

## Project structure

```text
weather-live-dashboard/
├── pom.xml
├── README.md
└── src/
    ├── main/
    │   ├── java/com/dhruv/weather/
    │   │   ├── WeatherLiveDashboardApplication.java
    │   │   ├── config/WeatherApiConfig.java
    │   │   ├── controller/WeatherController.java
    │   │   ├── dto/WeatherResponse.java
    │   │   ├── exception/
    │   │   │   ├── CityNotFoundException.java
    │   │   │   ├── GlobalExceptionHandler.java
    │   │   │   └── WeatherProviderException.java
    │   │   └── service/WeatherService.java
    │   └── resources/
    │       ├── application.properties
    │       └── static/
    │           ├── index.html
    │           ├── css/styles.css
    │           └── js/app.js
    └── test/java/com/dhruv/weather/service/WeatherServiceTest.java
```

## Important implementation notes

- The browser calls only your own Spring Boot endpoint. The external provider URLs are called from the backend.
- `RestClient` performs the upstream HTTP requests.
- The backend converts provider data into a stable application DTO instead of exposing the raw provider response.
- `@RestControllerAdvice` provides consistent JSON error responses.
- The application does not persist weather data. It fetches fresh data when a search is submitted.
- The displayed data is current as returned by the provider; this is not a continuously streaming feed. A user search triggers a fresh request.

## Suggested manual test cases

1. Search `Bhopal` — should show current conditions and forecast.
2. Search `London` — should show the selected city's weather.
3. Search a nonsense city name — should show a clear not-found message.
4. Submit an empty field — browser and backend validation should reject it.
5. Disconnect the internet and search — the UI should show a friendly error.
6. Resize the browser to mobile width — cards should adapt to the screen.

## Before using this in a job application

Run it yourself, inspect the code, test the scenarios, and make sure you can explain every class and method. Do not claim features or testing you have not personally verified.
