package com.service;

import java.util.Scanner;

public class Travels {

    private static JourneyService journeyService = new JourneyService();

    public static void showMenuOptions2() {
        Scanner scanner = new Scanner(System.in);
        int choice;

        while (true) {
            System.out.println("\n==============================");
            System.out.println("       🧭 Travel Menu");
            System.out.println("==============================");
            System.out.println("1. Plan Journey");
            System.out.println("2. Reschedule Booking Date");
            System.out.print("Enter your choice: ");

            try {
                choice = Integer.parseInt(scanner.nextLine());
            } catch (NumberFormatException e) {
                System.out.println("Invalid input. Please enter a number.");
                continue;
            }

            switch (choice) {
                case 1:
                    journeyService.planJourney();
                    break;
                case 2:
                    journeyService.reScheduleJourney();
                    break;
                default:
                    System.out.println("Invalid choice. Please enter 1 or 2.");
            }
        }
    }
}
