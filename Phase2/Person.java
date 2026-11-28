public abstract class Person implements IPerson {
    private final int id;
    private final String name;
    private String phoneNumber;
    private IBST<ITimeSlot, IRide> schedule;

    //constructor
    public Person(int id, String name, String phoneNumber) {
        if (name == null || name.trim().isEmpty())
            throw new IllegalArgumentException("name must not be empty");
        this.id = id;
        this.name = name.trim();
        setPhoneNumber(phoneNumber);
        schedule = new BST<ITimeSlot, IRide>();
    }

    //getters
    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    // edge case of phone number
    public void setPhoneNumber(String phoneNumber) {
        if (phoneNumber == null || phoneNumber.length() != 10)
            throw new IllegalArgumentException("the phone must have exactly 10 digits");
        for (int i = 0; i < 10; i++) {
            char c = phoneNumber.charAt(i);
            if (c < '0' || c > '9')
                throw new IllegalArgumentException("the phone must have digits only");
        }
        this.phoneNumber = phoneNumber;
    }

    public IBST<ITimeSlot, IRide> getSchedule() {
        return schedule;
    }

    public String toString() {
        return id + " | " + name + " | " + phoneNumber;
    }
}
