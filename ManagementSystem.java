import java.util.ArrayList;

/*
 * ManagementSystem Class
 *
 * Purpose:
 * This class is the core logic engine for the smart home simulation.
 * It manages rooms and devices, enforces system rules like power limits and
 * day/night modes, and maintains waiting lists for deferred device activations.
 * It only stores the admin and user passwords, but the Password validation 
 * and authorization for changes are handled (by Main).
 */

public class ManagementSystem {

    // --- Constants for Power Modes ---

    // Defines the maximum power allowed in LOW mode (in Watts).
    public static final double POWER_MODE_LOW = 1000.0;
    // Defines the maximum power allowed in NORMAL mode (in Watts). This is the
    // default
    public static final double POWER_MODE_NORMAL = 4000.0;
    // Defines the maximum power allowed in HIGH mode (in Watts).
    public static final double POWER_MODE_HIGH = 10000.0;

    // --- Attributes ---

    // Stores the administrator's password.
    private String adminPassword;
    // Stores the normal user's password.
    private String userPassword;

    // Contains all the Room objects currently managed by the system.
    private ArrayList<Room> rooms;

    // Stores the current maximum power (in Watts) allowed for all running devices.
    private double maxAllowedPower;

    // Tracks the current time mode. 'true' means Day time, 'false' means Night
    // time.
    private boolean day;

    // List of devices in Standby (status 2) waiting for Day time.
    private ArrayList<Device> waitingListDay;
    // List of devices in Standby (status 2) waiting for enough power.
    private ArrayList<Device> waitingListPower;

    // --- Constructor ---

    /*
     * Initializes a new ManagementSystem object
     * Sets default states (NORMAL power, Day time, empty lists).
     * Stores the initial admin and user passwords provided by Main
     * admin pass and user pass are the initial passwords asked whene the
     * application is first run
     */
    public ManagementSystem(String adminPassword, String userPassword) {
        setAdminPassword(adminPassword);
        setUserPassword(userPassword);

        this.maxAllowedPower = POWER_MODE_NORMAL;
        this.day = true;
        this.rooms = new ArrayList<Room>();

        this.waitingListDay = new ArrayList<Device>();
        this.waitingListPower = new ArrayList<Device>();
    }

    // --- Password Handling ---

    /*
     * (Public Static) Checks if a password meets complexity rules:
     * >= 8 chars, 1+ uppercase, 1+ lowercase, 1+ digit.
     * Used by Main during initial setup and password changes for validation.
     * Returns 'true' if valid, 'false' otherwise.
     */
    public static boolean isValidPassword(String password) {
        if (password == null || password.length() < 8) {
            return false;
        }
        boolean hasUpper = false, hasLower = false, hasDigit = false;
        // Loop through each character to check for required type

        for (int i = 0; i < password.length(); i++) {
            char c = password.charAt(i);
            if (Character.isUpperCase(c)) {
                hasUpper = true;
            } else if (Character.isLowerCase(c)) {
                hasLower = true;
            } else if (Character.isDigit(c)) {
                hasDigit = true;
            }
            if (hasUpper && hasLower && hasDigit) {
                return true;
            }
        }
        return false;
    }

    // password validation is assumed by the main;
    public void setAdminPassword(String adminPassword) {
        this.adminPassword = adminPassword;
    }

    public void setUserPassword(String userPassword) {
        this.userPassword = userPassword;
    }

    public String getAdminPassword() {
        return adminPassword;
    }

    public String getUserPassword() {
        return userPassword;
    }

    // --- Room Management ---

    public boolean setRooms(ArrayList<Room> rooms) {
        if (rooms == null) {
            return false;
        }
        this.rooms = rooms;
        return true;
    }

    /*
     * Adds a new room if the code is unique.
     * Returns 'true' if added, 'false' if duplicate code.
     */
    public boolean addRoom(Room room) {
        if (searchRoomByCode(room.getCode()) == null) {
            rooms.add(room);
            return true;
        }
        return false; // Duplicate code
    }

    /*
     * Removes a room by its code.
     * Returns 'true' if removed, 'false' if not found.
     */
    public boolean removeRoom(String code) {
        Room roomToRemove = searchRoomByCode(code);
        if (roomToRemove != null) {
            return rooms.remove(roomToRemove);
        }
        return false; // Not found
    }

