# Complexity Analysis

This document describes the time and space complexity of the data structures, station operations, and Huffman compression pipeline implemented in the current **Last Station** source tree.

The analysis is based on the implementation in `src/main/java`. It distinguishes the general algorithmic cost from the tighter bounds that apply to this project, where the Huffman alphabet is fixed to the six event symbols `A` through `F`.

## 1. Notation and assumptions

| Symbol | Meaning |
|---|---|
| `N` | Number of wagons currently stored across the input queue, siding stack, and output queue. |
| `R` | Number of wagon IDs registered during the current program run. IDs remain registered after a wagon leaves the output queue. |
| `L` | Number of events in the event log. |
| `k` | Number of distinct event symbols present in the event log; `0 <= k <= 6`. |
| `B` | Number of bits in the Huffman-encoded event log. |
| `d` | Maximum length of a generated Huffman code. For a full binary Huffman tree with `k` leaves, `d <= k - 1`; therefore `d <= 5` here. |

Unless explicitly stated otherwise, `n` in an individual data-structure row means the number of elements currently held by that structure. Array indexing, pointer updates, arithmetic on primitive values, and fixed-size checks are treated as `O(1)` operations.

The event alphabet is fixed: only `A`, `B`, `C`, `D`, `E`, and `F` are valid. This fixed bound is important when interpreting the Huffman complexities.

## 2. Core data structures

### 2.1 Singly linked list — `WagonLinkedList`

The list maintains `head`, `tail`, and `size` references/values. Keeping the tail pointer allows insertion at either end without traversing the list.

| Operation | Time complexity | Reason |
|---|---:|---|
| `addFirst` | `O(1)` | Updates the new head and, when needed, the tail. |
| `addLast` | `O(1)` | Links the new node after the existing tail. |
| `removeFirst` | `O(1)` | Advances the head and detaches the removed node. |
| `peekFirst` | `O(1)` | Reads the head reference. |
| `isEmpty`, `size` | `O(1)` | Use the maintained size field. |
| `indexOf` | `O(n)` | May inspect every node. |
| `clear` | `O(n)` | Visits and detaches each node before resetting the list. |

**Space:** `O(n)` for the node references belonging to a list containing `n` wagons. The list object itself uses `O(1)` extra fields.

The insertion methods require a detached node. They do not scan the list to verify node ownership; this is a caller-side precondition documented by the implementation.

### 2.2 Stack — `WagonStack`

The stack is implemented by composition over `WagonLinkedList`, with the top stored at the list head. The current total weight is maintained incrementally rather than recomputed by traversing the stack.

| Operation | Time complexity | Reason |
|---|---:|---|
| `push`, `pop`, `peek` | `O(1)` | Delegate to constant-time head operations and update the stored weight. |
| `canPush` | `O(1)` | Checks the stored size and remaining weight capacity. |
| `size`, `isEmpty`, `currentWeight` | `O(1)` | Read maintained fields. |
| Remaining-capacity queries | `O(1)` | Use capacity values and the stored size/weight. |
| `clear` | `O(n)` | Detaches all stored nodes through the underlying list. |

**Space:** `O(n)` for the wagon nodes in the stack and `O(1)` additional metadata.

### 2.3 Queue — `WagonQueue`

The queue also uses `WagonLinkedList`: enqueue appends at the tail and dequeue removes from the head.

| Operation | Time complexity | Reason |
|---|---:|---|
| `enqueue` | `O(1)` | Delegates to `addLast`. |
| `dequeue` | `O(1)` | Delegates to `removeFirst`. |
| `peek`, `isEmpty`, `size` | `O(1)` | Read the head or maintained size. |
| `clear` | `O(n)` | Detaches every queued node. |

**Space:** `O(n)` for `n` queued wagon nodes.

### 2.4 ID registry — `IdRegistry`

The registry stores all previously accepted IDs in a manually managed dynamic `long[]`. Its `contains` operation scans the active portion of the array. When the array is full, it grows by allocating a larger array and copying the existing IDs.

| Operation | Time complexity | Reason |
|---|---:|---|
| `contains` | `O(R)` worst case | A linear scan over registered IDs. |
| `register` | `O(R)` worst case | Performs the duplicate scan; a resize may also copy `R` values. |
| Array growth | `O(R)` for that resize | Copies the active IDs into the larger array. |

The doubling strategy makes the copying cost of array growth amortized `O(1)` per successful append. However, the duplicate check remains linear, so **a complete `register` call is still `O(R)` in the worst case**.

**Space:** `O(R)` for the registered IDs and the dynamic array's unused capacity. Registering `R` distinct IDs one by one can take `O(R^2)` total time because each new ID may scan most of the IDs already stored.

## 3. Station engine operations

`StationEngine` coordinates the three station sections, the ID registry, and the event log. Successful transfers reuse the same `WagonNode`; they do not copy or recreate wagon nodes.

