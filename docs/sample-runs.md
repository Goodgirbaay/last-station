# Sample Runs and Verification Scenarios

This document records representative runs of **Last Station** using the current Java implementation. Each scenario starts a fresh application process, so the station state and event log begin empty.

The terminal clears and redraws the dashboard after each non-empty command. For readability, command transcripts and report excerpts below omit repeated dashboard borders, progress bars, and screen-clear control sequences. The values and messages shown are taken from actual runs of the application.

## 1. Compile and run

The project targets Java 17 and does not require Maven, Gradle, or external libraries.

### Windows PowerShell

Run these commands from the project root:

```powershell
$sources = Get-ChildItem .\src\main\java -Recurse -Filter *.java |
    ForEach-Object { $_.FullName }

javac --release 17 -Xlint:all -d .\out $sources
java -cp .\out station.app.Main
```

To compile both the application and its self-contained test programs:

```powershell
$sources = Get-ChildItem .\src\main\java, .\src\test\java -Recurse -Filter *.java |
    ForEach-Object { $_.FullName }

javac --release 17 -Xlint:all -d .\out $sources
```

At startup, the program asks for the maximum number of wagons `m` and maximum total siding weight `W`. Both values must be positive integers. Enter commands one per line after the dashboard appears.

## 2. Normal station workflow and Huffman compression

This scenario exercises all five successful station events: `A` (ENQ), `B` (PUSH), `C` (POP), `D` (BYPASS), and `E` (DEQ). It also demonstrates that `FIND` does not add an event.

**Initial configuration**

```text
m = 3
W = 100
```

**Commands**

```text
ENQ 101 40
ENQ 102 25
ENQ 103 15
PUSH
FIND 101
PUSH
BYPASS
POP
DEQ
POP
DEQ
DEQ
COMPRESS
EXIT
```

**Observed station behavior**

- Wagons 101, 102, and 103 are added to the input queue.
- `PUSH` transfers 101 and then 102 to the siding stack.
- `FIND 101` reports that wagon 101 is in `SIDING STACK` at position 1; it does not change the event log.
- `BYPASS` sends wagon 103 directly to the output queue.
- `POP` transfers the top siding wagon (102) behind wagon 103 in the output queue.
- The three `DEQ`/`POP` operations remove the output wagons in FIFO order.

**Compression report excerpt**

```text
Event count: 11
Event sequence: AAABBDCECEE
Original size: 33 bits

  SYMBOL   FREQUENCY      CODE
  A        3              01
  B        2              111
  C        2              00
  D        1              110
  E        3              10
  F        0              -

Encoded bit count: 25
Encoded bits: 0101011111111100010001010
Decoded event count: 11
Decoded sequence: AAABBDCECEE
Round-trip verification: PASS

Original size: 33 bits
Compressed size: 25 bits
Bit difference: 8 bits
Compression ratio: 0.7576
Space reduction: 24.24%
```

`COMPRESS` is read-only: it reports the current event log without adding an event or changing the station state.

## 3. Reaching both siding limits exactly

This scenario reaches both limits at the same time without exceeding either one.

**Initial configuration**

```text
m = 2
W = 100
```

**Commands**

```text
ENQ 201 60
ENQ 202 40
PUSH
PUSH
SHOW
COMPRESS
EXIT
```

After the second `PUSH`, the dashboard reports:

```text
Wagon Count : 2 / 2
Total Weight: 100 / 100
Remaining Slots : 0
Remaining Weight: 0
```

The event sequence is `AABB`: the two successful enqueues and two successful pushes. `SHOW` and `COMPRESS` do not add events.

## 4. Rejecting a push because of the wagon-count limit

This case makes the count limit the only exceeded constraint: the siding is full by count, while enough weight capacity remains for the next wagon.

**Initial configuration**

```text
m = 1
W = 100
```

**Commands**

```text
ENQ 301 60
ENQ 302 10
PUSH
PUSH
COMPRESS
EXIT
```

The second `PUSH` is rejected. Wagon 302 remains in the input queue. The status message identifies the count limit:

