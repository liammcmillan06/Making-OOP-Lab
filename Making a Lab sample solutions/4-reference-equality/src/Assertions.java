public class Assertions {
    // MISTAKE: == compares references, so equal Strings made separately count as different
    public static void assertEquals(Object expected, Object actual) {
        if (expected != actual) {
            throw new AssertionError("Expected " + expected + " got " + actual);
        }
    }

    public static void assertNotEquals(Object expected, Object actual) {
        if (expected == actual) {
            throw new AssertionError("Expected Not " + expected + " got " + actual);
        }
    }
}
