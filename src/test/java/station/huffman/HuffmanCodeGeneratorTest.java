package station.huffman;

public class HuffmanCodeGeneratorTest {

    public static void main(String[] args) {

        testMultipleSymbols();
        testSingleSymbol();
        testEmptyTree();
        testDuplicateSymbols();

        System.out.println(
                "HUFFMAN CODE GENERATOR TESTS: All tests passed.");
    }

    private static void testMultipleSymbols() {

        HuffmanTreeBuilder builder = new HuffmanTreeBuilder();
        HuffmanCodeGenerator generator = new HuffmanCodeGenerator();

        HuffmanNode root = builder.build("AABBCDEF");

        HuffmanCodeTable table = generator.generate(root);

        assertEquals("00", table.getCode('A'), "Code of A");
        assertEquals("01", table.getCode('B'), "Code of B");
        assertEquals("100", table.getCode('C'), "Code of C");
        assertEquals("101", table.getCode('D'), "Code of D");
        assertEquals("110", table.getCode('E'), "Code of E");
        assertEquals("111", table.getCode('F'), "Code of F");

        assertEquals(6, table.size(), "Code table size");

        System.out.println("[PASS] Multiple-symbol generation");
    }

    private static void testSingleSymbol() {

        HuffmanTreeBuilder builder = new HuffmanTreeBuilder();
        HuffmanCodeGenerator generator = new HuffmanCodeGenerator();

        HuffmanNode root = builder.build("AAAA");

        HuffmanCodeTable table = generator.generate(root);

        assertEquals("0", table.getCode('A'), "Single-symbol code");
        assertEquals(1, table.size(), "Single-symbol table size");

        assertTrue(!table.hasCode('B'), "B must not have a code");

        System.out.println("[PASS] Single-symbol generation");
    }

    private static void testEmptyTree() {

        HuffmanCodeGenerator generator = new HuffmanCodeGenerator();

        HuffmanCodeTable table = generator.generate(null);

        assertEquals(0, table.size(), "Empty table size");

        assertTrue(!table.hasCode('A'), "Empty tree must have no codes");

        System.out.println("[PASS] Empty-tree generation");
    }

    private static void testDuplicateSymbols() {

        HuffmanNode first = HuffmanNode.leaf('A', 1, 1);
        HuffmanNode second = HuffmanNode.leaf('A', 1, 2);

        HuffmanNode root = HuffmanNode.parent(
                first,
                second,
                3);

        HuffmanCodeGenerator generator = new HuffmanCodeGenerator();

        assertThrows(
                IllegalArgumentException.class,
                () -> generator.generate(root));

        System.out.println("[PASS] Duplicate-symbol detection");
    }

    private static void assertEquals(
            Object expected,
            Object actual,
            String message) {

        if (!expected.equals(actual)) {
            throw new AssertionError(
                    message + ": expected " + expected + ", got " + actual);
        }
    }

    private static void assertEquals(
            int expected,
            int actual,
            String message) {

        if (expected != actual) {
            throw new AssertionError(
                    message + ": expected " + expected + ", got " + actual);
        }
    }

    private static void assertTrue(
            boolean condition,
            String message) {

        if (!condition) {
            throw new AssertionError(message);
        }
    }

    private static void assertThrows(
            Class<? extends Throwable> expected,
            Runnable operation) {

        try {
            operation.run();
        } catch (Throwable actual) {

            if (expected.isInstance(actual)) {
                return;
            }

            throw new AssertionError(
                    "Unexpected exception: " + actual.getClass().getSimpleName(),
                    actual);
        }

        throw new AssertionError(
                "Expected exception: " + expected.getSimpleName());
    }
}