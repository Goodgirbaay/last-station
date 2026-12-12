
package station.tests;

import java.util.Arrays;
import java.util.Locale;

import station.commands.CommandProcessor;
import station.engine.StationEngine;
import station.model.StationSnapshot;
import station.ui.StationRenderer;

/**
 * Integration and acceptance tests for phase two of Last Station.
 *
 * <p>
 * Tests command processing, station operations, capacity limits,
 * event logging, error handling, and safe shutdown.
 * </p>
 */
public final class PhaseTwoAcceptanceTest {

    private static int passedTests;

    private PhaseTwoAcceptanceTest() {
        // Prevent instantiation.
    }

    public static void main(String[] args) {

        testNormalOperation();
        testExactCapacity();
        testCountCapacityViolation();
        testWeightCapacityViolation();
        testDuplicateIdAfterDequeue();
        testMalformedCommands();
        testEmptyStructureOperations();
        testReadOnlyCommands();
        testShutdown();

        System.out.println();
        System.out.println("========================================");
        System.out.println("PHASE TWO ACCEPTANCE TESTS");
        System.out.println("All " + passedTests + " test groups passed.");
        System.out.println("========================================");
    }

    /**
     * Tests a complete sequence of successful station operations.
     *
     * @implNote O(N) overall due to search and snapshot generation.
     */
    private static void testNormalOperation() {

        StationEngine engine = new StationEngine(2, 100);
        CommandProcessor processor = createProcessor(engine);

        processor.process("ENQ 101 40");
        processor.process("ENQ 102 60");
        processor.process("ENQ 103 80");

        processor.process("PUSH");
        processor.process("PUSH");

        String findResult = processor.process("FIND 102");

        checkContains(
                "FIND must report the correct position",
                findResult,
                "Position: 1");

        checkContains(
                "FIND must report the correct section",
                findResult,
                "SIDING STACK");

        processor.process("POP");
        processor.process("BYPASS");
        processor.process("DEQ");

        StationSnapshot snapshot = engine.getSnapshot();

        checkArray(
                "Input queue must be empty",
                new long[] {},
                snapshot.getInputIds());

        checkArray(
                "Siding stack must contain wagon 101",
                new long[] { 101 },
                snapshot.getSidingIds());

        checkArray(
                "Output queue must contain wagon 103",
                new long[] { 103 },
                snapshot.getOutputIds());

        checkEquals(
                "Remaining siding weight",
                60L,
                snapshot.getSidingRemainingWeight());

        checkEquals(
                "Event log for normal operation",
                "AAABBCDE",
                engine.getEventLog());

        pass("Normal station operation");
    }

    /**
     * Verifies that reaching both siding limits exactly is permitted.
     *
     * @implNote O(1) station operations, excluding snapshot generation.
     */
    private static void testExactCapacity() {

        StationEngine engine = new StationEngine(2, 100);
        CommandProcessor processor = createProcessor(engine);

        processor.process("ENQ 1 40");
        processor.process("ENQ 2 60");

        processor.process("PUSH");
        processor.process("PUSH");

        StationSnapshot snapshot = engine.getSnapshot();

        checkArray(
                "Both wagons must enter the siding",
                new long[] { 2, 1 },
                snapshot.getSidingIds());

        checkEquals(
                "Siding wagon count",
                2,
                snapshot.getSidingIds().length);

        checkEquals(
                "Siding current weight",
                100L,
                snapshot.getSidingCurrentWeight());

        checkEquals(
                "Remaining siding slots",
                0,
                snapshot.getSidingRemainingSlots());

        checkEquals(
                "Remaining siding weight",
                0L,
                snapshot.getSidingRemainingWeight());

        checkEquals(
                "Event log at exact capacity",
                "AABB",
                engine.getEventLog());

        pass("Exact count and weight capacity");
    }

