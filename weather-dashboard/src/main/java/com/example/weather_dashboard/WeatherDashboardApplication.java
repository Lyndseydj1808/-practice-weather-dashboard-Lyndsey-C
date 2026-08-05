package com.example.weather_dashboard;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import com.example.weather_dashboard.view.Menu;

import java.awt.*;

@SpringBootApplication
public class WeatherDashboardApplication implements CommandLineRunner {
	//CommandLineRunner runs the application in the console

	//private-only this class can see or use it...final-once the menu variable is assigned an object, it cannot be changed
	private final Menu menu;

	//dependency injection
    public WeatherDashboardApplication(Menu menu) {
        this.menu = menu;
    }

    public static void main(String[] args) {
		SpringApplication.run(WeatherDashboardApplication.class, args);
	}

	@Override
	public void run(String... args) throws Exception {
		menu.displayMenu();

	}
}
