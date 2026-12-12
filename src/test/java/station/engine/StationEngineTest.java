
package station.engine;

import java.util.Arrays;

import station.model.StationSnapshot;
import station.model.WagonSearchResult;
import station.model.WagonSearchResult.Section;

/**
 * Tests the integrated behavior of StationEngine.
 *
 * <p>The tests cover wagon registration, transfers between station sections,
 * capacity constraints, searching, event logging, and snapshot isolation.</p>
 *
 * <p>This test class uses custom assertions and does not require
 * an external testing framework.</p>
 */
public class StationEngineTest {

    private static int checks = 0;

    public static void main(String[] args) {
        testInitialState();
        testEnqueueAndRegistry();
        testInvalidEnqueue();
        testPushCountCapacity();
        testPushWeightCapacity();
        testEmptyOperations();
        testBypassWithFullStack();
        testFindAcrossSections();
        testPopAndDequeueOrder();
        testSnapshotIsolation();
        testRejectCommand();
        testShutdown();

        System.out.println(
                "All StationEngine tests passed (" + checks + " checks)."
        );
    }

    private static void testInitialState() {
        StationEngine engine = new StationEngine(3, 100);

        StationSnapshot snapshot = engine.getSnapshot();

        check(snapshot.getInputIds().length == 0,
                "Initial input queue should be empty.");

        check(snapshot.getSidingIds().length == 0,
                "Initial siding stack should be empty.");

        check(snapshot.getOutputIds().length == 0,
                "Initial output queue should be empty.");

        check(snapshot.getSidingMaxWagons() == 3,
                "Maximum siding wagon count is incorrect.");

        check(snapshot.getSidingMaxWeight() == 100,
                "Maximum siding weight is incorrect.");

        check(snapshot.getSidingCurrentWeight() == 0,
                "Initial siding weight should be zero.");

        check(snapshot.getSidingRemainingSlots() == 3,
                "Initial remaining slots are incorrect.");

        check(snapshot.getSidingRemainingWeight() == 100,
                "Initial remaining weight is incorrect.");

        check(engine.getEventLog().isEmpty(),
                "Initial event log should be empty.");
    }

    private static void testEnqueueAndRegistry() {
        StationEngine engine = new StationEngine(2, 100);

        // A wagon heavier than the siding limit is still allowed in the input queue.
        check(engine.enqueue(101, 150),
                "ENQ should accept a wagon heavier than the siding limit.");

        check(engine.enqueue(102, 50),
                "ENQ should accept a valid new wagon.");

        check(engine.getSnapshot().getInputIds().length == 2,
                "Input queue should contain two wagons.");

        check(engine.getSnapshot().getInputWeights()[0] == 150,
                "Input queue should preserve the wagon weight.");

        check(!engine.enqueue(101, 20),
                "Duplicate wagon ID should be rejected.");

        check(engine.getSnapshot().getInputIds().length == 2,
                "Duplicate registration must not add another wagon.");

        check(engine.getEventLog().equals("AAF"),
                "Unexpected event log after registration tests.");

        check(engine.enqueue(103, 75),
                "A new unique ID should still be accepted.");

        check(engine.getSnapshot().getInputIds().length == 3,
                "Input queue should contain three wagons.");

        check(engine.getEventLog().equals("AAFA"),
                "Successful registration should append event A.");
    }

    private static void testInvalidEnqueue() {
        StationEngine engine = new StationEngine(3, 100);

        check(!engine.enqueue(0, 10),
                "Zero ID should be rejected.");

        check(!engine.enqueue(-1, 10),
                "Negative ID should be rejected.");

        check(!engine.enqueue(10, 0),
                "Zero weight should be rejected.");

        check(!engine.enqueue(11, -5),
                "Negative weight should be rejected.");

        check(engine.getSnapshot().getInputIds().length == 0,
                "Invalid ENQ operations must not modify the input queue.");

        check(engine.getEventLog().equals("FFFF"),
                "Each invalid ENQ should generate exactly one F.");
    }

