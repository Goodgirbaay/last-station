package station.huffman;

public class HuffmanEncoderTest {

    public static void main(String[] args) {

        testMultipleSymbols();
        testSingleSymbol();
        testEmptyInput();
        testUnsupportedSymbols();
        testMissingCode();
        testNullArguments();

        System.out.println(
                "HUFFMAN ENCODER TESTS: All tests passed.");
    }

    private static void testMultipleSymbols() {

        HuffmanCodeTable table = createTable("AABBCDEF");

        HuffmanEncoder encoder = new HuffmanEncoder();

        String encoded = encoder.encode("AABBCDEF", table);

        assertEquals(
                "00000101100101110111",
                encoded,
                "Encoded event sequence");

        assertBitsOnly(encoded);

        System.out.println("[PASS] Multiple-symbol encoding");
    }

    private static void testSingleSymbol() {

        HuffmanCodeTable table = createTable("AAAA");

        HuffmanEncoder encoder = new HuffmanEncoder();

        String encoded = encoder.encode("AAAA", table);

        assertEquals(
                "0000",
                encoded,
                "Single-symbol encoding");

        System.out.println("[PASS] Single-symbol encoding");
    }

    private static void testEmptyInput() {

        HuffmanCodeTable table = createTable("");

        HuffmanEncoder encoder = new HuffmanEncoder();

        String encoded = encoder.encode("", table);

        assertEquals(
                "",
                encoded,
                "Empty input encoding");

        System.out.println("[PASS] Empty-input encoding");
    }

    private static void testUnsupportedSymbols() {

        HuffmanCodeTable table = createTable("ABCDEF");

        HuffmanEncoder encoder = new HuffmanEncoder();

        assertThrows(
                IllegalArgumentException.class,
                () -> encoder.encode("ABG", table));

        assertThrows(
                IllegalArgumentException.class,
                () -> encoder.encode("AbC", table));

        assertThrows(
                IllegalArgumentException.class,
                () -> encoder.encode("AB C", table));

        System.out.println("[PASS] Unsupported-symbol detection");
    }

    private static void testMissingCode() {

        HuffmanCodeTable table = new HuffmanCodeTable(
                new String[] { "0", "1", null, null, null, null });

        HuffmanEncoder encoder = new HuffmanEncoder();

        assertThrows(
                IllegalArgumentException.class,
                () -> encoder.encode("AC", table));

        System.out.println("[PASS] Missing-code detection");
    }

    private static void testNullArguments() {

        HuffmanEncoder encoder = new HuffmanEncoder();

        assertThrows(
                NullPointerException.class,
                () -> encoder.encode(null, createTable("A")));

        assertThrows(
                NullPointerException.class,
                () -> encoder.encode("A", null));

        System.out.println("[PASS] Null-argument validation");
    }

    private static HuffmanCodeTable createTable(String eventLog) {

        HuffmanTreeBuilder builder = new HuffmanTreeBuilder();
        HuffmanCodeGenerator generator = new HuffmanCodeGenerator();

        HuffmanNode root = builder.build(eventLog);

        return generator.generate(root);
    }

    private static void assertBitsOnly(String encoded) {

        for (int i = 0; i < encoded.length(); i++) {

            char bit = encoded.charAt(i);

            if (bit != '0' && bit != '1') {
                throw new AssertionError(
                        "Invalid character in encoded output: " + bit);
            }
        }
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
                    "Unexpected exception: "
                            + actual.getClass().getSimpleName(),
                    actual);
        }

        throw new AssertionError(
                "Expected exception: " + expected.getSimpleName());
    }
}