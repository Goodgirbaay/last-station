package station.structures;

import java.util.NoSuchElementException;

import station.interfaces.WagonQueueADT;

/**
 * Implements a FIFO queue for storing wagon nodes.
 *
 * <p>
 * The queue uses a singly linked list internally. Wagons are added to the rear
 * and removed from the front, preserving their insertion order.</p>
 */
public class WagonQueue implements WagonQueueADT {
    private final WagonLinkedList wagons;

    /**
     * Creates an empty wagon queue.
     */
    public WagonQueue() {
        this.wagons = new WagonLinkedList();
    }

    /**
     * Adds a detached wagon node to the rear of the queue.
     *
     * @param wagon the wagon node to add
     * @throws NullPointerException if wagon is null
     *
     * @implNote Runs in O(1) time.
     */
    @Override
    public void enqueue(WagonNode wagon) {
        wagons.addLast(wagon);
    }

    /**
     * Removes and returns the wagon at the front of the queue.
     *
     * @return the removed wagon node
     * @throws NoSuchElementException if the queue is empty
     *
     * @implNote Runs in O(1) time.
     */
    @Override
    public WagonNode dequeue() {
        return wagons.removeFirst();
    }

    /**
     * Returns the wagon at the front without removing it.
     *
     * @return the front wagon node, or null if the queue is empty
     *
     * @implNote Runs in O(1) time.
     */
    @Override
    public WagonNode peek() {
        return wagons.peekFirst();
    }

    /**
     * Checks whether the queue contains no wagons.
     *
     * @return true if the queue is empty; false otherwise
     *
     * @implNote Runs in O(1) time.
     */
    @Override
    public boolean isEmpty() {
        return wagons.isEmpty();
    }

    /**
     * Returns the number of wagons currently in the queue.
     *
     * @return the current number of wagons
     *
     * @implNote Runs in O(1) time.
     */
    @Override
    public int size() {
        return wagons.size();
    }

    /**
     * Removes all wagons from the queue and detaches their nodes.
     *
     * @implNote Runs in O(n) time.
     */
    @Override
    public void clear() {
        wagons.clear();
    }
}