| Operation | Time complexity | Reason |
|---|---:|---|
| `enqueue(id, weight)` | `O(R)` worst case | Node creation and queue insertion are constant time, but duplicate-ID registration is linear. |
| `push` | `O(1)` | Capacity checks, queue removal, stack insertion, and event recording are constant time. |
| `pop` | `O(1)` | Stack removal and output-queue insertion are constant time. |
| `bypass` | `O(1)` | Input-queue removal and output-queue insertion are constant time. |
| `dequeue` | `O(1)` | Removes the output queue's first node. The registry is deliberately not searched or modified. |
| `find(id)` | `O(N)` worst case | May traverse all three linked sections. |
| `getSnapshot()` | `O(N)` | Traverses each section to copy IDs and weights, then validates and defensively copies the arrays. |
| `shutdown()` | `O(N)` | Clears and detaches all wagons remaining in the station. |

Here, `N` counts only wagons currently in the station. `R` may be larger than `N`, because IDs of wagons already removed by `DEQ` remain registered for the rest of the run.

### Event-log operations

Appending one event character with `StringBuilder` is **amortized `O(1)`**. Recording `L` events therefore takes `O(L)` total append time and the log occupies `O(L)` space. Calling `getEventLog()` creates a `String` representation of the current log and takes `O(L)` time and `O(L)` space for that returned string.

### Display operations

Creating the station snapshot and formatting the wagons are both linear in the number of currently stored wagons. The renderer also processes the status text; let `M` be the number of characters in that text.

- Snapshot creation: `O(N)` time and `O(N)` additional space.
- Dashboard rendering: `O(N + M)` time and `O(N + M)` output space.

The dashboard uses fixed-width sections and a fixed-size capacity bar, so those parts add constant work per section.

## 4. Huffman compression

The implementation uses a manually managed array-backed forest. `removeMin()` scans the active roots and replaces the removed entry with the last active entry; it does not shift the remaining elements. Adding a parent root is constant time.

### 4.1 Frequency counting

`countFrequencies` reads each event once and increments one of six counters.

- **Time:** `O(L)`.
- **Auxiliary space:** `O(1)`, because the frequency array always has six entries.

### 4.2 Huffman tree construction

Let `k` be the number of distinct symbols with nonzero frequency.

| Work | Time complexity |
|---|---:|
| Create initial leaf roots | `O(k)` |
| One `removeMin()` | `O(k)` in the current forest size |
| One merge (two selections and one insertion) | `O(k)` |
| All `k - 1` merges | `O(k^2)` |
| Frequency counting plus tree construction | `O(L + k^2)` |

Each merge reduces the number of active trees by one. Since two roots are selected in every merge, and each selection scans the active array, the total selection work is quadratic in `k` in the general parameterized analysis.

**Auxiliary/result space:** `O(k)` for the tree nodes, forest references, frequency data, and merge-step records. The algorithm creates `k` leaves and `k - 1` internal nodes when `k > 0`.

For this project, `k <= 6`. Thus the forest never contains more than six roots, and the tree-construction work beyond frequency counting is bounded by a small constant. The complete construction is consequently `O(L)` for the actual six-symbol alphabet.

### 4.3 Code generation and code table

`HuffmanCodeGenerator` traverses every tree node once. At each leaf, it materializes the path from the root as a code string. Since a leaf's code can have length proportional to the tree height, copying the path for all leaves gives a worst-case bound of `O(k^2)` time and `O(k^2)` total space for the code strings; the recursive traversal uses `O(k)` stack space in the worst case.

`HuffmanCodeTable` stores exactly six entries and looks up a symbol by its array index, so `getCode`, `hasCode`, and `size` are `O(1)` for this project. Its constructor scans the supplied code bits and validates prefix-freeness. More generally, the pairwise prefix checks cost `O(k^2 * d)` in terms of `k` codes and maximum code length `d`; here both `k <= 6` and `d <= 5`, so the validation is bounded by a constant amount of work.

For a single-symbol event log, the implementation assigns the required code `0`; for an empty event log, the root is `null` and the code table is empty.

### 4.4 Encoding and decoding

Let `B` be the total number of encoded bits.

| Operation | Time complexity | Additional/output space |
|---|---:|---:|
| Encoding | `O(L + B)` | `O(B)` for the encoded string |
| Decoding | `O(B)` | `O(L)` for the decoded string |

Encoding visits each event symbol once, performs constant-time table lookup, and appends that symbol's code. The amount of appended data is exactly `B` bits. Decoding visits each input bit once and follows one tree edge per bit; a leaf is emitted whenever a codeword is completed.

Because there are at most six leaves, a codeword has at most five bits. Therefore `B <= 5L` for nonempty input, and both encoding and decoding are linear in `L` for this project.

### 4.5 Statistics and result validation

`HuffmanCompressionStats` validates the event sequence and encoded bit string in separate passes. Its time complexity is `O(L + B)` and its scalar statistics require `O(1)` space.

