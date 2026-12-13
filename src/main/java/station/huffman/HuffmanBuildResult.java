package station.huffman;

import java.util.Objects;

/**
 * Stores the complete result of a Huffman tree construction.
 *
 * <p>
 * The result contains the final Huffman tree, the sequence of
 * merge operations performed during construction, and the original
 * frequencies of the supported event symbols.
 * </p>
 *
 * <p>
 * An empty event log produces a null root and no merge steps.
 * A log containing only one distinct symbol produces a leaf root
 * and no merge steps.
 * </p>
 *
 * <p>
 * This class is immutable. Arrays are defensively copied when
 * received and whenever they are returned.
 * </p>
 */
public final class HuffmanBuildResult {
    /** The root of the constructed Huffman tree, or null for an empty log. */
    private final HuffmanNode root;

    /** The ordered sequence of merge operations. */
    private final HuffmanMergeStep[] mergeSteps;

    /** Frequencies of symbols A through F. */
    private final long[] frequencies;

    /**
     * Creates a result containing the information from a Huffman build.
     *
     * @param root        the root of the constructed tree, or null for an empty log
     * @param mergeSteps  the merge operations in their execution order
     * @param frequencies the frequencies of symbols A through F
     *
     * @throws NullPointerException     if either array is null
     * @throws IllegalArgumentException if the frequency array has an invalid
     *                                  length or value, or if the supplied tree and
     *                                  merge steps
     *                                  are inconsistent with the frequencies
     * @throws ArithmeticException      if the sum of frequencies overflows
     *
     * @implNote Runs in O(k) time and requires O(k) additional
     * space for validating and defensively copying the merge steps,
     * where k is the number of distinct symbols.
     */
    public HuffmanBuildResult(HuffmanNode root, HuffmanMergeStep[] mergeSteps, long[] frequencies) {
        Objects.requireNonNull(mergeSteps, "Merge steps must not be null.");
        Objects.requireNonNull(frequencies, "Frequencies must not be null.");

        if (frequencies.length != 6) {
            throw new IllegalArgumentException("Exactly six symbol frequencies are required.");
        }

        for (long frequency : frequencies) {
            if (frequency < 0) {
                throw new IllegalArgumentException("Symbol frequencies must not be negative.");
            }
        }

        int distinctSymbolCount = 0;
        long totalFrequency = 0;

        for (long frequency : frequencies) {
            if (frequency > 0) {
                distinctSymbolCount++;
            }

            totalFrequency = Math.addExact(totalFrequency, frequency);
        }

        int expectedMergeCount = Math.max(0, distinctSymbolCount - 1);

        if (mergeSteps.length != expectedMergeCount) {
            throw new IllegalArgumentException("The number of merge steps does not match "
                    + "the number of distinct symbols.");
        }

        if (distinctSymbolCount == 0) {
            if (root != null) {
                throw new IllegalArgumentException("An empty event log must not have a root.");
            }
        } else {
            if (root == null) {
                throw new IllegalArgumentException("A non-empty event log must have a root.");
            }

            if (root.getFrequency() != totalFrequency) {
                throw new IllegalArgumentException("Root frequency must equal the total event frequency.");
            }

            if (distinctSymbolCount == 1) {
                int symbolIndex = 0;

                while (frequencies[symbolIndex] == 0) {
                    symbolIndex++;
                }

                char expectedSymbol = (char) ('A' + symbolIndex);

                if (!root.isLeaf() || root.getSymbol() != expectedSymbol
                        || root.getFrequency() != frequencies[symbolIndex]) {
                    throw new IllegalArgumentException("A single-symbol log must produce "
                            + "a leaf containing that symbol.");
                }
            } else {
                if (root.isLeaf()) {
                    throw new IllegalArgumentException("A tree with multiple distinct symbols "
                            + "must have an internal root.");
                }

                if (mergeSteps[mergeSteps.length - 1].getMergedTree() != root) {
                    throw new IllegalArgumentException("The final merge step must produce the root.");
                }
            }
        }

        for (int i = 0; i < mergeSteps.length; i++) {
            Objects.requireNonNull(mergeSteps[i], "Merge steps must not contain null elements.");

            int expectedRemainingCount = distinctSymbolCount - i - 1;

            if (mergeSteps[i].getRemainingTreeCount() != expectedRemainingCount) {

                throw new IllegalArgumentException("Invalid remaining tree count at merge step " + (i + 1) + ".");
            }
        }

        this.root = root;
        this.mergeSteps = mergeSteps.clone();
        this.frequencies = frequencies.clone();
    }

    /**
     * Returns the root of the constructed Huffman tree.
     *
     * @return the root node, or null if the event log was empty
     *
     * @implNote Runs in O(1) time.
     */
    public HuffmanNode getRoot() {
        return root;
    }

    /**
     * Returns a copy of the merge steps in their execution order.
     *
     * @return a defensive copy of the merge steps
     *
     * @implNote Runs in O(k) time because the internal merge-step
     * array is defensively copied.
     */
    public HuffmanMergeStep[] getMergeSteps() {
        return mergeSteps.clone();
    }

    /**
     * Returns the number of merge operations performed.
     *
     * @return the number of merge steps
     *
     * @implNote Runs in O(1) time.
     */
    public int getMergeStepCount() {
        return mergeSteps.length;
    }

    /**
     * Returns the frequencies of symbols A through F.
     *
     * <p>
     * The returned array uses the following mapping:
     * </p>
     * <ul>
     * <li>Index 0: A</li>
     * <li>Index 1: B</li>
     * <li>Index 2: C</li>
     * <li>Index 3: D</li>
     * <li>Index 4: E</li>
     * <li>Index 5: F</li>
     * </ul>
     *
     * @return a defensive copy of the frequency array
     *
     * @implNote Runs in O(1) time.
     */
    public long[] getFrequencies() {
        return frequencies.clone();
    }

    /**
     * Returns the frequency of a specific event symbol.
     *
     * @param symbol the event symbol, from A to F
     * @return the frequency of the requested symbol
     * @throws IllegalArgumentException if the symbol is outside A-F
     *
     * @implNote Runs in O(1) time.
     */
    public long getFrequency(char symbol) {
        if (symbol < 'A' || symbol > 'F') {
            throw new IllegalArgumentException("Unsupported event symbol: " + symbol);
        }

        return frequencies[symbol - 'A'];
    }
}