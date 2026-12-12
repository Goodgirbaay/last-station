package station.ui;

import station.model.StationSnapshot;

/**
 * Renders the railway station state as a structured ASCII dashboard.
 *
 * <p>
 * The renderer uses an immutable station snapshot and does not
 * access or modify the underlying station data structures.
 * </p>
 *
 * <p>
 * The dashboard contains the input queue, siding stack, output queue,
 * siding capacity information, the latest operation message, and
 * the command prompt.
 * </p>
 */
public class StationRenderer {

        private static final int CONTENT_WIDTH = 76;
        private static final int PROGRESS_BAR_WIDTH = 20;

        private static final String NEW_LINE = System.lineSeparator();

        /**
         * Creates a station renderer.
         */
        public StationRenderer() {
        }

        /**
         * Generates an ASCII dashboard representing the current station state.
         *
         * <p>
         * The snapshot provides all wagon information in its original
         * traversal order. The renderer does not modify the supplied snapshot.
         * </p>
         *
         * @param snapshot      an immutable snapshot of the station
         * @param statusMessage the latest station operation message
         * @return the formatted station dashboard
         * @throws NullPointerException if snapshot is null
         *
         * @implNote Runs in O(N + L) time and requires O(N + L) output space,
         *           where N is the total number of wagons and L is the status message
         *           length.
         */
        public String display(
                        StationSnapshot snapshot,
                        String statusMessage) {

                if (snapshot == null) {
                        throw new NullPointerException(
                                        "Station snapshot must not be null.");
                }

                if (statusMessage == null || statusMessage.isBlank()) {
                        statusMessage = "No status message available.";
                }

                long[] inputIds = snapshot.getInputIds();
                long[] inputWeights = snapshot.getInputWeights();

                long[] sidingIds = snapshot.getSidingIds();
                long[] sidingWeights = snapshot.getSidingWeights();

                long[] outputIds = snapshot.getOutputIds();
                long[] outputWeights = snapshot.getOutputWeights();

                StringBuilder output = new StringBuilder();

                appendHeader(output);

                appendSection(
                                output,
                                "INPUT QUEUE",
                                "FRONT -> REAR",
                                inputIds,
                                inputWeights);

                appendSection(
                                output,
                                "SIDING STACK",
                                "TOP -> BOTTOM",
                                sidingIds,
                                sidingWeights);

                appendSection(
                                output,
                                "OUTPUT QUEUE",
                                "FRONT -> REAR",
                                outputIds,
                                outputWeights);

                appendCapacity(
                                output,
                                sidingIds.length,
                                snapshot.getSidingMaxWagons(),
                                snapshot.getSidingCurrentWeight(),
                                snapshot.getSidingMaxWeight(),
                                snapshot.getSidingRemainingSlots(),
                                snapshot.getSidingRemainingWeight());

                appendStatus(output, statusMessage);
                appendCommandPrompt(output);

                return output.toString();
        }

        /**
         * Appends the main dashboard header.
         *
         * @param output the destination string builder
         *
         * @implNote Runs in O(1) time.
         */
        private static void appendHeader(StringBuilder output) {
                appendBorder(output, CONTENT_WIDTH);

                appendPaddedLine(
                                output,
                                centerText("LAST STATION", CONTENT_WIDTH),
                                CONTENT_WIDTH);

                appendPaddedLine(
                                output,
                                centerText(
                                                "RAILWAY STATION MANAGEMENT SYSTEM",
                                                CONTENT_WIDTH),
                                CONTENT_WIDTH);

                appendBorder(output, CONTENT_WIDTH);
        }

