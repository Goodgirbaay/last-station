package station.huffman;

public class HuffmanBuildTraceTest {

    public static void main(String[] args) {

        testDeterministicMergeOrder();
        testSingleSymbolLog();
        testEmptyLog();
        testBackwardCompatibility();
        testDefensiveCopies();

        System.out.println(
                "HUFFMAN BUILD TRACE TESTS: All tests passed."
        );
    }

    private static void testDeterministicMergeOrder() {

        HuffmanTreeBuilder builder = new HuffmanTreeBuilder();

        HuffmanBuildResult result =
                builder.buildWithTrace("AABBCDEF");

        long[] frequencies = result.getFrequencies();

        assertEquals(2, frequencies[0], "Frequency of A");
        assertEquals(2, frequencies[1], "Frequency of B");
        assertEquals(1, frequencies[2], "Frequency of C");
        assertEquals(1, frequencies[3], "Frequency of D");
        assertEquals(1, frequencies[4], "Frequency of E");
        assertEquals(1, frequencies[5], "Frequency of F");

        HuffmanMergeStep[] steps = result.getMergeSteps();

        assertEquals(5, steps.length, "Merge step count");

        // Step 1: C + D
        assertLeaf(steps[0].getLeftTree(), 'C', 1, 3);
        assertLeaf(steps[0].getRightTree(), 'D', 1, 4);

        assertMergedNode(
                steps[0].getMergedTree(),
                steps[0].getLeftTree(),
                steps[0].getRightTree(),
                2,
                7
        );

        assertEquals(5, steps[0].getRemainingTreeCount(),
                "Remaining trees after step 1");

        // Step 2: E + F
        assertLeaf(steps[1].getLeftTree(), 'E', 1, 5);
        assertLeaf(steps[1].getRightTree(), 'F', 1, 6);

        assertMergedNode(
                steps[1].getMergedTree(),
                steps[1].getLeftTree(),
                steps[1].getRightTree(),
                2,
                8
        );

        assertEquals(4, steps[1].getRemainingTreeCount(),
                "Remaining trees after step 2");

        // Step 3: A + B
        assertLeaf(steps[2].getLeftTree(), 'A', 2, 1);
        assertLeaf(steps[2].getRightTree(), 'B', 2, 2);

        assertMergedNode(
                steps[2].getMergedTree(),
                steps[2].getLeftTree(),
                steps[2].getRightTree(),
                4,
                9
        );

        assertEquals(3, steps[2].getRemainingTreeCount(),
                "Remaining trees after step 3");

        // Step 4: CD + EF
        assertSame(
                steps[0].getMergedTree(),
                steps[3].getLeftTree(),
                "Left tree of step 4"
        );

        assertSame(
                steps[1].getMergedTree(),
                steps[3].getRightTree(),
                "Right tree of step 4"
        );

        assertMergedNode(
                steps[3].getMergedTree(),
                steps[0].getMergedTree(),
                steps[1].getMergedTree(),
                4,
                10
        );

        assertEquals(2, steps[3].getRemainingTreeCount(),
                "Remaining trees after step 4");

        // Step 5: AB + CDEF
        assertSame(
                steps[2].getMergedTree(),
                steps[4].getLeftTree(),
                "Left tree of step 5"
        );

        assertSame(
                steps[3].getMergedTree(),
                steps[4].getRightTree(),
                "Right tree of step 5"
        );

        assertMergedNode(
                steps[4].getMergedTree(),
                steps[2].getMergedTree(),
                steps[3].getMergedTree(),
                8,
                11
        );

        assertEquals(1, steps[4].getRemainingTreeCount(),
                "Remaining trees after step 5");

        assertSame(
                result.getRoot(),
                steps[4].getMergedTree(),
                "Final root"
        );

        System.out.println("[PASS] Deterministic merge order");
    }

