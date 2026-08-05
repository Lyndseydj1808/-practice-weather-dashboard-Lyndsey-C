package com.example.weather_dashboard.models;

//A Record is a special, shortcut way of writing a class whose only job is holding data, records are immutable
public record WeatherData (double temperature, String description, int humidity) {
}
