package station.structures;

import java.util.NoSuchElementException;

/**
 * Tests the functionality of WagonQueue.
 *
 * <p>
 * This test class uses custom assertions and does not require an external
 * testing framework.</p>
 */
public class WagonQueueTest {

    private static int checks = 0;

    public static void main(String[] args) {
        testInitialState();
        testEnqueue();
        testFIFOOrder();
        testEnqueueAfterDequeue();
        testPeek();
        testDequeueFromEmptyQueue();
        testNullInsertion();
        testClear();
        testRepeatedClear();

        System.out.println(
                "All WagonQueue tests passed (" + checks + " checks)."
        );
    }

    private static void testInitialState() {
        WagonQueue queue = new WagonQueue();

        check(queue.isEmpty(), "New queue should be empty.");
        check(queue.size() == 0, "Initial size should be zero.");
        check(queue.peek() == null, "Peek on an empty queue should return null.");
    }

    private static void testEnqueue() {
        WagonQueue queue = new WagonQueue();

        WagonNode first = new WagonNode(1, 100);
        WagonNode second = new WagonNode(2, 200);
        WagonNode third = new WagonNode(3, 300);

        queue.enqueue(first);

        check(!queue.isEmpty(), "Queue should not be empty after enqueue.");
        check(queue.size() == 1, "Queue size should be one.");
        check(queue.peek() == first, "First inserted wagon should be at the front.");

        queue.enqueue(second);
        queue.enqueue(third);

        check(queue.size() == 3, "Queue should contain three wagons.");
        check(queue.peek() == first, "Enqueue must not change the front wagon.");

        checkSequence(queue, first, second, third);
    }

    private static void testFIFOOrder() {
        WagonQueue queue = new WagonQueue();

        WagonNode first = new WagonNode(10, 50);
        WagonNode second = new WagonNode(11, 60);
        WagonNode third = new WagonNode(12, 70);

        queue.enqueue(first);
        queue.enqueue(second);
        queue.enqueue(third);

        WagonNode removed = queue.dequeue();

        check(
                removed == first,
                "The first inserted wagon should be removed first."
        );

        check(
                removed.getNext() == null,
                "Dequeued node should be detached."
        );

        check(queue.size() == 2, "Queue size should be two after dequeue.");
        check(queue.peek() == second, "Second wagon should become the front.");

        removed = queue.dequeue();

        check(removed == second, "Second dequeue returned the wrong wagon.");
        check(removed.getNext() == null, "Second dequeued node should be detached.");

        removed = queue.dequeue();

        check(removed == third, "Third dequeue returned the wrong wagon.");
        check(removed.getNext() == null, "Third dequeued node should be detached.");

        check(queue.isEmpty(), "Queue should be empty after removing all wagons.");
        check(queue.size() == 0, "Queue size should be zero.");
        check(queue.peek() == null, "Peek should return null after final dequeue.");
    }

    private static void testEnqueueAfterDequeue() {
        WagonQueue queue = new WagonQueue();

        WagonNode first = new WagonNode(20, 100);
        WagonNode second = new WagonNode(21, 200);
        WagonNode third = new WagonNode(22, 300);

        queue.enqueue(first);
        queue.enqueue(second);

        check(queue.dequeue() == first, "First dequeue returned the wrong node.");

        queue.enqueue(third);

        check(queue.size() == 2, "Queue size should be two.");
        checkSequence(queue, second, third);

        check(queue.dequeue() == second, "FIFO order was not preserved.");
        check(queue.dequeue() == third, "Newly inserted wagon should be removed last.");

        check(queue.isEmpty(), "Queue should be empty after all dequeues.");
    }

    private static void testPeek() {
        WagonQueue queue = new WagonQueue();

        WagonNode first = new WagonNode(30, 100);
        WagonNode second = new WagonNode(31, 200);

        queue.enqueue(first);
        queue.enqueue(second);

        WagonNode front = queue.peek();

        check(front == first, "Peek should return the front wagon.");
        check(queue.size() == 2, "Peek must not change queue size.");
        check(!queue.isEmpty(), "Peek must not remove any wagon.");

        checkSequence(queue, first, second);

        check(queue.peek() == first, "Repeated peek should return the same wagon.");
    }

