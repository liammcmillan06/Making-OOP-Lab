import java.util.Objects;

public class Assertions {
    public static void assertEquals(Object expected, Object actual){
        // Use `Object.equals()` instead of `expected.equals()` so that NullPointerException `null.equals()` cannot happen.
        if (!Objects.equals(actual,expected)){
            throw new AssertionError("Expected "+expected+" got " + actual);
        }
    }

    public static void assertNotEquals(Object expected, Object actual){
        if (Objects.equals(actual,expected)){
            throw new AssertionError("Expected Not "+expected+" got " + actual);
        }
    }
}
