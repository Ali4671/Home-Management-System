

/*
 * Room Class
 
 * This class represents a room in the smart home management system
 * Each room has a unique code, a description, and a list of devices
 * It provides methods to add, remove, and search for devices, as well as
 * to calculate the total power consumption and count specific types of devices
 */

 import java.util.ArrayList;

 public class Room {
 
     private String code; // Unique code for each room (e.g., "K1F")
     private String description; // Description of the room (e.g., "Kitchen - 1st Floor")
     private ArrayList<Device> deviceList; // An ArrayList to store all the devices in the room
 
     /*
      * Purpose: Initializes a Room object with a unique code and description
      * Pre-condition: Code and description must not be null or empty
      * Post-condition: A Room object is created with an empty device list
      */
     public Room(String code, String description) {
         setCode(code);
         setDescription(description);
         deviceList = new ArrayList<>(); // Initializing the device list
     }
 
     /*
      * Purpose: Sets the unique code for the room
      * Pre-condition: Code must not be null or empty
      * Post-condition: The code attribute is updated
      */
     public void setCode(String code) {
         this.code = code;
     }
 
     /*
      * Purpose: Sets the description of the room
      * Pre-condition: Description must not be null or empty
      * Post-condition: The description attribute is updated
      */
     public void setDescription(String description) {
         this.description = description;
     }
 
     /*
      * Purpose: Returns the unique code of the room
      * Pre-condition: None
      * Post-condition: The code attribute is returne
      */
     public String getCode() {
         return code;
     }
 
     /*
      * Purpose: Returns the description of the room
      * Pre-condition: None
      * Post-condition: The description attribute is returned
      */
     public String getDescription() {
         return description;
     }
 
     /*
      * Purpose: Returns the list of devices in the room
      * Pre-condition: None
      * Post-condition: The device list is returned
      */
     public ArrayList<Device> getDeviceList() {
         return deviceList;
     }
 
     /*
      * Purpose: Counts the number of lights in the room
      * Pre-condition: None
      * Post-condition: The total number of Light objects in the device list is returned
      */
     public int getNbLights() {
         int count = 0; // Counter for the number of lights
 
         for (Device device : deviceList) { // Iterate through each device

             if (device instanceof Light) {
                 count++; // Increment the counter if the device is a Light
             }
         }
         return count;
     }
 
     /*
      * Purpose: Counts the number of appliances in the room
      * Pre-condition: None
      * Post-condition: The total number of Appliance objects in the device list is returned
      */
     public int getNbAppliances() {
         int count = 0; // Counter for the number of appliances
 
         for (Device device : deviceList) { // Iterate through each device
             if (device instanceof Appliance) {
                 count++; // Increment the counter if the device is an Appliance
             }
         }
         return count;
     }
 
     /*
      * Purpose: Calculates the total current power consumption of all devices in the room
      * Pre-condition: None
      * Post-condition: The total power consumption is returned
      */
     public double getCurrentConsumption() {
         double power = 0; // Total current power consumption

         for (Device device : deviceList) { // iterate through each device
             power += device.getCurrentConsumption(); // add the device's power consumption
         }
         return power;
     }
 
     /*
      * Purpose: Adda device to the room.
      * Pre-condition: The device must not already exist in the room (based on ID)
      * Post-condition: The device is added to the device list if it does not already exist
      *                Returns true if the device is added successfully, false otherwise
      */
     public boolean addDevice(Device d) {
         for (Device device : deviceList) { // Check if the device already exists in the room
             if (device.getId() == d.getId()) {
                 System.out.println("Device is already present in the room.");
                 return false; // Return false if the device already exists
             }
         }
         deviceList.add(d); // Add the device to the list
         return true;
     }
 
     /*
      * Purpose: Remove    a device from the room
      * Pre-condition: The device must exist in the room
      * Post-condition: The device is removed from the device list
      * Returns true if the device is removed successfully, false if not
      */
     public boolean removeDevice(Device d) {
         return deviceList.remove(d);
     }
 
     /*
      * Purpose: Searches for a device in the room by its ID
      * Pre-condition: None
      * Post-condition: Returns the device if found, or null if no device with the given ID exists
      */
     public Device searchDeviceById(int id) {
         for (Device device : deviceList) { // Iterate through each device
             if (device.getId() == id) { // Check if the ID matches
                 return device; // Return the device if found
             }
         }
         return null; // Return null if no device with the given ID exists
     }
 
     /*
      * Purpose: Returns a detailed string representation of all devices in the room
      * Pre-condition: No
      * Post-condition: A formatted string listing all devices in the room is returned
      *  If the room has no devices, a message indicating this is returned
      */
     @Override
     public String toString() {
         StringBuilder sb = new StringBuilder();
 
         if (deviceList.isEmpty()) { // Check if the device list is empty
             return "No devices in this room.";
         }
 
         sb.append("Devices in Room " + code + ":\n");
         for (Device device : deviceList) { // List all devices in the room
             sb.append("- ");
             sb.append(device.toString() + "\n");
         }
         return sb.toString();
     }
 
     /*
      * Note: in the project "Breif" is spelled wrong, we kept it as is
      * and didnt correct to maintain consistency between our different parts.
      *
      * Purpose: Returns a brief summary of the rooms devices
      * Pre-condition: None
      * Post-condition: A formatted string summarizing the total number of devices, lights, and appliances is returned
      */
     public String toBreifString() {
         return "Total Number Of Devices in Room " + code + ": " + deviceList.size()
                 + "\nTotal number of Lights: " + getNbLights()
                 + "\nTotal Number of Appliances: " + getNbAppliances();
     }
 }