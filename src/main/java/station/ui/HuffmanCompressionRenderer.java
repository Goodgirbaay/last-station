package station.ui;

import java.util.Locale;
import java.util.Objects;

import station.huffman.HuffmanBuildResult;
import station.huffman.HuffmanCodeTable;
import station.huffman.HuffmanCompressionResult;
import station.huffman.HuffmanCompressionStats;

/**
 * Formats a complete Huffman compression result as a readable report.
 *
 * <p>The report includes the original event sequence, Huffman tree
 * construction steps, generated code table, encoded bit sequence,
 * decoding verification, and compression statistics.</p>
 *
 * <p>This renderer does not modify the compression result or perform
 * any encoding, decoding, or tree construction operations.</p>
 */
public final class HuffmanCompressionRenderer {
    /** Maximum preferred width of report lines. */
    private static final int LINE_WIDTH = 76;

    /** Renderer responsible for displaying Huffman tree construction. */
    private final HuffmanBuildRenderer buildRenderer =
            new HuffmanBuildRenderer();

    /**
     * Renders a complete Huffman compression report.
     *
     * @param result the verified compression result
     * @return the formatted compression report
     * @throws NullPointerException if the result is null
     */
    public String render(HuffmanCompressionResult result) {
        Objects.requireNonNull(
                result,
                "Compression result must not be null."
        );

        StringBuilder output = new StringBuilder();

        appendHeader(output);

        appendOriginalData(output, result);

        HuffmanBuildResult buildResult = result.getBuildResult();

        output.append('\n');
        output.append(buildRenderer.render(buildResult));

        appendCodeTable(
                output,
                buildResult,
                result.getCodeTable()
        );

        appendEncodedData(output, result);

        appendVerification(output, result);

        appendCompressionStatistics(
                output,
                result.getCompressionStats()
        );

        appendFooter(output);

        return output.toString();
    }

    /**
     * Appends the report title.
     *
     * @param output the output builder
     */
    private void appendHeader(StringBuilder output) {
        appendSeparator(output, '=');

        output.append(
                "                 HUFFMAN COMPRESSION REPORT\n"
        );

        appendSeparator(output, '=');
    }

    /**
     * Appends the original event sequence and its length.
     *
     * @param output the output builder
     * @param result the compression result
     */
    private void appendOriginalData(
            StringBuilder output,
            HuffmanCompressionResult result) {

        appendSectionTitle(output, "1. ORIGINAL EVENT DATA");

        output.append("Event count: ")
                .append(result.getCompressionStats().getOriginalEventCount())
                .append('\n');

        appendWrappedValue(
                output,
                "Event sequence: ",
                result.getOriginalEventLog()
        );

        output.append("Original size: ")
                .append(result.getCompressionStats().getOriginalBitCount())
                .append(" bits\n");
    }

    /**
     * Appends the generated Huffman code table.
     *
     * @param output the output builder
     * @param buildResult the tree construction result
     * @param codeTable the generated code table
     */
    private void appendCodeTable(
            StringBuilder output,
            HuffmanBuildResult buildResult,
            HuffmanCodeTable codeTable) {

        appendSectionTitle(output, "2. HUFFMAN CODE TABLE");

        output.append(
                String.format(
                        Locale.ROOT,
                        "  %-8s %-14s %s%n",
                        "SYMBOL",
                        "FREQUENCY",
                        "CODE"
                )
        );

        output.append("  --------------------------------\n");

        for (char symbol = 'A'; symbol <= 'F'; symbol++) {
            long frequency = buildResult.getFrequency(symbol);

            String code = codeTable.hasCode(symbol)
                    ? codeTable.getCode(symbol)
                    : "-";

            output.append(
                    String.format(
                            Locale.ROOT,
                            "  %-8c %-14d %s%n",
                            symbol,
                            frequency,
                            code
                    )
            );
        }

        output.append('\n');
    }

    /**
     * Appends the encoded binary representation.
     *
     * @param output the output builder
     * @param result the compression result
     */
    private void appendEncodedData(
            StringBuilder output,
            HuffmanCompressionResult result) {

        appendSectionTitle(output, "3. ENCODED DATA");

        output.append("Encoded bit count: ")
                .append(result.getEncodedBits().length())
                .append('\n');

        appendWrappedValue(
                output,
                "Encoded bits: ",
                result.getEncodedBits()
        );
    }