    /*
     * Finds and returns a Room object by its unique code.
     * Returns 'null' if no room matches the code.
     */
    public Room searchRoomByCode(String code) {
        for (int i = 0; i < rooms.size(); i++) {
            Room currentRoom = rooms.get(i);

            if (currentRoom.getCode().equals(code)) {
                return currentRoom;
            }
        }
        return null; // Not found
    }

    public ArrayList<Room> getRooms() {
        return rooms;
    }

    // --- Device Management & Searching -
    /*
     * Searches for a device globally by ID.
     * Returns the Device object if found, otherwise 'null'.
     */

    public Device searchDeviceByIdGlobal(int deviceId, Room[] outRoom) {
        outRoom[0] = null;// array to pass to the main the room of the device
        // Iterate through each room
        for (int i = 0; i < rooms.size(); i++) {
            Room currentRoom = rooms.get(i);
            // Search for the device within the current room
            Device foundDevice = currentRoom.searchDeviceById(deviceId);
            if (foundDevice != null) {
                outRoom[0] = currentRoom;
                return foundDevice;
            }
        }
        return null; // Device not found in any room
    }

    // --- Power and Time Mode Management ---

    /*
     * Sets the system's power mode and updates the max allowed power limit.
     * Checks power list if the limit increases. Defaults to NORMAL if mode is
     * unrecognized.
     */
    public void setPowerMode(double mode) {
        double previousMaxPower = this.maxAllowedPower; // Store the current limit

        if (mode == POWER_MODE_LOW) {
            this.maxAllowedPower = POWER_MODE_LOW;
        } else if (mode == POWER_MODE_HIGH) {
            this.maxAllowedPower = POWER_MODE_HIGH;
        } else {
            this.maxAllowedPower = POWER_MODE_NORMAL;
        }

        // Check the power waiting list only if the power limit has increased
        if (this.maxAllowedPower > previousMaxPower) {
            checkPowerWaitingList();
        }
    }

    public double getMaxAllowedPower() {
        return maxAllowedPower;
    }

    /*
     * Sets time to Day mode ('day' = true).
     * If changing from Night, processes the Day waiting list.
     * Returns 'true' if Main should prompt about lights (Req 6), 'false' otherwise.
     */
    public boolean setDayTime() {
        if (!this.day) { // Only act if currently Night
            this.day = true;
            processDayWaitingList(); // Check devices waiting for day time
            return true; // Signal Main to potentially ask about lights
        }
        return false; // Already Day
    }

    /*
     * Sets time to Night mode ('day' = false).
     * If changing from Day, finds running noisy Appliances (Req 4).
     * Returns the list of these devices for Main to handle (prompt user).
     */
    public ArrayList<Device> setNightTime() {
        ArrayList<Device> runningNoisyDevices = new ArrayList<Device>();
        if (this.day) { // Only act if currently Day
            this.day = false; // Set the time mode to Night

            // Iterate through all rooms and devices to find noisy ones that are on
            for (int i = 0; i < rooms.size(); i++) {
                Room room = rooms.get(i);
                ArrayList<Device> devices = room.getDeviceList();

                for (int j = 0; j < devices.size(); j++) {
                    Device device = devices.get(j);
                    // Check if its an Appliance, if its noisy and if its currently on

                    if (device instanceof Appliance) {
                        Appliance app = (Appliance) device;

                        if (app.isNoisy() && app.getStatus() == 1) {
                            runningNoisyDevices.add(app);
                        }
                    }
                }
            }
        }
        return runningNoisyDevices; // Return the list for main to process
    }

    public boolean isDayTime() {
        return day;
    }
    // --- Core Control Logic\
    /*
     * Calculates total current power consumption of all ON devices across all
     * rooms.
     */

    public double calculateTotalCurrentConsumption() {
        double totalPower = 0;
        // Iterate through each room
        for (int i = 0; i < rooms.size(); i++) {
            Room room = rooms.get(i);

            // Add the consumption of the current room to the total
            // The Room class's getCurrentConsumption sums up its devices
            totalPower += room.getCurrentConsumption();
        }
        return totalPower;
    }

