public class Rider extends Person implements IRider {
    private final String email;
    private final String homeCity;

    //constructor
    public Rider(int id, String name, String email, String phoneNumber, String homeCity) {
        super(id, name, phoneNumber);
        if (email == null || email.trim().isEmpty())
            throw new IllegalArgumentException("email must not be empty");
        if (homeCity == null || homeCity.trim().isEmpty())
            throw new IllegalArgumentException("home city must not be empty");
        this.email = email.trim();
        this.homeCity = homeCity.trim();
    }

    //getters
    public String getEmail() {
        return email;
    }

    public String getHomeCity() {
        return homeCity;
    }

    // compare by id
    public int compareTo(IRider other) {
        return Integer.compare(getId(), other.getId());
    }

    public String toString() {
        return "Rider " + super.toString() + " | " + email + " | " + homeCity;
    }
}
