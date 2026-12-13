package station.structures;

import java.util.NoSuchElementException;
import station.interfaces.LinkedListADT;

/**
 * A singly linked list implementation for storing wagon nodes.
 *
 * <p>
 * The list maintains references to its first and last nodes, along with its
 * current number of elements. This allows constant-time insertion at both ends
 * and removal from the beginning.
 * </p>
 *
 * <p>
 * Nodes must be detached from any existing chain before insertion. The caller
 * is responsible for ensuring that a node does not belong to another list or
 * already exist in this list.
 * </p>
 *
 * @implNote The implementation uses three internal fields: {@code head},
 * {@code tail}, and {@code size}. These fields must remain consistent after
 * every operation.
 */
public class WagonLinkedList implements LinkedListADT {
    private WagonNode head;
    private WagonNode tail;
    private int size;

    /**
     * Inserts a detached wagon node at the beginning of the list.
     *
     * @param wagon the non-null wagon node to insert
     * @throws NullPointerException if the specified node is null
     *
     * @implNote Runs in O(1) time.
     */
    @Override
    public void addFirst(WagonNode wagon) {
        if (wagon == null) {
            throw new NullPointerException("Wagon node must not be null.");
        }

        if (isEmpty()) {
            head = wagon;
            tail = wagon;
        } else {
            wagon.setNext(head);
            head = wagon;
        }

        size++;
    }

    /**
     * Inserts a detached wagon node at the end of the list.
     *
     * @param wagon the non-null wagon node to insert
     * @throws NullPointerException if the specified node is null
     *
     * @implNote Runs in O(1) time.
     */
    @Override
    public void addLast(WagonNode wagon) {
        if (wagon == null) {
            throw new NullPointerException("Wagon node must not be null.");
        }

        if (isEmpty()) {
            head = wagon;
            tail = wagon;
        } else {
            tail.setNext(wagon);
            tail = wagon;
        }

        size++;
    }

    /**
     * Removes and returns the first node in the list.
     *
     * <p>
     * The removed node is detached from the remaining chain.
     * </p>
     *
     * @return the removed wagon node
     * @throws NoSuchElementException if the list is empty
     *
     * @implNote Runs in O(1) time.
     */
    @Override
    public WagonNode removeFirst() {
        if (isEmpty()) {
            throw new NoSuchElementException("Cannot remove from an empty list.");
        }

        WagonNode removed = head;
        head = removed.getNext();

        removed.setNext(null);

        size--;

        if (isEmpty()) {
            tail = null;
        }

        return removed;
    }

    /**
     * Returns the first node without modifying the list.
     *
     * @return the first wagon node, or null if the list is empty
     *
     * @implNote Runs in O(1) time.
     */
    @Override
    public WagonNode peekFirst() {
        return head;
    }

    /**
     * Returns the index of the first node with the specified wagon ID.
     *
     * @param id the ID of the wagon to search for
     * @return the zero-based index of the matching node, or -1 if no matching
     * node exists
     *
     * @implNote Runs in O(n) time.
     */
    @Override
    public int indexOf(long id) {
        WagonNode current = head;
        int index = 0;

        while (current != null) {
            if (current.getId() == id) {
                return index;
            }

            current = current.getNext();
            index++;
        }

        return -1;
    }

    /**
     * Checks whether the list contains no nodes.
     *
     * @return true if the list is empty; false otherwise
     *
     * @implNote Runs in O(1) time.
     */
    @Override
    public boolean isEmpty() {
        return size == 0;
    }

    /**
     * Returns the current number of nodes in the list.
     *
     * @return the number of nodes
     *
     * @implNote Runs in O(1) time.
     */
    @Override
    public int size() {
        return size;
    }

    /**
     * Removes all nodes and detaches them from the chain.
     *
     * <p>
     * After this operation, the list contains no nodes, and its head, tail, and
     * size fields are reset.
     * </p>
     *
     * @implNote Runs in O(n) time.
     */
    @Override
    public void clear() {
        WagonNode current = head;

        while (current != null) {
            WagonNode next = current.getNext();
            current.setNext(null);
            current = next;
        }

        head = null;
        tail = null;
        size = 0;
    }
}
