package station.huffman;

import java.util.Objects;

/**
 * Stores the complete result of a Huffman compression operation.
 *
 * <p>The result includes the original event sequence, the Huffman
 * tree construction details, the generated code table, the encoded
 * bit sequence, the decoded sequence, and compression statistics.</p>
 *
 * <p>An instance is created only after the encoded sequence has been
 * successfully decoded and verified against the original input.</p>
 *
 * <p>This class is immutable. All referenced result objects are
 * themselves immutable.</p>
 */
public final class HuffmanCompressionResult {
    /** Original event sequence before compression. */
    private final String originalEventLog;

    /** Complete Huffman tree construction result. */
    private final HuffmanBuildResult buildResult;

    /** Generated Huffman code table. */
    private final HuffmanCodeTable codeTable;

    /** Encoded binary representation. */
    private final String encodedBits;

    /** Event sequence reconstructed by decoding. */
    private final String decodedEventLog;

    /** Statistics describing compression effectiveness. */
    private final HuffmanCompressionStats compressionStats;

    /**
     * Creates a complete and verified compression result.
     *
     * <p>This constructor is package-private because compression
     * results should normally be produced by HuffmanCompressor.</p>
     *
     * @param originalEventLog original event sequence
     * @param buildResult Huffman tree construction result
     * @param codeTable generated Huffman code table
     * @param encodedBits encoded binary representation
     * @param decodedEventLog decoded event sequence
     * @param compressionStats compression statistics
     *
     * @throws NullPointerException if any argument is null
     * @throws IllegalArgumentException if the decoded sequence differs
     *         from the original sequence or the supplied components
     *         are inconsistent
     *
     * @implNote Validation runs in O(L) time, where L is the
     * original event-log length. The supported alphabet contains
     * exactly six symbols, so frequency validation requires
     * six linear scans of the original sequence.
     */
    HuffmanCompressionResult(
            String originalEventLog,
            HuffmanBuildResult buildResult,
            HuffmanCodeTable codeTable,
            String encodedBits,
            String decodedEventLog,
            HuffmanCompressionStats compressionStats) {

        this.originalEventLog = Objects.requireNonNull(originalEventLog, "Original event log must not be null.");

        this.buildResult = Objects.requireNonNull(buildResult, "Build result must not be null.");

        this.codeTable = Objects.requireNonNull(codeTable, "Code table must not be null.");

        this.encodedBits = Objects.requireNonNull(encodedBits, "Encoded bits must not be null.");

        this.decodedEventLog = Objects.requireNonNull(decodedEventLog, "Decoded event log must not be null.");

        this.compressionStats = Objects.requireNonNull(compressionStats, "Compression statistics must not be null.");

        validateResult();
    }

    /**
     * Validates the consistency of all components in the result.
     *
     * @throws IllegalArgumentException if the components are inconsistent
     *
     * @implNote Runs in O(L) time. The original sequence is
     * scanned once for each of the six supported symbols.
     */
    private void validateResult() {
        if (!originalEventLog.equals(decodedEventLog)) {
            throw new IllegalArgumentException("Decoded event log does not match the original event log.");
        }

        if (compressionStats.getOriginalEventCount() != originalEventLog.length()) {
            throw new IllegalArgumentException("Compression statistics contain an incorrect event count.");
        }

        if (compressionStats.getCompressedBitCount() != encodedBits.length()) {
            throw new IllegalArgumentException("Compression statistics contain an incorrect encoded size.");
        }

        for (char symbol = 'A'; symbol <= 'F'; symbol++) {
            long expectedFrequency = 0;

            for (int i = 0; i < originalEventLog.length(); i++) {
                if (originalEventLog.charAt(i) == symbol) {
                    expectedFrequency++;
                }
            }

            if (buildResult.getFrequency(symbol) != expectedFrequency) {
                throw new IllegalArgumentException("Incorrect frequency for symbol: " + symbol);
            }

            if ((expectedFrequency > 0) != codeTable.hasCode(symbol)) {
                throw new IllegalArgumentException("Code table does not match the original symbols: " + symbol);
            }
        }
    }

    /**
     * Returns the original event sequence.
     *
     * @return the uncompressed event sequence
     *
     * @implNote Runs in O(1) time.
     */
    public String getOriginalEventLog() {
        return originalEventLog;
    }

    /**
     * Returns the complete Huffman tree construction result.
     *
     * @return the build result containing the root and merge steps
     *
     * @implNote Runs in O(1) time.
     */
    public HuffmanBuildResult getBuildResult() {
        return buildResult;
    }

    /**
     * Returns the generated Huffman code table.
     *
     * @return the code table
     *
     * @implNote Runs in O(1) time.
     */
    public HuffmanCodeTable getCodeTable() {
        return codeTable;
    }

    /**
     * Returns the encoded binary representation.
     *
     * @return the compressed bit sequence
     *
     * @implNote Runs in O(1) time.
     */
    public String getEncodedBits() {
        return encodedBits;
    }

    /**
     * Returns the decoded event sequence.
     *
     * @return the reconstructed event sequence
     *
     * @implNote Runs in O(1) time.
     */
    public String getDecodedEventLog() {
        return decodedEventLog;
    }

    /**
     * Returns the compression statistics.
     *
     * @return the compression statistics
     *
     * @implNote Runs in O(1) time.
     */
    public HuffmanCompressionStats getCompressionStats() {
        return compressionStats;
    }
}