package station.structures;

import java.util.NoSuchElementException;

/**
 * Tests the functionality and capacity constraints of WagonStack.
 *
 * <p>This test class uses custom assertions and does not require
 * an external testing framework.</p>
 */
public class WagonStackTest {

    private static int checks = 0;

    public static void main(String[] args) {
        testInitialState();
        testInvalidCapacity();
        testPushAndLIFOOrder();
        testPeek();
        testCountCapacity();
        testWeightCapacity();
        testCanPush();
        testPopFromEmptyStack();
        testNullInsertion();
        testClear();

        System.out.println(
                "All WagonStack tests passed (" + checks + " checks)."
        );
    }

    private static void testInitialState() {
        WagonStack stack = new WagonStack(5, 1000);

        check(stack.isEmpty(), "New stack should be empty.");
        check(stack.size() == 0, "Initial size should be zero.");
        check(stack.currentWeight() == 0, "Initial weight should be zero.");
        check(stack.remainingWeight() == 1000, "Initial remaining weight is incorrect.");
        check(stack.remainingSlots() == 5, "Initial remaining slots are incorrect.");
        check(stack.peek() == null, "Peek on an empty stack should return null.");
    }

    private static void testInvalidCapacity() {
        expectException(
                IllegalArgumentException.class,
                () -> new WagonStack(0, 100),
                "Zero maximum wagon count should be rejected."
        );

        expectException(
                IllegalArgumentException.class,
                () -> new WagonStack(-1, 100),
                "Negative maximum wagon count should be rejected."
        );

        expectException(
                IllegalArgumentException.class,
                () -> new WagonStack(5, 0),
                "Zero maximum weight should be rejected."
        );

        expectException(
                IllegalArgumentException.class,
                () -> new WagonStack(5, -100),
                "Negative maximum weight should be rejected."
        );
    }

    private static void testPushAndLIFOOrder() {
        WagonStack stack = new WagonStack(3, 100);

        WagonNode first = new WagonNode(1, 10);
        WagonNode second = new WagonNode(2, 20);
        WagonNode third = new WagonNode(3, 30);

        check(stack.push(first), "First push should succeed.");
        check(stack.push(second), "Second push should succeed.");
        check(stack.push(third), "Third push should succeed.");

        check(stack.size() == 3, "Stack should contain three wagons.");
        check(stack.currentWeight() == 60, "Total weight should be 60.");
        check(stack.remainingWeight() == 40, "Remaining weight should be 40.");
        check(stack.remainingSlots() == 0, "No slots should remain.");

        checkSequence(stack, third, second, first);

        WagonNode removed = stack.pop();

        check(removed == third, "Pop should return the last inserted wagon.");
        check(removed.getNext() == null, "Popped node should be detached.");
        check(stack.currentWeight() == 30, "Weight after first pop should be 30.");
        check(stack.size() == 2, "Size after first pop should be two.");

        checkSequence(stack, second, first);

        removed = stack.pop();

        check(removed == second, "Second pop returned the wrong wagon.");
        check(removed.getNext() == null, "Second popped node should be detached.");
        check(stack.currentWeight() == 10, "Weight after second pop should be 10.");

        removed = stack.pop();

        check(removed == first, "Third pop returned the wrong wagon.");
        check(removed.getNext() == null, "Third popped node should be detached.");

        check(stack.isEmpty(), "Stack should be empty after removing all wagons.");
        check(stack.currentWeight() == 0, "Weight should be zero after removing all wagons.");
    }

    private static void testPeek() {
        WagonStack stack = new WagonStack(3, 100);

        WagonNode first = new WagonNode(10, 20);
        WagonNode second = new WagonNode(11, 30);

        stack.push(first);
        stack.push(second);

        WagonNode top = stack.peek();

        check(top == second, "Peek should return the top wagon.");
        check(stack.size() == 2, "Peek must not change the stack size.");
        check(stack.currentWeight() == 50, "Peek must not change the total weight.");
        checkSequence(stack, second, first);
    }

    private static void testCountCapacity() {
        WagonStack stack = new WagonStack(2, 1000);

        WagonNode first = new WagonNode(20, 100);
        WagonNode second = new WagonNode(21, 200);
        WagonNode third = new WagonNode(22, 300);

        check(stack.push(first), "First wagon should fit.");
        check(stack.push(second), "Second wagon should fit.");

        check(!stack.canPush(third), "canPush should reject a wagon when all slots are occupied.");
        check(!stack.push(third), "Push should fail when the count capacity is full.");

        check(stack.size() == 2, "Failed push must not change stack size.");
        check(stack.currentWeight() == 300, "Failed push must not change total weight.");
        checkSequence(stack, second, first);
    }