```text
PUSH rejected: siding wagon-count capacity would be exceeded.
```

The event sequence is `AABF`: two successful enqueues, one successful push, and one rejected push.

## 5. Rejecting a push because of the total-weight limit

This case makes the weight limit the only exceeded constraint: a siding slot remains available, but the next wagon is too heavy for the remaining weight capacity.

**Initial configuration**

```text
m = 2
W = 100
```

**Commands**

```text
ENQ 401 70
ENQ 402 40
PUSH
PUSH
COMPRESS
EXIT
```

The second `PUSH` is rejected. Wagon 402 remains in the input queue. The status message identifies the weight limit:

```text
PUSH rejected: siding weight capacity would be exceeded.
```

The event sequence is `AABF`.

## 6. Rejecting reuse of an ID after DEQ

Wagon IDs remain registered for the entire station session, even after the corresponding wagon leaves the output queue.

**Initial configuration**

```text
m = 2
W = 100
```

**Commands**

```text
ENQ 77 20
BYPASS
DEQ
ENQ 77 25
COMPRESS
EXIT
```

The second `ENQ` is rejected because ID 77 has already been used:

```text
ENQ rejected: wagon ID 77 has already been used.
```

The event sequence is `ADEF`: successful enqueue, successful bypass, successful dequeue, and rejected enqueue.

## 7. Invalid commands and operations on empty structures

This scenario checks empty-structure operations, missing arguments, extra arguments, and an unknown command.

**Initial configuration**

```text
m = 2
W = 100
```

**Commands**

```text
PUSH
POP
BYPASS
DEQ
ENQ
ENQ 10 5 extra
FIND
UNKNOWN
COMPRESS
EXIT
```

The first four commands are rejected because their source structures are empty. The next two commands have invalid argument counts, `FIND` is missing its required ID, and `UNKNOWN` is not a supported command. Each rejected command contributes exactly one `F` event.

The compression report therefore contains:

```text
Event count: 8
Event sequence: FFFFFFFF
Encoded bit count: 8
Encoded bits: 00000000
Round-trip verification: PASS
```

A blank input line is ignored by the interactive loop and is not recorded as an event.

## 8. Empty event log

Start the program and run `COMPRESS` before performing any station operation.

**Initial configuration**

```text
m = 2
W = 100
```

**Commands**

```text
COMPRESS
EXIT
```

The report confirms that no Huffman tree is created for an empty event log:

```text
Event count: 0
Event sequence: (empty)
No events were recorded. No Huffman tree was created.
Encoded bit count: 0
Encoded bits: (empty)
Round-trip verification: PASS
Compression ratio: N/A
Space reduction: N/A
```

## 9. Single-symbol event log

A single successful `ENQ` produces an event log containing only `A`.

**Initial configuration**

```text
m = 2
W = 100
```

**Commands**

```text
ENQ 501 20
COMPRESS
EXIT
```

For a one-symbol alphabet, the implementation assigns the sole symbol the code `0`:

```text
Event count: 1
Event sequence: A

  SYMBOL   FREQUENCY      CODE
  A        1              0
  B        0              -
  C        0              -
  D        0              -
  E        0              -
  F        0              -

Encoded bit count: 1
Encoded bits: 0
Decoded sequence: A
Round-trip verification: PASS

Original size: 3 bits
Compressed size: 1 bits
Compression ratio: 0.3333
Space reduction: 66.67%
```

## 10. Verification record

The following checks were run against the project archive used to prepare this document:

- Application and test sources compiled successfully with `javac --release 17 -Xlint:all`.
- All 21 self-contained test programs under `src/test/java` completed successfully.
- The interactive scenarios above were executed through `station.app.Main`; the displayed event sequences, encoded bit strings, and compression statistics were checked against the actual output.

**Test-suite disclosure:** The test programs included in this project were written with AI assistance. They are useful project-level checks, but they are not an independently authored or externally certified test suite. Passing them demonstrates that the current implementation passed these particular checks; it does not by itself prove complete correctness or full compliance with every possible input and execution environment.
