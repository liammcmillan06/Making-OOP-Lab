import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

public class TestRunner {
    private final Object testInstance;
    private final List<Method> testMethods = new ArrayList<>();

    public TestRunner(Class<?> testClass) {
        try {
            testInstance = testClass.getDeclaredConstructor().newInstance();
        } catch (ReflectiveOperationException e) {
            throw new RuntimeException("Could not create an instance of " + testClass.getName(), e);
        }

        // MISTAKE: never checks for @Test, so every method is treated as a test
        // (and a class with no @Test methods is never rejected)
        for (Method method : testClass.getDeclaredMethods()) {
            testMethods.add(method);
        }
    }

    public void runTests() {
        runTests(false, false);
    }

    public void runTests(boolean passSilently, boolean showErrors) {
        int testsPassed = 0;
        String testPlural = " Test" + (testMethods.size() == 1 ? " " : "s ");
        System.out.println("Running " + testMethods.size() + testPlural + "for " + testInstance.getClass().getName());

        for (Method method : testMethods) {
            try {
                method.invoke(testInstance);
                if (!passSilently) System.out.println("PASSED | " + method.getName());
                testsPassed++;
            } catch (Exception e) {
                System.out.println("FAILED | " + method.getName());
                if (showErrors) System.out.println("\t - " + e.getCause());
            }
        }

        System.out.print(testInstance.getClass().getName() + ": ");
        if (testsPassed == testMethods.size()) {
            System.out.println("All " + testMethods.size() + testPlural + "Passed");
        } else {
            System.out.println(testsPassed + "/" + testMethods.size() + testPlural + "Passed");
        }
    }
}