    /*
     * Attempts to turn on a device, applying power and noise constraints.
     * Returns status code:
     * 1: Success.
     * 0: Already ON.
     * -1: Power Limit Exceeded (added to power waiting list if user chose).
     * -2: Noisy Device at Night (added to day waiting list if user chose).
     * -3: Error (e.g., null device).
     */
    public int turnOnDevice(Device device, int level) {
        // Basic validation
        if (device == null) {
            return -3;
        }
        // Check if already on
        if (device.getStatus() == 1) {
            return 0; // Already on
        }

        // Calculate the power this device would consume if turned on
        double devicePowerDemand = calculatePotentialPowerDemand(device, level);
        // Calculate the current total power consumption of the system
        double currentTotalPower = calculateTotalCurrentConsumption();

        // Check Power Constraint: If turning this device on exceeds the limit
        if (currentTotalPower + devicePowerDemand > this.maxAllowedPower) {
            System.out.println("Info: Turning on device " + device.getId() + " exceeds power limit.");
            // Main will handle prompting the user about adding to the waiting list
            return -1; // Power limit exceeded
        }

        // Check Noise Constraint: If its Night and the device is a noisy Appliance
        if (!this.day && device instanceof Appliance) {
            Appliance app = (Appliance) device;
            if (app.isNoisy()) {
                System.out.println("Info: Cannot turn on noisy device " + device.getId() + " during Night time.");
                return -2; // Noisy device at night violation
            }
        }

        // no checks were triggered, so we can turn on the device
        waitingListDay.remove(device);
        waitingListPower.remove(device);

        if (device instanceof Light) {
            Light light = (Light) device;
            light.turnOn(level);

        } else if (device instanceof Appliance) {
            Appliance app = (Appliance) device;
            // Check if a valid power level index is provided
            if (level >= 0 && app.getPowerLevels() != null && level < app.getPowerLevels().length) {
                app.turnOn(level);
            } else {
                app.turnOn();
            }
        } else {
            // For generic devices, just turn them on
            device.turnOn();
        }
        return 1; // Success
    }

    /*
     * Turns off a specified device.
     * After turning off, checks the power waiting list to see if power is now
     * available.
     * Returns 'true' if the device was turned off, 'false' if it was already off or
     * null.
     */
    public boolean turnOffDevice(Device device) {

        if (device == null || device.getStatus() == 0) { // Status 0 means Off
            return false;
        }

        // Proceed to turn the device off
        device.turnOff(); // Set status to 0 (Off)

        // Turning off a device might frees up power so we check the power waiting list
        checkPowerWaitingList();

        return true;
    }

    // --- Waiting List Management ---

    /*
     * Adds a device to the Day waiting list (if not already present).
     * Sets the device status to Standby (2).
     * Ensures the device is removed from the power waiting list.
     * Returns true if added (or already present), false if device is null.
     */
    public boolean addDeviceToDayWaitingList(Device device) {
        if (device == null) {
            return false;
        }
        // Ensure device is in standby mode
        device.setStatus(2);
        // Remove from the other list to avoid inconsistent state
        waitingListPower.remove(device);
        // Add to the day list only if it's not already there
        if (!waitingListDay.contains(device)) {
            waitingListDay.add(device);
        }
        // Return true indicating the device is now correctly managed in the day list
        return true;
    }

    /*
     * Adds a device to the Power waiting list (if not already present).
     * Sets the device status to Standby (2).
     * Ensures the device is removed from the day waiting list.
     * Returns true if added (or already present), false if device is null.
     */
    public boolean addDeviceToPowerWaitingList(Device device) {
        if (device == null) {
            return false;
        }
        device.setStatus(2);
        // Remove from the other list to avoid inconsistent state
        waitingListDay.remove(device);
        if (!waitingListPower.contains(device)) {
            waitingListPower.add(device);
        }
        return true;
    }

