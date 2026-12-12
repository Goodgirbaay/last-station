
package station.model;

import java.util.Arrays;

/**
 * Tests the correctness and immutability of StationSnapshot.
 *
 * <p>This test class uses custom assertions and does not require
 * an external testing framework.</p>
 */
public class StationSnapshotTest {

    private static int checks = 0;

    public static void main(String[] args) {
        testValidSnapshot();
        testEmptySnapshot();
        testConstructorDefensiveCopy();
        testGetterDefensiveCopy();
        testInvalidSectionData();
        testInvalidCapacities();
        testInvalidSidingWeight();

        System.out.println(
                "All StationSnapshot tests passed (" + checks + " checks)."
        );
    }

    private static void testValidSnapshot() {
        StationSnapshot snapshot = createValidSnapshot();

        check(
                Arrays.equals(snapshot.getInputIds(), new long[]{1, 2}),
                "Input IDs are incorrect."
        );

        check(
                Arrays.equals(snapshot.getInputWeights(), new long[]{10, 20}),
                "Input weights are incorrect."
        );

        check(
                Arrays.equals(snapshot.getSidingIds(), new long[]{3, 4}),
                "Siding IDs are incorrect."
        );

        check(
                Arrays.equals(snapshot.getSidingWeights(), new long[]{30, 40}),
                "Siding weights are incorrect."
        );

        check(
                Arrays.equals(snapshot.getOutputIds(), new long[]{5}),
                "Output IDs are incorrect."
        );

        check(
                Arrays.equals(snapshot.getOutputWeights(), new long[]{50}),
                "Output weights are incorrect."
        );

        check(snapshot.getSidingMaxWagons() == 3,
                "Maximum siding wagon count is incorrect.");

        check(snapshot.getSidingMaxWeight() == 100,
                "Maximum siding weight is incorrect.");

        check(snapshot.getSidingCurrentWeight() == 70,
                "Current siding weight is incorrect.");

        check(snapshot.getSidingRemainingSlots() == 1,
                "Remaining siding slots are incorrect.");

        check(snapshot.getSidingRemainingWeight() == 30,
                "Remaining siding weight is incorrect.");
    }

    private static void testEmptySnapshot() {
        StationSnapshot snapshot = new StationSnapshot(
                new long[0],
                new long[0],
                new long[0],
                new long[0],
                new long[0],
                new long[0],
                5,
                100,
                0
        );

        check(snapshot.getInputIds().length == 0,
                "Empty input queue should have no IDs.");

        check(snapshot.getSidingIds().length == 0,
                "Empty siding should have no IDs.");

        check(snapshot.getOutputIds().length == 0,
                "Empty output queue should have no IDs.");

        check(snapshot.getSidingCurrentWeight() == 0,
                "Empty siding should have zero current weight.");

        check(snapshot.getSidingRemainingSlots() == 5,
                "Empty siding should have all slots available.");

        check(snapshot.getSidingRemainingWeight() == 100,
                "Empty siding should have all weight capacity available.");
    }

    private static void testConstructorDefensiveCopy() {
        long[] inputIds = {10, 20};
        long[] inputWeights = {100, 200};

        long[] sidingIds = {30};
        long[] sidingWeights = {300};

        long[] outputIds = {40};
        long[] outputWeights = {400};

        StationSnapshot snapshot = new StationSnapshot(
                inputIds,
                inputWeights,
                sidingIds,
                sidingWeights,
                outputIds,
                outputWeights,
                5,
                1000,
                300
        );

        // Modify the original arrays after snapshot construction.
        inputIds[0] = 999;
        inputWeights[0] = 999;

        sidingIds[0] = 999;
        sidingWeights[0] = 999;

        outputIds[0] = 999;
        outputWeights[0] = 999;

        check(
                snapshot.getInputIds()[0] == 10,
                "Snapshot must not be affected by changes to input ID arrays."
        );

        check(
                snapshot.getInputWeights()[0] == 100,
                "Snapshot must not be affected by changes to input weight arrays."
        );

        check(
                snapshot.getSidingIds()[0] == 30,
                "Snapshot must not be affected by changes to siding ID arrays."
        );

        check(
                snapshot.getSidingWeights()[0] == 300,
                "Snapshot must not be affected by changes to siding weight arrays."
        );

        check(
                snapshot.getOutputIds()[0] == 40,
                "Snapshot must not be affected by changes to output ID arrays."
        );

        check(
                snapshot.getOutputWeights()[0] == 400,
                "Snapshot must not be affected by changes to output weight arrays."
        );
    }

    private static void testGetterDefensiveCopy() {
        StationSnapshot snapshot = createValidSnapshot();

        // Modify arrays returned by the getters.
        snapshot.getInputIds()[0] = 999;
        snapshot.getInputWeights()[0] = 999;

        snapshot.getSidingIds()[0] = 999;
        snapshot.getSidingWeights()[0] = 999;

        snapshot.getOutputIds()[0] = 999;
        snapshot.getOutputWeights()[0] = 999;

        check(
                snapshot.getInputIds()[0] == 1,
                "Input ID getter exposes the internal array."
        );

        check(
                snapshot.getInputWeights()[0] == 10,
                "Input weight getter exposes the internal array."
        );

        check(
                snapshot.getSidingIds()[0] == 3,
                "Siding ID getter exposes the internal array."
        );

        check(
                snapshot.getSidingWeights()[0] == 30,
                "Siding weight getter exposes the internal array."
        );

        check(
                snapshot.getOutputIds()[0] == 5,
                "Output ID getter exposes the internal array."
        );

        check(
                snapshot.getOutputWeights()[0] == 50,
                "Output weight getter exposes the internal array."
        );
    }

