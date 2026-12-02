public class TimeSlot implements ITimeSlot {
    private final IDateTime start;
    private final IDateTime end;

    //constructor
    public TimeSlot(IDateTime start, IDateTime end) {
        if (start == null || end == null)
            throw new IllegalArgumentException("invalid time slot");

        if (start.compareTo(end) >= 0)
            throw new IllegalArgumentException("end must be after start");

        this.start = start;
        this.end = end;
    }

    //getters
    public IDateTime getStart() {
        return start;
    }

    public IDateTime getEnd() {
        return end;
    }

    public int compareTo(ITimeSlot other) {
        if (end.compareTo(other.getStart()) <= 0)
            return -1;

        if (start.compareTo(other.getEnd()) >= 0)
            return 1;

        return 0;
    }

    public String toString() {
        return start.format() + " - " + end.format();
    }
}
