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

}