    private static void testPushCountCapacity() {
        StationEngine engine = new StationEngine(1, 100);

        engine.enqueue(201, 30);
        engine.enqueue(202, 30);

        check(engine.push(),
                "First PUSH should succeed.");

        check(!engine.push(),
                "Second PUSH should fail because the wagon count limit is reached.");

        StationSnapshot snapshot = engine.getSnapshot();

        check(
                Arrays.equals(snapshot.getInputIds(), new long[]{202}),
                "Failed PUSH must leave the second wagon in the input queue."
        );

        check(
                Arrays.equals(snapshot.getSidingIds(), new long[]{201}),
                "The first wagon should remain in the siding."
        );

        check(snapshot.getSidingCurrentWeight() == 30,
                "Siding weight is incorrect after count-capacity rejection.");

        check(engine.getEventLog().equals("AABF"),
                "Unexpected event log after count-capacity test.");
    }

    private static void testPushWeightCapacity() {
        StationEngine engine = new StationEngine(5, 100);

        engine.enqueue(301, 60);
        engine.enqueue(302, 41);

        check(engine.push(),
                "First PUSH should succeed.");

        check(!engine.push(),
                "Second PUSH should fail because the weight limit would be exceeded.");

        StationSnapshot snapshot = engine.getSnapshot();

        check(
                Arrays.equals(snapshot.getInputIds(), new long[]{302}),
                "Failed weight check must preserve the input wagon."
        );

        check(
                Arrays.equals(snapshot.getSidingIds(), new long[]{301}),
                "First wagon should remain in the siding."
        );

        check(snapshot.getSidingCurrentWeight() == 60,
                "Siding weight should remain 60.");

        check(snapshot.getSidingRemainingWeight() == 40,
                "Remaining weight capacity should be 40.");

        check(engine.getEventLog().equals("AABF"),
                "Unexpected event log after weight-capacity test.");
    }

    private static void testEmptyOperations() {
        StationEngine engine = new StationEngine(3, 100);

        check(!engine.push(),
                "PUSH on an empty input queue should fail.");

        check(!engine.pop(),
                "POP on an empty siding should fail.");

        check(!engine.bypass(),
                "BYPASS on an empty input queue should fail.");

        check(!engine.dequeue(),
                "DEQ on an empty output queue should fail.");

        check(engine.getEventLog().equals("FFFF"),
                "Each failed operation should generate exactly one F.");

        StationSnapshot snapshot = engine.getSnapshot();

        check(snapshot.getInputIds().length == 0,
                "Empty operations must not modify the input queue.");

        check(snapshot.getSidingIds().length == 0,
                "Empty operations must not modify the siding.");

        check(snapshot.getOutputIds().length == 0,
                "Empty operations must not modify the output queue.");
    }

    private static void testBypassWithFullStack() {
        StationEngine engine = new StationEngine(1, 100);

        engine.enqueue(401, 20);
        engine.enqueue(402, 30);

        check(engine.push(),
                "PUSH should succeed.");

        check(engine.bypass(),
                "BYPASS should succeed even when the siding is full.");

        StationSnapshot snapshot = engine.getSnapshot();

        check(
                Arrays.equals(snapshot.getInputIds(), new long[0]),
                "Input queue should be empty after BYPASS."
        );

        check(
                Arrays.equals(snapshot.getSidingIds(), new long[]{401}),
                "BYPASS must not modify the siding stack."
        );

        check(
                Arrays.equals(snapshot.getOutputIds(), new long[]{402}),
                "Bypassed wagon should enter the output queue."
        );

        check(engine.getEventLog().equals("AABD"),
                "Unexpected event log after BYPASS.");
    }