`HuffmanCompressionResult` checks the round trip, lengths, and symbol frequencies. It scans the original event sequence once for each of the six supported symbols. Because six is fixed, this validation takes `O(L)` time.

### 4.6 Complete compression operation

`HuffmanCompressor.compress` performs frequency counting, tree construction, code generation, encoding, decoding, round-trip comparison, statistics calculation, and result validation.

- **General parameterized time:** `O(L + B + k^2)`.
- **General parameterized storage:** `O(L + B + k^2)` for generated strings, the encoded/decoded result, tree data, code strings, and merge trace.
- **For this project's fixed alphabet:** `k <= 6` and `B <= 5L`, so the complete compression operation is `O(L)` time and `O(L)` retained/temporary storage.

The compression operation also materializes the current event log as a `String`; that copy is linear in `L` and does not change the overall bound.

## 5. Report rendering

`HuffmanBuildRenderer` prints each merge step, including the selected subtrees and the merged subtree. A subtree may contain `O(k)` nodes, and up to `k - 1` merge steps are printed. Therefore, the merge-trace portion can require `O(k^2)` time and output space in a general `k`-symbol analysis.

`HuffmanCompressionRenderer` additionally prints the original event sequence, encoded bits, decoded sequence, code table, and statistics. Its overall bound is:

- **Time:** `O(L + B + k^2)`.
- **Output space:** `O(L + B + k^2)`.

With the actual alphabet of at most six symbols, the tree-report portion is constant-bounded and `B <= 5L`, leaving a linear `O(L)` report-generation bound.

## 6. Overall storage characteristics

During normal station operation, the principal retained structures use:

- `O(N)` space for wagon nodes currently in the three station sections;
- `O(R)` space for all IDs registered during the run;
- `O(L)` space for the event log.

Thus the main long-lived station state uses `O(N + R + L)` space. Snapshot creation and rendering temporarily require additional `O(N)` space. Running compression temporarily retains the encoded and decoded strings and Huffman result data, requiring `O(L + B + k^2)` additional/result storage, which is `O(L)` under the project's fixed six-symbol alphabet.

## 7. Design trade-offs and practical implications

1. **Simple transfers:** The queue and stack operations are constant time because all transfers operate on node references and use head/tail pointers. This avoids traversing or copying the wagons during `PUSH`, `POP`, and `BYPASS`.
2. **Permanent ID uniqueness:** The registry uses a dynamic array and linear duplicate search. This is straightforward and keeps the implementation independent of ready-made map/set containers, but `ENQ` becomes linear in the number of IDs registered so far. A run that successfully registers `R` distinct IDs can spend `O(R^2)` time on duplicate checks overall.
3. **Small fixed Huffman alphabet:** A linear-scan forest gives `O(k^2)` tree construction rather than using a more complex priority queue. Since `k` is at most six, the forest scan is tightly bounded and fits the project's small event alphabet.
4. **Defensive snapshots and immutable results:** Cloning arrays and retaining both encoded and decoded data add linear memory use, but prevent callers from mutating station snapshots or verified compression results through shared arrays.

## 8. Complexity summary

| Component / operation | Time complexity | Space complexity |
|---|---:|---:|
| Linked-list insertion/removal at head or tail | `O(1)` | `O(1)` extra per operation |
| Linked-list search / clear | `O(n)` | `O(1)` extra |
| Stack push / pop / peek | `O(1)` | `O(1)` extra per operation |
| Queue enqueue / dequeue / peek | `O(1)` | `O(1)` extra per operation |
| ID registry lookup / registration | `O(R)` worst case | `O(R)` total |
| Station `PUSH`, `POP`, `BYPASS`, `DEQ` | `O(1)` | `O(1)` extra per operation |
| Station `ENQ` | `O(R)` worst case | `O(1)` amortized array append, `O(R)` registry total |
| Station `FIND` / snapshot / shutdown | `O(N)` | Snapshot: `O(N)`; shutdown: `O(1)` extra |
| Huffman frequency counting | `O(L)` | `O(1)` |
| Huffman tree construction | `O(L + k^2)` | `O(k)` |
| Huffman code generation | `O(k^2)` worst case | `O(k^2)` codes + `O(k)` recursion |
| Huffman encoding | `O(L + B)` | `O(B)` |
| Huffman decoding | `O(B)` | `O(L)` |
| Complete Huffman compression | `O(L + B + k^2)`; `O(L)` here | `O(L + B + k^2)`; `O(L)` here |
| Station dashboard rendering | `O(N + M)` | `O(N + M)` output |
| Huffman report rendering | `O(L + B + k^2)`; `O(L)` here | `O(L + B + k^2)` output |

---

**Important:** The `O(L)` bounds for complete Huffman compression and report rendering rely on the project-specific restriction to six event symbols. The more general `O(L + B + k^2)` expressions are included to make the algorithmic cost clear if the alphabet were ever expanded.
