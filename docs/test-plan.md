# Test Plan

This document describes the test programs included in the current **Last Station** source tree, the requirements they exercise, how to run them, and the limitations of the available test coverage.

## 1. Test approach

The project uses standalone Java test programs. Each test class has its own `main()` method and performs assertions directly; the repository does not currently use JUnit, TestNG, Maven, or Gradle, and it does not contain a single aggregate test runner.

The available checks are organized into four levels:

1. **Data-structure tests** validate the custom linked list, queue, stack, and ID registry independently.
2. **Model and engine tests** validate snapshots and station-state transitions.
3. **Integration tests** validate command processing, event logging, station constraints, and the `COMPRESS` command.
4. **Huffman and rendering tests** validate tree construction, deterministic tie-breaking, code generation, encoding/decoding, statistics, and textual reports.

A successful test program exits normally. An assertion failure or unexpected exception causes that program to fail and return a non-zero process status.

## 2. Test inventory

The current `src/test/java` directory contains **21 standalone test classes**.

### 2.1 Custom data structures

| Test class | Main coverage |
|---|---|
| `station.structures.WagonLinkedListTest` | Empty-list behavior, insertion at both ends, mixed insertion, removal, lookup, clearing, and null insertion. |
| `station.structures.WagonQueueTest` | FIFO ordering, enqueue after dequeue, peek, empty dequeue, null insertion, and clearing. |
| `station.structures.WagonStackTest` | LIFO ordering, peek, invalid capacities, count and weight limits, `canPush`, empty pop, null insertion, and clearing. |
| `station.structures.IdRegistryTest` | Registration, duplicate rejection, lookup, invalid IDs, dynamic-array expansion, repeated expansion, and large ID values. |

### 2.2 Models and station engine

| Test class | Main coverage |
|---|---|
| `station.model.StationSnapshotTest` | Valid and empty snapshots, constructor/getter defensive copies, invalid section data, invalid capacities, and siding-weight consistency. |
| `station.engine.StationEngineTest` | Initial state, enqueue and ID registration, invalid enqueue, separate count/weight limits, operations on empty structures, bypass behavior, search, transfer/dequeue order, snapshot isolation, rejected commands, and shutdown. |

### 2.3 Station and command integration

| Test class | Main coverage |
|---|---|
| `station.tests.PhaseTwoAcceptanceTest` | Normal operation, exact capacity, separate count and weight violations, duplicate ID rejection after `DEQ`, malformed commands, operations on empty structures, read-only commands, and shutdown. |
| `station.commands.CommandProcessorCompressionTest` | Compression of an empty event log, compression of real station events, inclusion of failure events, preservation of station state during compression, and rejection of extra `COMPRESS` arguments. |

### 2.4 Huffman implementation

| Test class | Main coverage |
|---|---|
| `station.huffman.HuffmanNodeTest` | Leaf and parent construction, invalid inputs, creation order, and frequency overflow. |
| `station.huffman.HuffmanForestTest` | Forest state, insertion, minimum-frequency selection, creation-order tie-breaking, removal positions, reuse after removal, and empty-forest behavior. |
| `station.huffman.HuffmanTreeBuilderTest` | Empty and null logs, invalid symbols, single-symbol logs, multi-symbol construction, and deterministic tree construction. |
| `station.huffman.HuffmanBuildTraceTest` | Deterministic merge order, empty and single-symbol logs, compatibility of the build result, and defensive copies. |
| `station.huffman.HuffmanCodeGeneratorTest` | Multi-symbol code generation, the single-symbol case, empty trees, and duplicate-symbol handling. |
| `station.huffman.HuffmanCodeTableTest` | Valid tables, missing symbols, defensive copies, invalid codes, and prefix violations. |
| `station.huffman.HuffmanEncoderTest` | Encoding multiple symbols, single-symbol and empty inputs, unsupported symbols, missing codes, and null arguments. |
| `station.huffman.HuffmanDecoderTest` | Multi-symbol decoding, encode/decode round trips, single-symbol and empty-tree cases, invalid bits, truncated sequences, and null input. |
| `station.huffman.HuffmanCompressionStatsTest` | Normal, single-symbol, and empty-input statistics, zero/negative reduction cases, and invalid inputs. |
| `station.huffman.HuffmanCompressorTest` | Normal compression, empty and single-symbol logs, multiple event sequences, invalid symbols, and null input. |

