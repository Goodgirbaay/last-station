package station.structures;

import station.interfaces.WagonStackADT;

import java.util.NoSuchElementException;

/**
 * Implements a bounded stack for storing wagon nodes.
 *
 * <p>
 * The stack enforces both a maximum wagon count and a maximum combined weight.
 * It uses a linked list internally, with the first node representing the top of
 * the stack.</p>
 */
public class WagonStack implements WagonStackADT {
    private final WagonLinkedList wagons;
    private final int maxWagons;
    private final long maxWeight;
    private long currentWeight;

    /**
     * Creates an empty stack with the specified capacity constraints.
     *
     * @param maxWagons the maximum number of wagons; must be positive
     * @param maxWeight the maximum combined weight; must be positive
     * @throws IllegalArgumentException if either capacity is not positive
     */
    public WagonStack(int maxWagons, long maxWeight) {
        if (maxWagons <= 0) {
            throw new IllegalArgumentException(
                    "Maximum number of wagons must be positive."
            );
        }

        if (maxWeight <= 0) {
            throw new IllegalArgumentException(
                    "Maximum weight must be positive."
            );
        }

        this.wagons = new WagonLinkedList();
        this.maxWagons = maxWagons;
        this.maxWeight = maxWeight;
        this.currentWeight = 0;
    }

    /**
     * Returns the maximum number of wagons allowed in the stack.
     *
     * @return the maximum wagon count
     *
     * @implNote Runs in O(1) time.
     */
    public int getMaxWagons() {
        return maxWagons;
    }

    /**
     * Returns the maximum combined weight allowed in the stack.
     *
     * @return the maximum weight capacity
     *
     * @implNote Runs in O(1) time.
     */
    public long getMaxWeight() {
        return maxWeight;
    }

    /**
     * Adds a wagon to the top of the stack if both capacity constraints are
     * satisfied.
     *
     * @param wagon the detached wagon node to add
     * @return true if the wagon was successfully added; false if either
     * capacity limit would be exceeded
     * @throws NullPointerException if wagon is null
     *
     * @implNote Runs in O(1) time.
     */
    @Override
    public boolean push(WagonNode wagon) {
        if (!canPush(wagon)) {
            return false;
        }

        wagons.addFirst(wagon);
        currentWeight += wagon.getWeight();

        return true;
    }

    /**
     * Removes and returns the wagon at the top of the stack.
     *
     * @return the removed wagon node
     * @throws NoSuchElementException if the stack is empty
     *
     * @implNote Runs in O(1) time.
     */
    @Override
    public WagonNode pop() {
        WagonNode poppedWagon = wagons.removeFirst();

        currentWeight -= poppedWagon.getWeight();

        return poppedWagon;
    }

    /**
     * Returns the wagon at the top without removing it.
     *
     * @return the top wagon node, or null if the stack is empty
     *
     * @implNote Runs in O(1) time.
     */
    @Override
    public WagonNode peek() {
        return wagons.peekFirst();
    }

    /**
     * Checks whether a wagon can be added without exceeding either capacity
     * constraint.
     *
     * @param wagon the detached wagon node to check
     * @return true if the wagon fits within the remaining capacity
     * @throws NullPointerException if wagon is null
     *
     * @implNote Runs in O(1) time.
     */
    @Override
    public boolean canPush(WagonNode wagon) {
        if (wagon == null) {
            throw new NullPointerException("Wagon node must not be null.");
        }

        return wagon.getWeight() <= maxWeight - currentWeight && size() < maxWagons;
    }

    /**
     * Checks whether the stack contains no wagons.
     *
     * @return true if the stack is empty; false otherwise
     *
     * @implNote Runs in O(1) time.
     */
    @Override
    public boolean isEmpty() {
        return wagons.isEmpty();
    }

    /**
     * Returns the number of wagons currently in the stack.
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
     * Returns the combined weight of all wagons currently in the stack.
     *
     * @return the current total weight
     *
     * @implNote Runs in O(1) time.
     */
    @Override
    public long currentWeight() {
        return currentWeight;
    }

    /**
     * Returns the remaining weight capacity of the stack.
     *
     * @return the available weight capacity
     *
     * @implNote Runs in O(1) time.
     */
    @Override
    public long remainingWeight() {
        return maxWeight - currentWeight;
    }

    /**
     * Returns the number of additional wagons that can fit in the stack.
     *
     * @return the number of remaining slots
     *
     * @implNote Runs in O(1) time.
     */
    @Override
    public int remainingSlots() {
        return maxWagons - size();
    }

    /**
     * Removes all wagons from the stack and resets its current weight.
     *
     * @implNote Runs in O(n) time, where n is the number of wagons
     * currently stored in the stack.
     */
    @Override
    public void clear() {
        wagons.clear();
        currentWeight = 0;
    }
}
