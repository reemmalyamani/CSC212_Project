import java.io.File;
import java.io.FileNotFoundException;
import java.util.Scanner;

public class RideSharingSystem implements IRideSharingSystem {

    // indexes
    private IBST<Integer, IRider> ridersById;
    private IBST<String, IBST<Integer, IRider>> ridersByName;
    private IBST<String, IBST<Integer, IRider>> ridersByHomeCity;

    private IBST<Integer, IDriver> driversById;
    private IBST<String, IDriver> driversByPlate;
    private IBST<VehicleType, IBST<Integer, IDriver>> driversByVehicleType;

    private IBST<Integer, IRide> ridesById;
    private IBST<String, IBST<Integer, IRide>> ridesByPickupLocation;
    private IBST<IDateTime, IBST<Integer, IRide>> ridesByPickupTime;

    private int nextRideId;

    public RideSharingSystem() {
        ridersById = new BST<Integer, IRider>();
        ridersByName = new BST<String, IBST<Integer, IRider>>();
        ridersByHomeCity = new BST<String, IBST<Integer, IRider>>();

        driversById = new BST<Integer, IDriver>();
        driversByPlate = new BST<String, IDriver>();
        driversByVehicleType = new BST<VehicleType, IBST<Integer, IDriver>>();

        ridesById = new BST<Integer, IRide>();
        ridesByPickupLocation = new BST<String, IBST<Integer, IRide>>();
        ridesByPickupTime = new BST<IDateTime, IBST<Integer, IRide>>();

        nextRideId = 1;
    }

//reem:

    // helper: add to a BST inside a BST
    private static <K extends Comparable<K>, T> void insertIntoIndex(
            IBST<K, IBST<Integer, T>> index, K outerKey, int id, T data) {
        if (index.findKey(outerKey)) {
            index.retrieve().insert(id, data);
        } else {
            IBST<Integer, T> inner = new BST<Integer, T>();
            inner.insert(id, data);
            index.insert(outerKey, inner);
        }
    }

    // helper: remove from a BST inside a BST (remove the key if the inner BST is empty)
    private static <K extends Comparable<K>, T> void removeFromIndex(
            IBST<K, IBST<Integer, T>> index, K outerKey, int id) {
        if (!index.findKey(outerKey))
            return;
        IBST<Integer, T> inner = index.retrieve();
        inner.removeKey(id);
        if (inner.empty())
            index.removeKey(outerKey);
    }

    // helper: search a BST inside a BST
    private static <K extends Comparable<K>, T> LinkedList<T> searchIndex(
            IBST<K, IBST<Integer, T>> index, K outerKey) {
        if (outerKey == null || !index.findKey(outerKey))
            return new LinkedList<T>();
        return index.retrieve().inOrder();
    }

    public int loadRidersFromCSV(String ridersFilePath) {
        Scanner file;
        try {
            file = new Scanner(new File(ridersFilePath));
        } catch (FileNotFoundException e) {
            return -1;
        }
        int count = 0;
        while (file.hasNextLine()) {
            String[] f = file.nextLine().split(",");
            if (f.length != 5)
                continue;
            try {
                IRider rider = new Rider(Integer.parseInt(f[0].trim()), f[1].trim(),
                        f[2].trim(), f[3].trim(), f[4].trim());
                if (addRider(rider))
                    count++;
            } catch (IllegalArgumentException e) {
                // skip wrong line
            }
        }
        file.close();
        return count;
    }

    public boolean addRider(IRider rider) {
        if (rider == null || ridersById.findKey(rider.getId()))
            return false;
        ridersById.insert(rider.getId(), rider);
        insertIntoIndex(ridersByName, rider.getName(), rider.getId(), rider);
        insertIntoIndex(ridersByHomeCity, rider.getHomeCity(), rider.getId(), rider);
        return true;
    }

    public IRider searchRiderById(int riderId) {
        if (ridersById.findKey(riderId))
            return ridersById.retrieve();
        return null;
    }

    public LinkedList<IRider> searchRidersByName(String fullName) {
        return searchIndex(ridersByName, fullName);
    }

    public LinkedList<IRider> searchRidersByHomeCity(String homeCity) {
        return searchIndex(ridersByHomeCity, homeCity);
    }

    public LinkedList<IRider> getAllRiders() {
        return ridersById.inOrder();
    }