### 2.5 Text renderers

| Test class | Main coverage |
|---|---|
| `station.ui.StationRendererTest` | Empty sections, wagon ordering, capacity indicators, empty/full capacity, large values, long or blank status messages, null snapshots, snapshot immutability, and consistent line width. |
| `station.ui.HuffmanBuildRendererTest` | Rendering multi-symbol, single-symbol, and empty-log build reports. |
| `station.ui.HuffmanCompressionRendererTest` | Normal, empty-log, and single-symbol reports, large values, and null results. |

## 3. Requirement-oriented coverage matrix

| Requirement or edge case | Available coverage |
|---|---|
| Linked-list, queue, and stack behavior | Dedicated structure tests. |
| Unique IDs for the entire station session | `IdRegistryTest`, `StationEngineTest`, and `PhaseTwoAcceptanceTest`. |
| Exact siding count capacity | `WagonStackTest` and `PhaseTwoAcceptanceTest`. |
| Exact siding weight capacity | `WagonStackTest` and `PhaseTwoAcceptanceTest`. |
| Count-limit and weight-limit violations tested separately | `StationEngineTest` and `PhaseTwoAcceptanceTest`. |
| Reuse of an ID after the original wagon has left through `DEQ` | `PhaseTwoAcceptanceTest`. |
| Missing, extra, malformed, and unknown command input | `PhaseTwoAcceptanceTest`. |
| Operations attempted on empty station structures | `StationEngineTest` and `PhaseTwoAcceptanceTest`. |
| Event-log symbols for successful and rejected commands | Engine and phase-two integration tests. |
| Empty event log | Huffman builder/compressor/renderer tests and compression-command integration test. |
| Single-symbol event log | Huffman builder, encoder/decoder, compressor, statistics, renderer, and integration tests. |
| Huffman tie-breaking and deterministic tree construction | `HuffmanForestTest`, `HuffmanTreeBuilderTest`, and `HuffmanBuildTraceTest`. |
| Invalid encoded bits and truncated code sequences | `HuffmanDecoderTest`. |
| `Decode(Encode(S)) == S` | `HuffmanDecoderTest` and `HuffmanCompressorTest`. |
| `COMPRESS` must not modify the station or append an event | `CommandProcessorCompressionTest`. |

The table describes coverage represented in the current test source. It is not a claim that every possible input, state transition, or platform has been exhaustively tested.

## 4. Running the test suite

Run all commands from the project root. A JDK 17 or later is required.

### 4.1 Windows PowerShell

Compile the application and test sources:

```powershell
$sources = Get-ChildItem .\src\main\java, .\src\test\java -Recurse -Filter *.java |
    ForEach-Object { $_.FullName }

New-Item -ItemType Directory -Force .\out | Out-Null
javac --release 17 -Xlint:all -d .\out $sources
```

Run all 21 test programs:

```powershell
$testClasses = @(
    "station.tests.PhaseTwoAcceptanceTest",
    "station.commands.CommandProcessorCompressionTest",
    "station.engine.StationEngineTest",
    "station.huffman.HuffmanBuildTraceTest",
    "station.huffman.HuffmanCodeGeneratorTest",
    "station.huffman.HuffmanCodeTableTest",
    "station.huffman.HuffmanCompressionStatsTest",
    "station.huffman.HuffmanCompressorTest",
    "station.huffman.HuffmanDecoderTest",
    "station.huffman.HuffmanEncoderTest",
    "station.huffman.HuffmanForestTest",
    "station.huffman.HuffmanNodeTest",
    "station.huffman.HuffmanTreeBuilderTest",
    "station.model.StationSnapshotTest",
    "station.structures.IdRegistryTest",
    "station.structures.WagonLinkedListTest",
    "station.structures.WagonQueueTest",
    "station.structures.WagonStackTest",
    "station.ui.HuffmanBuildRendererTest",
    "station.ui.HuffmanCompressionRendererTest",
    "station.ui.StationRendererTest"
)

foreach ($testClass in $testClasses) {
    Write-Host "`n=== $testClass ==="
    java -cp .\out $testClass

    if ($LASTEXITCODE -ne 0) {
        throw "Test program failed: $testClass"
    }
}

