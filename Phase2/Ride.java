
public abstract class Ride implements IRide {

    protected final int rideId;
    protected final String pickupLocation;
    protected final String dropoffLocation;
    protected final ITimeSlot timeSlot;
    protected final IDriver driver;

    public Ride(int rideId, String pickupLocation,
                String dropoffLocation, ITimeSlot timeSlot,
                IDriver driver) {

        this.rideId = rideId;
        this.pickupLocation = pickupLocation;
        this.dropoffLocation = dropoffLocation;
        this.timeSlot = timeSlot;
        this.driver = driver;
    }

    @Override
    public int getRideId() {
        return rideId;
    }

    @Override
    public String getPickupLocation() {
        return pickupLocation;
    }

    @Override
    public String getDropoffLocation() {
        return dropoffLocation;
    }

    @Override
    public ITimeSlot getTimeSlot() {
        return timeSlot;
    }

    @Override
    public IDriver getDriver() {
        return driver;
    }

    @Override
    public abstract boolean hasRider(int riderId);

    @Override
    public int compareTo(IRide other) {
        return Integer.compare(this.rideId, other.getRideId());
    }

    @Override
    public String toString() {
        return "RideID: " + rideId
                + ", Pickup Location: " + pickupLocation
                + ", Pickup Time: " + timeSlot.getStart().format()
                + ", Drop-off Location: " + dropoffLocation
                + ", Drop-off Time: " + timeSlot.getEnd().format()
                + ", Driver ID: " + (driver == null ? "None" : driver.getId());
    }
}
