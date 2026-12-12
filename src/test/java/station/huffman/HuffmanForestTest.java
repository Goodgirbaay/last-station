package station.huffman;

import java.util.NoSuchElementException;

/**
 * Unit tests for the HuffmanForest class.
 *
 * <p>Tests insertion, minimum-tree selection, tie-breaking,
 * removal, capacity management, and empty-forest behavior.</p>
 */
public final class HuffmanForestTest {

    private static int passedTests;

    private HuffmanForestTest() {
        // Prevent instantiation.
    }

    /**
     * Executes all HuffmanForest tests.
     *
     * @param args command-line arguments (not used)
     */
    public static void main(String[] args) {

        testInitialState();
        testAddAndSize();
        testNullInsertion();
        testCapacityLimit();
        testMinimumFrequency();
        testCreationOrderTieBreaking();
        testRemovalPositions();
        testRemovalFromSingleElementForest();
        testReuseAfterRemoval();
        testRemoveFromEmptyForest();

        System.out.println();
        System.out.println("========================================");
        System.out.println("HUFFMAN FOREST TESTS");
        System.out.println("All " + passedTests + " test groups passed.");
        System.out.println("========================================");
    }

    /**
     * Tests the initial state of an empty forest.
     */
    private static void testInitialState() {

        HuffmanForest forest = new HuffmanForest();

        check(
                "New forest must be empty",
                forest.isEmpty()
        );

        checkEquals(
                "Initial forest size",
                0,
                forest.size()
        );

        pass("Initial forest state");
    }

    /**
     * Tests insertion and size updates.
     */
    private static void testAddAndSize() {

        HuffmanForest forest = new HuffmanForest();

        HuffmanNode first = HuffmanNode.leaf('A', 5, 1);
        HuffmanNode second = HuffmanNode.leaf('B', 8, 2);

        forest.add(first);

        checkEquals(
                "Size after first insertion",
                1,
                forest.size()
        );

        check(
                "Forest must not be empty after insertion",
                !forest.isEmpty()
        );

        forest.add(second);

        checkEquals(
                "Size after second insertion",
                2,
                forest.size()
        );

        pass("Insertion and size management");
    }

    /**
     * Tests rejection of null tree references.
     */
    private static void testNullInsertion() {

        HuffmanForest forest = new HuffmanForest();

        expectThrows(
                NullPointerException.class,
                () -> forest.add(null),
                "Null tree insertion must be rejected"
        );

        checkEquals(
                "Failed insertion must not change forest size",
                0,
                forest.size()
        );

        pass("Null insertion validation");
    }

    /**
     * Tests the fixed capacity of the forest.
     */
    private static void testCapacityLimit() {

        HuffmanForest forest = new HuffmanForest();

        for (int i = 0; i < 6; i++) {

            char symbol = (char) ('A' + i);

            forest.add(
                    HuffmanNode.leaf(
                            symbol,
                            i + 1,
                            i + 1
                    )
            );
        }

        checkEquals(
                "Forest must contain six trees",
                6,
                forest.size()
        );

        expectThrows(
                IllegalStateException.class,
                () -> forest.add(
                        HuffmanNode.leaf('A', 10, 7)
                ),
                "Seventh tree insertion must be rejected"
        );

        checkEquals(
                "Failed seventh insertion must not change size",
                6,
                forest.size()
        );

        pass("Forest capacity limit");
    }

    /**
     * Tests selection based on minimum frequency.
     */
    private static void testMinimumFrequency() {

        HuffmanForest forest = new HuffmanForest();

        HuffmanNode a = HuffmanNode.leaf('A', 7, 1);
        HuffmanNode b = HuffmanNode.leaf('B', 3, 2);
        HuffmanNode c = HuffmanNode.leaf('C', 5, 3);

        forest.add(a);
        forest.add(b);
        forest.add(c);

        checkSame(
                "Lowest-frequency tree must be selected first",
                b,
                forest.removeMin()
        );

        checkEquals(
                "Size after removing minimum",
                2,
                forest.size()
        );

        checkSame(
                "Next minimum-frequency tree",
                c,
                forest.removeMin()
        );

        checkSame(
                "Last remaining tree",
                a,
                forest.removeMin()
        );

        check(
                "Forest must be empty after removing all trees",
                forest.isEmpty()
        );

        pass("Minimum-frequency selection");
    }

