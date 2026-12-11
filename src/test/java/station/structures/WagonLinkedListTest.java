package station.structures;

/**
 * Manual test suite for the WagonLinkedList implementation.
 *
 * <p>Each test verifies a specific behavior or edge case.
 * The program throws an AssertionError if any test fails.</p>
 */
public class WagonLinkedListTest {

    public static void main(String[] args) {
        testEmptyList();
        testAddFirst();
        testAddLast();
        testMixedInsertion();
        testRemoveFirst();
        testRemoveFromEmptyList();
        testIndexOf();
        testClear();
        testNullInsertion();

        System.out.println("All WagonLinkedList tests passed.");
    }

    private static void testEmptyList() {
        WagonLinkedList list = new WagonLinkedList();

        check(list.isEmpty(), "New list should be empty.");
        check(list.size() == 0, "Initial size should be zero.");
        check(list.peekFirst() == null, "peekFirst should return null.");
    }

    private static void testAddFirst() {
        WagonLinkedList list = new WagonLinkedList();

        WagonNode a = new WagonNode(1, 100);
        WagonNode b = new WagonNode(2, 200);
        WagonNode c = new WagonNode(3, 300);

        list.addFirst(a);
        list.addFirst(b);
        list.addFirst(c);

        check(list.size() == 3, "Size should be three.");
        checkSequence(list, c, b, a);
    }

    private static void testAddLast() {
        WagonLinkedList list = new WagonLinkedList();

        WagonNode a = new WagonNode(1, 100);
        WagonNode b = new WagonNode(2, 200);
        WagonNode c = new WagonNode(3, 300);

        list.addLast(a);
        list.addLast(b);
        list.addLast(c);

        check(list.size() == 3, "Size should be three.");
        checkSequence(list, a, b, c);
    }

    private static void testMixedInsertion() {
        WagonLinkedList list = new WagonLinkedList();

        WagonNode a = new WagonNode(1, 100);
        WagonNode b = new WagonNode(2, 200);
        WagonNode c = new WagonNode(3, 300);
        WagonNode d = new WagonNode(4, 400);

        list.addFirst(b);
        list.addLast(c);
        list.addFirst(a);
        list.addLast(d);

        checkSequence(list, a, b, c, d);
    }

    private static void testRemoveFirst() {
        WagonLinkedList list = new WagonLinkedList();

        WagonNode a = new WagonNode(1, 100);
        WagonNode b = new WagonNode(2, 200);
        WagonNode c = new WagonNode(3, 300);

        list.addLast(a);
        list.addLast(b);
        list.addLast(c);

        WagonNode removed = list.removeFirst();

        check(removed == a, "Removed node must be the original first node.");
        check(removed.getNext() == null, "Removed node must be detached.");
        checkSequence(list, b, c);

        list.removeFirst();
        list.removeFirst();

        check(list.isEmpty(), "List should be empty after removing all nodes.");
        check(list.peekFirst() == null, "Head should be null after removing all nodes.");

        // Verify that insertion still works after the list becomes empty.
        WagonNode d = new WagonNode(4, 400);
        list.addLast(d);

        checkSequence(list, d);
    }

    private static void testRemoveFromEmptyList() {
        WagonLinkedList list = new WagonLinkedList();

        expectException(
                java.util.NoSuchElementException.class,
                list::removeFirst,
                "Removing from an empty list must throw NoSuchElementException."
        );
    }

    private static void testIndexOf() {
        WagonLinkedList list = new WagonLinkedList();

        list.addLast(new WagonNode(10, 100));
        list.addLast(new WagonNode(20, 200));
        list.addLast(new WagonNode(30, 300));

        check(list.indexOf(10) == 0, "First node should have index zero.");
        check(list.indexOf(20) == 1, "Second node should have index one.");
        check(list.indexOf(30) == 2, "Third node should have index two.");
        check(list.indexOf(99) == -1, "Missing ID should return -1.");
    }

    private static void testClear() {
        WagonLinkedList list = new WagonLinkedList();

        WagonNode a = new WagonNode(1, 100);
        WagonNode b = new WagonNode(2, 200);
        WagonNode c = new WagonNode(3, 300);

        list.addLast(a);
        list.addLast(b);
        list.addLast(c);

        list.clear();

        check(list.isEmpty(), "List should be empty after clear.");
        check(list.size() == 0, "Size should be zero after clear.");
        check(list.peekFirst() == null, "Head should be null after clear.");

        check(a.getNext() == null, "First node should be detached.");
        check(b.getNext() == null, "Second node should be detached.");
        check(c.getNext() == null, "Third node should be detached.");

        // Verify that the cleared list can be reused.
        WagonNode d = new WagonNode(4, 400);
        list.addFirst(d);

        checkSequence(list, d);

        list.clear();

        // Clearing an already empty list must also be safe.
        check(list.isEmpty(), "Clearing an empty list should be safe.");
    }

    private static void testNullInsertion() {
        WagonLinkedList list = new WagonLinkedList();

        expectException(
                NullPointerException.class,
                () -> list.addFirst(null),
                "addFirst must reject null."
        );

        expectException(
                NullPointerException.class,
                () -> list.addLast(null),
                "addLast must reject null."
        );

        check(list.isEmpty(), "Failed insertion must not modify the list.");
    }

    /**
     * Verifies the exact node order and checks the list size.
     */
    private static void checkSequence(
            WagonLinkedList list,
            WagonNode... expected
    ) {
        WagonNode current = list.peekFirst();

        for (WagonNode node : expected) {
            check(current == node, "Unexpected node order or identity.");
            current = current.getNext();
        }

        check(current == null, "List contains unexpected extra nodes.");
        check(list.size() == expected.length, "Incorrect list size.");
    }

    /**
     * Throws an AssertionError when the specified condition is false.
     */
    private static void check(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }

    /**
     * Verifies that an operation throws the expected exception type.
     */
    private static void expectException(
            Class<? extends Throwable> expected,
            Runnable operation,
            String message
    ) {
        try {
            operation.run();
        } catch (Throwable actual) {
            if (expected.isInstance(actual)) {
                return;
            }

            throw new AssertionError(
                    message + " Actual exception: " + actual.getClass().getName(),
                    actual
            );
        }

        throw new AssertionError(message + " No exception was thrown.");
    }
}
