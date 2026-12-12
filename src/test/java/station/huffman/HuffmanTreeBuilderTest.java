
package station.huffman;

/**
 * Integration tests for the HuffmanTreeBuilder class.
 *
 * <p>Tests empty logs, single-symbol logs, invalid input,
 * multi-symbol construction, and deterministic tie-breaking.</p>
 */
public final class HuffmanTreeBuilderTest {

    private static int passedTests;

    private HuffmanTreeBuilderTest() {
        // Prevent instantiation.
    }

    /**
     * Executes all HuffmanTreeBuilder tests.
     *
     * @param args command-line arguments (not used)
     */
    public static void main(String[] args) {

        testEmptyEventLog();
        testNullEventLog();
        testInvalidSymbols();
        testSingleSymbolEventLog();
        testMultipleSymbols();
        testDeterministicTreeConstruction();

        System.out.println();
        System.out.println("========================================");
        System.out.println("HUFFMAN TREE BUILDER TESTS");
        System.out.println("All " + passedTests + " test groups passed.");
        System.out.println("========================================");
    }

    /**
     * Tests building a tree from an empty event log.
     */
    private static void testEmptyEventLog() {

        HuffmanTreeBuilder builder = new HuffmanTreeBuilder();

        HuffmanNode root = builder.build("");

        check(
                "Empty event log must produce no tree",
                root == null
        );

        pass("Empty event log");
    }

    /**
     * Tests rejection of a null event log.
     */
    private static void testNullEventLog() {

        HuffmanTreeBuilder builder = new HuffmanTreeBuilder();

        expectThrows(
                NullPointerException.class,
                () -> builder.build(null),
                "Null event log must be rejected"
        );

        pass("Null event log validation");
    }

    /**
     * Tests rejection of unsupported event symbols.
     */
    private static void testInvalidSymbols() {

        HuffmanTreeBuilder builder = new HuffmanTreeBuilder();

        expectThrows(
                IllegalArgumentException.class,
                () -> builder.build("AABBG"),
                "Unsupported symbol G must be rejected"
        );

        expectThrows(
                IllegalArgumentException.class,
                () -> builder.build("AABBa"),
                "Lowercase symbols must be rejected"
        );

        expectThrows(
                IllegalArgumentException.class,
                () -> builder.build("AB C"),
                "Whitespace must be rejected"
        );

        pass("Invalid event symbol validation");
    }

    /**
     * Tests construction from an event log containing one distinct symbol.
     */
    private static void testSingleSymbolEventLog() {

        HuffmanTreeBuilder builder = new HuffmanTreeBuilder();

        HuffmanNode root = builder.build("AAAAA");

        check(
                "Single-symbol tree must not be null",
                root != null
        );

        check(
                "Single-symbol tree must contain one leaf",
                root.isLeaf()
        );

        checkEquals(
                "Single-symbol tree symbol",
                'A',
                root.getSymbol()
        );

        checkEquals(
                "Single-symbol frequency",
                5L,
                root.getFrequency()
        );

        checkEquals(
                "Single-symbol creation order",
                1L,
                root.getCreationOrder()
        );

        check(
                "Single-symbol tree must have no children",
                root.getLeft() == null && root.getRight() == null
        );

        pass("Single-symbol event log");
    }

    /**
     * Tests construction from an event log containing all six symbols.
     */
    private static void testMultipleSymbols() {

        HuffmanTreeBuilder builder = new HuffmanTreeBuilder();

        HuffmanNode root = builder.build("AABBCDEF");

        check(
                "Root must not be null",
                root != null
        );

        check(
                "Root must be an internal node",
                !root.isLeaf()
        );

        checkEquals(
                "Total root frequency",
                8L,
                root.getFrequency()
        );

        checkEquals(
                "Root creation order",
                11L,
                root.getCreationOrder()
        );

        checkEquals(
                "Root left subtree frequency",
                4L,
                root.getLeft().getFrequency()
        );

        checkEquals(
                "Root right subtree frequency",
                4L,
                root.getRight().getFrequency()
        );

        pass("Multiple-symbol event log");
    }