    /**
     * Tests creation-order tie-breaking for equal frequencies.
     */
    private static void testCreationOrderTieBreaking() {

        HuffmanForest forest = new HuffmanForest();

        HuffmanNode later = HuffmanNode.leaf('B', 5, 2);
        HuffmanNode earliest = HuffmanNode.leaf('A', 5, 1);
        HuffmanNode latest = HuffmanNode.leaf('C', 5, 3);

        // Deliberately insert nodes in a different order.
        forest.add(later);
        forest.add(latest);
        forest.add(earliest);

        checkSame(
                "Smallest creation order must win the tie",
                earliest,
                forest.removeMin()
        );

        checkSame(
                "Second smallest creation order must be selected next",
                later,
                forest.removeMin()
        );

        checkSame(
                "Largest creation order must be selected last",
                latest,
                forest.removeMin()
        );

        pass("Creation-order tie-breaking");
    }

    /**
     * Tests removal when the minimum is at different array positions.
     */
    private static void testRemovalPositions() {

        HuffmanForest firstPositionForest = new HuffmanForest();

        HuffmanNode a1 = HuffmanNode.leaf('A', 1, 1);
        HuffmanNode b1 = HuffmanNode.leaf('B', 2, 2);
        HuffmanNode c1 = HuffmanNode.leaf('C', 3, 3);

        firstPositionForest.add(a1);
        firstPositionForest.add(b1);
        firstPositionForest.add(c1);

        checkSame(
                "Minimum at index zero",
                a1,
                firstPositionForest.removeMin()
        );

        checkSame(
                "Remaining element after first-position removal",
                b1,
                firstPositionForest.removeMin()
        );

        checkSame(
                "Final element after first-position removal",
                c1,
                firstPositionForest.removeMin()
        );

        HuffmanForest middlePositionForest = new HuffmanForest();

        HuffmanNode a2 = HuffmanNode.leaf('A', 5, 1);
        HuffmanNode b2 = HuffmanNode.leaf('B', 1, 2);
        HuffmanNode c2 = HuffmanNode.leaf('C', 4, 3);
        HuffmanNode d2 = HuffmanNode.leaf('D', 6, 4);

        middlePositionForest.add(a2);
        middlePositionForest.add(b2);
        middlePositionForest.add(c2);
        middlePositionForest.add(d2);

        checkSame(
                "Minimum at a middle position",
                b2,
                middlePositionForest.removeMin()
        );

        checkSame(
                "Array replacement after middle-position removal",
                c2,
                middlePositionForest.removeMin()
        );

        checkSame(
                "Remaining node after middle-position removal",
                a2,
                middlePositionForest.removeMin()
        );

        checkSame(
                "Last remaining node after middle-position removal",
                d2,
                middlePositionForest.removeMin()
        );

        HuffmanForest lastPositionForest = new HuffmanForest();

        HuffmanNode a3 = HuffmanNode.leaf('A', 5, 1);
        HuffmanNode b3 = HuffmanNode.leaf('B', 6, 2);
        HuffmanNode c3 = HuffmanNode.leaf('C', 1, 3);

        lastPositionForest.add(a3);
        lastPositionForest.add(b3);
        lastPositionForest.add(c3);

        checkSame(
                "Minimum at the last active position",
                c3,
                lastPositionForest.removeMin()
        );

        checkSame(
                "First remaining node after last-position removal",
                a3,
                lastPositionForest.removeMin()
        );

        checkSame(
                "Final remaining node after last-position removal",
                b3,
                lastPositionForest.removeMin()
        );

        pass("Minimum removal from different positions");
    }

    /**
     * Tests removal from a forest containing exactly one tree.
     */
    private static void testRemovalFromSingleElementForest() {

        HuffmanForest forest = new HuffmanForest();

        HuffmanNode node = HuffmanNode.leaf('A', 10, 1);

        forest.add(node);

        checkSame(
                "Single tree must be returned",
                node,
                forest.removeMin()
        );

        checkEquals(
                "Size after single-element removal",
                0,
                forest.size()
        );

        check(
                "Forest must be empty after single-element removal",
                forest.isEmpty()
        );

        pass("Single-element removal");
    }

