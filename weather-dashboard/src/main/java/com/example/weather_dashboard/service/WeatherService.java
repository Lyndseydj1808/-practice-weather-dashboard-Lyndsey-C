package com.example.weather_dashboard.service;

import com.example.weather_dashboard.models.WeatherData;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

@Service // Tells Spring to manage this class and allows Dependency Injection
public class WeatherService {

    // Spring reads this directly from the local application.properties file so the api key isn't on GitHub
    @Value("${openWeather.api.key}")
    private String apiKey;

    // The tool that actually sends our requests out over the internet
    // and waits for a response, similar job to HttpClient, just Spring's version.
    private final RestClient restClient = RestClient.create();

    // A tiny internal container, just like WeatherData, but this one only
    // exists to carry latitude and longitude between the two steps.
    // It's private because nothing outside this class ever needs to see it.
    private record Coordinates(double latitude, double longitude) {}

    // This is the ONLY method Menu will call.
    public WeatherData getWeatherForCity(String city) {
        Coordinates coordinates = getCoordinates(city);

        // If no coordinates found, the city was invalid.
        // Stop here and hand back null so Menu knows to show an error.
        if (coordinates == null) {
            return null;
        }

        return getWeatherData(coordinates);
    }

    // Step 1: turn a city name into latitude/longitude using
    // OpenWeatherMap's Geocoding API.
    private Coordinates getCoordinates(String city) {
        try {
            // Build the web address piece by piece. queryParam() automatically
            // handles encoding, so spaces/special characters in city names are safe.
            JsonNode response = restClient.get()             //restClient is the newer version of restTemplate
                    .uri(uriBuilder -> uriBuilder
                            .scheme("https")
                            .host("api.openweathermap.org")
                            .path("/geo/1.0/direct")
                            .queryParam("q", city)          // the city the user typed
                            .queryParam("limit", 1)         // only want the top match
                            .queryParam("appid", apiKey)
                            .build())
                    .retrieve()                             // actually send the request
                    .body(JsonNode.class);                  // read the reply as raw JSON

            // This API returns a JSON array. If it's empty, the city wasn't found.
            if (response == null || !response.isArray() || response.isEmpty()) {
                return null;
            }

            // Grab the first (best) match and pull out its coordinates.
            JsonNode first = response.get(0);
            double latitude = first.path("lat").asDouble();
            double longitude = first.path("lon").asDouble();

            return new Coordinates(latitude, longitude);

        } catch (RestClientException e) {
            // Covers network errors, bad responses, anything unexpected.
            // Treat all of it as "couldn't get coordinates."
            return null;
        }
    }

    // Step 2: use coordinates to get the actual current weather.
    private WeatherData getWeatherData(Coordinates coordinates) {
        try {
            JsonNode response = restClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .scheme("https")
                            .host("api.openweathermap.org")
                            .path("/data/2.5/weather")
                            .queryParam("lat", coordinates.latitude())
                            .queryParam("lon", coordinates.longitude())
                            .queryParam("appid", apiKey)
                            .queryParam("units", "imperial") // Fahrenheit, not Kelvin
                            .build())
                    .retrieve()
                    .body(JsonNode.class);

            if (response == null) {
                return null;
            }

            // Dig into the nested JSON to pull out just the three values we need.
            double temperature = response.path("main").path("temp").asDouble();
            int humidity = response.path("main").path("humidity").asInt();
            String description = response.path("weather").get(0).path("description").asText();

            // Package those three values into the model and return it.
            return new WeatherData(temperature, description, humidity);

        } catch (RestClientException e) {
            return null;
        }
    }
}
