# Architecture

This document describes the architecture implemented in the current `src/main/java` tree. It explains the responsibilities of the packages, the main object relationships, and the flow of a command through the application.

## 1. Architectural overview

The application is a console-based program organized around a small number of cooperating components:

- `Main` owns the interactive console loop and connects the input, command, engine, and display components.
- `CommandProcessor` parses and validates commands, then delegates station operations to `StationEngine`.
- `StationEngine` owns the live station state and is the only component that coordinates wagon movement and event-log updates.
- The `structures` package contains the manually implemented data structures used by the station.
- The `huffman` package performs the event-log compression pipeline independently of the live station structures.
- The `ui` package converts station snapshots and Huffman results into terminal text.

The implementation is divided into packages by responsibility. It is not a framework-based or dependency-injection architecture: the application creates its components directly in `Main` and in the `CommandProcessor` constructor.

## 2. Package responsibilities

| Package              | Main responsibility                                                                                                | Principal classes                                                                                            |
| -------------------- | ------------------------------------------------------------------------------------------------------------------ | ------------------------------------------------------------------------------------------------------------ |
| `station.app`        | Program entry point, startup configuration, console input loop, screen clearing, and dashboard refresh             | `Main`                                                                                                       |
| `station.commands`   | Command parsing, argument validation, command dispatch, and user-facing command output                             | `CommandProcessor`                                                                                           |
| `station.engine`     | Station state, wagon movement, capacity checks, ID registration, event logging, searching, snapshots, and shutdown | `StationEngine`                                                                                              |
| `station.interfaces` | Abstract Data Type (ADT) contracts for the custom structures                                                       | `LinkedListADT`, `WagonQueueADT`, `WagonStackADT`, `IdRegistryADT`                                           |
| `station.structures` | Concrete linked structures, wagon nodes, and the unique-ID registry                                                | `WagonNode`, `WagonLinkedList`, `WagonQueue`, `WagonStack`, `IdRegistry`                                     |
| `station.model`      | Data objects returned by station operations and used by the presentation layer                                     | `WagonSearchResult`, `StationSnapshot`                                                                       |
| `station.huffman`    | Frequency counting, Huffman tree construction, code generation, encoding, decoding, validation, and statistics     | `HuffmanNode`, `HuffmanForest`, `HuffmanTreeBuilder`, `HuffmanCompressor`, and related result/helper classes |
| `station.ui`         | Text rendering for the station dashboard and Huffman reports                                                       | `StationRenderer`, `HuffmanBuildRenderer`, `HuffmanCompressionRenderer`                                      |

## 3. Main component relationships

The following diagram shows the main runtime dependencies. It is a responsibility diagram rather than a complete class diagram of every helper method.

```mermaid
flowchart TD
    Main[station.app.Main]
    CP[CommandProcessor]
    Engine[StationEngine]
    StationView[StationRenderer]
    Compression[HuffmanCompressor]
    CompressionView[HuffmanCompressionRenderer]

    Main --> CP
    Main --> StationView
    CP --> Engine
    CP --> StationView
    CP --> Compression
    CP --> CompressionView

    subgraph State[Station state owned by StationEngine]
        Input[Input WagonQueue]
        Siding[WagonStack]
        Output[Output WagonQueue]
        Registry[IdRegistry]
        Log[Event log]
    end

    Engine --> Input
    Engine --> Siding
    Engine --> Output
    Engine --> Registry
    Engine --> Log

    Input --> List1[WagonLinkedList]
    Siding --> List2[WagonLinkedList]
    Output --> List3[WagonLinkedList]
    List1 --> Node[WagonNode]
    List2 --> Node
    List3 --> Node

    Engine --> Snapshot[StationSnapshot]
    Engine --> Search[WagonSearchResult]

    subgraph Huffman[Huffman compression pipeline]
        Builder[HuffmanTreeBuilder]
        Forest[HuffmanForest]
        HNode[HuffmanNode tree]
        Generator[HuffmanCodeGenerator]
        Table[HuffmanCodeTable]
        Encoder[HuffmanEncoder]
        Decoder[HuffmanDecoder]
        Stats[HuffmanCompressionStats]
        Result[HuffmanCompressionResult]
        Builder --> Forest
        Forest --> HNode
        Builder --> ResultBuild[HuffmanBuildResult and merge trace]
        HNode --> Generator
        Generator --> Table
        Table --> Encoder
        HNode --> Decoder
        Encoder --> Result
        Decoder --> Result
        Stats --> Result
        ResultBuild --> Result
    end

    Compression --> Builder
    Compression --> Generator
    Compression --> Encoder
    Compression --> Decoder
    Compression --> Stats
    Compression --> Result
    CompressionView --> Result
```