    /**
     * Appends the encode-decode verification result.
     *
     * <p>The original and decoded event sequences are compared
     * to verify the correctness of the Huffman implementation.</p>
     *
     * @param output the output builder
     * @param result the compression result
     *
     * @implNote Runs in O(L) time, where L is the event sequence length.
     */
    private void appendVerification(
            StringBuilder output,
            HuffmanCompressionResult result) {

        appendSectionTitle(output, "4. DECODING VERIFICATION");

        boolean verified = result.getOriginalEventLog().equals(
                result.getDecodedEventLog()
        );

        output.append("Decoded event count: ")
                .append(result.getDecodedEventLog().length())
                .append('\n');

        appendWrappedValue(
                output,
                "Decoded sequence: ",
                result.getDecodedEventLog()
        );

        output.append("Round-trip verification: ")
                .append(verified ? "PASS" : "FAIL")
                .append('\n');
    }

    /**
     * Appends the compression statistics.
     *
     * @param output the output builder
     * @param statistics the calculated compression statistics
     */
    private void appendCompressionStatistics(
            StringBuilder output,
            HuffmanCompressionStats statistics) {

        appendSectionTitle(output, "5. COMPRESSION STATISTICS");

        output.append("Original size: ")
                .append(statistics.getOriginalBitCount())
                .append(" bits\n");

        output.append("Compressed size: ")
                .append(statistics.getCompressedBitCount())
                .append(" bits\n");

        output.append("Bit difference: ")
                .append(statistics.getBitDifference())
                .append(" bits\n");

        if (!statistics.hasCompressionRatio()) {
            output.append("Compression ratio: N/A\n");
            output.append("Space reduction: N/A\n");

        } else {

            output.append("Compression ratio: ")
                    .append(
                            String.format(Locale.ROOT, "%.4f", statistics.getCompressionRatio())).append('\n');

            output.append("Space reduction: ").append(String.format(
                    Locale.ROOT, "%.2f%%", statistics.getSpaceReductionPercentage()))
                    .append('\n');
        }
    }

    /**
     * Appends a named section heading.
     *
     * @param output the output builder
     * @param title the section title
     */
    private void appendSectionTitle(StringBuilder output, String title) {
        output.append('\n');
        output.append(title).append('\n');

        appendSeparator(output, '-');
    }

    /**
     * Appends a value while keeping its lines within the preferred width.
     *
     * <p>Continuation lines are indented to align with the value
     * rather than the label.</p>
     *
     * @param output the output builder
     * @param label the value label
     * @param value the value to display
     */
    private void appendWrappedValue(StringBuilder output, String label, String value) {

        if (value.isEmpty()) {
            output.append(label).append("(empty)\n");

            return;
        }

        int indentation = label.length();

        int firstLineCapacity = Math.max(1, LINE_WIDTH - indentation);

        output.append(label);

        int offset = 0;

        int firstChunkSize = Math.min(firstLineCapacity, value.length());

        output.append(value, offset, offset + firstChunkSize);

        offset += firstChunkSize;

        output.append('\n');

        int continuationCapacity = Math.max(1, LINE_WIDTH - indentation);

        while (offset < value.length()) {
            output.append(" ".repeat(indentation));

            int chunkSize = Math.min(continuationCapacity, value.length() - offset);

            output.append(value, offset, offset + chunkSize);

            offset += chunkSize;

            output.append('\n');
        }
    }

    /**
     * Appends a horizontal separator.
     *
     * @param output the output builder
     * @param character the separator character
     */
    private void appendSeparator(StringBuilder output, char character) {

        for (int i = 0; i < LINE_WIDTH; i++) {
            output.append(character);
        }

        output.append('\n');
    }

    /**
     * Appends the report footer.
     *
     * @param output the output builder
     */
    private void appendFooter(StringBuilder output) {
        output.append('\n');
        appendSeparator(output, '=');

        output.append("             END OF HUFFMAN COMPRESSION REPORT\n");

        appendSeparator(output, '=');
    }
}