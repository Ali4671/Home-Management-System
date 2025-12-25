import java.util.ArrayList;
import java.util.Scanner;

/*
 * Main Class
 *
 * Purpose:
 * Acts as the primary user interface for the Smart Home Management System.
 * Handles initial password setup, user login (Admin/User), displays menus based on user roles,
 * gathers user input, interacts with the ManagementSystem instance ('manage') to perform actions,
 * and displays results or feedback to the user.
 * It enforces role-based permissions, including password checks for critical operations
 * (specifically login, password changes, and critical device control)
 * and handling system constraints like power limits and noisy devices at night.
 */
public class Main {
    private static ManagementSystem manage;
    private static Scanner scanner = new Scanner(System.in);

    /*
     * Main entry point for the Smart Home Management System application.
     * Initializes the system, handles password setup, and runs the main login loop.
     */
    public static void main(String[] args) {
        System.out.println("Welcome to the Smart Home Management System!");

        String adminPass;
        String userPass;

        // Initialize the ManagementSystem instance with validated passwords
        while (true) {
            System.out.println("\nPlease set the initial Administrator password.");
            System.out.println("(Requirements: >= 8 chars, 1+ uppercase, 1+ lowercase, 1+ digit)");
            System.out.print("Enter Admin Password: ");
            adminPass = scanner.nextLine();
            if (ManagementSystem.isValidPassword(adminPass)) {
                System.out.println("Admin password set successfully.");
                break;
            } else {
                System.out.println("Invalid password. Please try again, ensuring it meets the requirements.");
            }
        }
        while (true) {
            System.out.println("\nPlease set the initial User password.");
            System.out.println("(Requirements: >= 8 chars, 1+ uppercase, 1+ lowercase, 1+ digit)");
            System.out.print("Enter User Password: ");
            userPass = scanner.nextLine();
            if (ManagementSystem.isValidPassword(userPass)) {
                System.out.println("User password set successfully.");
                break;
            } else {
                System.out.println("Invalid password. Please try again, ensuring it meets the requirements.");
            }
        }
        manage = new ManagementSystem(adminPass, userPass);
        System.out.println("Initial setup complete.");

        // Main application loop
        boolean exit = false;
        while (!exit) {
            displayLoginMenu();
            int choice = readIntegerInput("Enter choice: ");

            switch (choice) {
                case 1: // Admin Login
                    handleAdminLogin(); // Requires Admin Password
                    break;
                case 2: // User Login
                    handleUserLogin(); // Requires User Password
                    break;
                case 3: // Exit
                    exit = true;
                    System.out.println("\nExiting Smart Home Management System.");
                    break;
                default:
                    System.out.println("Invalid choice. Please try again.");
                    break;
            }
        }
        scanner.close(); // Close the scanner when the application exits
    }

    /*
     * Displays the main login menu options.
     */
    private static void displayLoginMenu() {
        System.out.println("\n--- Login Menu ---");
        System.out.println("1. Admin Login");
        System.out.println("2. User Login");
        System.out.println("3. Exit");
        System.out.println("------------------");
    }

    /*
     * Handles the administrator login process.
     * Prompts for the admin password and verifies it. If successful, runs the admin
     * menu.
     */
    private static void handleAdminLogin() {
        System.out.print("Enter Admin Password: ");
        String enteredPassword = scanner.nextLine();

        // *** Password Check Required for Login ***
        if (manage.getAdminPassword().equals(enteredPassword)) {
            System.out.println("Admin login successful.");
            runAdminMenu();
        } else {
            System.out.println("Admin login failed. Incorrect password.");
        }
    }

    /*
     * Handles the normal user login process.
     * Prompts for the user password and verifies it. If successful, runs the user
     * menu.
     */
    private static void handleUserLogin() {
        System.out.print("Enter User Password: ");
        String enteredPassword = scanner.nextLine();

        // *** Password Check Required for Login ***
        if (manage.getUserPassword().equals(enteredPassword)) {
            System.out.println("User login successful.");
            runUserMenu();
        } else {
            System.out.println("User login failed. Incorrect password.");
        }
    }

    // =======================================
    // ========= ADMIN MENU SECTION ==========
    // =======================================

    /*
     * Displays the administrator menu and handles admin choices until logout.
     */
    private static void runAdminMenu() {
        boolean logout = false;
        while (!logout) {
            displayAdminMenuOptions();
            int choice = readIntegerInput("Admin Action: ");

            switch (choice) {
                // Room Management
                case 1:
                    handleAddRoom();
                    break;
                case 2:
                    handleRemoveRoom();
                    break; // Critical check requires Admin pass
                case 3:
                    handleListRooms();
                    break;
                // Device Management
                case 4:
                    handleAddDevice();
                    break;
                case 5:
                    handleRemoveDevice();
                    break; // Critical check requires Admin pass
                case 6:
                    handleListDevicesInRoom();
                    break;
                case 7:
                    handleSearchDeviceGlobal();
                    break;
                // System Settings
                case 8:
                    handleSetPowerMode();
                    break;
                case 9:
                    handleSetTimeMode(true);
                    break; // Pass true for role context
                // Security
                case 10:
                    handleChangePassword();
                    break; // Requires Admin pass
                // Shutdown
                case 11:
                    handleSystemShutdown(true);
                    break; // Pass true for role context
                // Logout
                case 12:
                    logout = true;
                    System.out.println("Admin logged out.");
                    break;
                default:
                    System.out.println("Invalid choice. Please try again.");
                    break;
            }
        }
    }

