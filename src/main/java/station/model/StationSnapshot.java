
package station.model;

import java.util.Objects;

/**
 * Represents an immutable snapshot of the railway station state.
 *
 * <p>
 * The snapshot stores the IDs and weights of wagons in all three
 * station sections, along with the current siding capacity information.
 * </p>
 *
 * <p>
 * All wagon information is stored as primitive arrays rather than
 * node references, ensuring that subsequent changes to the station
 * do not affect an existing snapshot.
 * </p>
 */
public class StationSnapshot {
    private final long[] inputIds;
    private final long[] inputWeights;

    private final long[] sidingIds;
    private final long[] sidingWeights;

    private final long[] outputIds;
    private final long[] outputWeights;

    private final int sidingMaxWagons;
    private final long sidingMaxWeight;
    private final long sidingCurrentWeight;

    /**
     * Creates an immutable snapshot of the station's current state.
     *
     * @param inputIds            IDs of wagons in the input queue, from front to
     *                            rear
     * @param inputWeights        weights of wagons in the input queue
     * @param sidingIds           IDs of wagons in the siding stack, from top to
     *                            bottom
     * @param sidingWeights       weights of wagons in the siding stack
     * @param outputIds           IDs of wagons in the output queue, from front to
     *                            rear
     * @param outputWeights       weights of wagons in the output queue
     * @param sidingMaxWagons     maximum number of wagons allowed in the siding
     * @param sidingMaxWeight     maximum combined weight allowed in the siding
     * @param sidingCurrentWeight current combined weight of the siding
     *
     * @throws NullPointerException     if any array is null
     * @throws IllegalArgumentException if array lengths are inconsistent,
     *                                  wagon data is invalid, or siding capacity
     *                                  values are inconsistent
     */
    public StationSnapshot(
            long[] inputIds,
            long[] inputWeights,
            long[] sidingIds,
            long[] sidingWeights,
            long[] outputIds,
            long[] outputWeights,
            int sidingMaxWagons,
            long sidingMaxWeight,
            long sidingCurrentWeight) {

        Objects.requireNonNull(inputIds, "Input IDs must not be null.");
        Objects.requireNonNull(inputWeights, "Input weights must not be null.");
        Objects.requireNonNull(sidingIds, "Siding IDs must not be null.");
        Objects.requireNonNull(sidingWeights, "Siding weights must not be null.");
        Objects.requireNonNull(outputIds, "Output IDs must not be null.");
        Objects.requireNonNull(outputWeights, "Output weights must not be null.");

        validateSection(inputIds, inputWeights, "Input queue");
        validateSection(sidingIds, sidingWeights, "Siding stack");
        validateSection(outputIds, outputWeights, "Output queue");

        if (sidingMaxWagons <= 0) {
            throw new IllegalArgumentException(
                    "Maximum number of siding wagons must be positive.");
        }

        if (sidingMaxWeight <= 0) {
            throw new IllegalArgumentException(
                    "Maximum siding weight must be positive.");
        }

        if (sidingIds.length > sidingMaxWagons) {
            throw new IllegalArgumentException(
                    "Siding wagon count exceeds its maximum capacity.");
        }

        if (sidingCurrentWeight < 0 ||
                sidingCurrentWeight > sidingMaxWeight) {
            throw new IllegalArgumentException(
                    "Current siding weight is outside the allowed capacity.");
        }

        long calculatedWeight = 0;

        for (long weight : sidingWeights) {
            if (weight > sidingMaxWeight - calculatedWeight) {
                throw new IllegalArgumentException(
                        "Siding wagon weights exceed the maximum capacity.");
            }

            calculatedWeight += weight;
        }

        if (calculatedWeight != sidingCurrentWeight) {
            throw new IllegalArgumentException(
                    "Current siding weight does not match the wagon weights.");
        }

        this.inputIds = inputIds.clone();
        this.inputWeights = inputWeights.clone();

        this.sidingIds = sidingIds.clone();
        this.sidingWeights = sidingWeights.clone();

        this.outputIds = outputIds.clone();
        this.outputWeights = outputWeights.clone();

        this.sidingMaxWagons = sidingMaxWagons;
        this.sidingMaxWeight = sidingMaxWeight;
        this.sidingCurrentWeight = sidingCurrentWeight;
    }

    /**
     * Validates the IDs and weights of a station section.
     *
     * @param ids         wagon IDs in the section
     * @param weights     corresponding wagon weights
     * @param sectionName name of the section being validated
     * @throws IllegalArgumentException if array lengths differ or
     *                                  any ID or weight is not positive
     */
    private static void validateSection(
            long[] ids,
            long[] weights,
            String sectionName) {

        if (ids.length != weights.length) {
            throw new IllegalArgumentException(
                    sectionName + ": ID and weight array lengths must match.");
        }

        for (int i = 0; i < ids.length; i++) {
            if (ids[i] <= 0) {
                throw new IllegalArgumentException(
                        sectionName + ": Wagon IDs must be positive.");
            }

            if (weights[i] <= 0) {
                throw new IllegalArgumentException(
                        sectionName + ": Wagon weights must be positive.");
            }
        }
    }

    /**
     * Returns a copy of the wagon IDs in the input queue,
     * ordered from front to rear.
     *
     * @return a copy of the input queue IDs
     */
    public long[] getInputIds() {
        return inputIds.clone();
    }

    /**
     * Returns a copy of the wagon weights in the input queue,
     * ordered from front to rear.
     *
     * @return a copy of the input queue weights
     */
    public long[] getInputWeights() {
        return inputWeights.clone();
    }

    /**
     * Returns a copy of the wagon IDs in the siding stack,
     * ordered from top to bottom.
     *
     * @return a copy of the siding stack IDs
     */
    public long[] getSidingIds() {
        return sidingIds.clone();
    }

    /**
     * Returns a copy of the wagon weights in the siding stack,
     * ordered from top to bottom.
     *
     * @return a copy of the siding stack weights
     */
    public long[] getSidingWeights() {
        return sidingWeights.clone();
    }

    /**
     * Returns a copy of the wagon IDs in the output queue,
     * ordered from front to rear.
     *
     * @return a copy of the output queue IDs
     */
    public long[] getOutputIds() {
        return outputIds.clone();
    }

    /**
     * Returns a copy of the wagon weights in the output queue,
     * ordered from front to rear.
     *
     * @return a copy of the output queue weights
     */
    public long[] getOutputWeights() {
        return outputWeights.clone();
    }

    /**
     * Returns the maximum number of wagons allowed in the siding.
     *
     * @return the maximum siding wagon count
     */
    public int getSidingMaxWagons() {
        return sidingMaxWagons;
    }

    /**
     * Returns the maximum combined weight allowed in the siding.
     *
     * @return the maximum siding weight
     */
    public long getSidingMaxWeight() {
        return sidingMaxWeight;
    }

    /**
     * Returns the current combined weight of the siding.
     *
     * @return the current siding weight
     */
    public long getSidingCurrentWeight() {
        return sidingCurrentWeight;
    }

    /**
     * Returns the number of additional wagons that can fit in the siding.
     *
     * @return the remaining number of wagon slots
     */
    public int getSidingRemainingSlots() {
        return sidingMaxWagons - sidingIds.length;
    }

    /**
     * Returns the remaining weight capacity of the siding.
     *
     * @return the remaining weight capacity
     */
    public long getSidingRemainingWeight() {
        return sidingMaxWeight - sidingCurrentWeight;
    }

}
