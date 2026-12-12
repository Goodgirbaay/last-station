package station.interfaces;

import station.structures.WagonNode;
import java.util.NoSuchElementException;

/**
 * Defines the operations of a FIFO queue for storing wagon nodes.
 *
 * <p>
 * The queue follows the First-In, First-Out (FIFO) principle, ensuring that
 * wagons are removed in the order they were inserted.
 * </p>
 */
public interface WagonQueueADT {

    /**
     * Adds a detached wagon node to the rear of the queue.
     *
     * @param wagon the wagon node to add
     * @throws NullPointerException if wagon is null
     */
    void enqueue(WagonNode wagon);

    /**
     * Removes and returns the wagon at the front of the queue.
     *
     * @return the removed wagon node
     * @throws NoSuchElementException if the queue is empty
     */
    WagonNode dequeue();

    /**
     * Returns the wagon at the front without removing it.
     *
     * @return the front wagon node, or null if the queue is empty
     */
    WagonNode peek();

    /**
     * Checks whether the queue contains no wagons.
     *
     * @return true if the queue is empty; false otherwise
     */
    boolean isEmpty();

    /**
     * Returns the number of wagons currently in the queue.
     *
     * @return the current number of wagons
     */
    int size();

    /**
     * Removes all wagons from the queue and detaches their nodes.
     */
    void clear();
}