    /**
     * Verifies that exceeding only the wagon-count limit is rejected.
     *
     * @implNote O(1) station operations.
     */
    private static void testCountCapacityViolation() {

        StationEngine engine = new StationEngine(1, 1000);
        CommandProcessor processor = createProcessor(engine);

        processor.process("ENQ 1 10");
        processor.process("ENQ 2 20");

        processor.process("PUSH");

        String result = processor.process("PUSH");

        StationSnapshot snapshot = engine.getSnapshot();

        checkArray(
                "Rejected wagon must remain in input queue",
                new long[] { 2 },
                snapshot.getInputIds());

        checkArray(
                "Siding must retain its original wagon",
                new long[] { 1 },
                snapshot.getSidingIds());

        checkEquals(
                "Failed PUSH must not change siding weight",
                10L,
                snapshot.getSidingCurrentWeight());

        checkContains(
                "Failure message must identify count capacity",
                result.toLowerCase(Locale.ROOT),
                "count");

        checkEquals(
                "Count violation event log",
                "AABF",
                engine.getEventLog());

        pass("Separate wagon-count capacity violation");
    }

    /**
     * Verifies that exceeding only the weight limit is rejected.
     *
     * @implNote O(1) station operations.
     */
    private static void testWeightCapacityViolation() {

        StationEngine engine = new StationEngine(5, 100);
        CommandProcessor processor = createProcessor(engine);

        boolean enqueued = engine.enqueue(1, 101);

        check(
                "A wagon heavier than W must be accepted into input queue",
                enqueued);

        String result = processor.process("PUSH");

        StationSnapshot snapshot = engine.getSnapshot();

        checkArray(
                "Rejected heavy wagon must remain in input queue",
                new long[] { 1 },
                snapshot.getInputIds());

        checkArray(
                "Siding must remain empty",
                new long[] {},
                snapshot.getSidingIds());

        checkEquals(
                "Failed PUSH must not change siding weight",
                0L,
                snapshot.getSidingCurrentWeight());

        checkContains(
                "Failure message must identify weight capacity",
                result.toLowerCase(Locale.ROOT),
                "weight");

        checkEquals(
                "Weight violation event log",
                "AF",
                engine.getEventLog());

        pass("Separate weight capacity violation");
    }

    /**
     * Verifies that an ID cannot be reused, even after DEQ.
     *
     * @implNote O(n) ID lookup.
     */
    private static void testDuplicateIdAfterDequeue() {

        StationEngine engine = new StationEngine(2, 100);
        CommandProcessor processor = createProcessor(engine);

        processor.process("ENQ 7 10");

        // Duplicate while the original wagon is still in the station.
        processor.process("ENQ 7 20");

        processor.process("BYPASS");
        processor.process("DEQ");

        // Duplicate after the original wagon has left the station.
        String result = processor.process("ENQ 7 30");

        checkContains(
                "Duplicate ID must be rejected",
                result,
                "already been used");

        checkArray(
                "No wagon should remain in the station",
                new long[] {},
                engine.getSnapshot().getInputIds());

        checkEquals(
                "Duplicate ID event log",
                "AFDEF",
                engine.getEventLog());

        pass("Duplicate ID rejection, including after DEQ");
    }

    /**
     * Verifies malformed commands and invalid arguments.
     *
     * @implNote Each command is parsed in O(L) time.
     */
    private static void testMalformedCommands() {

        StationEngine engine = new StationEngine(2, 100);
        CommandProcessor processor = createProcessor(engine);

        String[] invalidCommands = {
                "ENQ",
                "ENQ 1",
                "ENQ 1 10 extra",
                "ENQ abc 10",
                "ENQ 1 0",
                "PUSH 1",
                "FIND",
                "FIND 1 extra",
                "UNKNOWN"
        };

        for (String command : invalidCommands) {
            processor.process(command);
        }

        checkEquals(
                "Every malformed command must record exactly one F",
                "FFFFFFFFF",
                engine.getEventLog());

        check(
                "Blank input must not create an event",
                processor.process("   ").isEmpty());

        checkEquals(
                "Blank input must leave the event log unchanged",
                "FFFFFFFFF",
                engine.getEventLog());

        pass("Malformed commands and invalid arguments");
    }