    // remove rider and their rides
    public boolean removeRider(int riderId) {
        IRider rider = searchRiderById(riderId);
        if (rider == null)
            return false;

        // copy schedule to a list because it changes inside the loop
        LinkedList<IRide> rides = rider.getSchedule().inOrder();
        if (!rides.empty()) {
            rides.findFirst();
            while (true) {
                IRide ride = rides.retrieve();
                if (ride instanceof IPrivateRide) {
                    cancelRide(ride.getRideId());
                } else if (ride instanceof ISharedRide) {
                    ISharedRide shared = (ISharedRide) ride;
                    shared.removeParticipantById(riderId);
                    rider.getSchedule().removeKey(ride.getTimeSlot());
                    if (shared.isEmpty())
                        cancelRide(ride.getRideId());
                }
                if (rides.last())
                    break;
                rides.findNext();
            }
        }

        ridersById.removeKey(riderId);
        removeFromIndex(ridersByName, rider.getName(), riderId);
        removeFromIndex(ridersByHomeCity, rider.getHomeCity(), riderId);
        return true;
    }

    // tree statistics

    public int nbKeyCompRiderById(int riderId) {
        return ridersById.nbKeyComp(riderId);
    }

    // helper: get index by name
    private IBST<?, ?> getIndex(IndexName index) {
        switch (index) {
            case RIDERS_BY_ID:             return ridersById;
            case RIDERS_BY_NAME:           return ridersByName;
            case RIDERS_BY_HOME_CITY:      return ridersByHomeCity;
            case DRIVERS_BY_ID:            return driversById;
            case DRIVERS_BY_PLATE:         return driversByPlate;
            case DRIVERS_BY_VEHICLE_TYPE:  return driversByVehicleType;
            case RIDES_BY_ID:              return ridesById;
            case RIDES_BY_PICKUP_LOCATION: return ridesByPickupLocation;
            case RIDES_BY_PICKUP_TIME:     return ridesByPickupTime;
            default:                       return null;
        }
    }

    public int indexSize(IndexName index) {
        IBST<?, ?> bst = getIndex(index);
        return bst == null ? 0 : bst.size();
    }

    public int indexHeight(IndexName index) {
        IBST<?, ?> bst = getIndex(index);
        return bst == null ? 0 : bst.height();
    }
    
//Alanoud:
    

    public int loadDriversFromCSV(String driversFilePath) {
        Scanner file;
        try {
            file = new Scanner(new File(driversFilePath));
        } catch (FileNotFoundException e) {
            return -1;
        }
        int count = 0;
        while (file.hasNextLine()) {
            String[] f = file.nextLine().split(",");
            if (f.length != 5)
                continue;
            try {
                IDriver driver = new Driver(Integer.parseInt(f[0].trim()),
                        f[1].trim(), f[2].trim(), f[3].trim(),
                        VehicleType.valueOf(f[4].trim()));
                if (addDriver(driver))
                    count++;
            } catch (IllegalArgumentException e) {
                // skip wrong line
            }
        }
        file.close();
        return count;
    }

    public boolean addDriver(IDriver driver) {
        if (driver == null || driversById.findKey(driver.getId())
                || driversByPlate.findKey(driver.getVehiclePlate()))
            return false;

        driversById.insert(driver.getId(), driver);
        driversByPlate.insert(driver.getVehiclePlate(), driver);
        insertIntoIndex(driversByVehicleType, driver.getVehicleType(),
                driver.getId(), driver);
        return true;
    }

    public IDriver searchDriverById(int driverId) {
        if (driversById.findKey(driverId))
            return driversById.retrieve();
        return null;
    }

    public LinkedList<IDriver> searchDriversByVehicleType(VehicleType vehicleType) {
        return searchIndex(driversByVehicleType, vehicleType);
    }

    public LinkedList<IDriver> getAllDrivers() {
        return driversById.inOrder();
    }

    // remove driver and their rides
    public boolean removeDriver(int driverId) {
        IDriver driver = searchDriverById(driverId);
        if (driver == null)
            return false;

        // copy schedule to a list because it changes inside the loop
        LinkedList<IRide> rides = driver.getSchedule().inOrder();
        if (!rides.empty()) {
            rides.findFirst();
            while (true) {
                IRide ride = rides.retrieve();
                cancelRide(ride.getRideId());

                if (rides.last())
                    break;
                rides.findNext();
            }
        }

        driversById.removeKey(driverId);
        driversByPlate.removeKey(driver.getVehiclePlate());
        removeFromIndex(driversByVehicleType, driver.getVehicleType(), driverId);
        return true;
    }