    /*
     * Displays the menu options available to the administrator.
     */
    private static void displayAdminMenuOptions() {
        System.out.println("\n--- Admin Menu ---");
        System.out.println("Room Management:");
        System.out.println("  1. Add Room");
        System.out.println("  2. Remove Room");
        System.out.println("  3. List Rooms");
        System.out.println("Device Management:");
        System.out.println("  4. Add Device to Room");
        System.out.println("  5. Remove Device from Room"); // Critical requires Admin Pass
        System.out.println("  6. List Devices in Room");
        System.out.println("  7. Search Device Globally");
        System.out.println("System Settings:");
        System.out.println("  8. Set Power Mode (Low/Normal/High)");
        System.out.println("  9. Set Time Mode (Day/Night)"); // Critical requires Admin Pass via turn off
        System.out.println(" 10. Change Password (Admin/User)"); // Requires Admin Pass
        System.out.println(" 11. System Shutdown (Room/Global)"); // Critical requires Admin Pass via turn off
        System.out.println("------------------");
        System.out.println(" 12. Logout");
        System.out.println("------------------");
    }

    /*
     * Handles changing the Admin or User password, requiring Admin authorization.
     */
    private static void handleChangePassword() {
        System.out.println("\n--- Change Password ---");
        // Authorize
        System.out.print("Enter CURRENT Admin Password to authorize change: ");
        String currentAdminPassword = scanner.nextLine();

        // *** Password Check Required for Changing Passwords ***
        if (!manage.getAdminPassword().equals(currentAdminPassword)) {
            System.out.println("Incorrect current Admin password. Authorization failed.");
            return;
        }

        // Choose Role
        System.out.println("Which password do you want to change?");
        System.out.println("  1. Admin Password");
        System.out.println("  2. User Password");
        System.out.print("Choose option: ");
        int choice = readIntegerInput("");

        String roleToChange;
        if (choice == 1) {
            roleToChange = "admin";
        } else if (choice == 2) {
            roleToChange = "user";
        } else {
            System.out.println("Invalid choice.");
            return;
        }

        // Get and Validate New Password
        String newPassword;
        while (true) {
            System.out.println("\nEnter the NEW " + roleToChange.substring(0, 1).toUpperCase()
                    + roleToChange.substring(1) + " Password.");
            System.out.println("(Requirements: >= 8 chars, 1+ uppercase, 1+ lowercase, 1+ digit)");
            System.out.print("New Password: ");
            newPassword = scanner.nextLine();

            if (ManagementSystem.isValidPassword(newPassword)) {
                // Call Setter
                if (roleToChange.equals("admin")) {
                    manage.setAdminPassword(newPassword);
                    System.out.println("Admin password updated successfully.");
                } else {
                    manage.setUserPassword(newPassword);
                    System.out.println("User password updated successfully.");
                }
                break; // Exit loop on success
            } else {
                System.out.println("Invalid new password format. Please ensure it meets the requirements.");
            }
        }
    }

    /*
     * Handles adding a new room to the system.
     */
    private static void handleAddRoom() {
        System.out.print("Enter unique room code (e.g., K1F): ");
        String code = scanner.nextLine();
        System.out.print("Enter room description (e.g., Kitchen 1st Floor): ");
        String description = scanner.nextLine();

        if (code == null || code.trim().isEmpty() || description == null || description.trim().isEmpty()) {
            System.out.println("Error: Room code and description cannot be empty.");
            return;
        }

        Room newRoom = new Room(code.trim(), description.trim());
        if (manage.addRoom(newRoom)) {
            System.out.println("Room '" + newRoom.getCode() + "' added successfully.");
        } else {
            System.out.println("Error: Room with code '" + newRoom.getCode() + "' already exists.");
        }
    }

    /*
     * Handles removing a room from the system.
     * Note: This is an Admin-only action. Removing critical devices within the room
     * during this process is implicitly handled by ManagementSystem (if it were to
     * turn them off),
     * but this handler itself doesn't require a password. A confirmation is used.
     */
    private static void handleRemoveRoom() {
        System.out.print("Enter the code of the room to remove: ");
        String code = scanner.nextLine();
        if (code == null || code.trim().isEmpty()) {
            System.out.println("Error: Room code cannot be empty.");
            return;
        }

        boolean confirm = readYesNoInput(
                "Are you sure you want to remove room '" + code.trim() + "' and all its devices? (yes/no):");
        if (!confirm) {
            System.out.println("Removal cancelled.");
            return;
        }

        if (manage.removeRoom(code.trim())) {
            System.out.println("Room '" + code.trim() + "' removed successfully.");
        } else {
            System.out.println("Error: Room with code '" + code.trim() + "' not found.");
        }
    }