`HuffmanCompressionRenderer` also uses `HuffmanBuildRenderer` to include the tree-construction details in the final compression report.

## 4. Application startup and command lifecycle

### 4.1 Startup

`Main.main` reads two positive configuration values from standard input:

- `m`: maximum number of wagons allowed in the siding stack.
- `W`: maximum combined weight allowed in the siding stack.

It then creates a `StationEngine`, a `StationRenderer`, and a `CommandProcessor`. The initial dashboard is rendered before the command loop begins.

### 4.2 Processing a command

For each non-empty input line, the following sequence takes place:

1. `Main` reads the line and calls `CommandProcessor.process`.
2. `CommandProcessor` trims and tokenizes the input, normalizes the command keyword to uppercase, and validates the expected number of arguments.
3. For station operations, the processor calls the corresponding method on `StationEngine`.
4. The engine updates the station state, the status message, and—when the operation is successful or rejected—the event log.
5. The processor returns a status message, a search result formatted as text, a dashboard for `SHOW`, the help text for `HELP`, or a rendered Huffman report for `COMPRESS`.
6. `Main` clears the terminal and renders the current dashboard. `HELP` and `COMPRESS` output are printed separately before the dashboard so their longer reports remain visible in the command result.

The empty-line check is performed by `Main`; blank input is ignored and does not become a station event. `CommandProcessor` also returns an empty string for a blank command supplied directly to it.

### 4.3 Shutdown

`EXIT` causes `CommandProcessor` to call `StationEngine.shutdown` and set its exit flag. The engine clears all three station sections. If the input stream ends before `EXIT`, `Main` performs the same cleanup. The engine's ID registry and event log are not reset by `shutdown`; they remain part of that engine instance until it is discarded.

## 5. Station state and data-structure design

### 5.1 Ownership of wagon nodes

A wagon is represented by one `WagonNode`, containing an immutable positive `id` and `weight`, plus a mutable link to the next node. The same node instance is transferred between the input queue, siding stack, and output queue. The engine does not create a replacement node when a wagon moves between sections.

`WagonLinkedList.removeFirst` detaches the removed node by setting its `next` reference to `null`. The receiving structure can then insert that detached node. This supports the intended ownership rule: a wagon node is stored in only one station structure at a time.

### 5.2 Linked list

`WagonLinkedList` is the underlying singly linked list implementation. It maintains `head`, `tail`, and `size` fields. The head and tail references allow insertion at either end in constant time, while removal from the head is also constant time. The list stores `WagonNode` references rather than copying wagon data.

### 5.3 Queues

`WagonQueue` implements `WagonQueueADT` through composition: it delegates storage to a `WagonLinkedList`.

- `enqueue` inserts at the rear.
- `dequeue` removes from the front.
- `peek` reads the front without removing it.

The engine creates two independent instances: `inputQueue` and `outputQueue`. Both preserve FIFO order.

### 5.4 Siding stack

`WagonStack` implements `WagonStackADT` and also delegates node storage to a `WagonLinkedList`. The list head represents the top of the stack, so `push` and `pop` operate at the head.

In addition to the list, the stack stores:

- `maxWagons`, the maximum permitted number of nodes;
- `maxWeight`, the maximum permitted combined weight;
- `currentWeight`, the sum of weights currently stored.

`canPush` checks both remaining slots and remaining weight before insertion. The weight comparison is performed against `maxWeight - currentWeight`, avoiding an addition that could overflow. The engine performs its own capacity checks to produce a specific rejection message, then transfers the front input node to the stack.

### 5.5 Unique-ID registry

`IdRegistry` implements `IdRegistryADT` using a manually managed, dynamically resized `long[]`. Duplicate detection is a sequential search through registered IDs. When the array is full, its capacity doubles.

The registry is deliberately independent of the three station sections. An ID is registered when `ENQ` succeeds and is not removed when the wagon later leaves the output queue. Therefore, a previously used ID cannot be reused during the lifetime of the station engine.

## 6. StationEngine responsibilities and event log

`StationEngine` is the domain coordinator. It owns the two queues, the siding stack, the ID registry, and a `StringBuilder` event log. It implements the station operations called by `CommandProcessor`:

| Engine operation | State transition | Event symbol on success |
|---|---|---|
| `enqueue(id, weight)` | Create and register a wagon, then append it to the input queue | `A` |
| `push()` | Move the front input node to the top of the siding stack, subject to both siding limits | `B` |
| `pop()` | Move the top siding node to the rear of the output queue | `C` |
| `bypass()` | Move the front input node directly to the rear of the output queue | `D` |
| `dequeue()` | Remove the front output node from the station | `E` |

