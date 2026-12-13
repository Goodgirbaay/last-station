package station.huffman;

import java.util.Objects;

public class HuffmanNode {
    private final char symbol;
    private final long frequency;
    private final long creationOrder;
    private final HuffmanNode left;
    private final HuffmanNode right;

    /**
     * Creates an immutable Huffman tree node.
     *
     * <p>
     * A leaf node represents an event symbol from A to F and has
     * no children. An internal node has two children and uses
     * {@code '\0'} as its symbol.
     * </p>
     *
     * <p>
     * Every node must have a positive frequency and creation order.
     * Internal nodes must be created after both of their children.
     * </p>
     *
     * @param symbol        the event symbol, or '\0' for an internal node
     * @param frequency     the frequency represented by this node
     * @param creationOrder the node's creation sequence number
     * @param left          the left child, or null for a leaf
     * @param right         the right child, or null for a leaf
     *
     * @throws IllegalArgumentException if the frequency or creation
     *                                  order is not positive, the node structure is
     *                                  invalid,
     *                                  the symbol does not match the node type, or
     *                                  an internal
     *                                  node is not created after its children
     */
    private HuffmanNode(
            char symbol,
            long frequency,
            long creationOrder,
            HuffmanNode left,
            HuffmanNode right) {

        if (frequency <= 0) {
            throw new IllegalArgumentException("Node frequency must be positive.");
        }

        if (creationOrder <= 0) {
            throw new IllegalArgumentException("Creation order must be positive.");
        }

        boolean isLeaf = left == null && right == null;
        boolean isInternal = left != null && right != null;

        if (!isLeaf && !isInternal) {
            throw new IllegalArgumentException("A node must have either zero or two children.");
        }

        if (isLeaf) {
            if (symbol < 'A' || symbol > 'F') {
                throw new IllegalArgumentException("Leaf symbol must be between A and F.");
            }

        } else {
            if (symbol != '\0') {
                throw new IllegalArgumentException("Internal nodes cannot represent event symbols.");
            }

            if (creationOrder <= Math.max(left.creationOrder, right.creationOrder)) {
                throw new IllegalArgumentException(
                        "An internal node must be created after its children.");
            }
        }

        this.symbol = symbol;
        this.frequency = frequency;
        this.creationOrder = creationOrder;
        this.left = left;
        this.right = right;
    }

    /**
     * Creates a leaf node representing an event symbol.
     *
     * @param symbol        the event symbol (A-F)
     * @param frequency     the occurrence count of the symbol
     * @param creationOrder the node's creation sequence number
     * @return the newly created leaf node
     * @throws IllegalArgumentException if any argument is invalid
     *
     * @implNote Runs in O(1) time.
     */
    public static HuffmanNode leaf(char symbol, long frequency, long creationOrder) {
        return new HuffmanNode(symbol, frequency, creationOrder, null, null);
    }

    /**
     * Creates an internal node by combining two existing Huffman trees.
     *
     * <p>
     * The first tree becomes the left child and the second tree
     * becomes the right child.
     * </p>
     *
     * @param left          the first selected minimum-frequency tree
     * @param right         the second selected minimum-frequency tree
     * @param creationOrder the new node's creation sequence number
     * @return the newly created internal node
     * @throws NullPointerException     if either child is null
     * @throws IllegalArgumentException if the creation order is invalid
     * @throws ArithmeticException      if the combined frequency overflows
     *
     * @implNote Runs in O(1) time.
     */
    public static HuffmanNode parent(HuffmanNode left, HuffmanNode right, long creationOrder) {
        Objects.requireNonNull(left, "Left child must not be null.");
        Objects.requireNonNull(right, "Right child must not be null.");

        long combinedFrequency = Math.addExact(left.frequency, right.frequency);

        return new HuffmanNode('\0', combinedFrequency, creationOrder, left, right);
    }

    /**
     * Checks whether this node is a leaf.
     *
     * <p>
     * A leaf node has no children. The constructor guarantees
     * that a node cannot have exactly one child.
     * </p>
     *
     * @return true if this node is a leaf; false otherwise
     *
     * @implNote Runs in O(1) time.
     */
    public boolean isLeaf() {
        return left == null;
    }

    /**
     * Returns the event symbol represented by this node.
     *
     * @return the event symbol, or '\0' for an internal node
     *
     * @implNote Runs in O(1) time.
     */
    public char getSymbol() {
        return symbol;
    }

    /**
     * Returns the frequency represented by this node.
     *
     * @return the node frequency
     *
     * @implNote Runs in O(1) time.
     */
    public long getFrequency() {
        return frequency;
    }

    /**
     * Returns the creation sequence number of this node.
     *
     * @return the node's creation order
     *
     * @implNote Runs in O(1) time.
     */
    public long getCreationOrder() {
        return creationOrder;
    }

    /**
     * Returns the left child of this node.
     *
     * @return the left child, or null if this node is a leaf
     *
     * @implNote Runs in O(1) time.
     */
    public HuffmanNode getLeft() {
        return left;
    }

    /**
     * Returns the right child of this node.
     *
     * @return the right child, or null if this node is a leaf
     *
     * @implNote Runs in O(1) time.
     */
    public HuffmanNode getRight() {
        return right;
    }
}