    /*
     * Handles listing all rooms currently in the system with brief details.
     */
    private static void handleListRooms() {
        ArrayList<Room> rooms = manage.getRooms();
        if (rooms.isEmpty()) {
            System.out.println("There are no rooms in the system.");
            return;
        }
        System.out.println("\n--- Rooms List ---");
        for (Room room : rooms) {
            System.out.println("Code: " + room.getCode() + ", Description: " + room.getDescription()
                    + " (" + room.getDeviceList().size() + " devices: "
                    + room.getNbLights() + " Lights, "
                    + room.getNbAppliances() + " Appliances)");
        }
        System.out.println("------------------");
    }

    /*
     * Handles adding a new device (Generic, Light, or Appliance) to a specified
     * room.
     * This is an Admin-only action.
     */
    private static void handleAddDevice() {
        System.out.print("Enter the code of the room to add the device to: ");
        String roomCode = scanner.nextLine();
        if (roomCode == null || roomCode.trim().isEmpty()) {
            System.out.println("Error: Room code cannot be empty.");
            return;
        }
        Room targetRoom = manage.searchRoomByCode(roomCode.trim());
        if (targetRoom == null) {
            System.out.println("Error: Room with code '" + roomCode.trim() + "' not found.");
            return;
        }

        System.out.println("Select device type:");
        System.out.println("  1. Generic Device");
        System.out.println("  2. Light");
        System.out.println("  3. Appliance");
        int typeChoice = readIntegerInput("Enter choice: ");

        if (typeChoice < 1 || typeChoice > 3) {
            System.out.println("Invalid device type choice.");
            return;
        }

        // Common details
        int id = readIntegerInput("Enter device ID (100-999): ");
        System.out.print("Enter device name: ");
        String name = scanner.nextLine();
        double maxPower = readDoubleInput("Enter max power consumption (Watts, >0): ");
        boolean critical = readYesNoInput("Is the device critical? (yes/no): ");

        Device newDevice = null;
        try {
            switch (typeChoice) {
                case 1:
                    newDevice = new Device(id, name, maxPower, critical);
                    break;
                case 2:
                    boolean adjustable = readYesNoInput("Is the light adjustable? (yes/no): ");
                    newDevice = new Light(id, name, maxPower, critical, adjustable);
                    break;
                case 3:
                    boolean noisy = readYesNoInput("Is the appliance noisy? (yes/no): ");
                    int numberOfLevels = readIntegerInput("How many power levels does this appliance have? (>=1): ");
                    if (numberOfLevels < 1) {
                        System.out.println("Error: Appliance must have at least 1 power level. Defaulting to 1 level.");
                        numberOfLevels = 1;
                    }
                    int[] powerLevels = getPowerLevels(numberOfLevels);
                    newDevice = new Appliance(id, name, maxPower, critical, powerLevels, noisy);
                    break;
            }
        } catch (Exception e) {
            System.out.println("An error occurred during device creation: " + e.getMessage());
            return;
        }

        // Attempt to add the device
        if (newDevice != null) {
            if (newDevice.getId() == 0) {
                System.out.println("Error: Invalid Device ID (must be 100-999). Device not added.");
            } else if (newDevice.getMaxPowerConsumption() == 50 && maxPower <= 0) {
                System.out.println("Warning: Invalid Max Power Consumption (<=0). Defaulted to 50W.");
                if (targetRoom.addDevice(newDevice)) {
                    System.out.println("Device '" + name + "' (ID: " + newDevice.getId() + ") added to room '"
                            + targetRoom.getCode() + "' with default power.");
                } else {
                    /* Room handles duplicate ID msg */ }
            } else if (targetRoom.addDevice(newDevice)) {
                System.out.println("Device '" + name + "' (ID: " + newDevice.getId() + ") added to room '"
                        + targetRoom.getCode() + "'.");
            } else {
                /* Room handles duplicate ID msg */ }
        } else {
            System.out.println("Error: Could not create device. Check input values.");
        }
    }

    /*
     * Helper method to get power level percentages from the user.
     */
    private static int[] getPowerLevels(int numberOfLevels) {
        numberOfLevels = Math.max(1, numberOfLevels);
        int[] levels = new int[numberOfLevels];

        System.out.println("Enter power level percentages (0-100).");
        for (int i = 0; i < numberOfLevels; i++) {
            levels[i] = readIntegerInput("Enter power level " + (i + 1) + " (%): ");
            while (levels[i] < 0 || levels[i] > 100) {
                System.out.println("Invalid input. Percentage must be between 0 and 100.");
                levels[i] = readIntegerInput("Enter power level " + (i + 1) + " (%): ");
            }
        }
        return levels;
    }