A rejected station operation appends `F` and updates the status message. Syntax and argument errors are routed through `rejectCommand`, which also records one `F` event.

`FIND` is read-only when the ID is valid: it searches input queue, siding stack, and output queue in that order, and returns a `WagonSearchResult` containing the ID, weight, section, and one-based position. A valid search that does not find a wagon updates the status message but does not append an event. A non-positive ID is rejected and recorded as `F`.

`SHOW`, `HELP`, and `COMPRESS` do not add event symbols. The compression command reads the event-log string and does not modify the station state, the event log, or the latest station status message.

## 7. Models and presentation boundary

### `WagonSearchResult`

This immutable result object represents one successful `FIND`. Its `Section` enum identifies the input queue, siding stack, or output queue. Positions are one-based to match the command's displayed result.

### `StationSnapshot`

The engine builds a `StationSnapshot` by traversing the three current structures and copying their wagon IDs and weights into arrays. It also includes the siding limits and current total weight. The snapshot validates its input and returns defensive copies from array getters, so the renderer cannot modify the engine's live structures through a snapshot.

### Renderers

`StationRenderer` formats a `StationSnapshot` and status message as the station dashboard. It does not own or mutate station state.

`HuffmanBuildRenderer` formats the frequency table, merge trace, and generated code table from a `HuffmanBuildResult`.

`HuffmanCompressionRenderer` formats the full compression report, including the original event sequence, code table, encoded bit string, round-trip verification, and compression statistics. It delegates the tree-build portion of the report to `HuffmanBuildRenderer`.

## 8. Huffman compression architecture

The Huffman pipeline operates on a copy of the event-log text supplied by `StationEngine`; it is separate from the live wagon structures.

### 8.1 Frequency counting and initial forest

`HuffmanTreeBuilder.countFrequencies` counts the supported event symbols `A` through `F` in a six-element `long[]`. Any symbol outside that alphabet is rejected. Only symbols with a positive frequency become initial leaf nodes, and those leaves are created in alphabetical order.

`HuffmanForest` is a manually implemented fixed-size array that holds at most six independent tree roots. `removeMin` scans the active entries and selects the smallest frequency. When frequencies tie, the smaller creation-order value wins. After removal, the last active entry replaces the selected slot; the array is not shifted.

### 8.2 Tree construction and trace

`HuffmanTreeBuilder.buildWithTrace` repeatedly removes the two minimum roots. The first removed root becomes the left child and the second becomes the right child. A parent node is created with the sum of the child frequencies and is inserted back into the forest. Each merge is saved as a `HuffmanMergeStep`, including the selected trees, the combined tree, and the number of roots remaining after the merge.

The result is a `HuffmanBuildResult` containing the final root, the symbol frequencies, and the merge-step array. An empty event log produces a null root and no merge steps.

### 8.3 Code generation, encoding, and decoding

`HuffmanCodeGenerator` traverses the final tree recursively. A left edge appends `0`; a right edge appends `1`. The resulting codes are stored in `HuffmanCodeTable`, which uses a six-entry array indexed by symbol.

`HuffmanEncoder` replaces each event symbol with its code and concatenates the bits. `HuffmanDecoder` follows the same tree: `0` selects the left child and `1` the right child. Reaching a leaf emits its symbol and restarts traversal at the root.

The decoder explicitly handles the edge cases required by the implementation:

- An empty tree accepts only an empty bit string.
- A single-symbol tree uses the code `0`; each zero decodes one occurrence of that symbol, while any other bit is rejected.
- For a multi-symbol tree, any non-binary character, missing branch, or unfinished code at the end of the bit string is rejected.

### 8.4 Orchestration and validation

`HuffmanCompressor` coordinates the tree builder, code generator, encoder, and decoder. It then compares the decoded sequence with the original event log. A mismatch raises an exception instead of producing a successful compression result.

`HuffmanCompressionResult` groups the original event log, build trace, code table, encoded bits, decoded text, and statistics. `HuffmanCompressionStats` compares the encoded length `B` with the three-bit-per-event baseline `3L`, where `L` is the number of events. It reports the ratio `B / (3L)` and reduction `100 × (1 - B / (3L))`; the ratio is not applicable when `L = 0`.

## 9. Design boundaries and implementation constraints

- The queue, stack, linked list, ID registry, Huffman tree, and Huffman forest used by the application are implemented in project source code; no Java collection class replaces these required structures.
- Standard library classes are used for ordinary concerns such as console input, strings, arrays, exceptions, and process invocation for terminal clearing.
- The project is compiled directly with `javac`; it does not currently define a Maven or Gradle build.
- The test sources are separate from production sources under `src/test/java` and are standalone Java programs rather than tests managed by a unit-testing framework.

