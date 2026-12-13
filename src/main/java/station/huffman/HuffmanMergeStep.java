package station.huffman;

import station.huffman.HuffmanNode;

import java.util.Objects;

/**
 * Represents a single merge operation during Huffman tree construction.
 *
 * <p>
 * Each merge operation selects two trees from a Huffman forest,
 * combines them into a new parent node, and reduces the number of
 * trees remaining in the forest by one.
 * </p>
 *
 * <p>
 * The first selected tree becomes the left child, while the
 * second selected tree becomes the right child. This ordering
 * determines the corresponding Huffman bit assignments.
 * </p>
 *
 * <p>
 * Instances of this class are immutable.
 * </p>
 */
public class HuffmanMergeStep {
    private final HuffmanNode leftTree;
    private final HuffmanNode rightTree;
    private final HuffmanNode mergedTree;
    private final int remainingTreeCount;

    /**
     * Creates an immutable record of a Huffman tree merge operation.
     *
     * <p>
     * The merged tree must be an internal node whose left and right
     * children are exactly the two selected trees, in the specified order.
     * Its frequency must equal the sum of their frequencies.
     * </p>
     *
     * @param leftTree           the first selected tree and left child
     * @param rightTree          the second selected tree and right child
     * @param mergedTree         the resulting parent tree
     * @param remainingTreeCount the number of trees remaining after merging
     *
     * @throws NullPointerException     if any tree reference is null
     * @throws IllegalArgumentException if the remaining count is not positive,
     *                                  the merged tree has an invalid structure, or
     *                                  its frequency
     *                                  does not match the sum of its children's
     *                                  frequencies
     * @throws ArithmeticException      if the combined frequency overflows
     *
     * @implNote Runs in O(1) time.
     */
    public HuffmanMergeStep(HuffmanNode leftTree, HuffmanNode rightTree, HuffmanNode mergedTree,
            int remainingTreeCount) {

        Objects.requireNonNull(leftTree, "Left tree must not be null.");
        Objects.requireNonNull(rightTree, "Right tree must not be null.");
        Objects.requireNonNull(mergedTree, "Merged tree must not be null.");

        if (remainingTreeCount <= 0) {
            throw new IllegalArgumentException("Remaining tree count must be positive.");
        }

        if (mergedTree.isLeaf() || mergedTree.getLeft() != leftTree || mergedTree.getRight() != rightTree) {
            throw new IllegalArgumentException("Merged tree must contain the selected trees "
                    + "as its left and right children in the correct order.");
        }

        long expectedFrequency = Math.addExact(leftTree.getFrequency(), rightTree.getFrequency());

        if (mergedTree.getFrequency() != expectedFrequency) {
            throw new IllegalArgumentException("Merged tree frequency must equal the sum "
                    + "of its children's frequencies.");
        }

        this.leftTree = leftTree;
        this.rightTree = rightTree;
        this.mergedTree = mergedTree;
        this.remainingTreeCount = remainingTreeCount;
    }

    /**
     * Returns the first selected tree.
     *
     * @return the left child of the merged node
     *
     * @implNote Runs in O(1) time.
     */
    public HuffmanNode getLeftTree() {
        return leftTree;
    }

    /**
     * Returns the second selected tree.
     *
     * @return the right child of the merged node
     *
     * @implNote Runs in O(1) time.
     */
    public HuffmanNode getRightTree() {
        return rightTree;
    }

    /**
     * Returns the parent node created by this merge operation.
     *
     * @return the resulting merged tree
     *
     * @implNote Runs in O(1) time.
     */
    public HuffmanNode getMergedTree() {
        return mergedTree;
    }

    /**
     * Returns the number of trees remaining after this merge.
     *
     * @return the remaining number of trees in the forest
     *
     * @implNote Runs in O(1) time.
     */
    public int getRemainingTreeCount() {
        return remainingTreeCount;
    }
}
