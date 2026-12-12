
package station.app;

import java.util.Scanner;

import station.commands.CommandProcessor;
import station.engine.StationEngine;
import station.ui.StationRenderer;
import java.io.IOException;
import java.util.Locale;

/**
 * Entry point of the railway station application.
 *
 * <p>Reads station configuration, initializes the application
 * components, and manages the interactive command loop.</p>
 */
public final class Main {

    private Main() {
        // Prevent instantiation.
    }

    /**
     * Starts the railway station application.
     *
     * @param args command-line arguments (not used)
     */
    public static void main(String[] args) {

        try (Scanner scanner = new Scanner(System.in)) {

            Integer maxWagons = readPositiveInt(
                    scanner,
                    "Enter maximum siding wagon count (m): "
            );

            if (maxWagons == null) {
                return;
            }

            Long maxWeight = readPositiveLong(
                    scanner,
                    "Enter maximum siding weight (W): "
            );

            if (maxWeight == null) {
                return;
            }

            StationEngine engine =
                    new StationEngine(maxWagons, maxWeight);

            StationRenderer renderer = new StationRenderer();

            CommandProcessor processor =
                    new CommandProcessor(engine, renderer);

            clearScreen();
            displayDashboard(engine, renderer);

            while (!processor.isExitRequested()) {

                if (!scanner.hasNextLine()) {
                    break;
                }

                String commandLine = scanner.nextLine();

                if (commandLine.isBlank()) {
                    continue;
                }

                String result = processor.process(commandLine);

                clearScreen();

                if (hasStandaloneOutput(commandLine)) {
                    System.out.println(result);
                }

                displayDashboard(engine, renderer);

                if (processor.isExitRequested()) {
                    break;
                }
            }

            if (!processor.isExitRequested()) {
                engine.shutdown();

                clearScreen();
                displayDashboard(engine, renderer);
            }
        }
    }


    /**
     * Clears the terminal screen.
     *
     * <p>Uses the Windows CLS command on Windows systems
     * and ANSI escape sequences on other platforms.</p>
     */
    private static void clearScreen() {

        boolean isWindows = System.getProperty("os.name")
                .toLowerCase(java.util.Locale.ROOT)
                .contains("win");

        if (isWindows) {
            try {
                Process process = new ProcessBuilder(
                        "cmd.exe", "/c", "cls"
                )
                        .inheritIO()
                        .start();

                process.waitFor();
                return;

            } catch (IOException ex) {
                // Fall back to ANSI escape sequences.
            } catch (InterruptedException ex) {
                Thread.currentThread().interrupt();
            }
        }

        System.out.print("\033[H\033[2J");
        System.out.flush();
    }


    /**
     * Renders the current station dashboard.
     *
     * @param engine the station engine
     * @param renderer the dashboard renderer
     */
    private static void displayDashboard(
            StationEngine engine,
            StationRenderer renderer) {

        System.out.println(
                renderer.display(
                        engine.getSnapshot(),
                        engine.getLastStatusMessage()
                )
        );
    }

    /**
     * Determines whether a command produces standalone text output
     * that should be printed separately from the dashboard.
     *
     * @param commandLine the entered command
     * @return true for valid HELP or COMPRESS commands
     */
    private static boolean hasStandaloneOutput(String commandLine) {

        String[] tokens = commandLine.strip().split("\\s+");

        if (tokens.length != 1) {
            return false;
        }

        return tokens[0].equalsIgnoreCase("HELP")
                || tokens[0].equalsIgnoreCase("COMPRESS");
    }

    /**
     * Reads a strictly positive integer from standard input.
     *
     * @param scanner the input scanner
     * @param prompt the prompt displayed to the user
     * @return the parsed integer, or null if input ends
     */
    private static Integer readPositiveInt(
            Scanner scanner,
            String prompt) {

        while (true) {

            System.out.print(prompt);
            System.out.flush();

            if (!scanner.hasNextLine()) {
                return null;
            }

            String input = scanner.nextLine().strip();

            try {
                int value = Integer.parseInt(input);

                if (value > 0) {
                    return value;
                }

            } catch (NumberFormatException ignored) {
                // Invalid input is handled below.
            }

            System.out.println(
                    "Invalid input. Enter a positive integer."
            );
        }
    }

    /**
     * Reads a strictly positive long integer from standard input.
     *
     * @param scanner the input scanner
     * @param prompt the prompt displayed to the user
     * @return the parsed value, or null if input ends
     */
    private static Long readPositiveLong(
            Scanner scanner,
            String prompt) {

        while (true) {

            System.out.print(prompt);
            System.out.flush();

            if (!scanner.hasNextLine()) {
                return null;
            }

            String input = scanner.nextLine().strip();

            try {
                long value = Long.parseLong(input);

                if (value > 0) {
                    return value;
                }

            } catch (NumberFormatException ignored) {
                // Invalid input is handled below.
            }

            System.out.println(
                    "Invalid input. Enter a positive long integer."
            );
        }
    }
}
