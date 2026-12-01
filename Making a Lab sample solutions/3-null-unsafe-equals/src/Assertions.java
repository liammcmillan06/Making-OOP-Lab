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

    @FunctionalInterface
    public interface Executable {
        void execute() throws Throwable;
    }

    public static void assertThrows(Class<? extends Throwable> expected, Executable code) {
        try {
            code.execute();
        } catch (Throwable actual) {
            if (expected.isInstance(actual)) {
                return;
            }
            throw new AssertionError("Expected " + expected.getSimpleName() + " got " + actual.getClass().getSimpleName());
        }
        throw new AssertionError("Expected " + expected.getSimpleName() + " but nothing was thrown");
    }
}
