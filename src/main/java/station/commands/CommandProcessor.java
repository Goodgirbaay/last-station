package station.commands;

import java.util.Locale;
import java.util.Objects;

import station.engine.StationEngine;
import station.model.WagonSearchResult;
import station.ui.StationRenderer;
import station.huffman.HuffmanCompressionResult;
import station.huffman.HuffmanCompressor;
import station.ui.HuffmanCompressionRenderer;

/**
 * Parses, validates, and dispatches railway station commands.
 *
 * <p>
 * The processor delegates station operations to StationEngine
 * and uses StationRenderer to generate terminal output.
 * </p>
 *
 * <p>
 * Syntax errors are reported through the station engine so that
 * every rejected command is recorded exactly once.
 * </p>
 */
public class CommandProcessor {
    private final StationEngine engine;
    private final StationRenderer renderer;
    private final HuffmanCompressor huffmanCompressor;
    private final HuffmanCompressionRenderer compressionRenderer;

    private boolean exitRequested;


    /**
     * Creates a command processor for the specified station.
     *
     * @param engine   the station engine
     * @param renderer the dashboard renderer
     * @throws NullPointerException if either dependency is null
     */
    public CommandProcessor(
            StationEngine engine,
            StationRenderer renderer) {

        this.engine = Objects.requireNonNull(engine);
        this.renderer = Objects.requireNonNull(renderer);
        this.huffmanCompressor = new HuffmanCompressor();
        this.compressionRenderer = new HuffmanCompressionRenderer();

        exitRequested = false;
    }

    /**
     * Checks whether the user has requested program termination.
     *
     * @return true if exit has been requested; false otherwise
     */
    public boolean isExitRequested() {
        return exitRequested;
    }

    /**
     * Processes a command entered by the user.
     *
     * @param commandLine the complete command entered by the user
     * @return the result message or rendered dashboard
     *
     * @implNote Parsing takes O(L) time, where L is the command length.
     *           The overall complexity depends on the dispatched operation.
     */
    public String process(String commandLine) {
        if (exitRequested) {
            return "Station has already been shut down.";
        }

        if (commandLine == null) {
            return reject("Command input must not be null.");
        }

        String input = commandLine.strip();

        if (input.isEmpty()) {
            return "";
        }

        String[] tokens = input.split("\\s+");
        String keyword = tokens[0].toUpperCase(Locale.ROOT);

        switch (keyword) {

            case "ENQ":
                if (!hasExpectedArgumentCount(tokens, 2)) {
                    return reject(
                            "ENQ requires exactly 2 arguments: ENQ <id> <weight>.");
                }

                return processEnqueue(tokens);

            case "PUSH":
                if (!hasExpectedArgumentCount(tokens, 0)) {
                    return reject("PUSH does not accept any arguments.");
                }

                engine.push();
                return engine.getLastStatusMessage();

            case "POP":
                if (!hasExpectedArgumentCount(tokens, 0)) {
                    return reject("POP does not accept any arguments.");
                }

                engine.pop();
                return engine.getLastStatusMessage();

            case "BYPASS":
                if (!hasExpectedArgumentCount(tokens, 0)) {
                    return reject("BYPASS does not accept any arguments.");
                }

                engine.bypass();
                return engine.getLastStatusMessage();

            case "DEQ":
                if (!hasExpectedArgumentCount(tokens, 0)) {
                    return reject("DEQ does not accept any arguments.");
                }

                engine.dequeue();
                return engine.getLastStatusMessage();

            case "FIND":
                if (!hasExpectedArgumentCount(tokens, 1)) {
                    return reject(
                            "FIND requires exactly 1 argument: FIND <id>.");
                }

                return processFind(tokens);

            case "SHOW":
                if (!hasExpectedArgumentCount(tokens, 0)) {
                    return reject("SHOW does not accept any arguments.");
                }

                return renderer.display(
                        engine.getSnapshot(),
                        engine.getLastStatusMessage());

            case "HELP":
                if (!hasExpectedArgumentCount(tokens, 0)) {
                    return reject("HELP does not accept any arguments.");
                }

                return showHelp();

            case "COMPRESS":
                if (!hasExpectedArgumentCount(tokens, 0)) {
                    return reject("COMPRESS does not accept any arguments.");
                }

                return processCompression();

            case "EXIT":
                if (!hasExpectedArgumentCount(tokens, 0)) {
                    return reject("EXIT does not accept any arguments.");
                }

                engine.shutdown();
                exitRequested = true;

                return engine.getLastStatusMessage();

            default:
                return reject("Unknown command: " + tokens[0] + ".");
        }
    }

