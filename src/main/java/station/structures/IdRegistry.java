package station.structures;

import station.interfaces.IdRegistryADT;

/**
 * Maintains a registry of unique wagon IDs using a dynamically resizable array.
 *
 * <p>
 * Registered IDs remain stored for the lifetime of the registry, preventing a
 * wagon ID from being registered more than once.
 * </p>
 *
 * <p>
 * The internal array grows dynamically when its capacity is exhausted.
 * </p>
 */
public class IdRegistry implements IdRegistryADT {
    private static final int DEFAULT_CAPACITY = 10;
    private long[] ids;
    private int size;

    /**
     * Creates an empty ID registry with the default initial capacity.
     */
    public IdRegistry() {
        this.ids = new long[DEFAULT_CAPACITY];
        this.size = 0;
    }

    /**
     * Doubles the internal array capacity when no free positions remain.
     *
     * <p>
     * All previously registered IDs are preserved during expansion.
     * </p>
     *
     * @implNote Runs in O(n) time when resizing is required, where n is
     * the number of registered IDs. Otherwise, it runs in O(1) time.
     * Geometric growth provides amortized O(1) resizing overhead per insertion.
     */
    private void ensureCapacity() {
        if (size < ids.length) {
            return;
        }

        long[] newIds = new long[ids.length * 2];

        for (int i = 0; i < size; i++) {
            newIds[i] = ids[i];
        }

        ids = newIds;
    }

    /**
     * Registers a new wagon ID if it has not been registered before.
     *
     * @param id the wagon ID to register; must be positive
     * @return true if the ID was successfully registered; false if the ID
     *         already exists
     * @throws IllegalArgumentException if id is not positive
     *
     * @implNote Runs in O(n) worst-case time because duplicate detection
     * uses a linear search. Array resizing also takes O(n) time when needed.
     */
    @Override
    public boolean register(long id) {
        if (id <= 0) {
            throw new IllegalArgumentException("id must be positive");
        }

        if (contains(id)) {
            return false;
        }

        ensureCapacity();

        ids[size] = id;
        size++;

        return true;
    }

    /**
     * Checks whether a wagon ID has already been registered.
     *
     * @param id the wagon ID to search for
     * @return true if the ID exists in the registry; false otherwise
     *
     * @implNote Runs in O(n) time in the worst case, where n is the
     * number of registered IDs, because the internal array is searched
     * sequentially.
     */
    @Override
    public boolean contains(long id) {
        for (int i = 0; i < size; i++) {
            if (ids[i] == id) {
                return true;
            }
        }

        return false;
    }

    /**
     * Returns the number of unique IDs currently stored in the registry.
     *
     * @return the number of registered IDs
     */
    @Override
    public int size() {
        return size;
    }
}
