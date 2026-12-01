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

    @FunctionalInterface
    public interface Executable {
        void execute() throws Throwable;
    }

    public static void assertThrows(Class<? extends Throwable> expected, Executable code) {
        try {
            code.execute();
        } catch (Throwable actual) {
            if (!expected.isInstance(actual)) {
                throw new AssertionError("Expected " + expected.getSimpleName() + " got " + actual.getClass().getSimpleName());
            }
            // MISTAKE: this is inside the catch, so it runs when the RIGHT exception is thrown,
            // and never runs when nothing is thrown
            throw new AssertionError("Expected " + expected.getSimpleName() + " but nothing was thrown");
        }
    }
}