        /**
         * Appends a formatted section containing wagon IDs and weights.
         *
         * <p>
         * Queue contents are displayed from front to rear, while siding
         * contents are displayed from top to bottom. The supplied array
         * order is preserved.
         * </p>
         *
         * @param output    the destination string builder
         * @param title     the section title
         * @param direction the traversal direction description
         * @param ids       the wagon IDs in the section
         * @param weights   the corresponding wagon weights
         * @throws NullPointerException     if any argument is null
         * @throws IllegalArgumentException if the array lengths differ
         *
         * @implNote Runs in O(n) time, where n is the number of wagons
         *           in the section.
         */
        private static void appendSection(
                        StringBuilder output,
                        String title,
                        String direction,
                        long[] ids,
                        long[] weights) {

                if (title == null || direction == null ||
                                ids == null || weights == null) {
                        throw new NullPointerException(
                                        "Section arguments must not be null.");
                }

                if (ids.length != weights.length) {
                        throw new IllegalArgumentException(
                                        "ID and weight array lengths must match.");
                }

                appendBorder(output, CONTENT_WIDTH);

                appendPaddedLine(
                                output,
                                "  " + title,
                                CONTENT_WIDTH);

                appendPaddedLine(
                                output,
                                "  Direction: " + direction,
                                CONTENT_WIDTH);

                appendPaddedLine(output, "", CONTENT_WIDTH);

                if (ids.length == 0) {
                        appendPaddedLine(
                                        output,
                                        "  EMPTY",
                                        CONTENT_WIDTH);
                } else {
                        for (int i = 0; i < ids.length; i++) {
                                String wagonInfo = "  " + (i + 1)
                                                + ". ID: " + ids[i]
                                                + " | Weight: " + weights[i];

                                appendPaddedLine(
                                                output,
                                                wagonInfo,
                                                CONTENT_WIDTH);
                        }
                }

                appendPaddedLine(output, "", CONTENT_WIDTH);

                appendPaddedLine(
                                output,
                                "  Count: " + ids.length,
                                CONTENT_WIDTH);

                appendBorder(output, CONTENT_WIDTH);
        }

        /**
         * Appends the siding capacity panel.
         *
         * <p>
         * Both wagon count and total weight are displayed with ASCII
         * progress bars, together with their remaining capacities.
         * </p>
         *
         * @param output          the destination string builder
         * @param currentWagons   the current number of wagons in the siding
         * @param maxWagons       the maximum allowed wagon count
         * @param currentWeight   the current combined wagon weight
         * @param maxWeight       the maximum allowed combined weight
         * @param remainingSlots  the number of available wagon slots
         * @param remainingWeight the remaining weight capacity
         */
        private static void appendCapacity(
                        StringBuilder output,
                        int currentWagons,
                        int maxWagons,
                        long currentWeight,
                        long maxWeight,
                        int remainingSlots,
                        long remainingWeight) {

                appendBorder(output, CONTENT_WIDTH);

                appendPaddedLine(
                                output,
                                "  SIDING CAPACITY",
                                CONTENT_WIDTH);

                appendPaddedLine(output, "", CONTENT_WIDTH);

                appendPaddedLine(
                                output,
                                "  Wagon Count : " + currentWagons + " / " + maxWagons,
                                CONTENT_WIDTH);

                appendPaddedLine(
                                output,
                                "  Count Usage : "
                                                + createProgressBar(currentWagons, maxWagons),
                                CONTENT_WIDTH);

                appendPaddedLine(
                                output,
                                "  Total Weight: " + currentWeight + " / " + maxWeight,
                                CONTENT_WIDTH);

                appendPaddedLine(
                                output,
                                "  Weight Usage: "
                                                + createProgressBar(currentWeight, maxWeight),
                                CONTENT_WIDTH);

                appendPaddedLine(output, "", CONTENT_WIDTH);

                appendPaddedLine(
                                output,
                                "  Remaining Slots : " + remainingSlots,
                                CONTENT_WIDTH);

                appendPaddedLine(
                                output,
                                "  Remaining Weight: " + remainingWeight,
                                CONTENT_WIDTH);

                appendBorder(output, CONTENT_WIDTH);
        }

        /**
         * Appends the latest station operation message.
         *
         * <p>
         * Long messages are wrapped into multiple lines without
         * exceeding the dashboard content width.
         * </p>
         *
         * @param output        the destination string builder
         * @param statusMessage the latest operation message
         */
        private static void appendStatus(
                        StringBuilder output,
                        String statusMessage) {

                appendBorder(output, CONTENT_WIDTH);

                appendPaddedLine(
                                output,
                                "  LATEST STATUS",
                                CONTENT_WIDTH);

                appendPaddedLine(output, "", CONTENT_WIDTH);

                appendWrappedText(
                                output,
                                statusMessage,
                                CONTENT_WIDTH);

                appendBorder(output, CONTENT_WIDTH);
        }

