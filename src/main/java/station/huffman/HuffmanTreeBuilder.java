package station.huffman;

import java.util.Objects;

public class HuffmanTreeBuilder {
    /**
     * Creates an initial Huffman forest from symbol frequencies.
     *
     * <p>
     * Leaf nodes are created in alphabetical order.
     * Symbols with zero frequency are excluded from the forest.
     * Creation order is assigned consecutively only to created nodes.
     * </p>
     *
     * @param frequencies an array containing the frequencies of A through F
     * @return the initial forest containing all symbols with positive frequency
     * @throws NullPointerException     if the frequency array is null
     * @throws IllegalArgumentException if the array length is not six
     *                                  or contains a negative frequency
     *
     * @implNote Runs in O(1) time because the number of supported
     *           symbols is fixed at six.
     */
    private HuffmanForest createInitialForest(long[] frequencies) {
        Objects.requireNonNull(frequencies, "Frequency array must not be null.");

        if (frequencies.length != 6) {
            throw new IllegalArgumentException("Frequency array must contain exactly six elements.");
        }

        HuffmanForest forest = new HuffmanForest();

        long creationOrder = 1;

        for (int i = 0; i < frequencies.length; i++) {
            long frequency = frequencies[i];

            if (frequency < 0) {
                throw new IllegalArgumentException("Frequency cannot be negative.");
            }

            if (frequency == 0) {
                continue;
            }

            char symbol = (char) ('A' + i);

            forest.add(HuffmanNode.leaf(symbol, frequency, creationOrder++));
        }

        return forest;
    }

    /**
     * Builds a Huffman tree from the given event log.
     *
     * @param eventLog the event sequence containing symbols A through F
     * @return the root of the constructed Huffman tree,
     *         or null if the event log is empty
     * @throws NullPointerException     if the event log is null
     * @throws IllegalArgumentException if the event log contains
     *                                  unsupported symbols
     *
     * @implNote Runs in O(L + k^2) time, where L is the event-log
     * length and k is the number of distinct symbols. Uses O(k)
     * auxiliary space for the Huffman forest and merge operations.
     */
    public HuffmanNode build(String eventLog) {
        return buildWithTrace(eventLog).getRoot();
    }

    /**
     * Builds a Huffman tree and records every merge operation.
     *
     * <p>
     * The algorithm repeatedly selects the two trees with the
     * smallest frequencies from the forest. The first selected tree
     * becomes the left child, and the second becomes the right child.
     * </p>
     *
     * <p>
     * Each merge creates a new parent node whose frequency is the
     * sum of its children's frequencies. The resulting tree is added
     * back to the forest until only one tree remains.
     * </p>
     *
     * @param eventLog the event sequence containing symbols A through F
     * @return a complete result containing the root, merge steps,
     *         and symbol frequencies
     * @throws NullPointerException     if the event log is null
     * @throws IllegalArgumentException if the event log contains
     *                                  unsupported symbols
     * @throws ArithmeticException      if a combined frequency overflows
     *
     * @implNote Runs in O(L + k^2) time. Frequency counting takes
     * O(L), and the k - 1 merge operations take O(k^2) in total.
     * Uses O(k) auxiliary space for the forest and merge history.
     */
    public HuffmanBuildResult buildWithTrace(String eventLog) {
        long[] frequencies = countFrequencies(eventLog);
        HuffmanForest forest = createInitialForest(frequencies);

        int initialTreeCount = forest.size();

        HuffmanMergeStep[] mergeSteps = new HuffmanMergeStep[Math.max(0, initialTreeCount - 1)];

        long nextCreationOrder = initialTreeCount + 1L;

        int stepIndex = 0;

        while (forest.size() > 1) {
            HuffmanNode left = forest.removeMin();
            HuffmanNode right = forest.removeMin();

            HuffmanNode parent = HuffmanNode.parent(left, right, nextCreationOrder++);

            forest.add(parent);

            mergeSteps[stepIndex++] = new HuffmanMergeStep(left, right, parent, forest.size());
        }

        HuffmanNode root = forest.isEmpty() ? null : forest.removeMin();

        return new HuffmanBuildResult(root, mergeSteps, frequencies);
    }

    /**
     * Counts the occurrences of Huffman event symbols in an event log.
     *
     * <p>
     * The supported symbols are A, B, C, D, E, and F.
     * The returned array always contains six elements, where
     * index 0 represents A, index 1 represents B, and so on.
     * </p>
     *
     * @param eventLog the event sequence to analyze
     * @return an array containing the frequency of each event symbol
     * @throws NullPointerException     if the event log is null
     * @throws IllegalArgumentException if an unsupported symbol is found
     *
     * @implNote Runs in O(L) time and uses O(1) auxiliary space,
     *           where L is the length of the event log.
     */
    public long[] countFrequencies(String eventLog) {
        Objects.requireNonNull(eventLog, "Event log must not be null.");

        long[] frequencies = new long[6];

        for (int i = 0; i < eventLog.length(); i++) {
            char symbol = eventLog.charAt(i);

            if (symbol < 'A' || symbol > 'F') {
                throw new IllegalArgumentException("Invalid event symbol: " + symbol);
            }

            frequencies[symbol - 'A']++;
        }

        return frequencies;
    }
}
