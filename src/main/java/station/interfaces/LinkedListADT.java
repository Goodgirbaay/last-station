package station.interfaces;

import java.util.NoSuchElementException;
import station.structures.WagonNode;

/**
 * Defines the contract for a singly linked list of wagon nodes.
 *
 * <p>
 * The list maintains an ordered sequence of {@link WagonNode} instances.
 * Implementations must preserve node identity when inserting, removing,
 * or transferring nodes between data structures.
 * </p>
 *
 * <p>
 * A node must be detached from any existing chain before insertion.
 * Managing node ownership and ensuring that this precondition is satisfied
 * is the caller's responsibility.
 * </p>
 */
public interface LinkedListADT {

    /**
     * Inserts a wagon node at the beginning of the list.
     *
     * @param wagon the non-null, detached node to insert
     * @throws NullPointerException if {@code wagon} is null
     */
    void addFirst(WagonNode wagon);

    /**
     * Inserts a wagon node at the end of the list.
     *
     * @param wagon the non-null, detached node to insert
     * @throws NullPointerException if {@code wagon} is null
     */
    void addLast(WagonNode wagon);

    /**
     * Removes and returns the first wagon node in the list.
     *
     * <p>
     * The removed node must be detached from the list by clearing
     * its reference to the next node.
     * </p>
     *
     * @return the removed first node
     * @throws NoSuchElementException if the list is empty
     */
    WagonNode removeFirst();

    /**
     * Returns the first wagon node without removing it.
     *
     * @return the first node, or {@code null} if the list is empty
     */
    WagonNode peekFirst();

    /**
     * Searches for a wagon with the specified ID.
     *
     * <p>
     * If multiple nodes have the same ID, the index of the first
     * occurrence is returned.
     * </p>
     *
     * @param id the ID of the wagon to search for
     * @return the zero-based index of the first matching node,
     *         or {@code -1} if no matching node exists
     */
    int indexOf(long id);

    /**
     * Checks whether the list contains any nodes.
     *
     * @return {@code true} if the list is empty; {@code false} otherwise
     */
    boolean isEmpty();

    /**
     * Returns the number of nodes currently stored in the list.
     *
     * @return the number of nodes in the list
     */
    int size();

    /**
     * Removes all nodes from the list.
     *
     * <p>
     * Every node must be detached from the chain by clearing
     * its reference to the next node. After this operation,
     * the list must be empty.
     * </p>
     */
    void clear();
}