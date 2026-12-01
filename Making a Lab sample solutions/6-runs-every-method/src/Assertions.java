import java.util.Objects;

public class Assertions {
    // Objects.equals handles null safely and compares values, not references
    public static void assertEquals(Object expected, Object actual) {
        if (!Objects.equals(expected, actual)) {
            throw new AssertionError("Expected " + expected + " got " + actual);
        }
    }

    public static void assertNotEquals(Object expected, Object actual) {
        if (Objects.equals(expected, actual)) {
            throw new AssertionError("Expected Not " + expected + " got " + actual);
        }
    }
}
