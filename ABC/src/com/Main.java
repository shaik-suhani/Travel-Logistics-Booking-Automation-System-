package com;

import com.service.UserService;
import com.service.Travels;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.Scanner;

public class Main {

    private static UserService userService = new UserService();
    private static Travels travels = new Travels();

    public static void main(String[] args) {
        if (displayCompanyLogo()) {
            showMenuOptions();
        } else {
            System.out.println("Failed to load company logo. Exiting...");
        }
    }

    private static boolean displayCompanyLogo() {
        try (BufferedReader reader = new BufferedReader(
                new FileReader("C:\\Users\\Suhani\\LOGO.txt"))) {

            String line;
            while ((line = reader.readLine()) != null) {
                System.out.println(line);
            }
            return true;
        } catch (IOException e) {
            System.err.println("Error reading company logo file: " + e.getMessage());
            return false;
        }
    }

    private static void showMenuOptions() {
        Scanner scanner = new Scanner(System.in);
        int choice;

        while (true) {
            System.out.println("\n==============================");
            System.out.println("       🌐 Main Menu");
            System.out.println("==============================");
            System.out.println("1. New Admin User Registration");
            System.out.println("2. Login");
            System.out.print("Enter your choice: ");

            try {
                choice = Integer.parseInt(scanner.nextLine());
            } catch (NumberFormatException e) {
                System.out.println("Invalid input. Please enter a number.");
                continue;
            }

            switch (choice) {
                case 1:
                    userService.registerNewAdmin();
                    break;
                case 2:
                    if (userService.login() != null) {
                        travels.showMenuOptions2();
                    } else {
                        System.out.println("Login failed. Please try again.");
                    }
                    break;
                default:
                    System.out.println("Invalid choice. Please enter 1 or 2.");
            }
        }
    }
}
