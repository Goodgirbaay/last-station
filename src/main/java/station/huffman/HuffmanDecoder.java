package station.huffman;

import java.util.Objects;

/**
 * Decodes binary strings using a Huffman tree.
 *
 * <p>
 * The decoder traverses the tree according to the supplied
 * bits. Bit 0 selects the left child, while bit 1 selects
 * the right child. Whenever a leaf is reached, its symbol
 * is appended to the decoded output and traversal restarts
 * from the root.
 * </p>
 *
 * <p>
 * This class supports empty trees and single-symbol trees
 * according to the project specification.
 * </p>
 *
 * <p>
 * The supplied Huffman tree is never modified.
 * </p>
 */
public final class HuffmanDecoder {
    /**
     * Decodes a binary string using the supplied Huffman tree.
     *
     * @param encodedBits the binary string to decode
     * @param root        the root of the Huffman tree, or null for an empty tree
     * @return the decoded event sequence
     *
     * @throws NullPointerException     if encodedBits is null
     * @throws IllegalArgumentException if the input contains an invalid bit,
     *                                  the tree cannot decode the input, or the bit
     *                                  sequence
     *                                  ends before reaching a leaf
     *
     * @implNote Runs in O(B) time, where B is the number of encoded
     * bits. Each bit is processed exactly once, with constant-time
     * tree navigation. Uses O(L) additional space for the decoded
     * output, where L is the number of decoded symbols.
     */
    public String decode(String encodedBits, HuffmanNode root) {

        Objects.requireNonNull(
                encodedBits,
                "Encoded bit string must not be null.");

        if (root == null) {
            if (!encodedBits.isEmpty()) {
                throw new IllegalArgumentException(
                        "A non-empty bit string cannot be decoded "
                                + "without a Huffman tree.");
            }

            return "";
        }

        StringBuilder decoded = new StringBuilder();

        /*
         * A single-symbol Huffman tree has no internal nodes.
         * Its only valid code is 0.
         */
        if (root.isLeaf()) {

            for (int i = 0; i < encodedBits.length(); i++) {

                char bit = encodedBits.charAt(i);

                if (bit != '0') {
                    throw new IllegalArgumentException(
                            "Invalid bit at index " + i
                                    + " for a single-symbol Huffman tree: " + bit);
                }

                validateLeafSymbol(root);

                decoded.append(root.getSymbol());
            }

            return decoded.toString();
        }

        HuffmanNode current = root;

        for (int i = 0; i < encodedBits.length(); i++) {

            char bit = encodedBits.charAt(i);

            if (bit == '0') {
                current = current.getLeft();

            } else if (bit == '1') {
                current = current.getRight();

            } else {
                throw new IllegalArgumentException(
                        "Invalid bit at index " + i + ": " + bit);
            }

            if (current == null) {
                throw new IllegalArgumentException(
                        "The encoded sequence follows a missing "
                                + "branch at index " + i + ".");
            }

            if (current.isLeaf()) {

                validateLeafSymbol(current);

                decoded.append(current.getSymbol());

                // Start decoding the next symbol from the root.
                current = root;
            }
        }

        /*
         * If traversal did not return to the root, the last
         * encoded symbol is incomplete.
         */
        if (current != root) {
            throw new IllegalArgumentException(
                    "Truncated Huffman bit sequence: "
                            + "the final symbol is incomplete.");
        }

        return decoded.toString();
    }

    /**
     * Verifies that a Huffman leaf contains a supported event symbol.
     *
     * @param leaf the leaf node to validate
     * @throws IllegalArgumentException if its symbol is outside A-F
     */
    private void validateLeafSymbol(HuffmanNode leaf) {

        char symbol = leaf.getSymbol();

        if (symbol < 'A' || symbol > 'F') {
            throw new IllegalArgumentException(
                    "Unsupported symbol in Huffman tree: " + symbol);
        }
    }
}