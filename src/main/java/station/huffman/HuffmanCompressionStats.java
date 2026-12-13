package station.huffman;

import java.util.Objects;

/**
 * Stores statistics describing the effectiveness of Huffman encoding.
 *
 * <p>The original event sequence is assumed to use three bits per
 * event symbol. The compressed size is measured using the length
 * of the encoded binary string.</p>
 *
 * <p>The compression ratio is calculated as:</p>
 *
 * <pre>
 * compressed bits / original bits
 * </pre>
 *
 * <p>The space reduction percentage is calculated as:</p>
 *
 * <pre>
 * 100 * (1 - compression ratio)
 * </pre>
 *
 * <p>For an empty event sequence, the compression ratio and space
 * reduction percentage are undefined.</p>
 *
 * <p>This class is immutable.</p>
 */
public final class HuffmanCompressionStats {
    /** Number of bits used to represent one original event symbol. */
    private static final long BITS_PER_EVENT = 3L;

    /** Number of original event symbols. */
    private final long originalEventCount;

    /** Number of bits required by the original representation. */
    private final long originalBitCount;

    /** Number of bits in the Huffman-encoded representation. */
    private final long compressedBitCount;

    /**
     * Creates compression statistics from an original event sequence
     * and its encoded binary representation.
     *
     * @param eventLog the original event sequence
     * @param encodedBits the Huffman-encoded binary string
     *
     * @throws NullPointerException if either argument is null
     * @throws IllegalArgumentException if the event sequence contains
     *         unsupported symbols, the encoded string contains invalid
     *         bits, or the lengths are inconsistent
     * @throws ArithmeticException if the original bit count overflows
     *
     * @implNote Runs in O(L + B) time because the original event
     * sequence and encoded bit string are validated sequentially.
     * Requires O(1) additional space.
     */
    public HuffmanCompressionStats(String eventLog, String encodedBits) {
        Objects.requireNonNull(eventLog, "Event log must not be null.");

        Objects.requireNonNull(encodedBits, "Encoded bit string must not be null.");

        validateEventLog(eventLog);
        validateEncodedBits(encodedBits);

        this.originalEventCount = eventLog.length();

        this.originalBitCount = Math.multiplyExact(originalEventCount, BITS_PER_EVENT);

        this.compressedBitCount = encodedBits.length();

        if (originalEventCount == 0 && compressedBitCount != 0) {
            throw new IllegalArgumentException("An empty event log must have an empty encoded string.");
        }

        if (originalEventCount > 0 && compressedBitCount == 0) {
            throw new IllegalArgumentException("A non-empty event log must produce at least one bit.");
        }
    }

    /**
     * Returns the number of events in the original sequence.
     *
     * @return the original event count
     *
     * @implNote Runs in O(1) time.
     */
    public long getOriginalEventCount() {
        return originalEventCount;
    }

    /**
     * Returns the size of the original representation in bits.
     *
     * @return the original bit count
     *
     * @implNote Runs in O(1) time.
     */
    public long getOriginalBitCount() {
        return originalBitCount;
    }

    /**
     * Returns the size of the compressed representation in bits.
     *
     * @return the compressed bit count
     *
     * @implNote Runs in O(1) time.
     */
    public long getCompressedBitCount() {
        return compressedBitCount;
    }

    /**
     * Returns the difference between the original and compressed sizes.
     *
     * <p>A positive result indicates a reduction in size.
     * A negative result indicates that the encoded representation
     * is larger than the original representation.</p>
     *
     * @return original bit count minus compressed bit count
     *
     * @implNote Runs in O(1) time.
     */
    public long getBitDifference() {
        return originalBitCount - compressedBitCount;
    }

    /**
     * Indicates whether compression metrics can be calculated.
     *
     * @return true if the original event sequence is non-empty
     *
     * @implNote Runs in O(1) time.
     */
    public boolean hasCompressionRatio() {
        return originalBitCount > 0;
    }

    /**
     * Calculates the compression ratio.
     *
     * @return compressed bit count divided by original bit count
     * @throws IllegalStateException if the original sequence is empty
     *
     * @implNote Runs in O(1) time.
     */
    public double getCompressionRatio() {
        ensureCompressionRatioAvailable();

        return (double) compressedBitCount / originalBitCount;
    }

    /**
     * Calculates the percentage reduction in storage size.
     *
     * @return the percentage reduction, which may be negative
     *         when encoding increases the storage size
     * @throws IllegalStateException if the original sequence is empty
     *
     * @implNote Runs in O(1) time.
     */
    public double getSpaceReductionPercentage() {
        ensureCompressionRatioAvailable();

        return 100.0 * (1.0 - getCompressionRatio());
    }

    /**
     * Ensures that compression metrics are defined.
     *
     * @throws IllegalStateException if the original sequence is empty
     *
     * @implNote Runs in O(1) time.
     */
    private void ensureCompressionRatioAvailable() {
        if (!hasCompressionRatio()) {
            throw new IllegalStateException("Compression metrics are unavailable for an empty event log.");
        }
    }

    /**
     * Validates that every event belongs to the supported alphabet A-F.
     *
     * @param eventLog the event sequence to validate
     * @throws IllegalArgumentException if an unsupported symbol is found
     *
     * @implNote Runs in O(L) time, where L is the event-log length.
     */
    private void validateEventLog(String eventLog) {
        for (int i = 0; i < eventLog.length(); i++) {
            char symbol = eventLog.charAt(i);

            if (symbol < 'A' || symbol > 'F') {
                throw new IllegalArgumentException("Unsupported event symbol at index " + i + ": " + symbol);
            }
        }
    }

    /**
     * Validates that the encoded representation contains only binary digits.
     *
     * @param encodedBits the encoded representation
     * @throws IllegalArgumentException if a character other than 0 or 1
     *         is encountered
     *
     * @implNote Runs in O(B) time, where B is the encoded bit count.
     */
    private void validateEncodedBits(String encodedBits) {
        for (int i = 0; i < encodedBits.length(); i++) {
            char bit = encodedBits.charAt(i);

            if (bit != '0' && bit != '1') {
                throw new IllegalArgumentException("Invalid encoded bit at index " + i + ": " + bit);
            }
        }
    }
}