package station.huffman;

public class HuffmanCompressorTest {

    public static void main(String[] args) {

        testNormalCompression();
        testEmptyEventLog();
        testSingleSymbolCompression();
        testMultipleEventSequences();
        testInvalidEventLog();
        testNullEventLog();

        System.out.println(
                "HUFFMAN COMPRESSOR TESTS: All tests passed."
        );
    }

    private static void testNormalCompression() {

        HuffmanCompressor compressor = new HuffmanCompressor();

        HuffmanCompressionResult result =
                compressor.compress("AABBCDEF");

        assertEquals(
                "AABBCDEF",
                result.getOriginalEventLog(),
                "Original event log"
        );

        assertEquals(
                "AABBCDEF",
                result.getDecodedEventLog(),
                "Decoded event log"
        );

        assertEquals(
                "00000101100101110111",
                result.getEncodedBits(),
                "Encoded bit sequence"
        );

        assertEquals(
                5,
                result.getBuildResult().getMergeStepCount(),
                "Merge step count"
        );

        assertEquals(
                "00",
                result.getCodeTable().getCode('A'),
                "Code of A"
        );

        assertEquals(
                "111",
                result.getCodeTable().getCode('F'),
                "Code of F"
        );

        assertEquals(
                24,
                result.getCompressionStats().getOriginalBitCount(),
                "Original bit count"
        );

        assertEquals(
                20,
                result.getCompressionStats().getCompressedBitCount(),
                "Compressed bit count"
        );

        assertClose(
                16.6666666667,
                result.getCompressionStats().getSpaceReductionPercentage(),
                "Space reduction"
        );

        System.out.println("[PASS] Normal compression");
    }

    private static void testEmptyEventLog() {

        HuffmanCompressor compressor = new HuffmanCompressor();

        HuffmanCompressionResult result =
                compressor.compress("");

        assertEquals("", result.getOriginalEventLog(),
                "Empty original sequence");

        assertEquals("", result.getEncodedBits(),
                "Empty encoded sequence");

        assertEquals("", result.getDecodedEventLog(),
                "Empty decoded sequence");

        assertNull(result.getBuildResult().getRoot(),
                "Empty Huffman root");

        assertEquals(0, result.getCodeTable().size(),
                "Empty code table");

        assertEquals(0, result.getCompressionStats().getOriginalBitCount(),
                "Empty original bit count");

        System.out.println("[PASS] Empty event log");
    }

    private static void testSingleSymbolCompression() {

        HuffmanCompressor compressor = new HuffmanCompressor();

        HuffmanCompressionResult result =
                compressor.compress("AAAA");

        assertEquals("0000", result.getEncodedBits(),
                "Single-symbol encoded sequence");

        assertEquals("AAAA", result.getDecodedEventLog(),
                "Single-symbol decoded sequence");

        assertEquals(0, result.getBuildResult().getMergeStepCount(),
                "Single-symbol merge count");

        assertEquals("0", result.getCodeTable().getCode('A'),
                "Single-symbol Huffman code");

        assertClose(
                100.0 * (1.0 - 4.0 / 12.0),
                result.getCompressionStats().getSpaceReductionPercentage(),
                "Single-symbol reduction"
        );

        System.out.println("[PASS] Single-symbol compression");
    }

    private static void testMultipleEventSequences() {

        HuffmanCompressor compressor = new HuffmanCompressor();

        String[] inputs = {
                "A",
                "AAAA",
                "ABCDEF",
                "AABBCDEF",
                "FFFFFFFF",
                "FFFFEEEEDDDCCBBAAA",
                "ABACADAEAFABCDEF"
        };

        for (String input : inputs) {

            HuffmanCompressionResult result =
                    compressor.compress(input);

            assertEquals(
                    input,
                    result.getDecodedEventLog(),
                    "Round-trip verification for " + input
            );
        }

        System.out.println("[PASS] Multiple event sequences");
    }

    private static void testInvalidEventLog() {

        HuffmanCompressor compressor = new HuffmanCompressor();

        assertThrows(
                IllegalArgumentException.class,
                () -> compressor.compress("ABG")
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> compressor.compress("AB C")
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> compressor.compress("abc")
        );

        System.out.println("[PASS] Invalid event log detection");
    }

    private static void testNullEventLog() {

        HuffmanCompressor compressor = new HuffmanCompressor();

        assertThrows(
                NullPointerException.class,
                () -> compressor.compress(null)
        );

        System.out.println("[PASS] Null event log validation");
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

    private static void assertClose(
            double expected,
            double actual,
            String message) {

        double tolerance = 0.000001;

        if (Math.abs(expected - actual) > tolerance) {
            throw new AssertionError(
                    message + ": expected " + expected + ", got " + actual
            );
        }
    }

    private static void assertNull(
            Object value,
            String message) {

        if (value != null) {
            throw new AssertionError(
                    message + ": expected null."
            );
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
                    actual
            );
        }

        throw new AssertionError(
                "Expected exception: " + expected.getSimpleName()
        );
    }
}