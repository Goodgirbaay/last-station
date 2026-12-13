# Last Station

**Last Station** is a Java 17 data-structures project that simulates a railway station using manually implemented data structures. Wagons move through an input queue, a siding stack, and an output queue. The application records station events and compresses the resulting event log with a manually implemented Huffman coding pipeline.

## Features

- A railway-station simulation with an input FIFO queue, a LIFO siding stack, and an output FIFO queue.
- Manually implemented linked list, stack, queue, and wagon-ID registry.
- Siding capacity constraints based on both the maximum wagon count (`m`) and maximum total weight (`W`).
- Globally unique wagon IDs for the entire application session, including IDs belonging to wagons that have already left the station.
- Node-preserving transfers: a wagon is moved between station sections using the same node rather than creating a replacement node.
- A terminal dashboard that is refreshed after each non-empty command.
- An event log containing only the specified event symbols (`A`–`F`).
- A manually implemented Huffman tree builder, code generator, encoder, and decoder, including a merge-by-merge construction trace.
- Compression statistics and a round-trip check that verifies the decoded event sequence matches the original event log.

## Requirements

- Java Development Kit (JDK) 17 or later.
- A terminal that supports standard input and output. ANSI escape-sequence support is used to clear the screen on non-Windows platforms; Windows uses the `cls` command.
- No third-party libraries are required.

The project does not currently use Maven or Gradle. Compilation is performed directly with `javac`.

## Project structure

```text
last-station/
├── src/
│   ├── main/java/station/
│   │   ├── app/          # Application entry point
│   │   ├── commands/     # Command parsing, validation, and dispatch
│   │   ├── engine/       # Station state and operation coordination
│   │   ├── huffman/      # Huffman tree, encoding, decoding, and statistics
│   │   ├── interfaces/   # ADT contracts
│   │   ├── model/        # Immutable result and snapshot objects
│   │   ├── structures/   # Manually implemented data structures
│   │   └── ui/           # Terminal dashboard and compression reports
│   └── test/java/        # Standalone Java test programs
├── docs/                 # Project documentation
├── .gitignore
└── README.md
```

## Compile and run

Run the following commands from the project root.

### Windows PowerShell

```powershell
$sources = Get-ChildItem .\src\main\java, .\src\test\java -Recurse -Filter *.java |
    ForEach-Object { $_.FullName }

New-Item -ItemType Directory -Force .\out | Out-Null
javac --release 17 -Xlint:all -d .\out $sources
```

Start the application:

```powershell
java -cp .\out station.app.Main
```

### Linux / macOS

```bash
mkdir -p out
find src/main/java src/test/java -name '*.java' -print0 \
  | xargs -0 javac --release 17 -Xlint:all -d out
```

Start the application:

```bash
java -cp out station.app.Main
```

At startup, the application asks for two positive values:

- `m`: the maximum number of wagons allowed in the siding stack.
- `W`: the maximum combined weight allowed in the siding stack.

These limits are checked when a wagon is transferred into the siding with `PUSH`. A wagon whose individual weight exceeds `W` may still be registered in the input queue; the transfer to the siding will then be rejected.

## Commands

Commands are case-insensitive. Enter one command per line.

| Command | Syntax | Description |
|---|---|---|
| `ENQ` | `ENQ <id> <weight>` | Add a wagon to the rear of the input queue. Both values must be positive integers. |
| `PUSH` | `PUSH` | Move the first input wagon to the top of the siding stack, provided both siding limits are respected. |
| `POP` | `POP` | Move the top siding wagon to the rear of the output queue. |
| `BYPASS` | `BYPASS` | Move the first input wagon directly to the rear of the output queue. |
| `DEQ` | `DEQ` | Remove the first wagon from the output queue. |
| `FIND` | `FIND <id>` | Search the input queue, siding stack, and output queue. |
| `SHOW` | `SHOW` | Display the current station dashboard. |
| `COMPRESS` | `COMPRESS` | Build and display a Huffman compression report for the accumulated event log. |
| `HELP` | `HELP` | Display the command reference. |
| `EXIT` | `EXIT` | Shut down the station and clear the remaining wagons. |

A wagon ID cannot be reused during the same application session, even after the corresponding wagon has been removed with `DEQ`.

## Event log and Huffman compression

The event log stores operation symbols, not wagon IDs or weights.

| Symbol | Recorded event |
|---|---|
| `A` | Successful `ENQ` |
| `B` | Successful `PUSH` |
| `C` | Successful `POP` |
| `D` | Successful `BYPASS` |
| `E` | Successful `DEQ` |
| `F` | Rejected command or rejected station operation |

Rejected commands are recorded once. Read-only or informational commands such as `FIND`, `SHOW`, `HELP`, and `COMPRESS` do not add events. A normal `FIND` that does not locate a wagon is also not recorded as a rejected operation.

`COMPRESS` performs the following steps:

1. Count the occurrences of the event symbols in the log. Symbols with zero frequency are not added to the Huffman forest.
2. Construct a Huffman tree by repeatedly combining the two roots with the smallest frequencies. Ties are resolved by creation order.
3. Generate the code table, using `0` for a left edge and `1` for a right edge. A single-symbol log uses the code `0` for that symbol.
4. Encode the original event sequence and decode the resulting bit string using the same tree.
5. Verify that decoding reproduces the original event sequence and report the compression statistics.

The uncompressed baseline is three bits per event. For an event-log length `L` and encoded bit length `B`, the report uses:

- Compression ratio: `B / (3L)`.
- Space reduction: `100 × (1 - B / (3L))` percent.

For an empty event log, no Huffman tree is built and the compression ratio is reported as not applicable.

## Tests

The repository contains 21 standalone Java test programs under `src/test/java`. They are not JUnit tests; each test class has its own `main` method and can be run with `java -cp out <fully-qualified-class-name>` after compilation.

Examples:

```powershell
java -cp .\out station.tests.PhaseTwoAcceptanceTest
java -cp .\out station.commands.CommandProcessorCompressionTest
java -cp .\out station.huffman.HuffmanCompressorTest
```

### Test-suite disclosure

The test files were generated by an AI system during development. They are included as project-level checks for the implemented structures, station operations, Huffman components, rendering, and command integration. They are not instructor-provided or independently certified tests. Passing this test suite demonstrates that the current implementation passed these particular checks; it does not, by itself, prove complete correctness or full compliance with every project requirement. The required scenarios should also be reviewed against the original project specification and exercised as part of the final acceptance review.

## Documentation

Additional project notes are maintained in the `docs/` directory, including the architecture, complexity analysis, representative runs, and test plan.
