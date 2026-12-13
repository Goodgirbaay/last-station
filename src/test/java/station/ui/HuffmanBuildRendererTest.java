package station.ui;

import station.huffman.HuffmanBuildResult;
import station.huffman.HuffmanTreeBuilder;

public class HuffmanBuildRendererTest {
    public static void main(String[] args) {

        HuffmanTreeBuilder builder = new HuffmanTreeBuilder();
        HuffmanBuildRenderer renderer = new HuffmanBuildRenderer();

        testMultipleSymbols(builder, renderer);
        testSingleSymbol(builder, renderer);
        testEmptyLog(builder, renderer);

        System.out.println(
                "HUFFMAN BUILD RENDERER TESTS: All tests passed."
        );
    }

    private static void testMultipleSymbols(
            HuffmanTreeBuilder builder,
            HuffmanBuildRenderer renderer) {

        HuffmanBuildResult result =
                builder.buildWithTrace("AABBCDEF");

        String report = renderer.render(result);

        assertContains(report, "Step 1/5");
        assertContains(report, "Step 5/5");

        assertContains(report, "C:1");
        assertContains(report, "D:1");
        assertContains(report, "E:1");
        assertContains(report, "F:1");

        assertContains(report, "Combined frequency: 1 + 1 = 2");
        assertContains(report, "Remaining trees: 5");
        assertContains(report, "Remaining trees: 1");

        assertContains(report, "Final Huffman tree:");

        assertContains(report, "Minimum-selection strategy:");
        assertContains(report, "removeMin() scans all k active roots");
        assertContains(report, "Time and space complexity:");
        assertContains(report, "All k - 1 merges: O(k^2)");
        assertContains(report, "Complete construction: O(L + k^2)");
        assertContains(report, "Auxiliary storage: O(k)");

        System.out.println("[PASS] Multiple-symbol rendering");
    }

    private static void testSingleSymbol(
            HuffmanTreeBuilder builder,
            HuffmanBuildRenderer renderer) {

        HuffmanBuildResult result =
                builder.buildWithTrace("AAAA");

        String report = renderer.render(result);

        assertContains(report, "No merge operations are required.");
        assertContains(report, "A:4");

        if (report.contains("Step 1/")) {
            throw new AssertionError(
                    "Single-symbol input must not contain merge steps."
            );
        }

        System.out.println("[PASS] Single-symbol rendering");
    }

    private static void testEmptyLog(
            HuffmanTreeBuilder builder,
            HuffmanBuildRenderer renderer) {

        HuffmanBuildResult result =
                builder.buildWithTrace("");

        String report = renderer.render(result);

        assertContains(report, "No events were recorded.");
        assertContains(report, "No Huffman tree was created.");

        System.out.println("[PASS] Empty-log rendering");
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
}