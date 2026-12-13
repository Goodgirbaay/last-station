package station.huffman;

public class HuffmanCodeTableTest {

    public static void main(String[] args) {

        testValidTable();
        testMissingSymbol();
        testDefensiveCopy();
        testInvalidCode();
        testPrefixViolation();

        System.out.println(
                "HUFFMAN CODE TABLE TESTS: All tests passed.");
    }

    private static void testValidTable() {

        HuffmanCodeTable table = new HuffmanCodeTable(
                new String[] { "00", "01", "100", "101", "110", "111" });

        assertEquals("00", table.getCode('A'), "Code of A");
        assertEquals("01", table.getCode('B'), "Code of B");
        assertEquals("111", table.getCode('F'), "Code of F");

        assertEquals(6, table.size(), "Table size");

        System.out.println("[PASS] Valid code table");
    }

    private static void testMissingSymbol() {

        HuffmanCodeTable table = new HuffmanCodeTable(
                new String[] { "0", "1", null, null, null, null });

        assertTrue(table.hasCode('A'), "A must have a code");
        assertTrue(!table.hasCode('C'), "C must not have a code");

        assertThrows(
                IllegalArgumentException.class,
                () -> table.getCode('C'));

        assertEquals(2, table.size(), "Assigned code count");

        System.out.println("[PASS] Missing symbols");
    }

    private static void testDefensiveCopy() {

        String[] source = {
                "00", "01", "100", "101", "110", "111"
        };

        HuffmanCodeTable table = new HuffmanCodeTable(source);

        source[0] = "111";

        assertEquals(
                "00",
                table.getCode('A'),
                "Constructor defensive copy");

        String[] returned = table.getCodes();
        returned[0] = "111";

        assertEquals(
                "00",
                table.getCode('A'),
                "Getter defensive copy");

        System.out.println("[PASS] Defensive copies");
    }

    private static void testInvalidCode() {

        assertThrows(
                IllegalArgumentException.class,
                () -> new HuffmanCodeTable(
                        new String[] { "0", "2", null, null, null, null }));

        assertThrows(
                IllegalArgumentException.class,
                () -> new HuffmanCodeTable(
                        new String[] { "", "1", null, null, null, null }));

        assertThrows(
                IllegalArgumentException.class,
                () -> new HuffmanCodeTable(
                        new String[] { "0", "1" }));

        System.out.println("[PASS] Invalid codes");
    }

    private static void testPrefixViolation() {

        assertThrows(
                IllegalArgumentException.class,
                () -> new HuffmanCodeTable(
                        new String[] { "0", "01", "10", null, null, null }));

        System.out.println("[PASS] Prefix-free validation");
    }

    private static void assertEquals(
            Object expected,
            Object actual,
            String message) {

        if (!expected.equals(actual)) {
            throw new AssertionError(
                    message + ": expected " + expected + ", got " + actual);
        }
    }

    private static void assertEquals(
            int expected,
            int actual,
            String message) {

        if (expected != actual) {
            throw new AssertionError(
                    message + ": expected " + expected + ", got " + actual);
        }
    }

    private static void assertTrue(
            boolean condition,
            String message) {

        if (!condition) {
            throw new AssertionError(message);
        }
    }

    private static void assertThrows(
            Class<? extends Throwable> expected,
            Runnable operation) {

        try {
            operation.run();
        } catch (Throwable actual) {

            if (expected.isInstance(actual)) {
                return;
            }

            throw new AssertionError(
                    "Expected " + expected.getSimpleName()
                            + " but got " + actual.getClass().getSimpleName(),
                    actual);
        }

        throw new AssertionError(
                "Expected exception: " + expected.getSimpleName());
    }
}