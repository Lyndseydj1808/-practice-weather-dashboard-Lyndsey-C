package com.example.weather_dashboard.view;

import java.util.Scanner;

public class Menu {

    public void displayMenu() {

        System.out.println("Welcome to the Weather Dashboard!");
        System.out.println("Please select a city by entering the corresponding number:");
        System.out.println("1. St. Louis, Missouri");
        System.out.println("2. New York City, New York");
        System.out.println("3. Los Angeles, California");
        Scanner scanner = new Scanner(System.in);
        int choice = scanner.nextInt();

        if (choice == 1) {
        }else if(choice == 2) {
        } else if (choice == 3) {
        } else {
            System.out.println("Invalid choice. Please select a valid city number.");
        }
        }
    }

