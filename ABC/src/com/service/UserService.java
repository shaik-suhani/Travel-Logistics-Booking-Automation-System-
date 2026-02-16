package com.service;

import com.DataBaseUtil;
import com.model.User;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.Scanner;
import java.util.regex.Pattern;

public class UserService {

    Travels travel = new Travels();

    public UserService() { }

    // Email validation method
    private static boolean isValidEmail(String email) {
        String emailRegex = "^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}$";
        return Pattern.compile(emailRegex).matcher(email).matches();
    }

    // Phone number validation method
    private static boolean isValidPhoneNumber(String phoneNumber) {
        String phoneRegex = "^[0-9]{10}$";
        return Pattern.compile(phoneRegex).matcher(phoneNumber).matches();
    }

    // Gender validation method
    private static boolean isValidGender(String gender) {
        return gender.equalsIgnoreCase("male") ||
                gender.equalsIgnoreCase("female") ||
                gender.equalsIgnoreCase("other");
    }

    public void registerNewAdmin() {
        Scanner scanner = new Scanner(System.in);
        System.out.println("\nNew Admin User Registration");

        System.out.print("Enter first name: ");
        String firstName = scanner.nextLine();

        System.out.print("Enter last name: ");
        String lastName = scanner.nextLine();

        System.out.print("Enter mobile number: ");
        String mobileNumber = scanner.nextLine();

        if (!isValidPhoneNumber(mobileNumber)) {
            System.out.println("Invalid phone number. It must contain exactly 10 digits. Please try again.");
            return;
        }

        System.out.print("Enter gender: ");
        String gender = scanner.nextLine();

        if (!isValidGender(gender)) {
            System.out.println("Invalid gender. Please enter 'male', 'female', or 'other'.");
            return;
        }

        System.out.print("Enter email: ");
        String email = scanner.nextLine();

        if (!isValidEmail(email)) {
            System.out.println("Invalid email format. Please try again.");
            return;
        }

        System.out.print("Enter password: ");
        String password = scanner.nextLine();

        int missingUpper = 1, missingLower = 1, missingDigit = 1, missingSpecial = 1;
        String specialCharacters = "!@#$%^&*()-+";

        for (char c : password.toCharArray()) {
            if (Character.isUpperCase(c)) missingUpper = 0;
            else if (Character.isLowerCase(c)) missingLower = 0;
            else if (Character.isDigit(c)) missingDigit = 0;
            else if (specialCharacters.indexOf(c) != -1) missingSpecial = 0;
        }

        int requiredChanges = missingUpper + missingLower + missingDigit + missingSpecial;
        int minLengthRequired = Math.max(requiredChanges, 8 - password.length());

        if (minLengthRequired > 0) {
            System.out.println("Password is weak, try again.");
            return;
        }

        if (isUserExists(email)) {
            System.out.println("User with this email: " + email + " already exists.");
            return;
        }

        String sql = "INSERT INTO users (first_name, last_name, mobile_number, gender, email, password, failed_count, account_status, locked_until) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DataBaseUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, firstName);
            pstmt.setString(2, lastName);
            pstmt.setString(3, mobileNumber);
            pstmt.setString(4, gender);
            pstmt.setString(5, email);
            pstmt.setString(6, password);
            pstmt.setInt(7, 0); // failed_count
            pstmt.setString(8, "Active"); // account_status
            pstmt.setNull(9, Types.TIMESTAMP); // locked_until null at registration
            pstmt.executeUpdate();
            System.out.println("Registration successful. Please log in to continue.");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public User login() {
        Scanner scanner = new Scanner(System.in);
        System.out.println("\nUser Login");

        System.out.print("Enter email: ");
        String email = scanner.nextLine();

        if (!isValidEmail(email)) {
            System.out.println("Invalid email format. Please try again.");
            return null;
        }

        System.out.print("Enter password: ");
        String password = scanner.nextLine();

        String sql = "SELECT * FROM users WHERE email = ?";

        try (Connection conn = DataBaseUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, email);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                // Account lock handling
                String lockedUntilStr = rs.getString("locked_until");
                LocalDateTime lockedUntil = null;
                if (lockedUntilStr != null && !lockedUntilStr.trim().isEmpty()) {
                    lockedUntil = LocalDateTime.parse(lockedUntilStr.replace(' ', 'T'));
                }
                if (lockedUntil != null && lockedUntil.isAfter(LocalDateTime.now())) {
                    System.out.println("\nAccount is locked until " + lockedUntil + ". Please try after 24 hours.");
                    return null;
                }

                if (rs.getString("password").equals(password)) {
                    // Success: reset failed_count and lock
                    String resetSql = "UPDATE users SET failed_count = 0, locked_until = NULL WHERE email = ?";
                    try (PreparedStatement resetStmt = conn.prepareStatement(resetSql)) {
                        resetStmt.setString(1, email);
                        resetStmt.executeUpdate();
                    }
                    System.out.println("\nLogin Successful");
                    // Return user object with all fields from DB, including lockedUntil
                    return new User(
                        rs.getString("first_name"), rs.getString("last_name"),
                        rs.getString("mobile_number"), rs.getString("gender"),
                        email, password, 0, rs.getString("account_status"),
                        null // lockedUntil is cleared on successful login
                    );
                } else {
                    int failedCount = rs.getInt("failed_count") + 1;
                    if (failedCount >= 5) {
                        LocalDateTime unlockTime = LocalDateTime.now().plusHours(24);
                        String lockSql = "UPDATE users SET failed_count=?, locked_until=? WHERE email=?";
                        try (PreparedStatement lockStmt = conn.prepareStatement(lockSql)) {
                            lockStmt.setInt(1, failedCount);
                            lockStmt.setString(2, unlockTime.toString().replace('T', ' '));
                            lockStmt.setString(3, email);
                            lockStmt.executeUpdate();
                        }
                        System.out.println("Too many failed attempts. Account locked for 24 hours.");
                    } else {
                        String updateSql = "UPDATE users SET failed_count=? WHERE email=?";
                        try (PreparedStatement updateStmt = conn.prepareStatement(updateSql)) {
                            updateStmt.setInt(1, failedCount);
                            updateStmt.setString(2, email);
                            updateStmt.executeUpdate();
                        }
                        System.out.println("Invalid Credentials. (Failed attempts: " + failedCount + ")");
                    }
                }
            } else {
                System.out.println("User not found.");
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }

    private boolean isUserExists(String email) {
        String sql = "SELECT COUNT(*) FROM users WHERE email = ?";

        try (Connection conn = DataBaseUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, email);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }
}