Write-Host "`nAll 21 test programs passed."
```

### 4.2 Linux and macOS

Compile all application and test sources:

```bash
mkdir -p out
find src/main/java src/test/java -name '*.java' -print0 \
    | xargs -0 javac --release 17 -Xlint:all -d out
```

Run the test programs:

```bash
while IFS= read -r test_class; do
    echo "=== $test_class ==="
    java -cp out "$test_class" || exit 1
done <<'EOF'
station.tests.PhaseTwoAcceptanceTest
station.commands.CommandProcessorCompressionTest
station.engine.StationEngineTest
station.huffman.HuffmanBuildTraceTest
station.huffman.HuffmanCodeGeneratorTest
station.huffman.HuffmanCodeTableTest
station.huffman.HuffmanCompressionStatsTest
station.huffman.HuffmanCompressorTest
station.huffman.HuffmanDecoderTest
station.huffman.HuffmanEncoderTest
station.huffman.HuffmanForestTest
station.huffman.HuffmanNodeTest
station.huffman.HuffmanTreeBuilderTest
station.model.StationSnapshotTest
station.structures.IdRegistryTest
station.structures.WagonLinkedListTest
station.structures.WagonQueueTest
station.structures.WagonStackTest
station.ui.HuffmanBuildRendererTest
station.ui.HuffmanCompressionRendererTest
station.ui.StationRendererTest
```

The test programs are listed explicitly because the repository does not currently provide a test runner that discovers and executes them automatically.

## 5. Manual verification still required

The standalone test programs do not fully replace a real terminal run. Before delivery, manually verify at least the following:

- Start the application and check that invalid or non-positive startup values for `m` and `W` are rejected.
- Run the command workflow in the target terminal and verify that the dashboard is cleared and redrawn after each non-empty command.
- Check the terminal-clearing behavior on the operating systems and terminal environments where the project will be demonstrated.
- Enter `HELP`, `SHOW`, `FIND`, `COMPRESS`, and `EXIT` interactively and confirm their output and side effects match the specification.
- Re-run the required sample scenarios after any source-code change.

The current test set has no dedicated automated test for `Main`'s interactive startup/input loop or for OS-specific terminal-clearing behavior. Those checks must therefore be recorded as manual verification, not as automated test coverage.

## 6. AI-assisted test-suite disclosure

The test source files in `src/test/java` were written by AI. They are supplementary, project-specific checks created to exercise the implementation and its expected edge cases. They were not supplied as an independent official test suite by the course staff or another external evaluator.

A passing result means that the assertions included in these AI-written test programs passed for the version being tested. It does **not** independently prove complete compliance with the project specification, guarantee the absence of defects, or replace code review and manual verification. The tests should be reviewed and extended where additional requirements or edge cases are identified.

## 7. Verification record for the current archive

The uploaded project archive was checked on **13 December 2026** using JDK 17 compatibility settings:

- Compiled all **50 Java source files** under `src/main/java` and `src/test/java` with `javac --release 17 -Xlint:all`.
- Compilation completed without errors or compiler warnings.
- Executed all **21 standalone test programs** listed in Section 2.
- Result: **21 passed, 0 failed**.

This verification record applies only to the source version in the archive checked on that date. Repeat the compile and test commands after modifying the source code, tests, or project configuration.