    /*
     * Handles removing a device from any room. Requires Admin password for critical
     * devices.
     * This is an Admin-only action.
     */
    private static void handleRemoveDevice() {
        int deviceId = readIntegerInput("Enter the ID of the device to remove: ");

        Room[] foundInRoom = new Room[1];
        Device deviceToRemove = manage.searchDeviceByIdGlobal(deviceId, foundInRoom);

        if (deviceToRemove == null) {
            System.out.println("Error: Device with ID " + deviceId + " not found in any room.");
            return;
        }

        // Critical device check - Requires Admin password confirmation
        boolean proceed = true;
        if (deviceToRemove.isCritical()) {
            System.out.print("WARNING: This is a critical device. Enter Admin Password to confirm removal: ");
            String confirmPassword = scanner.nextLine();
            // *** Password Check Required for Critical Device Removal ***
            if (!manage.getAdminPassword().equals(confirmPassword)) {
                System.out.println("Password incorrect. Removal cancelled.");
                proceed = false;
            }
        } else {
            // Confirmation for non-critical removal
            proceed = readYesNoInput("Are you sure you want to remove device '" + deviceToRemove.getName() + "' (ID: "
                    + deviceId + ")? (yes/no):");
            if (!proceed) {
                System.out.println("Removal cancelled.");
            }
        }

        if (!proceed) {
            return; // Stop if check failed or user cancelled
        }

        // Proceed with removal
        if (foundInRoom[0] != null && foundInRoom[0].removeDevice(deviceToRemove)) {
            System.out.println(
                    "Device ID " + deviceId + " removed successfully from room '" + foundInRoom[0].getCode() + "'.");
        } else {
            System.out.println("Error: Failed to remove device ID " + deviceId + " (unexpected state).");
        }
    }

    /*
     * Handles listing all devices within a specified room.
     */
    private static void handleListDevicesInRoom() {
        System.out.print("Enter the code of the room to list devices for: ");
        String roomCode = scanner.nextLine();
        if (roomCode == null || roomCode.trim().isEmpty()) {
            System.out.println("Error: Room code cannot be empty.");
            return;
        }
        Room targetRoom = manage.searchRoomByCode(roomCode.trim());

        if (targetRoom == null) {
            System.out.println("Error: Room with code '" + roomCode.trim() + "' not found.");
            return;
        }

        System.out.println(
                "\n--- Devices in Room: " + targetRoom.getCode() + " (" + targetRoom.getDescription() + ") ---");
        ArrayList<Device> devices = targetRoom.getDeviceList();
        if (devices.isEmpty()) {
            System.out.println("This room contains no devices.");
        } else {
            for (Device device : devices) {
                System.out.println(device.toString());
            }
        }
        System.out.println("------------------------------------------");
    }

    /*
     * Handles searching for a device globally by its ID and displaying details.
     */
    private static void handleSearchDeviceGlobal() {
        int deviceId = readIntegerInput("Enter the ID of the device to search for: ");
        Room[] foundInRoom = new Room[1];
        Device device = manage.searchDeviceByIdGlobal(deviceId, foundInRoom);

        if (device != null && foundInRoom[0] != null) {
            System.out.println("\n--- Device Found ---");
            System.out.println("  Room: " + foundInRoom[0].getCode() + " (" + foundInRoom[0].getDescription() + ")");
            System.out.println("  Device Details: " + device.toString());
            System.out.println("--------------------");
        } else {
            System.out.println("Device with ID " + deviceId + " not found in the system.");
        }
    }

    // =======================================
    // ========= USER MENU SECTION ===========
    // =======================================

    /*
     * Displays the user menu and handles user choices until logout.
     */
    private static void runUserMenu() {
        boolean logout = false;
        while (!logout) {
            displayUserMenuOptions();
            int choice = readIntegerInput("User Action: ");

            switch (choice) {
                case 1:
                    handleListRooms();
                    break; // B.1
                case 2:
                    handleListDevicesInRoom();
                    break; // B.2
                case 3:
                    handleListRunningDevices();
                    break; // B.3
                case 4:
                    handleSearchRoomByUser();
                    break; // B.6
                case 5:
                    handleSearchDeviceByUser();
                    break; // B.7
                case 6:
                    handleDisplayWaitingLists();
                    break; // B.4 & B.5
                case 7:
                    handleTurnOnDevice(false);
                    break; // B.8 (pass false for role context)
                case 8:
                    handleTurnOffDevice();
                    break; // B.8 (critical needs Admin pass)
                case 9:
                    handleSystemShutdown(false);
                    break; // B.9 (pass false for role context)
                case 10:
                    handleSystemShutdown(false);
                    break;// B.10 (pass false for role context)
                case 11:
                    handleSetTimeMode(false);
                    break; // B.12 (pass false for role context)
                case 12:
                    handleDisplayTotalPower();
                    break; // B.11
                case 13: // B.13
                    logout = true;
                    System.out.println("User logged out.");
                    break;
                default:
                    System.out.println("Invalid choice. Please try again.");
                    break;
            }
        }
    }

    /*
     * Displays the menu options available to the normal user.
     */
    private static void displayUserMenuOptions() {
        System.out.println("\n--- User Menu ---");
        System.out.println("View Information:");
        System.out.println("  1. List All Rooms (Brief)");
        System.out.println("  2. List Devices in a Specific Room");
        System.out.println("  3. List All RUNNING Devices");
        System.out.println("  4. Search for a Specific Room (Details)");
        System.out.println("  5. Search for a Specific Device (Details)");
        System.out.println("  6. Display Waiting Lists (Day/Power)");
        System.out.println("Control:");
        System.out.println("  7. Turn On Device"); // Admin can turn on Critical, User cannot
        System.out.println("  8. Turn Off Device"); // Critical requires Admin Pass
        System.out.println("  9. Turn Off All Devices in Room"); // Critical requires Admin Pass via turn off
        System.out.println(" 10. Turn Off All Devices (Global)"); // Critical requires Admin Pass via turn off
        System.out.println("System Settings & Status:");
        System.out.println(" 11. Set Day/Night Mode"); // Critical requires Admin Pass via turn off
        System.out.println(" 12. Display Total Current Power");
        System.out.println("------------------");
        System.out.println(" 13. Logout");
        System.out.println("------------------");
    }

