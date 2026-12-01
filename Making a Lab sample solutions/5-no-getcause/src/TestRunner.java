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

        for (Method method : testClass.getDeclaredMethods()) {
            if (method.isAnnotationPresent(Test.class)) {
                testMethods.add(method);
            }
        }

        if (testMethods.isEmpty()) {
            throw new IllegalArgumentException(testClass.getName() + " has no @Test annotated methods");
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
                // MISTAKE: prints the InvocationTargetException wrapper instead of e.getCause()
                if (showErrors) System.out.println("\t - " + e);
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
