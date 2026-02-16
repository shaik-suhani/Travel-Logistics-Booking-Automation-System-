package com.service;

import com.model.Route;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;

public class JourneyService {

    private Scanner scanner = new Scanner(System.in);
    private List<Route> routes = new ArrayList<>();
    private Route lastBookedRoute;
    private LocalDate lastJourneyDate;
    private int lastBookedPassengers;

    public JourneyService() {
        loadRoutesFromFile("C:\\Users\\Suhani\\routes.txt");
    }

    private void loadRoutesFromFile(String path) {
        try (BufferedReader br = new BufferedReader(new FileReader(path))) {
            String line;
            int id = 1;
            while ((line = br.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length >= 4) {
                    String source = parts[0].trim();
                    String destination = parts[1].trim();
                    double distance = Double.parseDouble(parts[2].trim());
                    double price = Double.parseDouble(parts[3].trim());
                    Route route = new Route(id++, source, destination, null, price, 100); // 100 seats by default
                    routes.add(route);
                }
            }
        } catch (IOException e) {
            System.err.println("Error loading routes: " + path + " (" + e.getMessage() + ")");
        }
    }

    public void planJourney() {
        System.out.println("\n🚌 Plan Journey");

        System.out.print("Enter Source City: ");
        String source = scanner.nextLine().trim();

        System.out.print("Enter Destination City: ");
        String destination = scanner.nextLine().trim();

        Optional<Route> selectedRoute = routes.stream()
                .filter(r -> r.getSource().equalsIgnoreCase(source) && r.getDestination().equalsIgnoreCase(destination))
                .findFirst();

        if (!selectedRoute.isPresent()) {
            System.out.println("Route not found! Please enter valid cities from loaded routes.");
            return;
        }

        Route route = selectedRoute.get();

        System.out.print("Enter Journey Date (yyyy-MM-dd): ");
        String dateInput = scanner.nextLine().trim();
        LocalDate journeyDate;
        try {
            journeyDate = LocalDate.parse(dateInput, DateTimeFormatter.ofPattern("yyyy-MM-dd"));
        } catch (Exception e) {
            System.out.println("Invalid date format. Please use yyyy-MM-dd.");
            return;
        }

        System.out.print("Enter number of passengers: ");
        int numPassengers;
        try {
            numPassengers = Integer.parseInt(scanner.nextLine().trim());
            if (numPassengers <= 0 || numPassengers > route.getNoOfSeatsAvailable()) {
                System.out.println("Invalid passenger count. Max available seats: " + route.getNoOfSeatsAvailable());
                return;
            }
        } catch (NumberFormatException e) {
            System.out.println("Invalid number. Please try again.");
            return;
        }

        double totalCost = numPassengers * route.getTicketPricePerPassenger();

        // Save booking
        lastBookedRoute = route;
        lastJourneyDate = journeyDate;
        lastBookedPassengers = numPassengers;

        System.out.println("\n✅ Journey Details:");
        System.out.println("Route: " + route.getSource() + " → " + route.getDestination());
        System.out.println("Journey Date: " + journeyDate);
        System.out.println("Passengers: " + numPassengers);
        System.out.println("Ticket Price per Passenger: ₹" + route.getTicketPricePerPassenger());
        System.out.println("Total Cost: ₹" + totalCost);

        // Ask for reschedule or exit
        int choice = 0;
        while (choice != 1 && choice != 2) {
            System.out.println("\nDo you want to:");
            System.out.println("1. Reschedule");
            System.out.println("2. Exit");
            System.out.print("Enter your choice: ");
            try {
                choice = Integer.parseInt(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Invalid input. Enter 1 or 2.");
                continue;
            }

            switch (choice) {
                case 1:
                    reScheduleJourney();
                    choice = 2;
                    break;
                case 2:
                    System.out.println("Exiting the system. Thank you!");
                    System.exit(0);
                    break;
                default:
                    System.out.println("Invalid choice. Enter 1 or 2.");
            }
        }
    }

    public void reScheduleJourney() {
        if (lastBookedRoute == null) {
            System.out.println("No previous journey to reschedule.");
            return;
        }

        System.out.println("\n🔁 Reschedule Journey for " + lastBookedRoute.getSource() + " → " + lastBookedRoute.getDestination());
        LocalDate newDate = null;
        while (newDate == null) {
            System.out.print("Enter new journey date (yyyy-MM-dd): ");
            String newDateInput = scanner.nextLine().trim();
            try {
                newDate = LocalDate.parse(newDateInput, DateTimeFormatter.ofPattern("yyyy-MM-dd"));
            } catch (Exception e) {
                System.out.println("Invalid date format. Please try again.");
            }
        }

        lastJourneyDate = newDate;
        double totalCost = lastBookedPassengers * lastBookedRoute.getTicketPricePerPassenger();

        System.out.println("\n✅ Updated Journey Details:");
        System.out.println("Route: " + lastBookedRoute.getSource() + " → " + lastBookedRoute.getDestination());
        System.out.println("New Journey Date: " + lastJourneyDate);
        System.out.println("Passengers: " + lastBookedPassengers);
        System.out.println("Total Cost: ₹" + totalCost);

        System.out.println("\nExiting the system. Thank you!");
        System.exit(0);
    }
}
