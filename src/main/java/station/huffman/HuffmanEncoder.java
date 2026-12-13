package station.huffman;

import java.util.Objects;

/**
 * Encodes event sequences using a Huffman code table.
 *
 * <p>
 * Each event symbol is replaced with its corresponding
 * variable-length Huffman code. The resulting bit sequences
 * are concatenated without additional separators.
 * </p>
 *
 * <p>
 * This class does not modify the input sequence or
 * the supplied code table.
 * </p>
 */
public final class HuffmanEncoder {
    /**
     * Encodes an event sequence into a binary string.
     *
     * @param eventLog  the event sequence containing symbols A through F
     * @param codeTable the Huffman code table used for encoding
     * @return the encoded binary string
     *
     * @throws NullPointerException     if either argument is null
     * @throws IllegalArgumentException if the event sequence contains
     *                                  an unsupported symbol or a symbol without an
     *                                  assigned code
     *
     * @implNote Runs in O(L + B) time, where L is the number of
     * event symbols and B is the resulting encoded bit count.
     * Uses O(B) additional space for the encoded output.
     */
    public String encode(
            String eventLog,
            HuffmanCodeTable codeTable) {

        Objects.requireNonNull(
                eventLog,
                "Event log must not be null.");

        Objects.requireNonNull(
                codeTable,
                "Code table must not be null.");

        StringBuilder encoded = new StringBuilder();

        for (int i = 0; i < eventLog.length(); i++) {
            char symbol = eventLog.charAt(i);

            if (symbol < 'A' || symbol > 'F') {
                throw new IllegalArgumentException(
                        "Unsupported event symbol at index "
                                + i + ": " + symbol);
            }

            if (!codeTable.hasCode(symbol)) {
                throw new IllegalArgumentException(
                        "No Huffman code exists for event symbol: "
                                + symbol);
            }

            encoded.append(codeTable.getCode(symbol));
        }

        return encoded.toString();
    }
}