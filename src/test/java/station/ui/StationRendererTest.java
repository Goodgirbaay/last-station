
package station.ui;

import java.util.Arrays;

import station.model.StationSnapshot;

/**
 * Tests the formatting and correctness of StationRenderer.
 *
 * <p>The tests cover empty sections, wagon ordering, capacity indicators,
 * large numeric values, message wrapping, and snapshot immutability.</p>
 *
 * <p>This test class uses custom assertions and does not require
 * an external testing framework.</p>
 */
public class StationRendererTest {

    private static int checks = 0;

    private static final int DASHBOARD_WIDTH = 80;

    public static void main(String[] args) {
        testEmptySections();
        testWagonOrdering();
        testCapacityIndicators();
        testEmptyAndFullCapacity();
        testLargeNumbers();
        testLongStatusMessage();
        testNullAndBlankStatus();
        testNullSnapshot();
        testSnapshotImmutability();
        testConsistentLineWidth();

        System.out.println(
                "All StationRenderer tests passed (" + checks + " checks)."
        );
    }

    private static void testEmptySections() {
        StationRenderer renderer = new StationRenderer();

        StationSnapshot snapshot = createEmptySnapshot();

        String dashboard = renderer.display(
                snapshot,
                "Station ready."
        );

        check(dashboard.contains("INPUT QUEUE"),
                "Input queue section is missing.");

        check(dashboard.contains("SIDING STACK"),
                "Siding stack section is missing.");

        check(dashboard.contains("OUTPUT QUEUE"),
                "Output queue section is missing.");

        check(countOccurrences(dashboard, "EMPTY") == 3,
                "All three empty sections should display EMPTY.");

        check(dashboard.contains("Count: 0"),
                "Empty section count should be zero.");

        check(dashboard.contains("COMMAND >"),
                "Command prompt is missing.");

        check(dashboard.contains("Station ready."),
                "Initial status message is missing.");
    }

    private static void testWagonOrdering() {
        StationRenderer renderer = new StationRenderer();

        StationSnapshot snapshot = new StationSnapshot(
                new long[]{101, 102, 103},
                new long[]{40, 60, 50},

                new long[]{201, 202},
                new long[]{30, 70},

                new long[]{301, 302},
                new long[]{20, 80},

                5,
                200,
                100
        );

        String dashboard = renderer.display(
                snapshot,
                "Station ready."
        );

        String inputSection = extractSection(
                dashboard,
                "INPUT QUEUE",
                "SIDING STACK"
        );

        String sidingSection = extractSection(
                dashboard,
                "SIDING STACK",
                "OUTPUT QUEUE"
        );

        String outputSection = extractSection(
                dashboard,
                "OUTPUT QUEUE",
                "SIDING CAPACITY"
        );

        check(
                inputSection.indexOf("ID: 101")
                        < inputSection.indexOf("ID: 102")
                        && inputSection.indexOf("ID: 102")
                        < inputSection.indexOf("ID: 103"),
                "Input queue order should be front to rear."
        );

        check(
                sidingSection.indexOf("ID: 201")
                        < sidingSection.indexOf("ID: 202"),
                "Siding order should be top to bottom."
        );

        check(
                outputSection.indexOf("ID: 301")
                        < outputSection.indexOf("ID: 302"),
                "Output queue order should be front to rear."
        );

        check(inputSection.contains("Weight: 40"),
                "Input wagon weight is missing.");

        check(sidingSection.contains("Weight: 70"),
                "Siding wagon weight is missing.");

        check(outputSection.contains("Weight: 80"),
                "Output wagon weight is missing.");

        check(inputSection.contains("Count: 3"),
                "Input queue count is incorrect.");

        check(sidingSection.contains("Count: 2"),
                "Siding stack count is incorrect.");

        check(outputSection.contains("Count: 2"),
                "Output queue count is incorrect.");
    }