    /*
     * Handles listing all devices currently in the 'On' state across all rooms.
     */
    private static void handleListRunningDevices() {
        System.out.println("\n--- Currently Running Devices ---");
        ArrayList<Room> rooms = manage.getRooms();
        boolean foundRunning = false;

        if (rooms.isEmpty()) {
            System.out.println("There are no rooms in the system.");
            return;
        }

        for (Room room : rooms) {
            ArrayList<Device> devicesCopy = new ArrayList<>(room.getDeviceList());
            for (Device device : devicesCopy) {
                if (device.getStatus() == 1) { // Status 1 = On
                    foundRunning = true;
                    System.out.println("Room: " + room.getCode() + " | Device: " + device.toString());
                }
            }
        }

        if (!foundRunning) {
            System.out.println("No devices are currently running.");
        }
        System.out.println("---------------------------------");
    }

    /*
     * Handles searching for a specific room by code and displaying its detailed
     * device list.
     */
    private static void handleSearchRoomByUser() {
        System.out.print("Enter the code of the room to search for: ");
        String roomCode = scanner.nextLine();
        if (roomCode == null || roomCode.trim().isEmpty()) {
            System.out.println("Error: Room code cannot be empty.");
            return;
        }
        Room targetRoom = manage.searchRoomByCode(roomCode.trim());

        if (targetRoom == null) {
            System.out.println("Error: Room with code '" + roomCode.trim() + "' not found.");
        } else {
            System.out.println("\n--- Room Details ---");
            System.out.println("Code: " + targetRoom.getCode());
            System.out.println("Description: " + targetRoom.getDescription());
            System.out.println("--- Devices in Room ---");
            ArrayList<Device> devices = targetRoom.getDeviceList();
            if (devices.isEmpty()) {
                System.out.println("This room contains no devices.");
            } else {
                for (Device d : devices) {
                    System.out.println(d.toString());
                }
            }
            System.out.println("--------------------");
        }
    }

    /*
     * Handles searching for a specific device globally by ID. (User context)
     */
    private static void handleSearchDeviceByUser() {
        handleSearchDeviceGlobal(); // Reuses the existing global search logic
    }

    // =======================================
    // == COMMON/MODIFIED HANDLER METHODS ====
    // =======================================

