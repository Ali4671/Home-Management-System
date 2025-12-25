/*
 * Device Class
 *  
 * This class represents an electrical device in the smart home management system.
 * It includes attributes such as ID, name, maximum power consumption, status, and criticality.
 * The class provides methods to control the device (turn on/off), calculate current consumption,
 * and return a string representation of the device.
 *
 * Attributes:
 * - id: Unique identifier for the device (100-999, default 0 if invalid).
 * - name: Name of the device.
 * - maxPowerConsumption: Maximum power consumption in watts (default 50 if invalid).
 * - status: Current status of the device (0 = Off, 1 = On, 2 = Standby, default 0).
 * - critical: Indicates if the device is critical (default false).
 */
public class Device {
    private int id; // Unique identifier for the device (100-999, default 0 if invalid)
    private String name; // Name of the device
    private double maxPowerConsumption; // Maximum power consumption in watts (default 50 if invalid)
    private int status; // Current status of the device (0 = Off, 1 = On, 2 = Standby, default 0)
    private boolean critical; // Indicates if the device is critical (default false)

    /*
     * Constructor to initialize a Device with ID, name, and maximum power
     * consumption.
     */
    public Device(int id, String name, double maxPowerConsumption) {
        setId(id);
        setName(name);
        setMaxPowerConsumption(maxPowerConsumption);
    }

    /*
     * Constructor to initialize a Device with ID, name, maximum power consumption,
     * and criticality.
     */
    public Device(int id, String name, double maxPowerConsumption, boolean critical) {
        setId(id); // Set the ID of the device
        setName(name); // Set the name of the device
        setMaxPowerConsumption(maxPowerConsumption); // Set the maximum power consumption
        setCritical(critical); // Set whether the device is critical
    }

    /*
     * Sets the ID of the device.
     * 
     * Pre-condition: ID must be between 100 and 999.
     * Post-condition: The ID is set to the provided value if valid; otherwise, it
     * defaults to 0.
     */
    public void setId(int id) {

        if (id >= 100 && id <= 999) {
            this.id = id;

        } else {
            this.id = 0; // Default value for invalid ID
        }
    }

    // Sets the name of the device.

    public void setName(String name) {
        this.name = name;
    }

    /*
     * Sets the maximum power consumption of the device.
     * 
     * Pre-condition: maxPowerConsumption must be positive.
     * Post-condition: The maximum power consumption is set to the provided value if
     * valid
     * otherwise, it defaults to 50.
     */
    public void setMaxPowerConsumption(double maxPowerConsumption) {

        if (maxPowerConsumption > 0) {
            this.maxPowerConsumption = maxPowerConsumption;
        } else {
            this.maxPowerConsumption = 50; // Default value for invalid power consumption
        }
    }

    /*
     * Sets the status of the device.
     * 
     * Pre-condition: Status must be 0 (Off), 1 (On), or 2 (Standby)
     * Post-condition: The status is set to the provided value if valid; otherwise,
     * it defaults to 0
     */
    public void setStatus(int status) {
        if (status >= 0 && status <= 2) {
            this.status = status;
        } else {
            this.status = 0; // Default value for invalid status
        }
    }

    // Sets whether the device is critical

    public void setCritical(boolean critical) {
        this.critical = critical;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public double getMaxPowerConsumption() {
        return maxPowerConsumption;
    }

    public int getStatus() {
        return status;
    }

    public boolean isCritical() {
        return critical;
    }

    public void turnOn() {
        setStatus(1); // Set status to On
    }

    public void turnOff() {
        setStatus(0); // Set status to Off
    }

    public double getCurrentConsumption() {
        return (status == 1) ? maxPowerConsumption : 0;
    }

    // Returns a string representation of the device.

    @Override
    public String toString() {
        String statusString;

        if (status == 0) {
            statusString = "Off";
        } else if (status == 1) {
            statusString = "On";
        } else {
            statusString = "Standby";
        }

        String criticalString = critical ? "Critical" : "Not Critical";

        return "Device{id = " + id + ", name = '" + name + "', status = " + statusString +
                ", maxPowerConsumption = " + maxPowerConsumption + ", " + criticalString + "}";
    }
}