    /*
     * notice(remove from final code version before submitting):
     * for the internal methods we might put them pubic as it could
     * potentialy be helpful to be accessed by the main, but for now its kept
     * private.
     * 
     * 
     * 
     * (Internal) Iteratively checks the power waiting list.
     * Activates devices one by one if enough power becomes available.
     * If a device cannot be activated due to being noisy at night, it's moved
     * to the day waiting list. Continues until no more devices can be activated.
     */
    private void checkPowerWaitingList() {
        boolean changed; // Flag to track if any device was activated/moved in an iteration
        do {
            changed = false; // Reset flag for this iteration
            double currentTotalPower = calculateTotalCurrentConsumption();
            double availablePower = this.maxAllowedPower - currentTotalPower;
            Device deviceToProcess = null;
            int deviceIndex = -1;

            // Find the first device in the list that requires less or equal available power
            for (int i = 0; i < waitingListPower.size(); i++) {
                Device device = waitingListPower.get(i);
                // Calculate potential demand (using -1 for level indicates default level)
                double demand = calculatePotentialPowerDemand(device, -1);
                if (demand <= availablePower) {
                    deviceToProcess = device;
                    deviceIndex = i;
                    break; // Found a device that fits, process it
                }
            }

            // If a suitable device was found
            if (deviceToProcess != null) {
                // Check for the noisy-at-night conflict
                boolean noisyNightProblem = !this.day &&
                        (deviceToProcess instanceof Appliance) &&
                        ((Appliance) deviceToProcess).isNoisy();

                if (noisyNightProblem) {
                    // Conflict: Device fits power-wise but is noisy at night. Move it.
                    waitingListPower.remove(deviceIndex); // Remove from power list
                    addDeviceToDayWaitingList(deviceToProcess); // Add to day list (handles setting status=2)
                    System.out.println("Info: Device " + deviceToProcess.getId()
                            + " moved from power to day waiting list (noisy at night).");
                    changed = true; // State changed, loop again
                } else {
                    // No conflict: Turn the device ON
                    waitingListPower.remove(deviceIndex); // Remove from power list

                    // Activate the device directly using appropriate turnOn method
                    // We use default levels here as the original desired level isn't stored in the
                    // list
                    if (deviceToProcess instanceof Light) {
                        ((Light) deviceToProcess).turnOn();
                    } else if (deviceToProcess instanceof Appliance) {
                        ((Appliance) deviceToProcess).turnOn();
                    } else {
                        deviceToProcess.turnOn();
                    }
                    System.out
                            .println("Info: Device " + deviceToProcess.getId() + " activated from power waiting list.");
                    changed = true; // State changed, loop again (power consumption increased)
                }
            } else {
                // No device in the list fits the currently available power
                break; // Exit the loop
            }
            // Loop continues as long as a device was processed (activated or moved)
            // and the power waiting list is not empty
        } while (changed && !waitingListPower.isEmpty());
    }

    /*
     * (Internal) Processes the Day waiting list when the time mode switches to Day.
     * Iterates through a copy of the list, attempting to turn each device ON using
     * `turnOnDevice`.
     * If a device fails the power check (`turnOnDevice` returns -1), it's moved to
     * the power waiting list.
     */
    private void processDayWaitingList() {
        // Create a copy to iterate over, allows modifying the original list safely
        ArrayList<Device> devicesToProcess = new ArrayList<Device>(this.waitingListDay);
        this.waitingListDay.clear(); // Clear the original list immediately

        System.out.println("Processing Day Waiting List (" + devicesToProcess.size() + " devices)...");

        for (int i = 0; i < devicesToProcess.size(); i++) {
            Device device = devicesToProcess.get(i);
            System.out.println("Attempting to activate Device ID " + device.getId() + " (waiting for Day).");

            // Attempt to turn on using the standard method (checks power)
            // Use -1 for level to indicate default activation level
            int result = turnOnDevice(device, -1);

            if (result == -1) { // Turn on failed due to power limit
                System.out.println("Device ID " + device.getId()
                        + " could not be activated due to power limits. Moving to power waiting list.");
                addDeviceToPowerWaitingList(device); // Add to the power waiting list
            } else if (result == 1) {
                System.out.println("Device ID " + device.getId() + " successfully activated from Day waiting list.");
            } else if (result == 0) {
                System.out.println("Warning: Device ID " + device.getId() + " from Day waiting list was already ON.");
            }
        }
        System.out.println("Finished processing Day Waiting List.");
    }

    // ... (calculatePotentialPowerDemand) ...
    /*
     * (Internal Helper) Calculates the potential power demand if a device were
     * turned ON.
     * Uses the specified level if applicable (for Lights/Appliances), otherwise
     * defaults.
     * Parameter 'level': Desired intensity (0-100) for Light, power index (0+) for
     * Appliance, or -1 for default.
     * Returns the calculated power demand (watts).
     */
    private double calculatePotentialPowerDemand(Device device, int level) {
        double demand = 0; // Default demand is 0

        if (device == null) {
            return 0;
        }

        // Calculate demand based on device type
        if (device instanceof Light) {
            Light light = (Light) device;
            int targetLevel = 100; // Default intensity for lights
            // Use specified level if adjustable and level is valid (1-100)
            if (light.isAdjustable() && level >= 1 && level <= 100) {
                targetLevel = level;
            }
            // If level is 0, demand is 0 (turning off)
            if (level == 0) {
                demand = 0;
            } else {
                // Demand is proportional to intensity level
                demand = (targetLevel / 100.0) * light.getMaxPowerConsumption();
            }

        } else if (device instanceof Appliance) {
            Appliance app = (Appliance) device;
            int targetIndex = 0; // Default power level index for appliances
            // Use specified level index if valid
            if (app.getPowerLevels() != null && level >= 0 && level < app.getPowerLevels().length) {
                targetIndex = level;
            }

            // Ensure powerLevels array and index are valid before accessing
            if (app.getPowerLevels() != null && app.getPowerLevels().length > 0 && targetIndex >= 0
                    && targetIndex < app.getPowerLevels().length) {
                int percentage = app.getPowerLevels()[targetIndex];
                // Demand is based on the percentage at the target level
                demand = (percentage / 100.0) * app.getMaxPowerConsumption();
            } else {
                demand = 0;
            }

        } else {
            // For generic devices, demand is simply the maximum power consumption
            demand = device.getMaxPowerConsumption();
        }
        return demand;
    }

