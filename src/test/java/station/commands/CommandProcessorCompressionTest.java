package station.commands;

import java.util.Arrays;

import station.engine.StationEngine;
import station.model.StationSnapshot;
import station.ui.StationRenderer;

/**
 * Integration tests for the COMPRESS command and the live station event log.
 */
public final class CommandProcessorCompressionTest {

    private CommandProcessorCompressionTest() {
    }

    public static void main(String[] args) {

        testEmptyEventLog();
        testRealStationEvents();
        testFailureEventsAreCompressed();
        testCompressionDoesNotChangeStationState();
        testInvalidArguments();

        System.out.println(
                "COMMAND PROCESSOR COMPRESSION TESTS: All tests passed."
        );
    }

    private static void testEmptyEventLog() {

        StationEngine engine = new StationEngine(2, 100);
        CommandProcessor processor = createProcessor(engine);

        String report = processor.process("COMPRESS");

        assertContains(report, "HUFFMAN COMPRESSION REPORT");
        assertContains(report, "No events were recorded.");
        assertContains(report, "Round-trip verification: PASS");
        assertContains(report, "Compression ratio: N/A");

        assertEquals(
                "",
                engine.getEventLog(),
                "Empty event log remains empty"
        );

        System.out.println("[PASS] Empty event log");
    }

    private static void testRealStationEvents() {

        StationEngine engine = new StationEngine(2, 100);
        CommandProcessor processor = createProcessor(engine);

        processor.process("ENQ 10 20");
        processor.process("PUSH");
        processor.process("POP");
        processor.process("DEQ");

        assertEquals(
                "ABCE",
                engine.getEventLog(),
                "Expected live event log"
        );

        String report = processor.process("compress");

        assertContains(report, "Event sequence: ABCE");
        assertContains(report, "HUFFMAN TREE CONSTRUCTION");
        assertContains(report, "HUFFMAN CODE TABLE");
        assertContains(report, "Round-trip verification: PASS");

        assertEquals(
                "ABCE",
                engine.getEventLog(),
                "COMPRESS must not append an event"
        );

        System.out.println("[PASS] Compression of real station events");
    }

    private static void testFailureEventsAreCompressed() {

        StationEngine engine = new StationEngine(2, 100);
        CommandProcessor processor = createProcessor(engine);

        processor.process("ENQ 10 20");
        processor.process("ENQ 10 30");

        assertEquals(
                "AF",
                engine.getEventLog(),
                "Successful and rejected commands must both be logged"
        );

        String report = processor.process("COMPRESS");

        assertContains(report, "Event sequence: AF");
        assertContains(report, "Round-trip verification: PASS");

        assertEquals(
                "AF",
                engine.getEventLog(),
                "Compression must preserve failure events"
        );

        System.out.println("[PASS] Compression includes failure events");
    }

    private static void testCompressionDoesNotChangeStationState() {

        StationEngine engine = new StationEngine(2, 100);
        CommandProcessor processor = createProcessor(engine);

        processor.process("ENQ 10 20");
        processor.process("ENQ 20 30");
        processor.process("PUSH");

        String eventLogBefore = engine.getEventLog();
        String statusBefore = engine.getLastStatusMessage();
        StationSnapshot before = engine.getSnapshot();

        processor.process("COMPRESS");

        StationSnapshot after = engine.getSnapshot();

        assertEquals(
                eventLogBefore,
                engine.getEventLog(),
                "Event log must remain unchanged"
        );

        assertEquals(
                statusBefore,
                engine.getLastStatusMessage(),
                "Station status must remain unchanged"
        );

        assertTrue(
                Arrays.equals(before.getInputIds(), after.getInputIds()),
                "Input queue must remain unchanged"
        );

        assertTrue(
                Arrays.equals(before.getSidingIds(), after.getSidingIds()),
                "Siding stack must remain unchanged"
        );

        assertTrue(
                Arrays.equals(before.getOutputIds(), after.getOutputIds()),
                "Output queue must remain unchanged"
        );

        assertEquals(
                before.getSidingCurrentWeight(),
                after.getSidingCurrentWeight(),
                "Siding weight must remain unchanged"
        );

        System.out.println("[PASS] Compression preserves station state");
    }

    private static void testInvalidArguments() {

        StationEngine engine = new StationEngine(2, 100);
        CommandProcessor processor = createProcessor(engine);

        String message = processor.process("COMPRESS extra");

        assertContains(
                message,
                "COMPRESS does not accept any arguments."
        );

        assertEquals(
                "F",
                engine.getEventLog(),
                "Invalid COMPRESS syntax must record exactly one F"
        );

        System.out.println("[PASS] COMPRESS argument validation");
    }

    private static CommandProcessor createProcessor(
            StationEngine engine) {

        return new CommandProcessor(
                engine,
                new StationRenderer()
        );
    }

    private static void assertContains(
            String actual,
            String expected) {

        if (!actual.contains(expected)) {
            throw new AssertionError(
                    "Expected text was not found: " + expected
            );
        }
    }

    private static void assertEquals(
            Object expected,
            Object actual,
            String message) {

        if (!expected.equals(actual)) {
            throw new AssertionError(
                    message + ": expected " + expected + ", got " + actual
            );
        }
    }

    private static void assertEquals(
            long expected,
            long actual,
            String message) {

        if (expected != actual) {
            throw new AssertionError(
                    message + ": expected " + expected + ", got " + actual
            );
        }
    }

    private static void assertTrue(
            boolean condition,
            String message) {

        if (!condition) {
            throw new AssertionError(message);
        }
    }
}