    /*
     * Handles turning on a device, considering constraints, user roles, and
     * prompts.
     * Requires Admin password confirmation only if an Admin attempts to turn ON a
     * critical device.
     * Normal users are blocked from turning on critical devices.
     */
    private static void handleTurnOnDevice(boolean isAdmin) { // Keep isAdmin for role context
        int deviceId = readIntegerInput("Enter the ID of the device to turn ON: ");
        Room[] foundInRoom = new Room[1];
        Device device = manage.searchDeviceByIdGlobal(deviceId, foundInRoom);

        if (device == null) {
            System.out.println("Device with ID " + deviceId + " not found.");
            return;
        }

        int level = -1; // Default level indicator
        // Ask for level if applicable
        if (device instanceof Light && ((Light) device).isAdjustable()) {
            level = readIntegerInput("Enter intensity level (0=Off, 1-100, or -1 for default 100%): ");
            if (level == 0) {
                System.out.println("Setting intensity to 0 is equivalent to turning the device OFF.");
                handleTurnOffDevice(); // Redirect (parameter removed)
                return;
            }
            if (level != -1 && (level < 1 || level > 100)) {
                System.out.println("Invalid intensity level. Using default (100%).");
                level = -1;
            }
        } else if (device instanceof Appliance) {
            Appliance app = (Appliance) device;
            int maxLevelIndex = (app.getPowerLevels() != null) ? app.getPowerLevels().length - 1 : 0;
            maxLevelIndex = Math.max(0, maxLevelIndex);
            level = readIntegerInput("Enter power level index (0 to " + maxLevelIndex + ", or -1 for default 0): ");
            if (level != -1 && (level < 0 || level > maxLevelIndex)) {
                System.out.println("Invalid power level index. Using default (0).");
                level = -1;
            }
        }

        // Critical Device Check - Based on Role
        boolean proceed = true;
        if (device.isCritical()) {
            if (isAdmin) { // Only Admin can potentially turn on critical
                System.out.print("WARNING: Critical device. Enter Admin Password to confirm turning ON: ");
                String confirmPassword = scanner.nextLine();
                // *** Password Check Required for Admin turning ON Critical Device ***
                if (!manage.getAdminPassword().equals(confirmPassword)) {
                    System.out.println("Password incorrect. Turn ON cancelled.");
                    proceed = false;
                }
            } else { // User cannot turn on critical device
                System.out.println("Error: Normal users cannot turn on critical devices.");
                proceed = false;
            }
        }

        if (!proceed) {
            return; // Stop if check failed
        }

        // Attempt to Turn On via Management System
        int result = manage.turnOnDevice(device, level);

        // Handle Turn On Result
        switch (result) {
            case 1: // Success
                System.out.println("Device ID " + deviceId + " turned ON successfully.");
                break;
            case 0: // Already ON
                System.out.println("Device ID " + deviceId + " is already ON.");
                break;
            case -1: // Power Limit Exceeded
                System.out.println("Cannot turn on Device ID " + deviceId + ": System power limit exceeded.");
                boolean addToPowerWait = readYesNoInput("Add device to power waiting list? (yes/no): ");
                if (addToPowerWait) {
                    if (manage.addDeviceToPowerWaitingList(device)) {
                        System.out.println("Device added to power waiting list (Status: Standby).");
                    } else {
                        System.out.println("Failed to add device to power waiting list.");
                    }
                }
                break;
            case -2: // Noisy Device at Night
                System.out.println("Cannot turn on Device ID " + deviceId + ": Noisy appliance during Night time.");
                // Admin override option requires password only if device is also critical
                boolean allowOverrideAttempt = false;
                if (isAdmin) {
                    System.out.println("Admin options:");
                    System.out.println("  1. Add to Day waiting list");
                    System.out.println("  2. Turn ON anyway (override safety)");
                    System.out.println("  3. Cancel");
                    int noisyChoiceAdmin = readIntegerInput("Choose action: ");
                    if (noisyChoiceAdmin == 1) {
                        if (manage.addDeviceToDayWaitingList(device)) {
                            System.out.println("Device added to Day waiting list (Status: Standby).");
                        } else {
                            System.out.println("Failed to add device to day waiting list.");
                        }
                    } else if (noisyChoiceAdmin == 2) {
                        allowOverrideAttempt = true; // Admin wants to try override
                    } else {
                        System.out.println("Turn ON cancelled.");
                    }
                } else { // Normal User
                    boolean addToDayWait = readYesNoInput("Add device to Day waiting list? (yes/no): ");
                    if (addToDayWait) {
                        if (manage.addDeviceToDayWaitingList(device)) {
                            System.out.println("Device added to Day waiting list (Status: Standby).");
                        } else {
                            System.out.println("Failed to add device to day waiting list.");
                        }
                    } else {
                        System.out.println("Turn ON cancelled.");
                    }
                }

                // Handle override attempt if Admin chose it
                if (allowOverrideAttempt) {
                    System.out.println("Admin Override: Turning on noisy device at night...");
                    boolean criticalOverrideOk = true;
                    if (device.isCritical()) { // Check password ONLY if critical during override
                        System.out.print("Device is critical. Enter Admin Password to confirm override: ");
                        String confirmPassword = scanner.nextLine();
                        // *** Password Check Required for Admin overriding Critical Device ***
                        if (!manage.getAdminPassword().equals(confirmPassword)) {
                            System.out.println("Password incorrect. Override cancelled.");
                            criticalOverrideOk = false;
                        }
                    }
                    if (criticalOverrideOk) {
                        // Directly call device's turnOn (Bypasses ManagementSystem rules)
                        int targetLevel = (level == -1) ? ((device instanceof Appliance) ? 0 : 100) : level;
                        if (device instanceof Appliance) {
                            ((Appliance) device).turnOn(targetLevel);
                        } else if (device instanceof Light) {
                            ((Light) device).turnOn(targetLevel);
                        } else {
                            device.turnOn();
                        }
                        System.out.println("Device ID " + deviceId + " turned ON via override.");
                    }
                }
                break;
            case -3: // Error
            default:
                System.out.println("An unexpected error occurred while trying to turn on Device ID " + deviceId + ".");
                break;
        }
    }

    /*
     * Handles turning off a device. Requires Admin password for critical devices.
     * This method is called by both Admins and Users.
     */
    private static void handleTurnOffDevice() { // Removed isAdmin parameter
        int deviceId = readIntegerInput("Enter the ID of the device to turn OFF: ");
        Room[] foundInRoom = new Room[1];
        Device device = manage.searchDeviceByIdGlobal(deviceId, foundInRoom);

        if (device == null) {
            System.out.println("Device with ID " + deviceId + " not found.");
            return;
        }

        // Critical Device Check - Always requires Admin password
        boolean proceed = true;
        if (device.isCritical()) {
            System.out.print("WARNING: This is a critical device. Enter Admin Password to confirm turning OFF: ");
            String confirmPassword = scanner.nextLine();
            // *** Password Check Required for Turning OFF Critical Device ***
            if (!manage.getAdminPassword().equals(confirmPassword)) {
                System.out.println("Password incorrect. Turn OFF cancelled.");
                proceed = false;
            }
        }
        // Optional: Add simple confirmation for non-critical devices?
        // else {
        // proceed = readYesNoInput("Are you sure you want to turn off device " +
        // deviceId + "? (yes/no):");
        // if (!proceed) System.out.println("Turn OFF cancelled.");
        // }

        if (!proceed) {
            return; // Stop if check failed or user cancelled
        }

        // Attempt to Turn Off via Management System
        if (manage.turnOffDevice(device)) {
            System.out.println("Device ID " + deviceId + " turned OFF successfully.");
        } else {
            System.out.println("Device ID " + deviceId + " was already OFF or could not be turned off.");
        }
    }

