package Utilities;

public class HeightConverter {
    private static final double INCHES_TO_METERS = 0.0254;
    private static final int INCHES_PER_FOOT = 12;
    
    /**
     * Converts height from feet and inches to meters
     * @param feet The number of feet
     * @param inches The number of inches
     * @return The height in meters
     * @throws IllegalArgumentException if negative values are provided
     */
    public static double convertToMeters(int feet, int inches) {
        if (feet < 0 || inches < 0) {
            throw new IllegalArgumentException("Height measurements cannot be negative");
        }
        if (inches >= INCHES_PER_FOOT) {
            throw new IllegalArgumentException("Inches should be less than 12");
        }
        
        int totalInches = (feet * INCHES_PER_FOOT) + inches;
        return totalInches * INCHES_TO_METERS;
    }
    
    /**
     * Converts height from meters to feet and inches
     * @param meters The height in meters
     * @return An array where index 0 is feet and index 1 is inches
     * @throws IllegalArgumentException if negative value is provided
     */
    public static int[] convertFromMeters(double meters) {
        if (meters < 0) {
            throw new IllegalArgumentException("Height cannot be negative");
        }
        
        int totalInches = (int) Math.round(meters / INCHES_TO_METERS);
        int feet = totalInches / INCHES_PER_FOOT;
        int inches = totalInches % INCHES_PER_FOOT;
        
        return new int[]{feet, inches};
    }
    
    /**
     * Formats the height in a human-readable string
     * @param feet The number of feet
     * @param inches The number of inches
     * @return A formatted string (e.g., "5 feet 11 inches")
     */
    public static String formatHeight(int feet, int inches) {
        return String.format("%d feet %d inches", feet, inches);
    }
}