    private static void testSingleSymbolLog() {

        HuffmanTreeBuilder builder = new HuffmanTreeBuilder();

        HuffmanBuildResult result =
                builder.buildWithTrace("AAAA");

        assertEquals(0, result.getMergeStepCount(),
                "Single-symbol merge count");

        assertLeaf(result.getRoot(), 'A', 4, 1);

        System.out.println("[PASS] Single-symbol event log");
    }

    private static void testEmptyLog() {

        HuffmanTreeBuilder builder = new HuffmanTreeBuilder();

        HuffmanBuildResult result =
                builder.buildWithTrace("");

        assertNull(result.getRoot(), "Empty log root");

        assertEquals(0, result.getMergeStepCount(),
                "Empty log merge count");

        System.out.println("[PASS] Empty event log");
    }

    private static void testBackwardCompatibility() {

        HuffmanTreeBuilder builder = new HuffmanTreeBuilder();

        HuffmanNode oldRoot = builder.build("AABBCDEF");

        HuffmanBuildResult result =
                builder.buildWithTrace("AABBCDEF");

        assertTrue(oldRoot != null, "Old build result");

        assertEquals(
                result.getRoot().getFrequency(),
                oldRoot.getFrequency(),
                "Backward-compatible root frequency"
        );

        assertTrue(
                oldRoot.getCreationOrder() == result.getRoot().getCreationOrder(),
                "Backward-compatible root creation order"
        );

        System.out.println("[PASS] Existing build method");
    }

    private static void testDefensiveCopies() {

        HuffmanTreeBuilder builder = new HuffmanTreeBuilder();

        HuffmanBuildResult result =
                builder.buildWithTrace("AABBCDEF");

        long[] frequencies = result.getFrequencies();
        frequencies[0] = 999;

        assertEquals(
                2,
                result.getFrequency('A'),
                "Frequency defensive copy"
        );

        HuffmanMergeStep[] steps = result.getMergeSteps();
        steps[0] = null;

        assertTrue(
                result.getMergeSteps()[0] != null,
                "Merge steps defensive copy"
        );

        System.out.println("[PASS] Defensive copies");
    }

    private static void assertLeaf(
            HuffmanNode node,
            char symbol,
            long frequency,
            long creationOrder) {

        assertTrue(node != null, "Leaf must not be null");
        assertTrue(node.isLeaf(), "Node must be a leaf");
        assertEquals(symbol, node.getSymbol(), "Leaf symbol");
        assertEquals(frequency, node.getFrequency(), "Leaf frequency");
        assertEquals(creationOrder, node.getCreationOrder(),
                "Leaf creation order");
    }

    private static void assertMergedNode(
            HuffmanNode node,
            HuffmanNode expectedLeft,
            HuffmanNode expectedRight,
            long expectedFrequency,
            long expectedCreationOrder) {

        assertTrue(node != null, "Merged node must not be null");
        assertTrue(!node.isLeaf(), "Merged node must be internal");

        assertSame(expectedLeft, node.getLeft(), "Left child");
        assertSame(expectedRight, node.getRight(), "Right child");

        assertEquals(expectedFrequency, node.getFrequency(),
                "Merged frequency");

        assertEquals(expectedCreationOrder, node.getCreationOrder(),
                "Merged creation order");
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

    private static void assertEquals(
            char expected,
            char actual,
            String message) {

        if (expected != actual) {
            throw new AssertionError(
                    message + ": expected " + expected + ", got " + actual
            );
        }
    }

    private static void assertSame(
            Object expected,
            Object actual,
            String message) {

        if (expected != actual) {
            throw new AssertionError(
                    message + ": references are not identical."
            );
        }
    }

    private static void assertNull(Object value, String message) {

        if (value != null) {
            throw new AssertionError(
                    message + ": expected null."
            );
        }
    }

    private static void assertTrue(boolean condition, String message) {

        if (!condition) {
            throw new AssertionError(message);
        }
    }
}