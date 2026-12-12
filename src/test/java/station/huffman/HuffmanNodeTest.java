package station.huffman;

/**
 * Unit tests for the HuffmanNode class.
 *
 * <p>Tests node construction, validation, immutability-related
 * behavior, child references, and frequency overflow handling.</p>
 */
public final class HuffmanNodeTest {

    private static int passedTests;

    private HuffmanNodeTest() {
        // Prevent instantiation.
    }

    /**
     * Executes all HuffmanNode tests.
     *
     * @param args command-line arguments (not used)
     */
    public static void main(String[] args) {

        testLeafCreation();
        testLeafValidation();
        testParentCreation();
        testNullChildren();
        testParentCreationOrder();
        testFrequencyOverflow();

        System.out.println();
        System.out.println("========================================");
        System.out.println("HUFFMAN NODE TESTS");
        System.out.println("All " + passedTests + " test groups passed.");
        System.out.println("========================================");
    }

    /**
     * Tests the creation and properties of a valid leaf.
     */
    private static void testLeafCreation() {

        HuffmanNode node = HuffmanNode.leaf('A', 5, 1);

        check("Leaf must be recognized as a leaf", node.isLeaf());

        checkEquals(
                "Leaf symbol",
                'A',
                node.getSymbol()
        );

        checkEquals(
                "Leaf frequency",
                5L,
                node.getFrequency()
        );

        checkEquals(
                "Leaf creation order",
                1L,
                node.getCreationOrder()
        );

        check("Leaf left child must be null", node.getLeft() == null);

        check("Leaf right child must be null", node.getRight() == null);

        pass("Valid leaf creation");
    }

    /**
     * Tests validation of leaf symbols, frequency, and creation order.
     */
    private static void testLeafValidation() {

        expectThrows(
                IllegalArgumentException.class,
                () -> HuffmanNode.leaf('G', 5, 1),
                "Invalid leaf symbol must be rejected"
        );

        expectThrows(
                IllegalArgumentException.class,
                () -> HuffmanNode.leaf('A', 0, 1),
                "Zero leaf frequency must be rejected"
        );

        expectThrows(
                IllegalArgumentException.class,
                () -> HuffmanNode.leaf('A', -5, 1),
                "Negative leaf frequency must be rejected"
        );

        expectThrows(
                IllegalArgumentException.class,
                () -> HuffmanNode.leaf('A', 5, 0),
                "Zero creation order must be rejected"
        );

        expectThrows(
                IllegalArgumentException.class,
                () -> HuffmanNode.leaf('A', 5, -1),
                "Negative creation order must be rejected"
        );

        pass("Leaf argument validation");
    }

    /**
     * Tests creation of an internal node and its child references.
     */
    private static void testParentCreation() {

        HuffmanNode left = HuffmanNode.leaf('A', 5, 1);
        HuffmanNode right = HuffmanNode.leaf('B', 7, 2);

        HuffmanNode parent = HuffmanNode.parent(
                left,
                right,
                3
        );

        check(
                "Internal node must not be recognized as a leaf",
                !parent.isLeaf()
        );

        checkEquals(
                "Internal node symbol",
                '\0',
                parent.getSymbol()
        );

        checkEquals(
                "Combined frequency",
                12L,
                parent.getFrequency()
        );

        checkEquals(
                "Internal node creation order",
                3L,
                parent.getCreationOrder()
        );

        check(
                "Left child reference must be preserved",
                parent.getLeft() == left
        );

        check(
                "Right child reference must be preserved",
                parent.getRight() == right
        );

        pass("Valid internal node creation");
    }

    /**
     * Tests rejection of internal nodes with missing children.
     */
    private static void testNullChildren() {

        HuffmanNode node = HuffmanNode.leaf('A', 5, 1);

        expectThrows(
                NullPointerException.class,
                () -> HuffmanNode.parent(null, node, 2),
                "Null left child must be rejected"
        );

        expectThrows(
                NullPointerException.class,
                () -> HuffmanNode.parent(node, null, 2),
                "Null right child must be rejected"
        );

        pass("Null child validation");
    }

    /**
     * Tests the creation-order constraint of internal nodes.
     */
    private static void testParentCreationOrder() {

        HuffmanNode left = HuffmanNode.leaf('A', 5, 1);
        HuffmanNode right = HuffmanNode.leaf('B', 7, 2);

        expectThrows(
                IllegalArgumentException.class,
                () -> HuffmanNode.parent(left, right, 2),
                "Parent order equal to a child order must be rejected"
        );

        expectThrows(
                IllegalArgumentException.class,
                () -> HuffmanNode.parent(left, right, 1),
                "Parent order smaller than child orders must be rejected"
        );

        pass("Internal node creation-order validation");
    }

    /**
     * Tests detection of frequency overflow during parent creation.
     */
    private static void testFrequencyOverflow() {

        HuffmanNode left = HuffmanNode.leaf(
                'A',
                Long.MAX_VALUE,
                1
        );

        HuffmanNode right = HuffmanNode.leaf(
                'B',
                1,
                2
        );

        expectThrows(
                ArithmeticException.class,
                () -> HuffmanNode.parent(left, right, 3),
                "Frequency overflow must be detected"
        );

        pass("Frequency overflow protection");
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
