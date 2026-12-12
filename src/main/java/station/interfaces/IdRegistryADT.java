package station.interfaces;

/**
 * Defines the operations for maintaining a registry of unique wagon IDs.
 *
 * <p>
 * Once an ID is registered, it remains in the registry for the lifetime of the
 * registry, even if the corresponding wagon leaves the station.
 * </p>
 *
 * <p>
 * The registry does not allow duplicate or non-positive IDs.
 * </p>
 */
public interface IdRegistryADT {

    /**
     * Registers a new wagon ID if it has not been registered before.
     *
     * @param id the wagon ID to register; must be positive
     * @return true if the ID was successfully registered; false if the ID
     *         already exists
     * @throws IllegalArgumentException if id is not positive
     */
    boolean register(long id);

    /**
     * Checks whether a wagon ID has already been registered.
     *
     * @param id the wagon ID to search for
     * @return true if the ID exists in the registry; false otherwise
     */
    boolean contains(long id);

    /**
     * Returns the number of unique IDs currently stored in the registry.
     *
     * @return the number of registered IDs
     */
    int size();
}
