import java.util.Scanner;

public class Main {
    private static Scanner input = new Scanner(System.in);

    public static void main(String[] args) {
        RideSharingSystem system = new RideSharingSystem();

        // load files
        printLoaded("riders", system.loadRidersFromCSV("riders_100.csv"));
        printLoaded("drivers", system.loadDriversFromCSV("drivers_30.csv"));
        printLoaded("rides", system.loadRidesFromCSV("rides_40.csv"));

        system.balanceIdIndexes();

        int choice;
        do {
            printMenu();
            choice = readInt("Enter your choice: ");

            try {
                switch (choice) {
                    case 1:
                        printList(system.getAllRiders());
                        break;
                    case 2:
                        searchRiderById(system);
                        break;
                    case 3:
                        printList(system.searchRidersByHomeCity(readText("Enter home city: ")));
                        break;
                    case 4:
                        printList(system.getAllRidesAlphabetically());
                        break;
                    case 5:
                        showSchedule(system);
                        break;
                    case 6:
                        showIndexStatistics(system);
                        break;
                    case 7:
                        addRider(system);
                        break;
                    case 8:
                        printList(system.searchRidesByPickupTimeRange(
                                readDateTime("Enter start of range"), readDateTime("Enter end of range")));
                        break;
                    case 9:
                        VehicleType type = readVehicleType();
                        printList(system.findAvailableDrivers(readTimeSlot(), type));
                        break;
                    case 10:
                        addRide(system);
                        break;
                    case 11:
                        printResult(system.cancelRide(readInt("Enter ride ID: ")),
                                "Ride cancelled successfully.", "No ride with this ID.");
                        break;
                    case 12:
                        printResult(system.removeRider(readInt("Enter rider ID: ")),
                                "Rider removed successfully (with their rides).", "No rider with this ID.");
                        break;
                    case 0:
                        System.out.println("Exiting Ride Sharing System...");
                        break;
                    default:
                        System.out.println("Invalid choice. Please select an option from the menu.");
                }
            } catch (IllegalArgumentException e) {
                System.out.println("Invalid input: " + e.getMessage());
            }
        } while (choice != 0);
    }

    private static void printMenu() {
        System.out.println();
        System.out.println("========== Ride Sharing System ==========");
        System.out.println("1. List all riders");
        System.out.println("2. Search for a rider by ID");
        System.out.println("3. Search for riders by home city");
        System.out.println("4. List all rides alphabetically by pickup location");
        System.out.println("5. Show the schedule of a rider or a driver");
        System.out.println("6. Show index statistics");
        System.out.println("7. Add a rider");
        System.out.println("8. List rides in a pickup-time range");
        System.out.println("9. Find available drivers");
        System.out.println("10. Add a ride");
        System.out.println("11. Cancel a ride");
        System.out.println("12. Remove a rider");
        System.out.println("0. Exit");
        System.out.println("=========================================");
    }

    // option 2
    private static void searchRiderById(RideSharingSystem system) {
        int id = readInt("Enter rider ID: ");
        IRider rider = system.searchRiderById(id);
        if (rider == null)
            System.out.println("No rider with this ID.");
        else
            System.out.println(rider);
        System.out.println("Key comparisons: " + system.nbKeyCompRiderById(id));
    }

    // option 5
    private static void showSchedule(RideSharingSystem system) {
        String who = readText("Rider or driver? (R/D): ").toUpperCase();
        IPerson person;
        if (who.equals("R"))
            person = system.searchRiderById(readInt("Enter rider ID: "));
        else if (who.equals("D"))
            person = system.searchDriverById(readInt("Enter driver ID: "));
        else {
            System.out.println("Invalid choice. Please enter R or D.");
            return;
        }

        if (person == null) {
            System.out.println("No person with this ID.");
            return;
        }
        System.out.println(person);
        printList(person.getSchedule().inOrder());
    }

    // option 6
    private static void showIndexStatistics(RideSharingSystem system) {
        System.out.printf("%-26s %6s %8s %12s%n", "Index", "Size", "Height", "Min height");
        IndexName[] indexes = IndexName.values();
        for (int i = 0; i < indexes.length; i++) {
            int size = system.indexSize(indexes[i]);
            System.out.printf("%-26s %6d %8d %12d%n", indexes[i], size,
                    system.indexHeight(indexes[i]), minHeight(size));
        }
    }