    private static void testFindAcrossSections() {
        StationEngine engine = new StationEngine(3, 200);

        engine.enqueue(501, 10);
        engine.enqueue(502, 20);
        engine.enqueue(503, 30);
        engine.enqueue(504, 40);
        engine.enqueue(505, 50);

        engine.push();
        engine.push();

        engine.bypass();
        engine.bypass();

        StationSnapshot beforeFind = engine.getSnapshot();
        String logBeforeFind = engine.getEventLog();

        // Input queue: [505]
        // Siding stack: [502, 501]
        // Output queue: [503, 504]

        checkResult(
                engine.find(505),
                505, 50, 1, Section.INPUT_QUEUE,
                "FIND failed for the input queue."
        );

        checkResult(
                engine.find(501),
                501, 10, 2, Section.SIDING_STACK,
                "FIND failed for the siding stack."
        );

        checkResult(
                engine.find(503),
                503, 30, 1, Section.OUTPUT_QUEUE,
                "FIND failed for the first output wagon."
        );

        checkResult(
                engine.find(504),
                504, 40, 2, Section.OUTPUT_QUEUE,
                "FIND failed for the second output wagon."
        );

        check(engine.find(999) == null,
                "FIND should return null for an unknown ID.");

        StationSnapshot afterFind = engine.getSnapshot();

        check(
                Arrays.equals(beforeFind.getInputIds(), afterFind.getInputIds()),
                "FIND must not modify input queue order."
        );

        check(
                Arrays.equals(beforeFind.getSidingIds(), afterFind.getSidingIds()),
                "FIND must not modify siding order."
        );

        check(
                Arrays.equals(beforeFind.getOutputIds(), afterFind.getOutputIds()),
                "FIND must not modify output queue order."
        );

        check(
                logBeforeFind.equals(engine.getEventLog()),
                "FIND must not add events to the event log."
        );
    }

    private static void testPopAndDequeueOrder() {
        StationEngine engine = new StationEngine(3, 200);

        engine.enqueue(601, 10);
        engine.enqueue(602, 20);
        engine.enqueue(603, 30);
        engine.enqueue(604, 40);
        engine.enqueue(605, 50);

        engine.push();
        engine.push();

        engine.bypass();
        engine.bypass();

        // Output queue: [603, 604]
        // Siding stack: [602, 601]

        check(engine.pop(),
                "First POP should succeed.");

        check(engine.pop(),
                "Second POP should succeed.");

        StationSnapshot snapshot = engine.getSnapshot();

        check(
                Arrays.equals(
                        snapshot.getOutputIds(),
                        new long[]{603, 604, 602, 601}
                ),
                "POP must append wagons to the rear of the output queue."
        );

        check(snapshot.getSidingCurrentWeight() == 0,
                "Siding weight should be zero after both POP operations.");

        // DEQ must follow FIFO order.
        check(engine.dequeue(), "First DEQ should succeed.");

        check(
                Arrays.equals(
                        engine.getSnapshot().getOutputIds(),
                        new long[]{604, 602, 601}
                ),
                "First DEQ should remove wagon 603."
        );

        check(engine.dequeue(), "Second DEQ should succeed.");

        check(engine.dequeue(), "Third DEQ should succeed.");

        check(engine.dequeue(), "Fourth DEQ should succeed.");

        check(engine.getSnapshot().getOutputIds().length == 0,
                "Output queue should be empty after all DEQ operations.");

        check(engine.getEventLog().equals("AAAAABBDDCCEEEE"),
                "Event log is incorrect after transfer and departure operations.");

        // A wagon ID must remain registered even after its DEQ.
        check(!engine.enqueue(603, 99),
                "An ID must not be reusable after its wagon leaves the station.");

        check(
                engine.getEventLog().equals("AAAAABBDDCCEEEEF"),
                "Duplicate ID after DEQ should generate exactly one F."
        );
    }

    private static void testSnapshotIsolation() {
        StationEngine engine = new StationEngine(3, 100);

        engine.enqueue(701, 10);
        engine.enqueue(702, 20);
        engine.enqueue(703, 30);

        StationSnapshot oldSnapshot = engine.getSnapshot();

        engine.push();
        engine.push();
        engine.bypass();

        StationSnapshot newSnapshot = engine.getSnapshot();

        // The old snapshot must preserve the original station state.
        check(
                Arrays.equals(oldSnapshot.getInputIds(), new long[]{701, 702, 703}),
                "Old snapshot input data should remain unchanged."
        );

        check(oldSnapshot.getSidingIds().length == 0,
                "Old snapshot siding data should remain unchanged.");

        check(oldSnapshot.getOutputIds().length == 0,
                "Old snapshot output data should remain unchanged.");

        // The new snapshot must reflect the updated station state.
        check(
                Arrays.equals(newSnapshot.getInputIds(), new long[0]),
                "New snapshot input data is incorrect."
        );

        check(
                Arrays.equals(newSnapshot.getSidingIds(), new long[]{702, 701}),
                "New snapshot siding data is incorrect."
        );

        check(
                Arrays.equals(newSnapshot.getOutputIds(), new long[]{703}),
                "New snapshot output data is incorrect."
        );

        check(newSnapshot.getSidingCurrentWeight() == 30,
                "New snapshot siding weight is incorrect.");
    }

