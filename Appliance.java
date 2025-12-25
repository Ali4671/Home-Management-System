/*
 * Appliance Class
 * 
 * This class represents heavy appliances in the smart home management system.
 * It extends the Device class and adds functionality specific to appliances, such as power levels and noisiness.
 *
 * Attributes:
 * powerLevels: An array representing power consumption percentages. Default is 100% if not provided.
 * currentLevel: Represents the current power level selected. Default is 0.
 * noisy: Indicates whether the appliance is noisy. Default is false.
 *
 * Methods:
 * - turnOn(): Turns on the appliance at power level 0.
 * - turnOn(int level): Turns on the appliance at a specified power level.
 * - getCurrentConsumption(): Calculates the current power consumption based on the power level.
 * - toString(): Returns a string representation of the appliance.
 */

import java.util.Arrays;

public class Appliance extends Device {
    private int[] powerLevels; // Array of power consumption percentages. Default is 100%.
    private int currentLevel; // Current power level selected. Default is 0.
    private boolean noisy; // Indicates whether the appliance is noisy. Default is false.

    /*
     * Purpose: Initializes an Appliance object with ID, name, maximum power
     * consumption, power levels, and noisiness.
     */
    public Appliance(int id, String name, double maxPowerConsumption, int[] powerLevels, boolean noisy) {
        this(id, name, maxPowerConsumption, false, powerLevels, noisy);
    }

    /*
     * Purpose: Initializes an Appliance object with ID, name, maximum power
     */
    public Appliance(int id, String name, double maxPowerConsumption, boolean critical, int[] powerLevels,
            boolean noisy) {
        super(id, name, maxPowerConsumption, critical); // Call the superclass constructor
        setNoisy(noisy);
        setPowerLevels(powerLevels);
    }

    public int[] getPowerLevels() {
        return powerLevels;
    }

    public int getCurrentLevel() {
        return currentLevel;
    }

    public boolean isNoisy() {
        return noisy;
    }

    /*
     * Purpose: Sets the array of power levels.
     * Pre-condition: The array must not be null or empty. If invalid, it defaults
     * to an array with a single value of 100%.
     * Post-condition: The powerLevels attribute is updated and sorted in increasing
     * order.
     */
    public void setPowerLevels(int[] powerLevels) {

        if (powerLevels != null && powerLevels.length > 0) {
            Arrays.sort(powerLevels); // Sort the power levels in increasing order
            this.powerLevels = powerLevels;
        } else {
            this.powerLevels = new int[] { 100 }; // Default to 100% if invalid
        }
    }

    /*
     * Purpose: Sets the current power level (index) for the appliance.
     * Pre-condition: The currentLevel must be a valid index (>= 0 and <
     * powerLevels.length).
     * Post-condition: The currentLevel attribute is updated. If invalid, it
     * defaults to 0.
     */
    public void setCurrentLevel(int currentLevel) {

        if (currentLevel >= 0 && this.powerLevels != null && currentLevel < this.powerLevels.length) {
            this.currentLevel = currentLevel;
        } else {
            this.currentLevel = 0; // Default to index 0 if invalid, which equals to 100% of the power
        }
    }

    public void setNoisy(boolean noisy) {
        this.noisy = noisy;
    }

    /*
     * Purpose: Turns on the appliance at power level 0.
     * Pre-condition: None.
     * Post-condition: The appliance's status is set to "On" and the current power
     * level is set to 0.
     */
    public void turnOn() {
        super.turnOn();
        this.currentLevel = 0;
    }

    /*
     * Purpose: Turns on the appliance at a specified power level.
     * Pre-condition: The level must be a valid index (>= 0 and <
     * powerLevels.length).
     * Post-condition: The appliance's status is set to "On" and the current power
     * level is updated.
     */
    public void turnOn(int level) {
        if (level >= 0 && level < powerLevels.length) { // Check if the level is valid
            super.turnOn();
            this.currentLevel = level;
        }
    }

    /*
     * Purpose: Calculates the current power consumption of the appliance.
     * Pre-condition: None.
     * Post-condition: Returns the power consumption based on the current power
     * level and maximum power consumption.
     * If the appliance is "On", the consumption is proportional to the power level
     * percentage.
     * If the appliance is "Off" or in "Standby", the consumption is 0.
     */
    public double getCurrentConsumption() {
        if (getStatus() == 1) { // Check if the appliance is "On"
            return (powerLevels[currentLevel] / 100.0) * getMaxPowerConsumption();
            // gets the current power consumption
            // based on the power level percentage
        }
        return 0; // Return 0 if "Off" or in "Standby"
    }

    /*
     * Purpose: Returns a string representation of the appliance.
     * Pre-condition: None.
     * Post-condition: A formatted string representing the appliance's state is
     * returned.
     * Format: Appliance{ id=[id] , name=[name], [status: On/ Off/Standby], maximum
     * power consumption = [maxPowerConsumption], [critical/not critical], power
     * Levels = {[p0, p1, ...]} , level = [currentLevel], [noisy/not noisy] }
     */
    @Override
    public String toString() {
        // Determine the status string based on the current status of the appliance
        String statusString;

        if (getStatus() == 1) {
            statusString = "status: On";

        } else if (getStatus() == 2) {
            statusString = "status: Standby";

        } else {
            statusString = "status: Off";
        }

        // Determine if the appliance is critical or not
        String criticalString = isCritical() ? "critical" : "not critical";

        // Build the string representation of the power levels array
        StringBuilder powerLevelsStringBuilder = new StringBuilder("{");

        for (int i = 0; i < powerLevels.length; i++) {
            powerLevelsStringBuilder.append(powerLevels[i]); // Append the current power level

            // Add a comma between elements, but not after the last element
            if (i < powerLevels.length - 1) {
                powerLevelsStringBuilder.append(",");
            }
        }
        powerLevelsStringBuilder.append("}"); // Close the power levels string
        String powerLevelsString = powerLevelsStringBuilder.toString();

        // Determine if the appliance is noisy or not
        String noisyString = noisy ? "noisy" : "not noisy";

        // Construct and return the formatted string representation of the appliance
        return "Appliance{ id = " + getId() + " , name = " + getName() + ", " + statusString +
                ", maximum power consumption = " + getMaxPowerConsumption() + ", " + criticalString +
                ", power Levels = " + powerLevelsString + " , level = " + currentLevel + ", " + noisyString + " }";
    }
}