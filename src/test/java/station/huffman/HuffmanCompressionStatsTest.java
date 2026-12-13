package station.huffman;

public class HuffmanCompressionStatsTest {

    public static void main(String[] args) {

        testNormalCompression();
        testSingleSymbolCompression();
        testEmptyInput();
        testNoSizeReduction();
        testNegativeReduction();
        testInvalidInputs();

        System.out.println(
                "HUFFMAN COMPRESSION STATS TESTS: All tests passed."
        );
    }

    private static void testNormalCompression() {

        HuffmanCompressionStats stats =
                new HuffmanCompressionStats(
                        "AABBCDEF",
                        "00000101100101110111"
                );

        assertEquals(8, stats.getOriginalEventCount(),
                "Original event count");

        assertEquals(24, stats.getOriginalBitCount(),
                "Original bit count");

        assertEquals(20, stats.getCompressedBitCount(),
                "Compressed bit count");

        assertEquals(4, stats.getBitDifference(),
                "Bit difference");

        assertClose(
                20.0 / 24.0,
                stats.getCompressionRatio(),
                "Compression ratio"
        );

        assertClose(
                100.0 * (1.0 - 20.0 / 24.0),
                stats.getSpaceReductionPercentage(),
                "Space reduction percentage"
        );

        System.out.println("[PASS] Normal compression statistics");
    }

    private static void testSingleSymbolCompression() {

        HuffmanCompressionStats stats =
                new HuffmanCompressionStats(
                        "AAAA",
                        "0000"
                );

        assertEquals(12, stats.getOriginalBitCount(),
                "Single-symbol original bits");

        assertEquals(4, stats.getCompressedBitCount(),
                "Single-symbol compressed bits");

        assertClose(
                1.0 / 3.0,
                stats.getCompressionRatio(),
                "Single-symbol compression ratio"
        );

        assertClose(
                100.0 * (1.0 - 1.0 / 3.0),
                stats.getSpaceReductionPercentage(),
                "Single-symbol reduction"
        );

        System.out.println("[PASS] Single-symbol compression");
    }

    private static void testEmptyInput() {

        HuffmanCompressionStats stats =
                new HuffmanCompressionStats("", "");

        assertEquals(0, stats.getOriginalEventCount(),
                "Empty event count");

        assertEquals(0, stats.getOriginalBitCount(),
                "Empty original bits");

        assertEquals(0, stats.getCompressedBitCount(),
                "Empty compressed bits");

        assertTrue(
                !stats.hasCompressionRatio(),
                "Empty input must not have a compression ratio"
        );

        assertThrows(
                IllegalStateException.class,
                stats::getCompressionRatio
        );

        assertThrows(
                IllegalStateException.class,
                stats::getSpaceReductionPercentage
        );

        System.out.println("[PASS] Empty-input statistics");
    }

    private static void testNoSizeReduction() {

        HuffmanCompressionStats stats =
                new HuffmanCompressionStats(
                        "AB",
                        "000111"
                );

        assertEquals(6, stats.getOriginalBitCount(),
                "Original bits");

        assertEquals(6, stats.getCompressedBitCount(),
                "Compressed bits");

        assertClose(
                1.0,
                stats.getCompressionRatio(),
                "Ratio without size reduction"
        );

        assertClose(
                0.0,
                stats.getSpaceReductionPercentage(),
                "Reduction without size change"
        );

        System.out.println("[PASS] No size reduction");
    }

    private static void testNegativeReduction() {

        HuffmanCompressionStats stats =
                new HuffmanCompressionStats(
                        "AB",
                        "00011100"
                );

        assertEquals(-2, stats.getBitDifference(),
                "Negative bit difference");

        assertClose(
                8.0 / 6.0,
                stats.getCompressionRatio(),
                "Ratio when encoding increases size"
        );

        assertClose(
                100.0 * (1.0 - 8.0 / 6.0),
                stats.getSpaceReductionPercentage(),
                "Negative reduction percentage"
        );

        System.out.println("[PASS] Negative size reduction");
    }

    private static void testInvalidInputs() {

        assertThrows(
                NullPointerException.class,
                () -> new HuffmanCompressionStats(null, "")
        );

        assertThrows(
                NullPointerException.class,
                () -> new HuffmanCompressionStats("A", null)
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> new HuffmanCompressionStats("AG", "01")
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> new HuffmanCompressionStats("AB", "012")
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> new HuffmanCompressionStats("", "0")
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> new HuffmanCompressionStats("A", "")
        );

        System.out.println("[PASS] Invalid-input validation");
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