    /**
     * Tests adding new trees after earlier trees have been removed.
     */
    private static void testReuseAfterRemoval() {

        HuffmanForest forest = new HuffmanForest();

        HuffmanNode[] nodes = new HuffmanNode[6];

        for (int i = 0; i < 6; i++) {

            nodes[i] = HuffmanNode.leaf(
                    (char) ('A' + i),
                    i + 1,
                    i + 1
            );

            forest.add(nodes[i]);
        }

        // Remove the minimum-frequency tree (A).
        checkSame(
                "First minimum tree must be removed",
                nodes[0],
                forest.removeMin()
        );

        checkEquals(
                "Size after removing one tree",
                5,
                forest.size()
        );

        // Insert a new tree after freeing one position.
        HuffmanNode replacement =
                HuffmanNode.leaf('A', 100, 7);

        forest.add(replacement);

        checkEquals(
                "Forest must accept a new tree after removal",
                6,
                forest.size()
        );

        // The remaining original trees must be selected first.
        for (int i = 1; i < 6; i++) {

            checkSame(
                    "Existing tree must precede the replacement",
                    nodes[i],
                    forest.removeMin()
            );
        }

        // The replacement has the highest frequency.
        checkSame(
                "Newly inserted tree must remain accessible",
                replacement,
                forest.removeMin()
        );

        check(
                "Forest must be empty after removing all trees",
                forest.isEmpty()
        );

        pass("Forest reuse after removal");
    }

    /**
     * Tests removal from an empty forest.
     */
    private static void testRemoveFromEmptyForest() {

        HuffmanForest forest = new HuffmanForest();

        expectThrows(
                NoSuchElementException.class,
                forest::removeMin,
                "Removing from an empty forest must fail"
        );

        checkEquals(
                "Empty forest size must remain zero",
                0,
                forest.size()
        );

        pass("Removal from empty forest");
    }

    /**
     * Checks a boolean condition.
     *
     * @param description description of the assertion
     * @param condition expected condition
     */
    private static void check(
            String description,
            boolean condition) {

        if (!condition) {
            throw new AssertionError(
                    "FAILED: " + description
            );
        }
    }

    /**
     * Compares two expected values.
     *
     * @param description assertion description
     * @param expected expected value
     * @param actual actual value
     */
    private static void checkEquals(
            String description,
            Object expected,
            Object actual) {

        if (!expected.equals(actual)) {
            throw new AssertionError(
                    "FAILED: " + description
                            + "\nExpected: " + expected
                            + "\nActual:   " + actual
            );
        }
    }

    /**
     * Checks whether two references point to the same object.
     *
     * @param description assertion description
     * @param expected expected object reference
     * @param actual actual object reference
     */
    private static void checkSame(
            String description,
            Object expected,
            Object actual) {

        if (expected != actual) {
            throw new AssertionError(
                    "FAILED: " + description
                            + "\nExpected and actual references differ."
            );
        }
    }

    /**
     * Verifies that an operation throws the expected exception.
     *
     * @param expectedType expected exception class
     * @param operation operation being tested
     * @param description assertion description
     */
    private static void expectThrows(
            Class<? extends RuntimeException> expectedType,
            Runnable operation,
            String description) {

        try {
            operation.run();

        } catch (RuntimeException exception) {

            if (expectedType.isInstance(exception)) {
                return;
            }

            throw new AssertionError(
                    "FAILED: " + description
                            + "\nExpected exception: "
                            + expectedType.getSimpleName()
                            + "\nActual exception: "
                            + exception.getClass().getSimpleName(),
                    exception
            );
        }

        throw new AssertionError(
                "FAILED: " + description
                        + "\nExpected exception: "
                        + expectedType.getSimpleName()
                        + "\nNo exception was thrown."
        );
    }

    /**
     * Reports a successfully completed test group.
     *
     * @param testName test group description
     */
    private static void pass(String testName) {

        passedTests++;

        System.out.println("[PASS] " + testName);
    }
}