    private static void testInvalidSectionData() {
        // ID and weight arrays must have matching lengths.
        expectException(
                IllegalArgumentException.class,
                () -> new StationSnapshot(
                        new long[]{1, 2},
                        new long[]{10},
                        new long[0],
                        new long[0],
                        new long[0],
                        new long[0],
                        5, 100, 0
                ),
                "Mismatched input array lengths should be rejected."
        );

        // IDs must be positive.
        expectException(
                IllegalArgumentException.class,
                () -> new StationSnapshot(
                        new long[]{0},
                        new long[]{10},
                        new long[0],
                        new long[0],
                        new long[0],
                        new long[0],
                        5, 100, 0
                ),
                "Zero wagon ID should be rejected."
        );

        // Weights must be positive.
        expectException(
                IllegalArgumentException.class,
                () -> new StationSnapshot(
                        new long[]{1},
                        new long[]{-10},
                        new long[0],
                        new long[0],
                        new long[0],
                        new long[0],
                        5, 100, 0
                ),
                "Negative wagon weight should be rejected."
        );
    }

    private static void testInvalidCapacities() {
        expectException(
                IllegalArgumentException.class,
                () -> new StationSnapshot(
                        new long[0], new long[0],
                        new long[0], new long[0],
                        new long[0], new long[0],
                        0, 100, 0
                ),
                "Zero maximum wagon count should be rejected."
        );

        expectException(
                IllegalArgumentException.class,
                () -> new StationSnapshot(
                        new long[0], new long[0],
                        new long[0], new long[0],
                        new long[0], new long[0],
                        5, 0, 0
                ),
                "Zero maximum siding weight should be rejected."
        );

        expectException(
                IllegalArgumentException.class,
                () -> new StationSnapshot(
                        new long[0], new long[0],
                        new long[]{1, 2}, new long[]{20, 30},
                        new long[0], new long[0],
                        1, 100, 50
                ),
                "Siding count exceeding its capacity should be rejected."
        );

        expectException(
                IllegalArgumentException.class,
                () -> new StationSnapshot(
                        new long[0], new long[0],
                        new long[0], new long[0],
                        new long[0], new long[0],
                        5, 100, -1
                ),
                "Negative current siding weight should be rejected."
        );

        expectException(
                IllegalArgumentException.class,
                () -> new StationSnapshot(
                        new long[0], new long[0],
                        new long[0], new long[0],
                        new long[0], new long[0],
                        5, 100, 101
                ),
                "Current weight exceeding maximum should be rejected."
        );
    }

    private static void testInvalidSidingWeight() {
        // The supplied current weight must match the sum of wagon weights.
        expectException(
                IllegalArgumentException.class,
                () -> new StationSnapshot(
                        new long[0], new long[0],
                        new long[]{1, 2}, new long[]{30, 40},
                        new long[0], new long[0],
                        5, 100, 60
                ),
                "Incorrect current siding weight should be rejected."
        );

        // The sum must not exceed the maximum capacity.
        expectException(
                IllegalArgumentException.class,
                () -> new StationSnapshot(
                        new long[0], new long[0],
                        new long[]{1, 2}, new long[]{60, 50},
                        new long[0], new long[0],
                        5, 100, 110
                ),
                "Siding weight exceeding capacity should be rejected."
        );

        // Verify that weight validation does not silently overflow long.
        expectException(
                IllegalArgumentException.class,
                () -> new StationSnapshot(
                        new long[0], new long[0],
                        new long[]{1, 2},
                        new long[]{Long.MAX_VALUE, 1},
                        new long[0], new long[0],
                        5, Long.MAX_VALUE, Long.MAX_VALUE
                ),
                "Siding weight overflow should be rejected."
        );
    }

    /**
     * Creates a valid snapshot for use in tests.
     *
     * @return a valid station snapshot
     */
    private static StationSnapshot createValidSnapshot() {
        return new StationSnapshot(
                new long[]{1, 2},
                new long[]{10, 20},
                new long[]{3, 4},
                new long[]{30, 40},
                new long[]{5},
                new long[]{50},
                3,
                100,
                70
        );
    }

    /**
     * Verifies a boolean condition.
     *
     * @param condition the condition to evaluate
     * @param message the assertion failure message
     */
    private static void check(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }

        checks++;
    }

    /**
     * Verifies that an operation throws the expected runtime exception.
     *
     * @param expectedType the expected exception class
     * @param action the operation to execute
     * @param message the assertion failure message
     */
    private static void expectException(
            Class<? extends RuntimeException> expectedType,
            Runnable action,
            String message) {

        try {
            action.run();
        } catch (RuntimeException actual) {
            check(
                    expectedType.isInstance(actual),
                    message + " Expected " + expectedType.getSimpleName()
                            + " but got " + actual.getClass().getSimpleName() + "."
            );
            return;
        }

        throw new AssertionError(message + " No exception was thrown.");
    }
}
