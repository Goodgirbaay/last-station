package station.interfaces;

import java.util.NoSuchElementException;
import station.structures.WagonNode;

/**
 * Defines the operations of a bounded stack for storing wagon nodes.
 *
 * <p>
 * The stack is subject to both a maximum number of wagons and a maximum total
 * weight.
 * </p>
 */
public interface WagonStackADT {

    /**
     * Adds a wagon to the top of the stack if both capacity constraints are
     * satisfied.
     *
     * @param wagon the detached wagon node to add
     * @return true if the wagon was successfully added; false if either
     *         capacity limit would be exceeded
     * @throws NullPointerException if wagon is null
     */
    boolean push(WagonNode wagon);

    /**
     * Removes and returns the wagon at the top of the stack.
     *
     * @return the removed wagon node
     * @throws NoSuchElementException if the stack is empty
     */
    WagonNode pop();

    /**
     * Returns the wagon at the top without removing it.
     *
     * @return the top wagon node, or null if the stack is empty
     */
    WagonNode peek();

    /**
     * Checks whether a wagon can be added without exceeding either capacity
     * constraint.
     *
     * @param wagon the detached wagon node to check
     * @return true if the wagon fits within the remaining capacity
     * @throws NullPointerException if wagon is null
     */
    boolean canPush(WagonNode wagon);

    /**
     * Checks whether the stack contains no wagons.
     *
     * @return true if the stack is empty; false otherwise
     */
    boolean isEmpty();

    /**
     * Returns the number of wagons currently in the stack.
     *
     * @return the current number of wagons
     */
    int size();

    /**
     * Returns the combined weight of all wagons currently in the stack.
     *
     * @return the current total weight
     */
    long currentWeight();

    /**
     * Returns the remaining weight capacity of the stack.
     *
     * @return the available weight capacity
     */
    long remainingWeight();

    /**
     * Returns the number of additional wagons that can fit in the stack.
     *
     * @return the number of remaining slots
     */
    int remainingSlots();

    /**
     * Removes all wagons from the stack and resets its current weight.
     */
    void clear();
}