    // smallest height = ceil(log2(n + 1))
    private static int minHeight(int n) {
        int h = 0;
        long capacity = 0;
        while (capacity < n) {
            h++;
            capacity = 2 * capacity + 1;
        }
        return h;
    }

    // option 7
    private static void addRider(RideSharingSystem system) {
        int id = readInt("Enter rider ID: ");
        String name = readText("Enter full name: ");
        String email = readText("Enter email: ");
        String phone = readText("Enter phone number (10 digits): ");
        String city = readText("Enter home city: ");

        printResult(system.addRider(new Rider(id, name, email, phone, city)),
                "Rider added successfully.", "Could not add rider: a rider with this ID already exists.");
    }

    // option 10
    private static void addRide(RideSharingSystem system) {
        String type = readText("Enter ride type (PRIVATE or SHARED): ").toUpperCase();
        if (!type.equals("PRIVATE") && !type.equals("SHARED")) {
            System.out.println("Invalid ride type. Please enter PRIVATE or SHARED.");
            return;
        }

        String pickupLocation = readText("Enter pickup location: ");
        String dropoffLocation = readText("Enter drop-off location: ");
        ITimeSlot timeSlot = readTimeSlot();
        int driverId = readInt("Enter driver ID: ");

        int rideId;
        if (type.equals("PRIVATE")) {
            int riderId = readInt("Enter rider ID: ");
            rideId = system.schedulePrivateRide(pickupLocation, dropoffLocation, timeSlot, riderId, driverId);
        } else {
            int count;
            do {
                count = readInt("Enter number of riders (at least 2): ");
                if (count < 2)
                    System.out.println("A shared ride must have at least 2 riders.");
            } while (count < 2);

            int[] riderIds = new int[count];
            for (int i = 0; i < count; i++)
                riderIds[i] = readInt("Enter rider ID " + (i + 1) + ": ");
            rideId = system.scheduleSharedRide(pickupLocation, dropoffLocation, timeSlot, riderIds, driverId);
        }

        if (rideId == -1)
            System.out.println("Could not add ride: check the IDs and that the time slot has no conflict.");
        else
            System.out.println("Ride added successfully. Ride ID: " + rideId);
    }

    // input helpers

    private static String readText(String prompt) {
        System.out.print(prompt);
        return input.nextLine().trim();
    }

    private static int readInt(String prompt) {
        while (true) {
            try {
                return Integer.parseInt(readText(prompt));
            } catch (NumberFormatException e) {
                System.out.println("Invalid number. Please enter an integer.");
            }
        }
    }

    private static VehicleType readVehicleType() {
        while (true) {
            try {
                return VehicleType.valueOf(readText("Enter vehicle type (SEDAN, LUXURY_SEDAN, SUV, VAN): ").toUpperCase());
            } catch (IllegalArgumentException e) {
                System.out.println("Invalid vehicle type. Please try again.");
            }
        }
    }

    private static IDateTime readDateTime(String prompt) {
        while (true) {
            try {
                return DateTime.parse(readText(prompt + " (MM/DD/YYYY HH:MM): "));
            } catch (RuntimeException e) {
                System.out.println("Invalid date or time. Please try again.");
            }
        }
    }

    private static ITimeSlot readTimeSlot() {
        IDateTime start = readDateTime("Enter pickup date/time");
        IDateTime end = readDateTime("Enter drop-off date/time");
        return new TimeSlot(start, end);
    }

    // output helpers

    private static void printLoaded(String what, int count) {
        if (count == -1)
            System.out.println("Could not open the " + what + " file.");
        else
            System.out.println("Loaded " + count + " " + what + ".");
    }

    private static void printResult(boolean ok, String success, String failure) {
        System.out.println(ok ? success : failure);
    }

    private static <T> void printList(LinkedList<T> list) {
        if (list == null || list.empty()) {
            System.out.println("No results found.");
            return;
        }
        list.findFirst();
        while (true) {
            System.out.println(list.retrieve());
            if (list.last())
                break;
            list.findNext();
        }
    }
}
