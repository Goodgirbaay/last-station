package station.structures;

/**
 * Represents a wagon as a node in a singly linked data structure.
 *
 * <p>
 * Each node stores an immutable wagon ID and weight, along with a reference to
 * the next node in the chain. The node's link can be updated by data structures
 * within this package to support insertion, removal, and transfer operations.
 * </p>
 *
 * <p>
 * Wagon IDs and weights must be positive values.
 * </p>
 */
public class WagonNode {

    private final long id;
    private final long weight;
    private WagonNode next;

    /**
     * Creates a wagon node with the specified ID and weight.
     *
     * @param id the unique identifier of the wagon; must be positive
     * @param weight the weight of the wagon; must be positive
     * @throws IllegalArgumentException if id or weight is not positive
     */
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

    /**
     * Returns the unique identifier of this wagon.
     *
     * @return the wagon ID
     */
    public long getId() {
        return id;
    }

    /**
     * Returns the weight of this wagon.
     *
     * @return the wagon weight
     */
    public long getWeight() {
        return weight;
    }

    /**
     * Returns the next node in the linked chain.
     *
     * @return the next wagon node, or null if this node is the last one
     */
    public WagonNode getNext() {
        return next;
    }

    /**
     * Updates the reference to the next node in the linked chain.
     *
     * @param next the next wagon node, or null to detach this node
     */
    void setNext(WagonNode next) {
        this.next = next;
    }
}
