package station.ui;

import java.util.Objects;

import station.huffman.HuffmanBuildResult;
import station.huffman.HuffmanMergeStep;
import station.huffman.HuffmanNode;

/**
 * Formats and displays the steps performed during Huffman tree construction.
 *
 * <p>
 * The renderer displays symbol frequencies, selected subtrees,
 * merged trees, and the number of remaining trees after each merge.
 * </p>
 *
 * <p>
 * This class does not modify the Huffman tree or the build result.
 * </p>
 */
public final class HuffmanBuildRenderer {
    /** Width of the horizontal separators in the report. */
    private static final int SEPARATOR_WIDTH = 64;

    /**
     * Creates a formatted report of the Huffman tree construction.
     *
     * @param result the result of Huffman tree construction
     * @return the formatted construction report
     * @throws NullPointerException if the result is null
     */
    public String render(HuffmanBuildResult result) {

        Objects.requireNonNull(
                result,
                "Build result must not be null.");

        StringBuilder output = new StringBuilder();

        appendHeader(output);
        appendFrequencies(output, result);
        appendAlgorithmAnalysis(output);

        HuffmanMergeStep[] steps = result.getMergeSteps();

        if (result.getRoot() == null) {
            output.append("\nNo events were recorded. ");
            output.append("No Huffman tree was created.\n");

            return output.toString();
        }

        if (steps.length == 0) {
            output.append("\nNo merge operations are required.\n");
        } else {
            appendMergeSteps(output, steps);
        }

        appendFinalTree(output, result.getRoot());

        return output.toString();
    }

    /**
     * Appends the report title and its separators.
     *
     * @param output the output builder
     */
    private void appendHeader(StringBuilder output) {

        appendSeparator(output);

        output.append(
                "                 HUFFMAN TREE CONSTRUCTION\n");

        appendSeparator(output);
    }

    /**
     * Appends the frequencies of all supported event symbols.
     *
     * @param output the output builder
     * @param result the Huffman build result
     */
    private void appendFrequencies(
            StringBuilder output,
            HuffmanBuildResult result) {

        output.append("\nSymbol frequencies:\n");

        for (char symbol = 'A'; symbol <= 'F'; symbol++) {

            output.append("  ")
                    .append(symbol)
                    .append(" = ")
                    .append(result.getFrequency(symbol))
                    .append('\n');
        }
    }

    /**
     * Appends the minimum-selection strategy and complexity analysis.
     *
     * <p>The Huffman forest uses a fixed-size array. Each minimum
     * selection scans the active roots and applies creation-order
     * tie-breaking. The last active element replaces the removed
     * element, avoiding array shifting.</p>
     *
     * @param output the output builder
     */
    private void appendAlgorithmAnalysis(StringBuilder output) {
        output.append("\nMinimum-selection strategy:\n");

        output.append("  Active tree roots are stored in a fixed-size array.\n");
        output.append("  removeMin() scans all k active roots and selects\n");
        output.append("  the tree with the smallest frequency. Ties are\n");
        output.append("  resolved using the smaller creation order.\n");
        output.append("  The last active entry replaces the removed entry,\n");
        output.append("  avoiding shifts. Adding a parent takes O(1).\n");

        output.append("\nTime and space complexity:\n");

        output.append("  Frequency counting: O(L)\n");
        output.append("  One minimum selection: O(k)\n");
        output.append("  One merge (two selections): O(k)\n");
        output.append("  All k - 1 merges: O(k^2)\n");
        output.append("  Complete construction: O(L + k^2)\n");
        output.append("  Auxiliary storage: O(k)\n");

        output.append(
                "  L = event-log length; k = distinct symbol count.\n"
        );

        output.append(
                "  Since k <= 6, construction is O(L) for this alphabet.\n"
        );
    }

    /**
     * Appends every merge operation in its execution order.
     *
     * @param output the output builder
     * @param steps  the recorded merge operations
     */
    private void appendMergeSteps(
            StringBuilder output,
            HuffmanMergeStep[] steps) {

        for (int i = 0; i < steps.length; i++) {

            HuffmanMergeStep step = steps[i];

            HuffmanNode left = step.getLeftTree();
            HuffmanNode right = step.getRightTree();
            HuffmanNode merged = step.getMergedTree();

            output.append("\n");
            appendSeparator(output);

            output.append("Step ")
                    .append(i + 1)
                    .append('/')
                    .append(steps.length)
                    .append('\n');

            output.append("Left tree  (bit 0, order ")
                    .append(left.getCreationOrder())
                    .append("): ");

            appendTree(output, left);
            output.append('\n');

            output.append("Right tree (bit 1, order ")
                    .append(right.getCreationOrder())
                    .append("): ");

            appendTree(output, right);
            output.append('\n');

            output.append("Merged tree: ");
            appendTree(output, merged);
            output.append('\n');

            output.append("Combined frequency: ")
                    .append(left.getFrequency())
                    .append(" + ")
                    .append(right.getFrequency())
                    .append(" = ")
                    .append(merged.getFrequency())
                    .append('\n');

            output.append("Remaining trees: ")
                    .append(step.getRemainingTreeCount())
                    .append('\n');
        }

        output.append('\n');
        appendSeparator(output);
    }

    /**
     * Recursively appends the structure of a Huffman subtree.
     *
     * <p>
     * Leaves are represented as SYMBOL:FREQUENCY.
     * Internal nodes are represented as
     * (LEFT, RIGHT):FREQUENCY.
     * </p>
     *
     * @param output the output builder
     * @param node   the subtree root
     */
    private void appendTree(
            StringBuilder output,
            HuffmanNode node) {

        if (node.isLeaf()) {

            output.append(node.getSymbol())
                    .append(':')
                    .append(node.getFrequency());

            return;
        }

        output.append('(');

        appendTree(output, node.getLeft());

        output.append(", ");

        appendTree(output, node.getRight());

        output.append("):")
                .append(node.getFrequency());
    }

    /**
     * Appends the final Huffman tree.
     *
     * @param output the output builder
     * @param root   the root of the final tree
     */
    private void appendFinalTree(
            StringBuilder output,
            HuffmanNode root) {

        output.append("\nFinal Huffman tree:\n");

        appendTree(output, root);

        output.append('\n');

        appendSeparator(output);
    }

    /**
     * Appends a horizontal separator.
     *
     * @param output the output builder
     */
    private void appendSeparator(StringBuilder output) {

        for (int i = 0; i < SEPARATOR_WIDTH; i++) {
            output.append('=');
        }

        output.append('\n');
    }
}