    // --- Utility Methods ---
    public ArrayList<Device> getWaitingListDay() {
        return new ArrayList<Device>(this.waitingListDay);
    }

    public ArrayList<Device> getWaitingListPower() {
        return new ArrayList<Device>(this.waitingListPower);
    }

    // --- Bulk Operations ---
    /*
     * Attempts to turn off all devices in a specified room.
     * Returns 'true' if all devices attempted were turned off (or already off),
     * 'false' if
     * the room is null or if turnOffDevice reported an issue for any device.
     */
    public boolean shutDownOneRoom(Room room) {
        if (room == null) {
            return false;
        }
        boolean allOffSuccess = true; // Assume success initially

        // Use a copy of the device list to avoid issues if turnOffDevice modifies the
        // list indirectly (e.g via waiting lists)
        ArrayList<Device> devicesInRoom = new ArrayList<Device>(room.getDeviceList());

        System.out.println("Shutting down devices in room: " + room.getCode());
        // Iterate through the copied list of devices
        for (int i = 0; i < devicesInRoom.size(); i++) {
            Device device = devicesInRoom.get(i);
            // Check if the device is currently ON or in Standby
            if (device.getStatus() != 0) { // Status 0 is Off
                System.out.println("  Turning off device ID " + device.getId() + "...");
                // Attempt to turn off the device (authentication assumed handled by Main)
                if (!turnOffDevice(device)) {
                    allOffSuccess = false; // Mark the overall operation as potentially incomplete
                }
            }
        }
        return allOffSuccess; // Return whether all attempts were nominally successful
    }

    /*
     * Attempts to turn off ALL devices in ALL rooms by calling shutDownOneRoom for
     * each.
     * Returns 'true' if shutdown was attempted for all rooms without
     * shutDownOneRoom reporting failure for any room.
     */
    public boolean shutDownAllDevices() {
        boolean overallSuccess = true; // Assume overall success
        System.out.println("Initiating global device shutdown...");
        // Iterate through all rooms managed by the system
        for (int i = 0; i < rooms.size(); i++) {
            Room room = rooms.get(i);
            // Call shutDownOneRoom for the current room
            if (!shutDownOneRoom(room)) {
                overallSuccess = false; // If any room reported an issue, mark the overall operation
            }
        }
        System.out.println("Global device shutdown process completed.");
        return overallSuccess; // Return the overall success status
    }

    /*
     * Attempts to turn off all Lights across all rooms.
     * Returns 'true' if all ON lights were attempted to be turned off without
     * turnOffDevice reporting errors.
     */
    public boolean turnOffAllLights() {
        boolean allLightsOffSuccess = true; // Assume success
        System.out.println("Attempting to turn off all lights...");
        // Iterate through all rooms
        for (int i = 0; i < rooms.size(); i++) {
            Room room = rooms.get(i);
            // Use a copy of the list to avoid modification issues if structure changes
            ArrayList<Device> devicesInRoom = new ArrayList<Device>(room.getDeviceList());
            // Iterate through devices in the current room
            for (int j = 0; j < devicesInRoom.size(); j++) {
                Device device = devicesInRoom.get(j);
                // Check if the device is a Light and if it's currently ON (status 1)
                if (device instanceof Light && device.getStatus() == 1) {
                    System.out
                            .println("  Turning off Light ID " + device.getId() + " in room " + room.getCode() + "...");
                    // Attempt to turn off the light (authentication assumed handled by Main)
                    if (!turnOffDevice(device)) {
                        allLightsOffSuccess = false; // Mark if any turn-off attempt failed
                    }
                }
            }
        }
        System.out.println("Finished attempting to turn off all lights.");
        return allLightsOffSuccess; // Return overall success status
    }
}