    private static void testDequeueFromEmptyQueue() {
        WagonQueue queue = new WagonQueue();

        expectException(
                NoSuchElementException.class,
                queue::dequeue,
                "Dequeue on an empty queue should throw NoSuchElementException."
        );

        check(queue.isEmpty(), "Failed dequeue must leave the queue empty.");
        check(queue.size() == 0, "Failed dequeue must not change the size.");
    }

    private static void testNullInsertion() {
        WagonQueue queue = new WagonQueue();

        expectException(
                NullPointerException.class,
                () -> queue.enqueue(null),
                "Enqueue with null should throw NullPointerException."
        );

        check(queue.isEmpty(), "Null insertion must not modify the queue.");
        check(queue.size() == 0, "Null insertion must not change the size.");
    }

    private static void testClear() {
        WagonQueue queue = new WagonQueue();

        WagonNode first = new WagonNode(40, 100);
        WagonNode second = new WagonNode(41, 200);
        WagonNode third = new WagonNode(42, 300);

        queue.enqueue(first);
        queue.enqueue(second);
        queue.enqueue(third);

        check(first.getNext() == second, "Initial node links are incorrect.");
        check(second.getNext() == third, "Initial node links are incorrect.");

        queue.clear();

        check(queue.isEmpty(), "Queue should be empty after clear.");
        check(queue.size() == 0, "Queue size should be zero after clear.");
        check(queue.peek() == null, "Peek after clear should return null.");

        check(first.getNext() == null, "First node should be detached after clear.");
        check(second.getNext() == null, "Second node should be detached after clear.");
        check(third.getNext() == null, "Third node should be detached after clear.");

        WagonNode newWagon = new WagonNode(43, 400);

        queue.enqueue(newWagon);

        check(queue.size() == 1, "Queue should accept new wagons after clear.");
        check(queue.peek() == newWagon, "New wagon should be at the front.");
    }

    private static void testRepeatedClear() {
        WagonQueue queue = new WagonQueue();

        queue.clear();

        check(queue.isEmpty(), "Clear on an empty queue should be safe.");

        WagonNode wagon = new WagonNode(50, 150);
        queue.enqueue(wagon);

        queue.clear();
        queue.clear();

        check(queue.isEmpty(), "Repeated clear should leave the queue empty.");
        check(wagon.getNext() == null, "Cleared wagon should be detached.");
    }

    /**
     * Verifies the exact node order in the queue.
     *
     * @param queue the queue being tested
     * @param expected the expected nodes from front to rear
     */
    private static void checkSequence(
            WagonQueue queue,
            WagonNode... expected) {

        WagonNode current = queue.peek();

        for (int i = 0; i < expected.length; i++) {
            check(
                    current == expected[i],
                    "Incorrect node at queue position " + i + "."
            );

            current = current.getNext();
        }

        check(current == null, "Queue contains unexpected additional nodes.");

        check(
                queue.size() == expected.length,
                "Queue size does not match expected sequence."
        );
    }

    /**
     * Verifies a boolean condition.
     *
     * @param condition the condition to evaluate
     * @param message the assertion failure message
     */
    private static void check(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }

        checks++;
    }

    /**
     * Verifies that an operation throws the expected runtime exception.
     *
     * @param expectedType the expected exception class
     * @param action the operation to execute
     * @param message the assertion failure message
     */
    private static void expectException(
            Class<? extends RuntimeException> expectedType,
            Runnable action,
            String message) {

        try {
            action.run();
        } catch (RuntimeException actual) {
            check(
                    expectedType.isInstance(actual),
                    message + " Expected " + expectedType.getSimpleName()
                    + " but got " + actual.getClass().getSimpleName() + "."
            );
            return;
        }

        throw new AssertionError(message + " No exception was thrown.");
    }
}
