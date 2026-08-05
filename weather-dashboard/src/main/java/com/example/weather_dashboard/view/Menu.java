package com.example.weather_dashboard.view;

import com.example.weather_dashboard.models.WeatherData;
import com.example.weather_dashboard.service.WeatherService;
import org.springframework.stereotype.Component;

import java.util.Scanner;

@Component //Have to have this for the dependency injection to work
public class Menu {
    private final WeatherService weatherService;

    public Menu(WeatherService weatherService) {
        this.weatherService = weatherService;
    }

    public void displayMenu() {
        System.out.println("Welcome to the Weather Dashboard!");

        Scanner scanner = new Scanner(System.in);
        boolean running = true;

        while (running) {//loops back to this so user can enter another city.
            System.out.println("Please enter a city to see current weather conditions (or type 'exit' to quit):");
            String city = scanner.nextLine();

            if (city.equalsIgnoreCase("exit")) {
                running = false;
                continue;
            }

            WeatherData weatherData = weatherService.getWeatherForCity(city);

            if (weatherData != null) {
                System.out.println("Temperature: " + weatherData.temperature() + "°F\n" +
                        "Conditions: " + weatherData.description() + "\n" +
                        "Humidity: " + weatherData.humidity() + "%");
            } else {
                System.out.println("Invalid city. No weather data available.");
            }
        }

        System.out.println("Thanks for using the Weather Dashboard. Goodbye!");
    }
}