    private static void testCapacityIndicators() {
        StationRenderer renderer = new StationRenderer();

        StationSnapshot snapshot = new StationSnapshot(
                new long[0],
                new long[0],

                new long[]{101, 102},
                new long[]{50, 50},

                new long[0],
                new long[0],

                4,
                200,
                100
        );

        String dashboard = renderer.display(
                snapshot,
                "Capacity test."
        );

        String halfProgress = "[##########..........]";

        check(
                dashboard.contains("Wagon Count : 2 / 4"),
                "Siding wagon count is incorrect."
        );

        check(
                dashboard.contains("Count Usage : " + halfProgress),
                "Count progress bar is incorrect."
        );

        check(
                dashboard.contains("Total Weight: 100 / 200"),
                "Siding total weight is incorrect."
        );

        check(
                dashboard.contains("Weight Usage: " + halfProgress),
                "Weight progress bar is incorrect."
        );

        check(
                dashboard.contains("Remaining Slots : 2"),
                "Remaining slots are incorrect."
        );

        check(
                dashboard.contains("Remaining Weight: 100"),
                "Remaining weight is incorrect."
        );
    }

    private static void testEmptyAndFullCapacity() {
        StationRenderer renderer = new StationRenderer();

        StationSnapshot emptySnapshot = createEmptySnapshot();

        String emptyDashboard = renderer.display(
                emptySnapshot,
                "Empty capacity test."
        );

        check(
                emptyDashboard.contains(
                        "Count Usage : [....................]"
                ),
                "Empty count capacity bar should contain no filled cells."
        );

        check(
                emptyDashboard.contains(
                        "Weight Usage: [....................]"
                ),
                "Empty weight capacity bar should contain no filled cells."
        );

        StationSnapshot fullSnapshot = new StationSnapshot(
                new long[0],
                new long[0],

                new long[]{101, 102},
                new long[]{50, 50},

                new long[0],
                new long[0],

                2,
                100,
                100
        );

        String fullDashboard = renderer.display(
                fullSnapshot,
                "Full capacity test."
        );

        check(
                fullDashboard.contains(
                        "Count Usage : [####################]"
                ),
                "Full count capacity bar should be completely filled."
        );

        check(
                fullDashboard.contains(
                        "Weight Usage: [####################]"
                ),
                "Full weight capacity bar should be completely filled."
        );

        check(
                fullDashboard.contains("Remaining Slots : 0"),
                "A full siding should have zero remaining slots."
        );

        check(
                fullDashboard.contains("Remaining Weight: 0"),
                "A full siding should have zero remaining weight."
        );
    }

    private static void testLargeNumbers() {
        StationRenderer renderer = new StationRenderer();

        long largeId = Long.MAX_VALUE;
        long largeWeight = Long.MAX_VALUE;

        StationSnapshot snapshot = new StationSnapshot(
                new long[]{largeId},
                new long[]{largeWeight},

                new long[0],
                new long[0],

                new long[0],
                new long[0],

                5,
                largeWeight,
                0
        );

        String dashboard = renderer.display(
                snapshot,
                "Large number test."
        );

        check(
                dashboard.contains("ID: " + largeId),
                "Large wagon ID was not rendered correctly."
        );

        check(
                dashboard.contains("Weight: " + largeWeight),
                "Large wagon weight was not rendered correctly."
        );
    }

    private static void testLongStatusMessage() {
        StationRenderer renderer = new StationRenderer();

        StationSnapshot snapshot = createEmptySnapshot();

        // Test a word longer than the available indented line width.
        String longWord = "X".repeat(75);

        String dashboard = renderer.display(
                snapshot,
                longWord
        );

        check(
                dashboard.contains("X".repeat(74)),
                "Long status word was not split correctly."
        );

        check(
                dashboard.contains("X"),
                "Remaining characters of the long word are missing."
        );

        checkConsistentLineWidths(dashboard);

        // Test a long sentence containing multiple words.
        String longMessage =
                "The station operation completed successfully. ".repeat(10);

        String secondDashboard = renderer.display(
                snapshot,
                longMessage
        );

        check(
                secondDashboard.contains("The station operation"),
                "Long status sentence was not rendered."
        );

        checkConsistentLineWidths(secondDashboard);
    }

    private static void testNullAndBlankStatus() {
        StationRenderer renderer = new StationRenderer();

        StationSnapshot snapshot = createEmptySnapshot();

        String nullDashboard = renderer.display(snapshot, null);

        check(
                nullDashboard.contains("No status message available."),
                "Null status should use the default message."
        );

        String blankDashboard = renderer.display(snapshot, "   ");

        check(
                blankDashboard.contains("No status message available."),
                "Blank status should use the default message."
        );
    }

