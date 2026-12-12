package station.engine;

import station.model.StationSnapshot;
import station.model.WagonSearchResult;
import station.structures.IdRegistry;
import station.structures.WagonNode;
import station.structures.WagonQueue;
import station.structures.WagonStack;

/**
 * Coordinates the data structures and operations of the railway station.
 *
 * <p>
 * The engine manages incoming wagons, the siding stack, outgoing wagons, and
 * the registry of previously used wagon IDs. It also maintains an event log for
 * successful and rejected station operations.
 * </p>
 */
public class StationEngine {

    private final WagonQueue inputQueue;
    private final WagonStack sidingStack;
    private final WagonQueue outputQueue;

    private final IdRegistry idRegistry;

    private final StringBuilder eventLog;

    /**
     * Creates a station engine with the specified siding capacity limits.
     *
     * @param maxWagons maximum number of wagons allowed in the siding; must be
     *                  positive
     * @param maxWeight maximum combined weight allowed in the siding; must be
     *                  positive
     * @throws IllegalArgumentException if either capacity is not positive
     */
    public StationEngine(int maxWagons, long maxWeight) {
        this.inputQueue = new WagonQueue();
        this.sidingStack = new WagonStack(maxWagons, maxWeight);
        this.outputQueue = new WagonQueue();

        this.idRegistry = new IdRegistry();

        this.eventLog = new StringBuilder();
    }

    /**
     * Returns the event log accumulated during station operations.
     *
     * @return the event log as an immutable string
     *
     * @implNote Runs in O(n) time, where n is the event log length.
     */
    public String getEventLog() {
        return eventLog.toString();
    }

    /**
     * Creates a new wagon and adds it to the rear of the input queue.
     *
     * @param id     the unique wagon ID; must be positive
     * @param weight the wagon weight; must be positive
     * @return true if the wagon was successfully added; false otherwise
     *
     * @implNote Runs in O(n) time due to duplicate ID detection.
     */
    public boolean enqueue(long id, long weight) {
        try {
            WagonNode wagon = new WagonNode(id, weight);

            if (!idRegistry.register(id)) {
                eventLog.append("F");
                return false;
            }

            inputQueue.enqueue(wagon);
            eventLog.append("A");

            return true;

        } catch (IllegalArgumentException ex) {
            eventLog.append("F");
            return false;
        }
    }

    /**
     * Moves the first wagon from the input queue to the top of the siding stack
     * if both stack capacity constraints are satisfied.
     *
     * @return true if the wagon was successfully transferred; false otherwise
     *
     * @implNote Runs in O(1) time.
     */
    public boolean push() {
        if (inputQueue.isEmpty()) {
            eventLog.append("F");
            return false;
        }

        WagonNode wagon = inputQueue.peek();

        if (!sidingStack.canPush(wagon)) {
            eventLog.append("F");
            return false;
        }

        WagonNode movedWagon = inputQueue.dequeue();
        sidingStack.push(movedWagon);

        eventLog.append("B");

        return true;
    }

    /**
     * Moves the top wagon from the siding stack to the rear of the output queue.
     *
     * @return true if the transfer succeeds; false if the siding stack is empty
     *
     * @implNote Runs in O(1) time.
     */
    public boolean pop() {
        if (sidingStack.isEmpty()) {
            eventLog.append("F");
            return false;
        }

        WagonNode poppedWagon = sidingStack.pop();
        outputQueue.enqueue(poppedWagon);

        eventLog.append("C");
        return true;
    }

    /**
     * Moves the first wagon from the input queue directly to the rear
     * of the output queue without passing through the siding stack.
     *
     * @return true if the transfer succeeds; false if the input queue is empty
     *
     * @implNote Runs in O(1) time.
     */
    public boolean bypass() {
        if (inputQueue.isEmpty()) {
            eventLog.append("F");
            return false;
        }

        WagonNode firstWagon = inputQueue.dequeue();
        outputQueue.enqueue(firstWagon);

        eventLog.append("D");
        return true;
    }

    /**
     * Removes the first wagon from the output queue, completing its
     * departure from the station.
     *
     * @return true if a wagon was successfully removed;
     *         false if the output queue is empty
     *
     * @implNote Runs in O(1) time. The removed node becomes eligible
     *           for garbage collection when no references to it remain.
     */
    public boolean dequeue() {
        if (outputQueue.isEmpty()) {
            eventLog.append("F");
            return false;
        }

        outputQueue.dequeue();

        eventLog.append("E");
        return true;
    }