    public LinkedList<IDriver> findAvailableDrivers(ITimeSlot timeSlot,
                                                    VehicleType vehicleType) {
        LinkedList<IDriver> result = new LinkedList<IDriver>();

        if (timeSlot == null || vehicleType == null)
            return result;

        LinkedList<IDriver> drivers = searchDriversByVehicleType(vehicleType);

        if (!drivers.empty()) {
            drivers.findFirst();
            while (true) {
                IDriver driver = drivers.retrieve();

                if (!driver.getSchedule().findKey(timeSlot))
                    result.insert(driver);

                if (drivers.last())
                    break;
                drivers.findNext();
            }
        }

        return result;
    }

//Aljohara

@Override
public LinkedList<IRide> searchRidesByPickupLocation(String pickupLocation) {
    return searchIndex(ridesByPickupLocation, pickupLocation);
}

@Override
public LinkedList<IRider> getSharedRideParticipants(int rideId) {
    if (ridesById.findKey(rideId)) {
        IRide ride = ridesById.retrieve();

        if (ride instanceof ISharedRide)
            return ((ISharedRide) ride).getParticipants();
    }

    return new LinkedList<IRider>();
}

@Override
public LinkedList<IRide> getAllRidesAlphabetically() {
    LinkedList<IRide> result = new LinkedList<IRide>();

    LinkedList<IBST<Integer, IRide>> locations =
            ridesByPickupLocation.inOrder();

    if (locations.empty())
        return result;

    locations.findFirst();

    while (true) {
        LinkedList<IRide> rides = locations.retrieve().inOrder();

        if (!rides.empty()) {
            rides.findFirst();

            while (true) {
                result.insert(rides.retrieve());

                if (rides.last())
                    break;

                rides.findNext();
            }
        }

        if (locations.last())
            break;

        locations.findNext();
    }

    return result;
}

@Override
public LinkedList<IRide> searchRidesByPickupTimeRange(
        IDateTime from, IDateTime to) {

    LinkedList<IRide> result = new LinkedList<IRide>();

    if (from == null || to == null || from.compareTo(to) > 0)
        return result;

    LinkedList<IBST<Integer, IRide>> times =
            ridesByPickupTime.rangeSearch(from, to);

    if (times.empty())
        return result;

    times.findFirst();

    while (true) {
        LinkedList<IRide> rides = times.retrieve().inOrder();

        if (!rides.empty()) {
            rides.findFirst();

            while (true) {
                result.insert(rides.retrieve());

                if (rides.last())
                    break;

                rides.findNext();
            }
        }

        if (times.last())
            break;

        times.findNext();
    }

    return result;
}

@Override
public LinkedList<IRide> searchRidesByRiderName(String riderName) {

    BST<Integer, IRide> result = new BST<Integer, IRide>();

    LinkedList<IRider> riders = searchRidersByName(riderName);

    if (riders.empty())
        return result.inOrder();

    riders.findFirst();

    while (true) {
        IRider rider = riders.retrieve();

        LinkedList<IRide> rides = rider.getSchedule().inOrder();

        if (!rides.empty()) {
            rides.findFirst();

            while (true) {
                IRide ride = rides.retrieve();

                result.insert(ride.getRideId(), ride);

                if (rides.last())
                    break;

                rides.findNext();
            }
        }

        if (riders.last())
            break;

        riders.findNext();
    }

    return result.inOrder();
}

@Override
public int schedulePrivateRide(String pickupLocation,
        String dropoffLocation, ITimeSlot timeSlot,
        int riderId, int driverId) {

    IRider rider = searchRiderById(riderId);
    IDriver driver = searchDriverById(driverId);

    if (rider == null || driver == null ||
            pickupLocation == null || dropoffLocation == null ||
            timeSlot == null)
        return -1;

    if (rider.getSchedule().findKey(timeSlot))
        return -1;

    if (driver.getSchedule().findKey(timeSlot))
        return -1;

    int rideId = nextRideId;

    IRide ride = new PrivateRide(rideId, pickupLocation,
            dropoffLocation, timeSlot, rider, driver);

    ridesById.insert(rideId, ride);

    insertIntoIndex(ridesByPickupLocation,
            pickupLocation, rideId, ride);

    insertIntoIndex(ridesByPickupTime,
            timeSlot.getStart(), rideId, ride);

    rider.getSchedule().insert(timeSlot, ride);
    driver.getSchedule().insert(timeSlot, ride);

    nextRideId++;

    return rideId;
}

@Override
public int scheduleSharedRide(String pickupLocation,
        String dropoffLocation, ITimeSlot timeSlot,
        int[] riderIds, int driverId) {

    IDriver driver = searchDriverById(driverId);

    if (driver == null || riderIds == null ||
            riderIds.length < 2 ||
            pickupLocation == null || dropoffLocation == null ||
            timeSlot == null)
        return -1;

    if (driver.getSchedule().findKey(timeSlot))
        return -1;

    IRider[] riders = new IRider[riderIds.length];

    IBST<Integer, IRider> checkedRiders =
            new BST<Integer, IRider>();

    for (int i = 0; i < riderIds.length; i++) {

        riders[i] = searchRiderById(riderIds[i]);

        if (riders[i] == null)
            return -1;

        if (!checkedRiders.insert(riderIds[i], riders[i]))
            return -1;

        if (riders[i].getSchedule().findKey(timeSlot))
            return -1;
    }

    int rideId = nextRideId;

    SharedRide ride = new SharedRide(rideId, pickupLocation,
            dropoffLocation, timeSlot, driver);

    for (int i = 0; i < riders.length; i++) {
        if (!ride.addParticipant(riders[i]))
            return -1;
    }

    ridesById.insert(rideId, ride);

    insertIntoIndex(ridesByPickupLocation,
            pickupLocation, rideId, ride);

    insertIntoIndex(ridesByPickupTime,
            timeSlot.getStart(), rideId, ride);

    driver.getSchedule().insert(timeSlot, ride);

    for (int i = 0; i < riders.length; i++) {
        riders[i].getSchedule().insert(timeSlot, ride);
    }

    nextRideId++;

    return rideId;
}

@Override
public boolean cancelRide(int rideId) {

    if (!ridesById.findKey(rideId))
        return false;

    IRide ride = ridesById.retrieve();

    ITimeSlot timeSlot = ride.getTimeSlot();

    ride.getDriver().getSchedule().removeKey(timeSlot);

    if (ride instanceof IPrivateRide) {

        IRider rider = ((IPrivateRide) ride).getRider();

        rider.getSchedule().removeKey(timeSlot);

    } else if (ride instanceof ISharedRide) {

        LinkedList<IRider> participants =
                ((ISharedRide) ride).getParticipants();

        if (!participants.empty()) {

            participants.findFirst();

            while (true) {

                IRider rider = participants.retrieve();

                rider.getSchedule().removeKey(timeSlot);

                if (participants.last())
                    break;

                participants.findNext();
            }
        }
    }

    removeFromIndex(ridesByPickupLocation,
            ride.getPickupLocation(), rideId);

    removeFromIndex(ridesByPickupTime,
            timeSlot.getStart(), rideId);

    ridesById.removeKey(rideId);

    return true;
}

@Override
public int loadRidesFromCSV(String ridesFilePath) {

    Scanner file;

    try {
        file = new Scanner(new File(ridesFilePath));
    } catch (FileNotFoundException e) {
        return -1;
    }

    int count = 0;

    while (file.hasNextLine()) {

        String[] f = file.nextLine().split(",");

        if (f.length != 7)
            continue;

        try {

            String rideType = f[0].trim();
            String pickupLocation = f[1].trim();

            IDateTime pickupTime =
                    DateTime.parse(f[2].trim());

            IDateTime dropoffTime =
                    DateTime.parse(f[3].trim());

            String dropoffLocation = f[4].trim();

            int driverId = Integer.parseInt(f[5].trim());

            ITimeSlot timeSlot =
                    new TimeSlot(pickupTime, dropoffTime);

            int rideId = -1;

            if (rideType.equalsIgnoreCase("PRIVATE")) {

                int riderId = Integer.parseInt(f[6].trim());

                rideId = schedulePrivateRide(
                        pickupLocation, dropoffLocation,
                        timeSlot, riderId, driverId);

            } else if (rideType.equalsIgnoreCase("SHARED")) {

                String[] riderStrings = f[6].trim().split(";");

                int[] riderIds = new int[riderStrings.length];

                for (int i = 0; i < riderStrings.length; i++) {
                    riderIds[i] =
                            Integer.parseInt(riderStrings[i].trim());
                }

                rideId = scheduleSharedRide(
                        pickupLocation, dropoffLocation,
                        timeSlot, riderIds, driverId);
            }

            if (rideId != -1)
                count++;

        } catch (IllegalArgumentException e) {
            // skip wrong line
        }
    }

    file.close();

    return count;
}

    // Bonus: balance only the three ID indexes after loading.
    public void balanceIdIndexes() {
        ((BST<Integer, IRider>) ridersById).balance();
        ((BST<Integer, IDriver>) driversById).balance();
        ((BST<Integer, IRide>) ridesById).balance();
    }

}

