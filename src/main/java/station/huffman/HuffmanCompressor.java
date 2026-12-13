package station.huffman;

import java.util.Objects;

/**
 * Coordinates the complete Huffman compression process.
 *
 * <p>The compressor builds a Huffman tree, generates the
 * corresponding code table, encodes the original event sequence,
 * decodes the resulting bit sequence, and calculates compression
 * statistics.</p>
 *
 * <p>Before returning a result, the compressor verifies that
 * decoding the encoded sequence reproduces the original input.</p>
 *
 * <p>This class does not modify the supplied event sequence.</p>
 */
public final class HuffmanCompressor {
    /** Builds Huffman trees and records their construction steps. */
    private final HuffmanTreeBuilder treeBuilder = new HuffmanTreeBuilder();

    /** Generates Huffman codes from a constructed tree. */
    private final HuffmanCodeGenerator codeGenerator = new HuffmanCodeGenerator();

    /** Converts event sequences into binary representations. */
    private final HuffmanEncoder encoder = new HuffmanEncoder();

    /** Reconstructs event sequences from binary representations. */
    private final HuffmanDecoder decoder = new HuffmanDecoder();

    /**
     * Compresses an event sequence using Huffman coding.
     *
     * <p>The operation includes a complete encode-decode verification.
     * A compression result is returned only if the decoded sequence
     * exactly matches the original event sequence.</p>
     *
     * @param eventLog the original event sequence containing symbols A-F
     * @return the complete and verified compression result
     *
     * @throws NullPointerException if the event sequence is null
     * @throws IllegalArgumentException if the event sequence contains
     *         unsupported symbols
     * @throws IllegalStateException if the encode-decode verification
     *         fails
     * @throws ArithmeticException if an intermediate frequency or
     *         bit-count calculation overflows
     *
     * @implNote Runs in O(L + B + k^2) time, including tree construction,
     * code generation, encoding, decoding, and result validation.
     * Uses O(L + B + k^2) auxiliary and result storage, where L is the
     * original event count, B is the encoded bit count, and k is the
     * number of distinct symbols.
     */
    public HuffmanCompressionResult compress(String eventLog) {
        Objects.requireNonNull(eventLog, "Event log must not be null.");

        // Build the Huffman tree and record all merge operations.
        HuffmanBuildResult buildResult = treeBuilder.buildWithTrace(eventLog);

        HuffmanNode root = buildResult.getRoot();

        // Generate the code assigned to every present event symbol.
        HuffmanCodeTable codeTable = codeGenerator.generate(root);

        // Encode the original event sequence.
        String encodedBits = encoder.encode(eventLog, codeTable);

        // Decode the generated bits to verify encoding correctness.
        String decodedEventLog = decoder.decode(encodedBits, root);

        // Ensure that the original sequence has been reconstructed.
        if (!eventLog.equals(decodedEventLog)) {
            throw new IllegalStateException("Huffman verification failed: "
                    + "decoded data differs from the original event log.");
        }

        // Calculate the compression statistics.
        HuffmanCompressionStats statistics = new HuffmanCompressionStats(eventLog, encodedBits);

        // Return the complete, verified compression result.
        return new HuffmanCompressionResult(
                eventLog,
                buildResult,
                codeTable,
                encodedBits,
                decodedEventLog,
                statistics
        );
    }
}