    /*
     * Handles setting the system time mode (Day/Night).
     * Critical device turn-offs triggered by this require Admin password via
     * handleTurnOffDevice.
     * The 'isAdmin' parameter provides context for Admin-specific override options
     * if any were needed.
     */
    private static void handleSetTimeMode(boolean isAdmin) { // Keep isAdmin for context if needed later
        System.out.println("Current time mode is: " + (manage.isDayTime() ? "Day" : "Night"));
        System.out.println("Select new Time Mode:");
        System.out.println("  1. Day");
        System.out.println("  2. Night");
        int choice = readIntegerInput("Enter choice: ");

        if (choice == 1) { // Set to Day
            if (!manage.isDayTime()) {
                boolean didSwitch = manage.setDayTime(); // Processes Day waiting list
                System.out.println("Time mode set to Day.");
                if (didSwitch) { // Ask about lights only if switched
                    boolean turnOffLights = readYesNoInput(
                            "It's now Day time. Turn off all lights (critical lights require Admin password)? (yes/no): ");
                    if (turnOffLights) {
                        // Call the bulk turn off method; critical checks happen internally
                        if (manage.turnOffAllLights()) {
                            System.out
                                    .println("Attempted to turn off all lights (check critical device confirmations).");
                        } else {
                            System.out.println("Issue turning off lights (some may be off/failed).");
                        }
                    }
                }
            } else {
                System.out.println("System is already in Day mode.");
            }
        } else if (choice == 2) { // Set to Night
            if (manage.isDayTime()) {
                ArrayList<Device> runningNoisyDevices = manage.setNightTime(); // Sets day=false
                System.out.println("Time mode set to Night.");

                if (!runningNoisyDevices.isEmpty()) {
                    System.out.println("WARNING: The following noisy appliances are currently running:");
                    ArrayList<Device> noisyCopy = new ArrayList<>(runningNoisyDevices); // Iterate safely
                    for (Device noisyDevice : noisyCopy) {
                        if (noisyDevice.getStatus() != 1)
                            continue; // Check if still running

                        System.out.println("  - " + noisyDevice.getName() + " (ID: " + noisyDevice.getId()
                                + ") in Room " + findRoomCodeForDevice(noisyDevice.getId()));
                        boolean turnOff = readYesNoInput("Turn off this device? (yes/no): ");
                        if (turnOff) {
                            // Delegate to the standard turn off handler which requires Admin pass for
                            // critical
                            System.out.println("Please confirm the ID of the device to turn off.");
                            handleTurnOffDevice(); // Critical check happens here
                        } else {
                            System.out.println("Device ID " + noisyDevice.getId() + " remains ON.");
                        }
                    }
                } else {
                    System.out.println("No noisy appliances are currently running.");
                }
            } else {
                System.out.println("System is already in Night mode.");
            }
        } else {
            System.out.println("Invalid choice. Time mode unchanged.");
        }
    }

    /*
     * Handles setting the system-wide power mode (Admin only action).
     */
    private static void handleSetPowerMode() {
        System.out.println("Select Power Mode:");
        System.out.println("  1. Low (" + ManagementSystem.POWER_MODE_LOW + "W)");
        System.out.println("  2. Normal (" + ManagementSystem.POWER_MODE_NORMAL + "W)");
        System.out.println("  3. High (" + ManagementSystem.POWER_MODE_HIGH + "W)");
        int choice = readIntegerInput("Enter choice: ");

        double selectedMode;
        String modeName;

        switch (choice) {
            case 1:
                selectedMode = ManagementSystem.POWER_MODE_LOW;
                modeName = "Low";
                break;
            case 3:
                selectedMode = ManagementSystem.POWER_MODE_HIGH;
                modeName = "High";
                break;
            case 2:
            default: // Default to Normal
                selectedMode = ManagementSystem.POWER_MODE_NORMAL;
                modeName = "Normal";
                if (choice != 2)
                    System.out.println("Invalid choice, defaulting to Normal mode.");
                break;
        }
        manage.setPowerMode(selectedMode);
        System.out.println("System power mode set to " + modeName + " (" + selectedMode + "W).");
    }

