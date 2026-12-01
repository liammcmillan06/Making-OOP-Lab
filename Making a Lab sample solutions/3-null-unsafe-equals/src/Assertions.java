public class Assertions {
    // MISTAKE: expected.equals(actual) throws a NullPointerException when expected is null
    public static void assertEquals(Object expected, Object actual) {
        if (!expected.equals(actual)) {
            throw new AssertionError("Expected " + expected + " got " + actual);
        }
    }

    public static void assertNotEquals(Object expected, Object actual) {
        if (expected.equals(actual)) {
            throw new AssertionError("Expected Not " + expected + " got " + actual);
        }
    }
}
