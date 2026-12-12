
package station.model;

/**
 * Represents the result of finding a wagon within a station section.
 *
 * <p>
 * The result contains a snapshot of the wagon's ID, weight,
 * position, and the section in which it was found. All fields
 * are immutable after construction.
 * </p>
 */
public class WagonSearchResult {

    /**
     * Identifies the station section containing the wagon.
     */
    public enum Section {

        /** The input queue. */
        INPUT_QUEUE,

        /** The siding stack. */
        SIDING_STACK,

        /** The output queue. */
        OUTPUT_QUEUE
    }

    private final long id;
    private final long weight;
    private final int position;
    private final Section section;

    /**
     * Creates a search result with the specified wagon information.
     *
     * @param id       the positive ID of the wagon
     * @param weight   the positive weight of the wagon
     * @param position the one-based position of the wagon in its section
     * @param section  the station section containing the wagon
     * @throws IllegalArgumentException if id, weight, or position
     *                                  is not positive
     * @throws NullPointerException     if section is null
     */
    public WagonSearchResult(
            long id,
            long weight,
            int position,
            Section section) {

        if (id <= 0) {
            throw new IllegalArgumentException("Wagon ID must be positive.");
        }

        if (weight <= 0) {
            throw new IllegalArgumentException("Wagon weight must be positive.");
        }

        if (position <= 0) {
            throw new IllegalArgumentException("Position must be positive.");
        }

        if (section == null) {
            throw new NullPointerException("Section must not be null.");
        }

        this.id = id;
        this.weight = weight;
        this.position = position;
        this.section = section;
    }

    /**
     * Returns the ID of the found wagon.
     *
     * @return the wagon ID
     */
    public long getId() {
        return id;
    }

    /**
     * Returns the weight of the found wagon.
     *
     * @return the wagon weight
     */
    public long getWeight() {
        return weight;
    }

    /**
     * Returns the one-based position of the wagon in its section.
     *
     * @return the wagon position
     */
    public int getPosition() {
        return position;
    }

    /**
     * Returns the station section containing the wagon.
     *
     * @return the corresponding station section
     */
    public Section getSection() {
        return section;
    }
}