    /**
     * Verifies operations performed on empty station structures.
     *
     * @implNote Each attempted operation takes O(1) time.
     */
    private static void testEmptyStructureOperations() {

        StationEngine engine = new StationEngine(2, 100);
        CommandProcessor processor = createProcessor(engine);

        processor.process("PUSH");
        processor.process("POP");
        processor.process("BYPASS");
        processor.process("DEQ");

        checkEquals(
                "Each empty-structure operation must record one F",
                "FFFF",
                engine.getEventLog());

        StationSnapshot snapshot = engine.getSnapshot();

        checkEquals(
                "Input queue must remain empty",
                0,
                snapshot.getInputIds().length);

        checkEquals(
                "Siding stack must remain empty",
                0,
                snapshot.getSidingIds().length);

        checkEquals(
                "Output queue must remain empty",
                0,
                snapshot.getOutputIds().length);

        pass("Operations on empty structures");
    }

    /**
     * Verifies that read-only commands do not change the event log.
     *
     * @implNote FIND takes O(N); SHOW takes O(N).
     */
    private static void testReadOnlyCommands() {

        StationEngine engine = new StationEngine(2, 100);
        CommandProcessor processor = createProcessor(engine);

        processor.process("ENQ 10 20");

        String eventLogBeforeReadOnlyCommands = engine.getEventLog();

        processor.process("FIND 999");
        processor.process("SHOW");
        processor.process("HELP");
        processor.process("COMPRESS");

        checkEquals(
                "Read-only commands must not create events",
                eventLogBeforeReadOnlyCommands,
                engine.getEventLog());

        check(
                "Missing wagon search must not be reported as a command error",
                !engine.getLastStatusMessage().contains("rejected")
                        && engine.getEventLog().equals("A"));

        pass("Read-only command event logging");
    }

    /**
     * Verifies that EXIT clears every station section safely.
     *
     * @implNote Clearing the station takes O(N) time.
     */
    private static void testShutdown() {

        StationEngine engine = new StationEngine(2, 100);
        CommandProcessor processor = createProcessor(engine);

        processor.process("ENQ 1 10");
        processor.process("ENQ 2 20");
        processor.process("ENQ 3 30");

        processor.process("PUSH");
        processor.process("BYPASS");

        String eventLogBeforeExit = engine.getEventLog();

        checkArray(
                "Input queue before EXIT",
                new long[] { 3 },
                engine.getSnapshot().getInputIds());

        checkArray(
                "Siding before EXIT",
                new long[] { 1 },
                engine.getSnapshot().getSidingIds());

        checkArray(
                "Output queue before EXIT",
                new long[] { 2 },
                engine.getSnapshot().getOutputIds());

        processor.process("EXIT");

        StationSnapshot snapshot = engine.getSnapshot();

        checkArray(
                "Input queue after EXIT",
                new long[] {},
                snapshot.getInputIds());

        checkArray(
                "Siding after EXIT",
                new long[] {},
                snapshot.getSidingIds());

        checkArray(
                "Output queue after EXIT",
                new long[] {},
                snapshot.getOutputIds());

        check(
                "Processor must recognize EXIT",
                processor.isExitRequested());

        checkEquals(
                "EXIT must not add an event",
                eventLogBeforeExit,
                engine.getEventLog());

        pass("Safe shutdown and complete cleanup");
    }

    private static CommandProcessor createProcessor(
            StationEngine engine) {

        return new CommandProcessor(
                engine,
                new StationRenderer());
    }

    private static void check(
            String description,
            boolean condition) {

        if (!condition) {
            throw new AssertionError(
                    "FAILED: " + description);
        }
    }

    private static void checkEquals(
            String description,
            Object expected,
            Object actual) {

        if (expected == null
                ? actual != null
                : !expected.equals(actual)) {

            throw new AssertionError(
                    "FAILED: " + description
                            + "\nExpected: " + expected
                            + "\nActual:   " + actual);
        }
    }

    private static void checkArray(
            String description,
            long[] expected,
            long[] actual) {

        if (!Arrays.equals(expected, actual)) {

            throw new AssertionError(
                    "FAILED: " + description
                            + "\nExpected: " + Arrays.toString(expected)
                            + "\nActual:   " + Arrays.toString(actual));
        }
    }

    private static void checkContains(
            String description,
            String actual,
            String expectedPart) {

        check(
                description,
                actual != null && actual.contains(expectedPart));
    }

    private static void pass(String testName) {

        passedTests++;

        System.out.println(
                "[PASS] " + testName);
    }
}