    private static void testNullSnapshot() {
        StationRenderer renderer = new StationRenderer();

        expectException(
                NullPointerException.class,
                () -> renderer.display(null, "Test message."),
                "Rendering a null snapshot should throw NullPointerException."
        );
    }

    private static void testSnapshotImmutability() {
        StationRenderer renderer = new StationRenderer();

        StationSnapshot snapshot = new StationSnapshot(
                new long[]{101, 102},
                new long[]{10, 20},

                new long[]{201},
                new long[]{30},

                new long[]{301},
                new long[]{40},

                3,
                100,
                30
        );

        long[] originalInputIds = snapshot.getInputIds();
        long[] originalInputWeights = snapshot.getInputWeights();

        long[] originalSidingIds = snapshot.getSidingIds();
        long[] originalSidingWeights = snapshot.getSidingWeights();

        long[] originalOutputIds = snapshot.getOutputIds();
        long[] originalOutputWeights = snapshot.getOutputWeights();

        renderer.display(snapshot, "Immutability test.");

        check(
                Arrays.equals(snapshot.getInputIds(), originalInputIds),
                "Renderer must not modify input IDs."
        );

        check(
                Arrays.equals(snapshot.getInputWeights(), originalInputWeights),
                "Renderer must not modify input weights."
        );

        check(
                Arrays.equals(snapshot.getSidingIds(), originalSidingIds),
                "Renderer must not modify siding IDs."
        );

        check(
                Arrays.equals(snapshot.getSidingWeights(), originalSidingWeights),
                "Renderer must not modify siding weights."
        );

        check(
                Arrays.equals(snapshot.getOutputIds(), originalOutputIds),
                "Renderer must not modify output IDs."
        );

        check(
                Arrays.equals(snapshot.getOutputWeights(), originalOutputWeights),
                "Renderer must not modify output weights."
        );
    }

    private static void testConsistentLineWidth() {
        StationRenderer renderer = new StationRenderer();

        StationSnapshot snapshot = new StationSnapshot(
                new long[]{Long.MAX_VALUE, 20},
                new long[]{Long.MAX_VALUE, 30},

                new long[]{30},
                new long[]{40},

                new long[]{50},
                new long[]{60},

                3,
                100,
                40
        );

        String dashboard = renderer.display(
                snapshot,
                "Checking dashboard alignment."
        );

        checkConsistentLineWidths(dashboard);
    }

    /**
     * Verifies that every dashboard line has the same width.
     *
     * @param dashboard the rendered dashboard
     */
    private static void checkConsistentLineWidths(String dashboard) {
        String[] lines = dashboard.split("\\R");

        check(lines.length > 0, "Dashboard should contain lines.");

        int expectedWidth = lines[0].length();

        check(
                expectedWidth == DASHBOARD_WIDTH,
                "Dashboard border width is incorrect."
        );

        for (int i = 0; i < lines.length; i++) {
            check(
                    lines[i].length() == expectedWidth,
                    "Dashboard line " + i + " has an inconsistent width."
            );
        }
    }

    /**
     * Extracts the text between two section titles.
     *
     * @param dashboard the complete dashboard
     * @param startTitle the beginning section title
     * @param endTitle the following section title
     * @return the extracted dashboard section
     */
    private static String extractSection(
            String dashboard,
            String startTitle,
            String endTitle) {

        int start = dashboard.indexOf(startTitle);
        int end = dashboard.indexOf(endTitle, start + startTitle.length());

        check(start >= 0, "Section not found: " + startTitle);
        check(end > start, "Following section not found: " + endTitle);

        return dashboard.substring(start, end);
    }

    /**
     * Counts the occurrences of a substring in a string.
     *
     * @param text the source text
     * @param target the substring to count
     * @return the number of occurrences
     */
    private static int countOccurrences(String text, String target) {
        int count = 0;
        int index = 0;

        while ((index = text.indexOf(target, index)) != -1) {
            count++;
            index += target.length();
        }

        return count;
    }

    /**
     * Creates an empty station snapshot.
     *
     * @return an empty snapshot with valid siding capacities
     */
    private static StationSnapshot createEmptySnapshot() {
        return new StationSnapshot(
                new long[0],
                new long[0],

                new long[0],
                new long[0],

                new long[0],
                new long[0],

                3,
                100,
                0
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
