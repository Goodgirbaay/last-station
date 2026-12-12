package station.huffman;

import java.util.NoSuchElementException;
import java.util.Objects;

public class HuffmanForest {
    private static final int MAX_TREES = 6;
    private final HuffmanNode[] trees;
    private int size;

    /**
     * Creates an empty Huffman forest.
     *
     * <p>
     * The forest uses a fixed-size array capable of storing
     * at most six independent Huffman trees, corresponding
     * to the event symbols A through F.
     * </p>
     *
     * @implNote Initialization takes O(1) time.
     */
    public HuffmanForest() {
        this.trees = new HuffmanNode[MAX_TREES];
        this.size = 0;
    }

    /**
     * Adds a Huffman tree to the forest.
     *
     * @param node the root of the tree to add
     * @throws NullPointerException  if the node is null
     * @throws IllegalStateException if the forest is full
     *
     * @implNote Runs in O(1) time.
     */
    public void add(HuffmanNode node) {
        Objects.requireNonNull(node, "Tree node must not be null.");

        if (size >= MAX_TREES) {
            throw new IllegalStateException("Huffman forest has reached its maximum capacity.");
        }

        trees[size] = node;
        size++;
    }

    /**
     * Checks whether the forest contains any trees.
     *
     * @return true if the forest is empty
     *
     * @implNote Runs in O(1) time.
     */
    public boolean isEmpty() {
        return size == 0;
    }

    /**
     * Returns the number of trees currently in the forest.
     *
     * @return the number of stored trees
     *
     * @implNote Runs in O(1) time.
     */
    public int size() {
        return size;
    }

    /**
     * Removes and returns the tree with the minimum frequency.
     *
     * <p>
     * If multiple trees have the same frequency, the tree
     * with the smaller creation order is selected.
     * </p>
     *
     * <p>
     * After locating the minimum tree, the last active element
     * replaces its position to avoid shifting the remaining elements.
     * </p>
     *
     * @return the root of the removed Huffman tree
     * @throws NoSuchElementException if the forest is empty
     *
     * @implNote Runs in O(k) time, where k is the number of
     *           trees currently stored in the forest.
     */
    public HuffmanNode removeMin() {
        if (isEmpty()) {
            throw new NoSuchElementException("Cannot remove a tree from an empty Huffman forest.");
        }

        int minIndex = 0;

        for (int i = 1; i < size; i++) {
            HuffmanNode candidate = trees[i];
            HuffmanNode currentMin = trees[minIndex];

            boolean lowerFrequency = candidate.getFrequency() < currentMin.getFrequency();

            boolean earlierCreation = candidate.getFrequency() == currentMin.getFrequency()
                    && candidate.getCreationOrder() < currentMin.getCreationOrder();

            if (lowerFrequency || earlierCreation) {
                minIndex = i;
            }
        }

        HuffmanNode minNode = trees[minIndex];

        int lastIndex = size - 1;

        if (minIndex != lastIndex) {
            trees[minIndex] = trees[lastIndex];
        }

        trees[lastIndex] = null;
        size--;

        return minNode;
    }
}
