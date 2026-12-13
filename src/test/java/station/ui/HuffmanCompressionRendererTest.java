package station.ui;

import station.huffman.HuffmanCompressionResult;
import station.huffman.HuffmanCompressor;

public class HuffmanCompressionRendererTest {

    public static void main(String[] args) {

        testNormalReport();
        testEmptyEventLog();
        testSingleSymbolReport();
        testLongValues();
        testNullResult();

        System.out.println(
                "HUFFMAN COMPRESSION RENDERER TESTS: All tests passed."
        );
    }

    private static void testNormalReport() {

        HuffmanCompressor compressor = new HuffmanCompressor();

        HuffmanCompressionResult result =
                compressor.compress("AABBCDEF");

        HuffmanCompressionRenderer renderer =
                new HuffmanCompressionRenderer();

        String report = renderer.render(result);

        assertContains(report, "HUFFMAN COMPRESSION REPORT");
        assertContains(report, "AABBCDEF");
        assertContains(report, "HUFFMAN TREE CONSTRUCTION");
        assertContains(report, "HUFFMAN CODE TABLE");
        assertContains(report, "Encoded bit count: 20");
        assertContains(report, "00000101100101110111");
        assertContains(report, "Round-trip verification: PASS");
        assertContains(report, "Compression ratio: 0.8333");
        assertContains(report, "Space reduction: 16.67%");
        assertContains(report, "END OF HUFFMAN COMPRESSION REPORT");
        assertContains(report, "Decoded sequence: AABBCDEF");
        assertContains(report, "Minimum-selection strategy:");
        assertContains(report, "Complete construction: O(L + k^2)");

        System.out.println("[PASS] Normal compression report");
    }

    private static void testEmptyEventLog() {

        HuffmanCompressor compressor = new HuffmanCompressor();

        HuffmanCompressionResult result =
                compressor.compress("");

        HuffmanCompressionRenderer renderer =
                new HuffmanCompressionRenderer();

        String report = renderer.render(result);

        assertContains(report, "Event sequence: (empty)");
        assertContains(report, "No events were recorded.");
        assertContains(report, "Compression ratio: N/A");
        assertContains(report, "Space reduction: N/A");
        assertContains(report, "Round-trip verification: PASS");
        assertContains(report, "Decoded sequence: (empty)");

        System.out.println("[PASS] Empty-event report");
    }

    private static void testSingleSymbolReport() {

        HuffmanCompressor compressor = new HuffmanCompressor();

        HuffmanCompressionResult result =
                compressor.compress("AAAA");

        HuffmanCompressionRenderer renderer =
                new HuffmanCompressionRenderer();

        String report = renderer.render(result);

        assertContains(report, "No merge operations are required.");
        assertContains(report, "A        4              0");
        assertContains(report, "Encoded bits: 0000");
        assertContains(report, "Round-trip verification: PASS");
        assertContains(report, "Compressed size: 4 bits");

        System.out.println("[PASS] Single-symbol report");
    }

    private static void testLongValues() {

        String original = "A".repeat(100);

        HuffmanCompressor compressor = new HuffmanCompressor();

        HuffmanCompressionResult result =
                compressor.compress(original);

        HuffmanCompressionRenderer renderer =
                new HuffmanCompressionRenderer();

        String report = renderer.render(result);

        assertContains(report, "Event sequence:");
        assertContains(report, "Encoded bits:");

        String[] lines = report.split("\\R");

        for (String line : lines) {

            if (line.length() > 76) {
                throw new AssertionError(
                        "Report line exceeds the preferred width: "
                                + line.length()
                );
            }
        }

        System.out.println("[PASS] Long-value wrapping");
    }

    private static void testNullResult() {

        HuffmanCompressionRenderer renderer =
                new HuffmanCompressionRenderer();

        assertThrows(
                NullPointerException.class,
                () -> renderer.render(null)
        );

        System.out.println("[PASS] Null-result validation");
    }

    private static void assertContains(
            String actual,
            String expected) {

        if (!actual.contains(expected)) {
            throw new AssertionError(
                    "Expected text was not found: " + expected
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