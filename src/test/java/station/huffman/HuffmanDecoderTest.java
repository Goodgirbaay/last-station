package station.huffman;

public class HuffmanDecoderTest {

    public static void main(String[] args) {

        testMultipleSymbols();
        testRoundTrip();
        testSingleSymbol();
        testEmptyTree();
        testInvalidBits();
        testTruncatedSequence();
        testNullInput();

        System.out.println(
                "HUFFMAN DECODER TESTS: All tests passed.");
    }

    private static void testMultipleSymbols() {

        HuffmanTreeBuilder builder = new HuffmanTreeBuilder();
        HuffmanDecoder decoder = new HuffmanDecoder();

        HuffmanNode root = builder.build("AABBCDEF");

        String decoded = decoder.decode(
                "00000101100101110111",
                root);

        assertEquals(
                "AABBCDEF",
                decoded,
                "Decoded event sequence");

        System.out.println("[PASS] Multiple-symbol decoding");
    }

    private static void testRoundTrip() {

        String[] testInputs = {
                "A",
                "AAAA",
                "ABCDEF",
                "AABBCDEF",
                "FFFFEEEEDDDCCBBAAA",
                "ABACADAEAFABCDEF"
        };

        HuffmanTreeBuilder builder = new HuffmanTreeBuilder();
        HuffmanCodeGenerator generator = new HuffmanCodeGenerator();
        HuffmanEncoder encoder = new HuffmanEncoder();
        HuffmanDecoder decoder = new HuffmanDecoder();

        for (String original : testInputs) {

            HuffmanNode root = builder.build(original);

            HuffmanCodeTable table = generator.generate(root);

            String encoded = encoder.encode(original, table);

            String decoded = decoder.decode(encoded, root);

            assertEquals(
                    original,
                    decoded,
                    "Round-trip test for " + original);
        }

        System.out.println("[PASS] Encode-decode round trip");
    }

    private static void testSingleSymbol() {

        HuffmanTreeBuilder builder = new HuffmanTreeBuilder();
        HuffmanDecoder decoder = new HuffmanDecoder();

        HuffmanNode root = builder.build("AAAA");

        assertEquals(
                "AAAA",
                decoder.decode("0000", root),
                "Single-symbol decoding");

        assertEquals(
                "",
                decoder.decode("", root),
                "Empty bit sequence with single-symbol tree");

        assertThrows(
                IllegalArgumentException.class,
                () -> decoder.decode("1", root));

        assertThrows(
                IllegalArgumentException.class,
                () -> decoder.decode("01", root));

        System.out.println("[PASS] Single-symbol decoding");
    }

    private static void testEmptyTree() {

        HuffmanDecoder decoder = new HuffmanDecoder();

        assertEquals(
                "",
                decoder.decode("", null),
                "Empty tree decoding");

        assertThrows(
                IllegalArgumentException.class,
                () -> decoder.decode("0", null));

        System.out.println("[PASS] Empty-tree decoding");
    }

    private static void testInvalidBits() {

        HuffmanTreeBuilder builder = new HuffmanTreeBuilder();
        HuffmanDecoder decoder = new HuffmanDecoder();

        HuffmanNode root = builder.build("AABBCDEF");

        assertThrows(
                IllegalArgumentException.class,
                () -> decoder.decode("0102", root));

        assertThrows(
                IllegalArgumentException.class,
                () -> decoder.decode("01A", root));

        assertThrows(
                IllegalArgumentException.class,
                () -> decoder.decode("01 01", root));

        System.out.println("[PASS] Invalid-bit detection");
    }

    private static void testTruncatedSequence() {

        HuffmanTreeBuilder builder = new HuffmanTreeBuilder();
        HuffmanDecoder decoder = new HuffmanDecoder();

        HuffmanNode root = builder.build("AABBCDEF");

        /*
         * The first bit leads to an internal node.
         * No complete symbol has been decoded at the end.
         */
        assertThrows(
                IllegalArgumentException.class,
                () -> decoder.decode("0", root));

        System.out.println("[PASS] Truncated-sequence detection");
    }

    private static void testNullInput() {

        HuffmanDecoder decoder = new HuffmanDecoder();

        HuffmanNode root = new HuffmanTreeBuilder().build("A");

        assertThrows(
                NullPointerException.class,
                () -> decoder.decode(null, root));

        System.out.println("[PASS] Null-input validation");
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