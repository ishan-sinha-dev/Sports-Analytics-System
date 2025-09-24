package com.sports.util;

import java.time.LocalDate;
import java.util.regex.Pattern;
import java.util.regex.Matcher;

/**
 * Utility class for validating user inputs in the Sports Analytics System.
 */
public class ValidationUtil {
    
    // Common validation patterns
    private static final Pattern EMAIL_PATTERN = 
            Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$");
    
    private static final Pattern NAME_PATTERN = 
            Pattern.compile("^[A-Za-z\\s'-]{2,50}$");
    
    private static final Pattern USERNAME_PATTERN = 
            Pattern.compile("^[A-Za-z0-9_]{3,20}$");
    
    private static final Pattern PASSWORD_PATTERN = 
            Pattern.compile("^(?=.*[0-9])(?=.*[a-z])(?=.*[A-Z])(?=.*[@#$%^&+=])(?=\\S+$).{8,}$");
    
    /**
     * Validates if a string is not null or empty
     * @param value String to validate
     * @return true if the string is not null or empty
     */
    public static boolean isNotEmpty(String value) {
        return value != null && !value.trim().isEmpty();
    }
    
    /**
     * Validates if a string is a valid email address
     * @param email Email address to validate
     * @return true if the email is valid
     */
    public static boolean isValidEmail(String email) {
        if (!isNotEmpty(email)) {
            return false;
        }
        Matcher matcher = EMAIL_PATTERN.matcher(email);
        return matcher.matches();
    }
    
    /**
     * Validates if a string is a valid name
     * @param name Name to validate
     * @return true if the name is valid
     */
    public static boolean isValidName(String name) {
        if (!isNotEmpty(name)) {
            return false;
        }
        Matcher matcher = NAME_PATTERN.matcher(name);
        return matcher.matches();
    }
    
    /**
     * Validates if a string is a valid username
     * @param username Username to validate
     * @return true if the username is valid
     */
    public static boolean isValidUsername(String username) {
        if (!isNotEmpty(username)) {
            return false;
        }
        Matcher matcher = USERNAME_PATTERN.matcher(username);
        return matcher.matches();
    }
    
    /**
     * Validates if a string is a valid password
     * @param password Password to validate
     * @return true if the password is valid
     */
    public static boolean isValidPassword(String password) {
        if (!isNotEmpty(password)) {
            return false;
        }
        Matcher matcher = PASSWORD_PATTERN.matcher(password);
        return matcher.matches();
    }
    
    /**
     * Validates if a value is a valid integer
     * @param value String value to validate
     * @return true if the value is a valid integer
     */
    public static boolean isValidInteger(String value) {
        if (!isNotEmpty(value)) {
            return false;
        }
        try {
            Integer.parseInt(value);
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }
    
    /**
     * Validates if a value is a valid double
     * @param value String value to validate
     * @return true if the value is a valid double
     */
    public static boolean isValidDouble(String value) {
        if (!isNotEmpty(value)) {
            return false;
        }
        try {
            Double.parseDouble(value);
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }
    
    /**
     * Validates if a value is within a specified range
     * @param value Value to validate
     * @param min Minimum value (inclusive)
     * @param max Maximum value (inclusive)
     * @return true if the value is within the range
     */
    public static boolean isInRange(int value, int min, int max) {
        return value >= min && value <= max;
    }
    
    /**
     * Validates if a value is within a specified range
     * @param value Value to validate
     * @param min Minimum value (inclusive)
     * @param max Maximum value (inclusive)
     * @return true if the value is within the range
     */
    public static boolean isInRange(double value, double min, double max) {
        return value >= min && value <= max;
    }
    
    /**
     * Validates if a date is in the future
     * @param date Date to validate
     * @return true if the date is in the future
     */
    public static boolean isFutureDate(LocalDate date) {
        return date != null && date.isAfter(LocalDate.now());
    }
    
    /**
     * Validates player data before database insertion
     * @param name Player name
     * @param ageStr Player age as string
     * @param role Player role
     * @param rankingStr Player ranking as string
     * @return null if validation passes, error message otherwise
     */
    public static String validatePlayerData(String name, String ageStr, String role, String rankingStr) {
        if (!isValidName(name)) {
            return "Please enter a valid name (2-50 characters, letters, spaces, hyphens and apostrophes only)";
        }
        
        if (!isValidInteger(ageStr)) {
            return "Please enter a valid age (numeric value)";
        }
        
        int age = Integer.parseInt(ageStr);
        if (!isInRange(age, 15, 45)) {
            return "Player age must be between 15 and 45";
        }
        
        if (!isNotEmpty(role)) {
            return "Player role is required";
        }
        
        if (!isValidInteger(rankingStr)) {
            return "Please enter a valid ranking (numeric value)";
        }
        
        int ranking = Integer.parseInt(rankingStr);
        if (!isInRange(ranking, 1, 10)) {
            return "Player ranking must be between 1 and 10";
        }
        
        return null; // No validation errors
    }
    
    /**
     * Validates performance data before database insertion/update
     * @param matchesStr Number of matches as string
     * @param inningsStr Number of innings as string
     * @param runsStr Total runs as string
     * @param wicketsStr Total wickets as string
     * @return null if validation passes, error message otherwise
     */
    public static String validatePerformanceData(String matchesStr, String inningsStr, String runsStr, String wicketsStr) {
        if (!isValidInteger(matchesStr)) {
            return "Please enter a valid number of matches";
        }
        
        if (!isValidInteger(inningsStr)) {
            return "Please enter a valid number of innings";
        }
        
        if (!isValidInteger(runsStr)) {
            return "Please enter a valid number of runs";
        }
        
        if (!isValidInteger(wicketsStr)) {
            return "Please enter a valid number of wickets";
        }
        
        int matches = Integer.parseInt(matchesStr);
        int innings = Integer.parseInt(inningsStr);
        
        if (innings > matches) {
            return "Number of innings cannot exceed number of matches";
        }
        
        return null; // No validation errors
    }
    
    /**
     * Validates team data before database insertion/update
     * @param name Team name
     * @param squadSizeStr Squad size as string
     * @param owner Team owner name
     * @return null if validation passes, error message otherwise
     */
    public static String validateTeamData(String name, String squadSizeStr, String owner) {
        if (!isNotEmpty(name)) {
            return "Team name is required";
        }
        
        if (!isValidInteger(squadSizeStr)) {
            return "Please enter a valid squad size";
        }
        
        int squadSize = Integer.parseInt(squadSizeStr);
        if (!isInRange(squadSize, 11, 25)) {
            return "Squad size must be between 11 and 25";
        }
        
        if (!isNotEmpty(owner)) {
            return "Team owner name is required";
        }
        
        return null; // No validation errors
    }
    
    /**
     * Validates tournament data before database insertion/update
     * @param name Tournament name
     * @param location Tournament location
     * @param startDate Tournament start date
     * @param endDate Tournament end date
     * @return null if validation passes, error message otherwise
     */
    public static String validateTournamentData(String name, String location, LocalDate startDate, LocalDate endDate) {
        if (!isNotEmpty(name)) {
            return "Tournament name is required";
        }
        
        if (!isNotEmpty(location)) {
            return "Tournament location is required";
        }
        
        if (startDate == null) {
            return "Start date is required";
        }
        
        if (endDate == null) {
            return "End date is required";
        }
        
        if (endDate.isBefore(startDate)) {
            return "End date cannot be before start date";
        }
        
        return null; // No validation errors
    }
}