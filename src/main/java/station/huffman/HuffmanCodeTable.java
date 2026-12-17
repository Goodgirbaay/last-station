package station.huffman;

import java.util.Objects;

/**
 * Stores the Huffman codes assigned to event symbols A through F.
 *
 * <p>
 * Each array index corresponds to one symbol:
 * index 0 represents A, index 1 represents B, and so on.
 * </p>
 *
 * <p>
 * A null entry indicates that the corresponding symbol
 * was not present in the original event sequence.
 * </p>
 *
 * <p>
 * This class is immutable. The supplied array is copied
 * during construction, and returned arrays are defensive copies.
 * </p>
 */
public final class HuffmanCodeTable {
    private static final int SYMBOL_COUNT = 6;
    private final String[] codes;
    private final int size;

    /**
     * Creates a Huffman code table.
     *
     * @param codes an array containing the codes for symbols A through F
     * @throws NullPointerException     if the array is null
     * @throws IllegalArgumentException if the array has an invalid length,
     *                                  a code contains characters other than 0 and
     *                                  1,
     *                                  or the codes are not prefix-free
     *
     * @implNote Runs in O(C) time, where C is the total number
     * of bits across all assigned codes. The fixed six-symbol
     * alphabet bounds the number of prefix comparisons.
     */
    public HuffmanCodeTable(String[] codes) {
        Objects.requireNonNull(codes, "Code array must not be null.");

        if (codes.length != SYMBOL_COUNT) {
            throw new IllegalArgumentException(
                "Exactly six code entries are required.");
            }

        this.codes = codes.clone();

        int assignedCount = 0;

        for (String code : this.codes) {
            if (code == null) {
                continue;
            }

            if (code.isEmpty()) {
                throw new IllegalArgumentException(
                        "Assigned Huffman codes must not be empty.");
            }

            for (int j = 0; j < code.length(); j++) {
                char bit = code.charAt(j);

                if (bit != '0' && bit != '1') {
                    throw new IllegalArgumentException(
                            "Huffman codes may contain only 0 and 1.");
                }
            }

            assignedCount++;
        }

        validatePrefixFree();

        this.size = assignedCount;
    }

    /**
     * Returns the Huffman code assigned to a symbol.
     *
     * @param symbol the requested event symbol, from A to F
     * @return the corresponding Huffman code
     * @throws IllegalArgumentException if the symbol is unsupported
     *                                  or has no assigned code
     *
     * @implNote Runs in O(1) time.
     */
    public String getCode(char symbol) {
        validateSymbol(symbol);

        String code = codes[symbol - 'A'];

        if (code == null) {
            throw new IllegalArgumentException(
                    "No Huffman code exists for symbol: " + symbol);
        }

        return code;
    }

    /**
     * Checks whether a symbol has an assigned Huffman code.
     *
     * @param symbol the event symbol to check
     * @return true if the symbol has a code; false otherwise
     * @throws IllegalArgumentException if the symbol is outside A-F
     *
     * @implNote Runs in O(1) time.
     */
    public boolean hasCode(char symbol) {
        validateSymbol(symbol);

        return codes[symbol - 'A'] != null;
    }

    /**
     * Returns a defensive copy of all Huffman codes.
     *
     * @return a six-element array containing the codes for A through F
     *
     * @implNote Runs in O(1) time.
     */
    public String[] getCodes() {
        return codes.clone();
    }

    /**
     * Returns the number of symbols with assigned codes.
     *
     * @return the number of assigned Huffman codes
     *
     * @implNote Runs in O(1) time.
     */
    public int size() {
        return size;
    }

    /**
     * Validates that no assigned code is a prefix of another code.
     *
     * <p>
     * This is a fundamental property of a Huffman code table:
     * it ensures that encoded sequences can be decoded unambiguously.
     * </p>
     *
     * @throws IllegalArgumentException if the table is not prefix-free
     *
     * @implNote Runs in O(C) time, where C is the total length
     * of the assigned code strings.
     */
    private void validatePrefixFree() {
        for (int i = 0; i < codes.length; i++) {
            if (codes[i] == null) {
                continue;
            }

            for (int j = i + 1; j < codes.length; j++) {
                if (codes[j] == null) {
                    continue;
                }

                if (codes[i].startsWith(codes[j]) || codes[j].startsWith(codes[i])) {

                    throw new IllegalArgumentException(
                            "Huffman codes must be prefix-free.");
                }
            }
        }
    }

    /**
     * Validates that a symbol belongs to the supported alphabet.
     *
     * @param symbol the symbol to validate
     * @throws IllegalArgumentException if the symbol is outside A-F
     *
     * @implNote Runs in O(1) time.
     */
    private void validateSymbol(char symbol) {
        if (symbol < 'A' || symbol > 'F') {
            throw new IllegalArgumentException(
                    "Unsupported event symbol: " + symbol);
        }
    }
}