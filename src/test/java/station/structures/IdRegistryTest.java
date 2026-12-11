package station.structures;

/**
 * Tests the functionality of IdRegistry, including duplicate detection and
 * dynamic array expansion.
 *
 * <p>
 * This test class uses custom assertions and does not require an external
 * testing framework.</p>
 */
public class IdRegistryTest {

    private static int checks = 0;

    public static void main(String[] args) {
        testInitialState();
        testRegister();
        testDuplicateRegistration();
        testContains();
        testInvalidIds();
        testCapacityExpansion();
        testRepeatedExpansion();
        testLargeIdValues();

        System.out.println(
                "All IdRegistry tests passed (" + checks + " checks)."
        );
    }

    private static void testInitialState() {
        IdRegistry registry = new IdRegistry();

        check(registry.size() == 0, "Initial registry size should be zero.");
        check(!registry.contains(1), "An empty registry should not contain any ID.");
    }

    private static void testRegister() {
        IdRegistry registry = new IdRegistry();

        check(registry.register(125), "First registration should succeed.");
        check(registry.register(240), "Second registration should succeed.");
        check(registry.register(375), "Third registration should succeed.");

        check(registry.size() == 3, "Registry should contain three IDs.");

        check(registry.contains(125), "Registry should contain ID 125.");
        check(registry.contains(240), "Registry should contain ID 240.");
        check(registry.contains(375), "Registry should contain ID 375.");
    }

    private static void testDuplicateRegistration() {
        IdRegistry registry = new IdRegistry();

        check(registry.register(100), "Initial registration should succeed.");

        check(
                !registry.register(100),
                "Registering an existing ID should return false."
        );

        check(registry.size() == 1, "Duplicate registration must not change size.");
        check(registry.contains(100), "Original ID should remain registered.");
    }

    private static void testContains() {
        IdRegistry registry = new IdRegistry();

        registry.register(10);
        registry.register(20);
        registry.register(30);

        check(registry.contains(10), "Should find the first ID.");
        check(registry.contains(20), "Should find the second ID.");
        check(registry.contains(30), "Should find the third ID.");

        check(!registry.contains(15), "Should not find an unregistered ID.");
        check(!registry.contains(40), "Should not find an ID beyond registered values.");

        check(!registry.contains(0), "Zero should not exist in the registry.");
        check(!registry.contains(-1), "Negative IDs should not exist in the registry.");

        check(registry.size() == 3, "Contains must not change registry size.");
    }

    private static void testInvalidIds() {
        IdRegistry registry = new IdRegistry();

        expectException(
                IllegalArgumentException.class,
                () -> registry.register(0),
                "Registering zero should throw IllegalArgumentException."
        );

        expectException(
                IllegalArgumentException.class,
                () -> registry.register(-1),
                "Registering a negative ID should throw IllegalArgumentException."
        );

        check(registry.size() == 0, "Invalid registration must not change size.");
    }

    private static void testCapacityExpansion() {
        IdRegistry registry = new IdRegistry();

        // Fill the initial capacity.
        for (int id = 1; id <= 10; id++) {
            check(
                    registry.register(id),
                    "Registration should succeed for ID " + id + "."
            );
        }

        check(registry.size() == 10, "Registry should contain ten IDs.");

        // Registering the eleventh ID should trigger expansion.
        check(
                registry.register(11),
                "Registration should succeed after the first expansion."
        );

        check(registry.size() == 11, "Size should be eleven after expansion.");

        // All previously registered IDs must remain accessible.
        for (int id = 1; id <= 11; id++) {
            check(
                    registry.contains(id),
                    "ID " + id + " was lost after expansion."
            );
        }

        // Registering a duplicate must not change the size.
        check(
                !registry.register(5),
                "Duplicate registration should fail after expansion."
        );

        check(
                registry.size() == 11,
                "Duplicate registration must not change size after expansion."
        );
    }

    private static void testRepeatedExpansion() {
        IdRegistry registry = new IdRegistry();

        final int totalIds = 1000;

        // Force multiple consecutive expansions.
        for (int id = 1; id <= totalIds; id++) {
            check(
                    registry.register(id),
                    "Registration failed for ID " + id + "."
            );
        }

        check(
                registry.size() == totalIds,
                "Registry should contain all registered IDs."
        );

        // Verify that no ID was lost during any expansion.
        for (int id = 1; id <= totalIds; id++) {
            check(
                    registry.contains(id),
                    "ID " + id + " was lost during repeated expansion."
            );
        }

        // Verify that duplicates are still rejected.
        for (int id = 1; id <= totalIds; id++) {
            check(
                    !registry.register(id),
                    "Duplicate ID " + id + " should be rejected."
            );
        }

        check(
                registry.size() == totalIds,
                "Duplicate registrations must not change the final size."
        );

        // A new ID must still be accepted after multiple expansions.
        check(
                registry.register(totalIds + 1L),
                "Registry should accept a new ID after repeated expansions."
        );

        check(
                registry.contains(totalIds + 1L),
                "The newly registered ID should be accessible."
        );

        check(
                registry.size() == totalIds + 1,
                "Registry size should increase after the final registration."
        );
    }

    private static void testLargeIdValues() {
        IdRegistry registry = new IdRegistry();

        long largeId = Long.MAX_VALUE;

        check(
                registry.register(largeId),
                "The maximum positive long value should be accepted."
        );

        check(
                registry.register(largeId - 1),
                "A large positive long value should be accepted."
        );

        check(
                registry.contains(largeId),
                "The maximum positive long value should remain accessible."
        );

        check(
                registry.contains(largeId - 1),
                "The second large ID should remain accessible."
        );

        check(
                !registry.register(largeId),
                "A large duplicate ID should be rejected."
        );

        check(
                registry.size() == 2,
                "Large ID values should be stored correctly without affecting size."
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