    /**
     * Verifies the exact tree structure produced by deterministic
     * frequency and creation-order tie-breaking.
     *
     * <p>The event log AABBCDEF must produce the following merges:
     *
     * <ol>
     *   <li>C(1) + D(1) = CD(2)</li>
     *   <li>E(1) + F(1) = EF(2)</li>
     *   <li>A(2) + B(2) = AB(4)</li>
     *   <li>CD(2) + EF(2) = CDEF(4)</li>
     *   <li>AB(4) + CDEF(4) = ROOT(8)</li>
     * </ol>
     * </p>
     */
    private static void testDeterministicTreeConstruction() {

        HuffmanTreeBuilder builder = new HuffmanTreeBuilder();

        HuffmanNode root = builder.build("AABBCDEF");

        // Verify the root.
        checkInternalNode(root, 8, 11);

        // Verify the left subtree: AB.
        HuffmanNode ab = root.getLeft();

        checkInternalNode(ab, 4, 9);

        checkLeaf(ab.getLeft(), 'A', 2, 1);
        checkLeaf(ab.getRight(), 'B', 2, 2);

        // Verify the right subtree: CDEF.
        HuffmanNode cdef = root.getRight();

        checkInternalNode(cdef, 4, 10);

        // Verify the CD subtree.
        HuffmanNode cd = cdef.getLeft();

        checkInternalNode(cd, 2, 7);

        checkLeaf(cd.getLeft(), 'C', 1, 3);
        checkLeaf(cd.getRight(), 'D', 1, 4);

        // Verify the EF subtree.
        HuffmanNode ef = cdef.getRight();

        checkInternalNode(ef, 2, 8);

        checkLeaf(ef.getLeft(), 'E', 1, 5);
        checkLeaf(ef.getRight(), 'F', 1, 6);

        pass("Deterministic tree structure and tie-breaking");
    }

    /**
     * Verifies that a node is a valid internal node
     * with the expected frequency and creation order.
     *
     * @param node the node to inspect
     * @param expectedFrequency expected frequency
     * @param expectedCreationOrder expected creation order
     */
    private static void checkInternalNode(
            HuffmanNode node,
            long expectedFrequency,
            long expectedCreationOrder) {

        check(
                "Internal node must not be null",
                node != null
        );

        check(
                "Node must be internal",
                !node.isLeaf()
        );

        checkEquals(
                "Internal node symbol",
                '\0',
                node.getSymbol()
        );

        checkEquals(
                "Internal node frequency",
                expectedFrequency,
                node.getFrequency()
        );

        checkEquals(
                "Internal node creation order",
                expectedCreationOrder,
                node.getCreationOrder()
        );

        check(
                "Internal node must have two children",
                node.getLeft() != null && node.getRight() != null
        );
    }

    /**
     * Verifies a leaf node's symbol, frequency, and creation order.
     *
     * @param node the leaf to inspect
     * @param expectedSymbol expected event symbol
     * @param expectedFrequency expected frequency
     * @param expectedCreationOrder expected creation order
     */
    private static void checkLeaf(
            HuffmanNode node,
            char expectedSymbol,
            long expectedFrequency,
            long expectedCreationOrder) {

        check(
                "Leaf node must not be null",
                node != null
        );

        check(
                "Node must be a leaf",
                node.isLeaf()
        );

        checkEquals(
                "Leaf symbol",
                expectedSymbol,
                node.getSymbol()
        );

        checkEquals(
                "Leaf frequency",
                expectedFrequency,
                node.getFrequency()
        );

        checkEquals(
                "Leaf creation order",
                expectedCreationOrder,
                node.getCreationOrder()
        );

        check(
                "Leaf must not have children",
                node.getLeft() == null && node.getRight() == null
        );
    }

    /**
     * Checks a boolean condition.
     *
     * @param description assertion description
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