    private static void testWeightCapacity() {
        WagonStack stack = new WagonStack(5, 100);

        WagonNode first = new WagonNode(30, 60);
        WagonNode exactFit = new WagonNode(31, 40);
        WagonNode exceedsLimit = new WagonNode(32, 1);

        check(stack.push(first), "First wagon should fit.");

        check(stack.remainingWeight() == 40, "Remaining weight should be 40.");

        check(
                stack.canPush(exactFit),
                "A wagon that exactly fills the remaining weight capacity should fit."
        );

        check(stack.push(exactFit), "Exact weight capacity should be accepted.");

        check(stack.currentWeight() == 100, "Total weight should equal maximum weight.");
        check(stack.remainingWeight() == 0, "Remaining weight should be zero.");

        check(
                !stack.canPush(exceedsLimit),
                "A wagon exceeding the weight capacity should be rejected."
        );

        check(
                !stack.push(exceedsLimit),
                "Push should fail when the weight capacity is insufficient."
        );

        check(stack.size() == 2, "Failed push must not change stack size.");
        check(stack.currentWeight() == 100, "Failed push must not change total weight.");
        checkSequence(stack, exactFit, first);
    }

    private static void testCanPush() {
        WagonStack stack = new WagonStack(3, 100);

        WagonNode wagon = new WagonNode(40, 50);

        check(stack.canPush(wagon), "Wagon should fit in an empty stack.");

        check(stack.isEmpty(), "canPush must not modify the stack.");
        check(stack.size() == 0, "canPush must not change the size.");
        check(stack.currentWeight() == 0, "canPush must not change the weight.");
        check(stack.remainingWeight() == 100, "canPush must not change remaining weight.");
        check(stack.remainingSlots() == 3, "canPush must not change remaining slots.");
    }

    private static void testPopFromEmptyStack() {
        WagonStack stack = new WagonStack(3, 100);

        expectException(
                NoSuchElementException.class,
                stack::pop,
                "Pop on an empty stack should throw NoSuchElementException."
        );

        check(stack.isEmpty(), "Failed pop must leave the stack empty.");
        check(stack.currentWeight() == 0, "Failed pop must not change the weight.");
    }

    private static void testNullInsertion() {
        WagonStack stack = new WagonStack(3, 100);

        expectException(
                NullPointerException.class,
                () -> stack.push(null),
                "Push with null should throw NullPointerException."
        );

        expectException(
                NullPointerException.class,
                () -> stack.canPush(null),
                "canPush with null should throw NullPointerException."
        );

        check(stack.isEmpty(), "Null insertion must not modify the stack.");
        check(stack.currentWeight() == 0, "Null insertion must not change the weight.");
    }

    private static void testClear() {
        WagonStack stack = new WagonStack(3, 100);

        WagonNode first = new WagonNode(50, 20);
        WagonNode second = new WagonNode(51, 30);
        WagonNode third = new WagonNode(52, 40);

        stack.push(first);
        stack.push(second);
        stack.push(third);

        check(second.getNext() == first, "Initial node links are incorrect.");
        check(third.getNext() == second, "Initial node links are incorrect.");

        stack.clear();

        check(stack.isEmpty(), "Stack should be empty after clear.");
        check(stack.size() == 0, "Size should be zero after clear.");
        check(stack.currentWeight() == 0, "Weight should be zero after clear.");

        check(first.getNext() == null, "First node should be detached after clear.");
        check(second.getNext() == null, "Second node should be detached after clear.");
        check(third.getNext() == null, "Third node should be detached after clear.");

        check(stack.peek() == null, "Peek after clear should return null.");

        stack.clear();

        check(stack.isEmpty(), "Calling clear on an empty stack should be safe.");

        WagonNode newWagon = new WagonNode(53, 25);

        check(stack.push(newWagon), "Stack should accept new wagons after clear.");
        check(stack.currentWeight() == 25, "Weight after reusing the stack is incorrect.");
        check(stack.peek() == newWagon, "New wagon should become the top.");
    }

    /**
     * Verifies the exact node order in the stack.
     *
     * @param stack the stack being tested
     * @param expected the expected nodes from top to bottom
     */
    private static void checkSequence(WagonStack stack, WagonNode... expected) {
        WagonNode current = stack.peek();

        for (int i = 0; i < expected.length; i++) {
            check(
                    current == expected[i],
                    "Incorrect node at stack position " + i + "."
            );

            current = current.getNext();
        }

        check(current == null, "Stack contains unexpected additional nodes.");
        check(stack.size() == expected.length, "Stack size does not match expected sequence.");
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