    /**
     * Searches a linked chain for a wagon with the specified ID.
     *
     * @param firstNode the first node of the section to search
     * @param id the wagon ID to find
     * @param section the station section being searched
     * @return a search result if the wagon is found; null otherwise
     *
     * @implNote Runs in O(n) time, where n is the number of nodes
     * in the chain, and uses O(1) auxiliary space.
     */
    private WagonSearchResult searchInSection(
            WagonNode firstNode,
            long id,
            WagonSearchResult.Section section) {

        WagonNode wagon = firstNode;
        int position = 1;

        while (wagon != null) {
            if (wagon.getId() == id) {
                return new WagonSearchResult(
                        id,
                        wagon.getWeight(),
                        position,
                        section
                );
            }

            wagon = wagon.getNext();
            position++;
        }

        return null;
    }


    /**
     * Searches for a wagon across all three station sections.
     *
     * @param id the wagon ID to search for
     * @return the search result if the wagon is found; null otherwise
     *
     * @implNote Runs in O(N) time, where N is the total number of
     * wagons across all station sections.
     */
    public WagonSearchResult find(long id) {
        WagonSearchResult result;

        result = searchInSection(
                inputQueue.peek(),
                id,
                WagonSearchResult.Section.INPUT_QUEUE
        );

        if (result != null) {
            return result;
        }

        result = searchInSection(
                sidingStack.peek(),
                id,
                WagonSearchResult.Section.SIDING_STACK
        );

        if (result != null) {
            return result;
        }

        result = searchInSection(
                outputQueue.peek(),
                id,
                WagonSearchResult.Section.OUTPUT_QUEUE
        );

        return result;
    }


    /**
     * Creates an immutable snapshot of the current station state.
     *
     * <p>Wagons are copied into arrays in their current traversal order:
     * front to rear for queues and top to bottom for the siding stack.
     * The station structures remain unchanged.</p>
     *
     * @return an independent snapshot of the current station state
     *
     * @implNote Runs in O(N) time and requires O(N) additional space,
     * where N is the total number of wagons across all sections.
     */
    public StationSnapshot getSnapshot() {
        int inputSize = inputQueue.size();
        int sidingSize = sidingStack.size();
        int outputSize = outputQueue.size();

        long[] inputIds = new long[inputSize];
        long[] inputWeights = new long[inputSize];

        long[] sidingIds = new long[sidingSize];
        long[] sidingWeights = new long[sidingSize];

        long[] outputIds = new long[outputSize];
        long[] outputWeights = new long[outputSize];

        copySection(
                inputQueue.peek(),
                inputIds,
                inputWeights
        );

        copySection(
                sidingStack.peek(),
                sidingIds,
                sidingWeights
        );

        copySection(
                outputQueue.peek(),
                outputIds,
                outputWeights
        );

        return new StationSnapshot(
                inputIds,
                inputWeights,
                sidingIds,
                sidingWeights,
                outputIds,
                outputWeights,
                sidingStack.getMaxWagons(),
                sidingStack.getMaxWeight(),
                sidingStack.currentWeight()
        );
    }

    /**
     * Copies the IDs and weights of a linked chain into separate arrays.
     *
     * <p>The traversal preserves the original node order and does not
     * modify any node or link.</p>
     *
     * @param firstNode the first node of the chain
     * @param ids the destination array for wagon IDs
     * @param weights the destination array for wagon weights
     * @throws IllegalStateException if the number of reachable nodes
     * does not match the expected array length
     *
     * @implNote Runs in O(n) time and uses O(1) auxiliary space.
     */
    private void copySection(
            WagonNode firstNode,
            long[] ids,
            long[] weights) {

        WagonNode current = firstNode;
        int index = 0;

        while (current != null && index < ids.length) {
            ids[index] = current.getId();
            weights[index] = current.getWeight();

            current = current.getNext();
            index++;
        }

        if (current != null || index != ids.length) {
            throw new IllegalStateException(
                    "Station structure size does not match its linked chain."
            );
        }
    }

}