    /**
     * Checks whether a command contains exactly the expected number
     * of arguments.
     *
     * @param tokens            the command tokens, including the keyword
     * @param expectedArguments the required number of arguments
     * @return true if the argument count matches; false otherwise
     *
     * @implNote Runs in O(1) time.
     */
    private boolean hasExpectedArgumentCount(
            String[] tokens,
            int expectedArguments) {

        return tokens.length == expectedArguments + 1;
    }

    /**
     * Registers and returns a command-processing error.
     *
     * @param message the reason for rejecting the command
     * @return the recorded failure message
     *
     * @implNote Each invocation records exactly one F event.
     */
    private String reject(String message) {

        engine.rejectCommand(message);

        return engine.getLastStatusMessage();
    }

    /**
     * Processes an ENQ command.
     *
     * @param tokens the command tokens
     * @return the result of the registration operation
     */
    private String processEnqueue(String[] tokens) {

        try {
            long id = Long.parseLong(tokens[1]);
            long weight = Long.parseLong(tokens[2]);

            engine.enqueue(id, weight);

            return engine.getLastStatusMessage();

        } catch (NumberFormatException ex) {

            return reject(
                    "ENQ rejected: ID and weight must be valid long integers.");
        }
    }

    /**
     * Processes a FIND command and formats the search result.
     *
     * @param tokens the command tokens
     * @return the formatted search result or the not-found message
     */
    private String processFind(String[] tokens) {

        final long id;

        try {
            id = Long.parseLong(tokens[1]);
        } catch (NumberFormatException ex) {

            return reject(
                    "FIND rejected: ID must be a valid long integer.");
        }

        WagonSearchResult result = engine.find(id);

        if (result == null) {
            return engine.getLastStatusMessage();
        }

        String sectionName = result.getSection()
                .name()
                .replace('_', ' ');

        return "Wagon " + result.getId()
                + "\nWeight: " + result.getWeight()
                + "\nSection: " + sectionName
                + "\nPosition: " + result.getPosition();
    }

    /**
     * Compresses the event log accumulated by the station engine and
     * returns the complete Huffman report.
     *
     * <p>The event log is read without modifying it. Compression is a
     * read-only command and must not append an event or change the
     * station status message.</p>
     *
     * @return the rendered Huffman compression report
     *
     * @implNote Runs in O(L) time for the fixed six-symbol event alphabet,
     * where L is the event-log length, including report generation.
     */
    private String processCompression() {

        String eventLog = engine.getEventLog();

        HuffmanCompressionResult result =
                huffmanCompressor.compress(eventLog);

        return compressionRenderer.render(result);
    }

    /**
     * Returns the list of supported commands and their syntax.
     *
     * @return the command reference
     */
    private String showHelp() {

        return """
                ===================== COMMAND REFERENCE =====================

                ENQ <id> <weight>
                    Add a new wagon to the input queue.

                PUSH
                    Move the first input wagon to the top of the siding stack.

                POP
                    Move the top siding wagon to the output queue.

                BYPASS
                    Move the first input wagon directly to the output queue.

                DEQ
                    Remove the first wagon from the output queue.

                FIND <id>
                    Search for a wagon across all station sections.

                SHOW
                    Display the complete station dashboard.

                COMPRESS
                    Compress the event log using Huffman coding.

                HELP
                    Display this command reference.

                EXIT
                    Shut down the station and remove all remaining wagons.

                ==============================================================
                """;
    }
}
