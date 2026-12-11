package station.structures;

public class WagonNode {
    final long id;
    final long weight;
    private WagonNode next;

    // Constructor

    public WagonNode(long id, long weight) {
        if (id <= 0) {
            throw new IllegalArgumentException("Wagon ID must be positive.");
        }

        if (weight <= 0) {
            throw new IllegalArgumentException("Wagon weight must be positive.");
        }

        this.id = id;
        this.weight = weight;
        this.next = null;
    }

    // Getters and Setters

    public long getId() {
        return id;
    }

    public long getWeight() {
        return weight;
    }

    WagonNode getNext() {
        return next;
    }    

    void setNext(WagonNode next) {
        this.next = next;
    }
}