        /**
         * Appends the command prompt panel.
         *
         * <p>
         * The prompt is displayed as a visual input area. Actual command
         * reading is handled by the application layer.
         * </p>
         *
         * @param output the destination string builder
         */
        private static void appendCommandPrompt(StringBuilder output) {
                appendBorder(output, CONTENT_WIDTH);

                appendPaddedLine(
                                output,
                                "  COMMAND >",
                                CONTENT_WIDTH);

                appendBorder(output, CONTENT_WIDTH);
        }

        /**
         * Appends a single line padded to the specified content width.
         *
         * @param output  the destination string builder
         * @param content the text to display
         * @param width   the available content width
         * @throws NullPointerException     if output or content is null
         * @throws IllegalArgumentException if content exceeds the given width
         *
         * @implNote Runs in O(width) time.
         */
        private static void appendPaddedLine(
                        StringBuilder output,
                        String content,
                        int width) {

                if (output == null || content == null) {
                        throw new NullPointerException(
                                        "Output and content must not be null.");
                }

                if (content.length() > width) {
                        throw new IllegalArgumentException(
                                        "Content exceeds the available dashboard width.");
                }

                output.append("| ")
                                .append(content)
                                .append(" ".repeat(width - content.length()))
                                .append(" |")
                                .append(NEW_LINE);
        }

        /**
         * Appends a horizontal ASCII border.
         *
         * @param output the destination string builder
         * @param width  the available content width
         */
        private static void appendBorder(
                        StringBuilder output,
                        int width) {

                output.append("+")
                                .append("-".repeat(width + 2))
                                .append("+")
                                .append(NEW_LINE);
        }

        /**
         * Creates a centered version of the supplied text.
         *
         * @param text  the text to center
         * @param width the target width
         * @return the centered text
         */
        private static String centerText(String text, int width) {
                if (text.length() >= width) {
                        return text;
                }

                int leftPadding = (width - text.length()) / 2;
                int rightPadding = width - text.length() - leftPadding;

                return " ".repeat(leftPadding)
                                + text
                                + " ".repeat(rightPadding);
        }

        /**
         * Creates an ASCII progress bar representing the current capacity usage.
         *
         * @param current the current used capacity
         * @param maximum the maximum available capacity
         * @return a fixed-width ASCII progress bar
         */
        private static String createProgressBar(
                        long current,
                        long maximum) {

                int filled = (int) Math.round(
                                ((double) current / maximum) * PROGRESS_BAR_WIDTH);

                filled = Math.max(
                                0,
                                Math.min(PROGRESS_BAR_WIDTH, filled));

                return "["
                                + "#".repeat(filled)
                                + ".".repeat(PROGRESS_BAR_WIDTH - filled)
                                + "]";
        }

        /**
         * Appends text while keeping each line within the specified width.
         *
         * <p>
         * Text is wrapped at whitespace boundaries. A single word longer
         * than the available width is split into smaller segments.
         * </p>
         *
         * @param output the destination string builder
         * @param text   the text to wrap
         * @param width  the maximum line width
         */
        private static void appendWrappedText(
                        StringBuilder output,
                        String text,
                        int width) {

                if (text == null || text.isBlank()) {
                        appendPaddedLine(
                                        output,
                                        "  No status message available.",
                                        width);
                        return;
                }

                String[] words = text.trim().split("\\s+");
                StringBuilder line = new StringBuilder();

                for (String word : words) {

                        if (word.length() > width - 2) {

                                if (line.length() > 0) {
                                        appendPaddedLine(
                                                        output,
                                                        "  " + line,
                                                        width);
                                        line.setLength(0);
                                }

                                int offset = 0;

                                while (offset < word.length()) {
                                        int end = Math.min(
                                                        offset + width - 2,
                                                        word.length());

                                        appendPaddedLine(
                                                        output,
                                                        "  " + word.substring(offset, end),
                                                        width);

                                        offset = end;
                                }

                                continue;
                        }

                        if (line.length() == 0) {
                                line.append(word);
                        } else if (line.length() + 1 + word.length() <= width - 2) {
                                line.append(' ').append(word);
                        } else {
                                appendPaddedLine(
                                                output,
                                                "  " + line,
                                                width);

                                line.setLength(0);
                                line.append(word);
                        }
                }

                if (line.length() > 0) {
                        appendPaddedLine(
                                        output,
                                        "  " + line,
                                        width);
                }
        }
}