    /**
     * Verifies the contents of a wagon search result.
     *
     * @param result the actual search result
     * @param expectedId expected wagon ID
     * @param expectedWeight expected wagon weight
     * @param expectedPosition expected one-based position
     * @param expectedSection expected station section
     * @param message assertion failure message
     */
    private static void checkResult(
            WagonSearchResult result,
            long expectedId,
            long expectedWeight,
            int expectedPosition,
            Section expectedSection,
            String message) {

        check(result != null, message + " Result should not be null.");

        check(result.getId() == expectedId,
                message + " Incorrect wagon ID.");

        check(result.getWeight() == expectedWeight,
                message + " Incorrect wagon weight.");

        check(result.getPosition() == expectedPosition,
                message + " Incorrect wagon position.");

        check(result.getSection() == expectedSection,
                message + " Incorrect station section.");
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

    private static void testRejectCommand() {
        StationEngine engine = new StationEngine(3, 100);

        engine.rejectCommand("Unknown command.");

        check(
                engine.getEventLog().equals("F"),
                "Rejected command should append exactly one F."
        );

        check(
                engine.getLastStatusMessage().equals("Unknown command."),
                "Failure message was not updated."
        );

        engine.rejectCommand(null);

        check(
                engine.getEventLog().equals("FF"),
                "Null rejection message should append exactly one F."
        );

        check(
                engine.getLastStatusMessage().equals("Invalid command."),
                "Null message should use the default message."
        );

        engine.rejectCommand("   ");

        check(
                engine.getEventLog().equals("FFF"),
                "Blank rejection message should append exactly one F."
        );

        check(
                engine.getLastStatusMessage().equals("Invalid command."),
                "Blank message should use the default message."
        );
    }

    private static void testShutdown() {
        StationEngine engine = new StationEngine(3, 100);

        engine.enqueue(801, 10);
        engine.enqueue(802, 20);
        engine.enqueue(803, 30);

        engine.push();
        engine.push();
        engine.bypass();

        String previousLog = engine.getEventLog();

        StationSnapshot before = engine.getSnapshot();

        check(before.getInputIds().length == 0,
                "Input queue should be empty before shutdown.");

        check(before.getSidingIds().length == 2,
                "Siding should contain two wagons before shutdown.");

        check(before.getOutputIds().length == 1,
                "Output queue should contain one wagon before shutdown.");

        engine.shutdown();

        StationSnapshot after = engine.getSnapshot();

        check(after.getInputIds().length == 0,
                "Input queue should be empty after shutdown.");

        check(after.getSidingIds().length == 0,
                "Siding should be empty after shutdown.");

        check(after.getOutputIds().length == 0,
                "Output queue should be empty after shutdown.");

        check(after.getSidingCurrentWeight() == 0,
                "Siding weight should be zero after shutdown.");

        check(after.getSidingMaxWagons() == 3,
                "Shutdown must preserve maximum wagon capacity.");

        check(after.getSidingMaxWeight() == 100,
                "Shutdown must preserve maximum weight capacity.");

        check(
                engine.getEventLog().equals(previousLog),
                "Shutdown must not modify the event log."
        );

        check(
                engine.getLastStatusMessage().contains("shut down"),
                "Shutdown status message was not updated."
        );

        // Shutdown should be safe to call more than once.
        engine.shutdown();

        check(engine.getSnapshot().getSidingCurrentWeight() == 0,
                "Repeated shutdown should remain safe.");

        check(
                engine.getEventLog().equals(previousLog),
                "Repeated shutdown must not modify the event log."
        );
    }
}
