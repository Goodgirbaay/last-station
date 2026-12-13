package station.huffman;

/**
 * Generates Huffman codes by traversing a constructed Huffman tree.
 *
 * <p>
 * Moving to a left child appends bit 0, while moving to a
 * right child appends bit 1. When a leaf is reached, the
 * accumulated bit sequence is assigned to its symbol.
 * </p>
 *
 * <p>
 * A single-symbol tree receives the code 0, as required
 * by the project specification.
 * </p>
 *
 * <p>
 * This class does not modify the supplied Huffman tree.
 * </p>
 */
public final class HuffmanCodeGenerator {
    /** Number of supported event symbols, A through F. */
    private static final int SYMBOL_COUNT = 6;

    /**
     * Generates a code table from the supplied Huffman tree.
     *
     * <p>
     * If the root is null, an empty code table is returned.
     * </p>
     *
     * @param root the root of the Huffman tree
     * @return a code table containing the generated Huffman codes
     * @throws IllegalArgumentException if the tree contains
     *                                  an unsupported symbol, a duplicate symbol,
     *                                  or an invalid internal node
     *
     * @implNote Runs in O(k^2) worst-case time, including the
     * generation and storage of all variable-length Huffman codes.
     * Uses O(k) recursion-stack space and O(k^2) space for the
     * generated code strings in the worst case.
     */
    public HuffmanCodeTable generate(HuffmanNode root) {
        String[] codes = new String[SYMBOL_COUNT];

        if (root != null) {
            StringBuilder path = new StringBuilder();

            generateCodes(root, path, codes);
        }

        return new HuffmanCodeTable(codes);
    }

    /**
     * Recursively traverses a Huffman subtree and assigns codes
     * to its leaf nodes.
     *
     * @param node  the current node
     * @param path  the bit sequence representing the path from the root
     * @param codes the array in which generated codes are stored
     *
     * @throws IllegalArgumentException if the tree structure is invalid,
     *                                  a leaf contains an unsupported symbol, or a
     *                                  symbol
     *                                  appears more than once
     *
     * @implNote Visits each tree node once. Creating the code
     * string at each leaf requires time proportional to its depth.
     * The total worst-case time is O(k^2), where k is the number
     * of distinct symbols. The recursion stack requires O(k) space.
     */
    private void generateCodes(
            HuffmanNode node,
            StringBuilder path,
            String[] codes) {

        if (node == null) {
            throw new IllegalArgumentException(
                    "Huffman tree must not contain null child nodes.");
        }

        if (node.isLeaf()) {
            char symbol = node.getSymbol();

            if (symbol < 'A' || symbol > 'F') {
                throw new IllegalArgumentException(
                        "Unsupported leaf symbol: " + symbol);
            }

            int index = symbol - 'A';

            if (codes[index] != null) {
                throw new IllegalArgumentException(
                        "Duplicate symbol in Huffman tree: " + symbol);
            }

            codes[index] = path.length() == 0
                    ? "0"
                    : path.toString();

            return;
        }

        HuffmanNode left = node.getLeft();
        HuffmanNode right = node.getRight();

        if (left == null || right == null) {
            throw new IllegalArgumentException(
                    "Internal Huffman nodes must have two children.");
        }

        path.append('0');

        generateCodes(left, path, codes);

        path.setLength(path.length() - 1);

        path.append('1');

        generateCodes(right, path, codes);

        path.setLength(path.length() - 1);
    }
}