    /*
     * Handles shutting down devices in one room or all rooms.
     * Critical device turn-offs triggered by this require Admin password via
     * handleTurnOffDevice.
     * The 'isAdmin' parameter is kept for potential future role-specific logic, but
     * not used for passwords here.
     */
    private static void handleSystemShutdown(boolean isAdmin) { // Keep isAdmin for context
        System.out.print("Enter Room Code to shut down, or 'ALL' for global shutdown: ");
        String target = scanner.nextLine().trim();
        if (target.isEmpty()) {
            System.out.println("Invalid target specified.");
            return;
        }

        // Use only yes/no confirmation for the overall shutdown action
        boolean confirm = readYesNoInput(
                "Are you sure you want to proceed with shutdown (Target: " + target + ")? (yes/no):");
        if (!confirm) {
            System.out.println("Shutdown cancelled.");
            return;
        }

        // Execute Shutdown
        boolean result = false;
        System.out.println("Initiating shutdown process..."); // Inform user
        if ("ALL".equalsIgnoreCase(target)) {
            result = manage.shutDownAllDevices(); // Critical checks happen internally
            if (result) {
                System.out.println("Global shutdown command processed.");
            } else {
                System.out.println("Global shutdown encountered issues or no devices were on/turnable off.");
            }
        } else {
            Room roomToShutDown = manage.searchRoomByCode(target);
            if (roomToShutDown != null) {
                result = manage.shutDownOneRoom(roomToShutDown); // Critical checks happen internally
                if (result) {
                    System.out.println("Room shutdown command processed for room '" + target + "'.");
                } else {
                    System.out.println("Room shutdown command for room '" + target
                            + "' encountered issues or no devices were on/turnable off.");
                }
            } else {
                System.out.println("Error: Room with code '" + target + "' not found.");
            }
        }

        // Always report potential critical device persistence
        System.out.println("Note: Critical devices require Admin password confirmation if they were not turned off.");
    }

    // =======================================
    // ==== SHARED DISPLAY/UTILITY METHODS ===
    // =======================================

    /*
     * Helper method to find the room code for a given device ID.
     */
    private static String findRoomCodeForDevice(int deviceId) {
        Room[] roomHolder = new Room[1];
        manage.searchDeviceByIdGlobal(deviceId, roomHolder);
        if (roomHolder[0] != null) {
            return roomHolder[0].getCode();
        }
        return "Unknown";
    }

    /*
     * Handles displaying the total current power consumption versus the maximum
     * allowed.
     */
    private static void handleDisplayTotalPower() {
        double totalPower = manage.calculateTotalCurrentConsumption();
        double maxPower = manage.getMaxAllowedPower();
        System.out.printf("\n--- System Power Status ---\n");
        System.out.printf("Current Total Consumption: %.2f Watts\n", totalPower);
        System.out.printf("Maximum Allowed Power:     %.2f Watts\n", maxPower);
        System.out.printf("Available Power:           %.2f Watts\n", maxPower - totalPower);
        System.out.printf("---------------------------\n");
    }

    /*
     * Handles displaying the devices currently in the Day and Power waiting lists.
     */
    private static void handleDisplayWaitingLists() {
        ArrayList<Device> dayList = manage.getWaitingListDay();
        ArrayList<Device> powerList = manage.getWaitingListPower();

        System.out.println("\n--- Waiting Lists ---");

        System.out.println("Waiting for Day Time (" + dayList.size() + " devices):");
        if (dayList.isEmpty()) {
            System.out.println("  (None)");
        } else {
            for (Device device : dayList) {
                System.out.println("  - ID: " + device.getId() + ", Name: " + device.getName() + " (Room: "
                        + findRoomCodeForDevice(device.getId()) + ")");
            }
        }

        System.out.println("\nWaiting for Power (" + powerList.size() + " devices):");
        if (powerList.isEmpty()) {
            System.out.println("  (None)");
        } else {
            for (Device device : powerList) {
                System.out.println("  - ID: " + device.getId() + ", Name: " + device.getName() + " (Room: "
                        + findRoomCodeForDevice(device.getId()) + ")");
            }
        }
        System.out.println("---------------------");
    }

    /*
     * Reads an integer input from the console with basic validation.
     */
    private static int readIntegerInput(String prompt) {
        int input = -1;
        while (true) {
            System.out.print(prompt);
            if (scanner.hasNextInt()) {
                input = scanner.nextInt();
                scanner.nextLine(); // Consume newline
                return input;
            } else {
                System.out.println("Invalid input. Please enter a whole number.");
                scanner.nextLine(); // Consume invalid input
            }
        }
    }

    /*
     * Reads a double input from the console with basic validation.
     */
    private static double readDoubleInput(String prompt) {
        double input = -1.0;
        while (true) {
            System.out.print(prompt);
            if (scanner.hasNextDouble()) {
                input = scanner.nextDouble();
                scanner.nextLine(); // Consume newline
                if (input <= 0 && prompt.toLowerCase().contains("power")) {
                    System.out.println("Power consumption must be positive.");
                } else {
                    return input;
                }
            } else {
                System.out.println("Invalid input. Please enter a number (e.g., 50.0 or 50).");
                scanner.nextLine(); // Consume invalid input
            }
        }
    }

    /*
     * Reads a "yes" or "no" input from the console, case-insensitive.
     */
    private static boolean readYesNoInput(String prompt) {
        while (true) {
            System.out.print(prompt + " ");
            String input = scanner.nextLine().trim().toLowerCase();
            if (input.equals("yes") || input.equals("y")) {
                return true;
            } else if (input.equals("no") || input.equals("n")) {
                return false;
            } else {
                System.out.println("Invalid input. Please enter 'yes' or 'no'.");
            }
        }
    }

}