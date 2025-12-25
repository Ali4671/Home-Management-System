/*
 * Light Class
 *
 * This class represents a lighting device in the smart home management system.
 * It extends the Device class and adds functionality specific to lights, such as adjustable intensity.
 *
 * Attributes:
 * adjustable: Determines whether the light is adjustable. Default is false.
 * level: Represents the intensity level of the light (0 to 100). Default is 100.
 *
 * Methods:
 *  turnOn(): Turns on the light at 100% intensity.
 *  turnOn(int level): Turns on the light at a specified intensity (if adjustable).
 *  getCurrentConsumption(): Calculates the current power consumption based on the intensity level.
 *  toString(): Returns a string representation of the light.
 */

public class Light extends Device {
    private boolean adjustable; // Determines whether the light is adjustable. Default false
    private int level; // Represents the intensity level of the light (0 to 100). Default100

    /*
     * Purpose: Initializes a Light object with ID, name, and maximum power
     * consumption.
     */
    public Light(int id, String name, double maxPowerConsumption) {
        this(id, name, maxPowerConsumption, false, false);
    }

    /*
     * Purpose: Initializes a Light object with ID, name, maximum power consumption,
     * and adjustable status.
     */
    public Light(int id, String name, double maxPowerConsumption, boolean adjustable) {
        this(id, name, maxPowerConsumption, adjustable, false);
    }

    /*
     * Purpose: Initializes a Light object with ID, name, maximum power consumption,
     * critical status, and adjustable status.
     */
    public Light(int id, String name, double maxPowerConsumption, boolean critical, boolean adjustable) {
        super(id, name, maxPowerConsumption, critical); // Call the superclass constructor
        setAdjustable(adjustable); // Set whether the light is adjustable
        setLevel(100); // Default intensity level is 100
    }

    public void setAdjustable(boolean adjustable) {
        this.adjustable = adjustable;
    }

    /*
     * Purpose: Sets the intensity level of the light.
     * checks wether the level is between 0 and 100.
     * if not it sets the level to 100.
     */
    public void setLevel(int level) {

        if (level >= 0 && level <= 100) {
            this.level = level;

        } else {
            this.level = 100; // Default value for invalid levels
        }
    }

    public boolean isAdjustable() {
        return adjustable;
    }

    public int getLevel() {
        return level;
    }

    /*
     * Purpose: Turns on the light at 100% intensity.
     */
    public void turnOn() {
        setStatus(1); // Set status to "On"
        this.level = 100; // Set intensity level to 100
    }

    /*
     * Purpose: Turns on the light at a specified intensity level.
     * Pre-condition: The light must be adjustable, and the level must be between 1
     * and 100.
     * Post-condition: The light's status is set to "On" and the intensity level is
     * updated.
     * If the light is not adjustable or the level is invalid, it defaults to 100%
     * intensity.
     */
    public void turnOn(int level) {

        if (adjustable && level >= 1 && level <= 100) { // Check if adjustable and level is valid
            setStatus(1); // Set status to "On"
            setLevel(level); // Set the intensity level

        } else { // Non-adjustable lights always turn on at 100% intensity
            turnOn(); // Call the default turnOn method
        }
    }

    /*
     * Purpose: Calculates the current power consumption of the light.
     * Post-condition: Returns the power consumption based on the light's status and
     * intensity level.
     * If the light is "On" and adjustable, the consumption is proportional to the
     * intensity level.
     * If the light is "On" and non-adjustable, the consumption is the maximum power
     * consumption.
     * If the light is "Off" or in "Standby", the consumption is 0.
     */
    public double getCurrentConsumption() {

        if (getStatus() == 1) { // Check if the light is On

            if (adjustable) { // If adjustable, calculate based on intensity level
                return (level / 100.0) * getMaxPowerConsumption();

            } else { // Non-adjustable lights consume maximum power when "On"
                return getMaxPowerConsumption();
            }
        } else { // If "Off" or in "Standby", consumption is 0
            return 0;
        }
    }

    /*
     * Purpose: Returns a string representation of the light.
     * Pre-condition: None.
     * Post-condition: A string containing the light's details (including superclass
     * attributes, adjustable status, and intensity level) is returned.
     */
    @Override
    public String toString() {
        return "Light {" + super.toString() +
                ", adjustable = " + isAdjustable() +
                ", level = " + getLevel() + "}";
    }
}