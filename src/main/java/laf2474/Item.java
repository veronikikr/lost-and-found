package laf2474;

/**
 * Απλό αντικείμενο που αναπαριστά μια εγγραφή του πίνακα LostAndFound.
 */
public class Item {

    private final int id;
    private final String description;
    private final String finder;
    private final String location;

    public Item(int id, String description, String finder, String location) {
        this.id = id;
        this.description = description;
        this.finder = finder;
        this.location = location;
    }

    public int getId() {
        return id;
    }

    public String getDescription() {
        return description;
    }

    public String getFinder() {
        return finder;
    }

    public String getLocation() {
        return location;
    }

    @Override
    public String toString() {
        return id + " " + description + " " + finder + " " + location;
    }
}
