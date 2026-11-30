import java.lang.reflect.Method;
import java.util.ArrayList;

public class TestRunner {
    // Instantiated version of Test Class, used with Reflection API to call its methods.
    private final Object testInstance;
    // List of @Test annotated methods found from Test Class.
    private final ArrayList<Method> testMethods;

    // Instantiate a testClass object and retrieve all @Test annotated methods.
    public TestRunner(Class<?> testClass){
        this.testMethods = new ArrayList<>();

        try{
            // Equivalent to `TestClass testInstance = new TestClass();`
            testInstance = testClass.getDeclaredConstructor().newInstance();
            for (Method method : testClass.getDeclaredMethods()){
                // if Method has @Test
                if (method.isAnnotationPresent(Test.class)){
                    this.testMethods.add(method);
                }
            }
            // Throw error if Class has no tests to run
            if(this.testMethods.isEmpty()){
                throw new IllegalArgumentException(testClass.getName()+" has no @Test annotated methods!!");
            }
        } catch (Exception e) {
            throw new RuntimeException("Failed to initialize TestRunner with class "+ testClass.getName(),e);
        }
    }

    public void runTests(){
        runTests(false,false);
    }
    // Run all @Test annotated methods and display results.
    public void runTests(boolean passSilently, boolean showErrors){
        int testsPassed = 0;

        // Print "Tests" if plural methods, otherwise use "Test"
        String testPlural = " Test"+(this.testMethods.size()==1?" ":"s ");
        System.out.println("Running "+this.testMethods.size()+testPlural+"for "+ this.testInstance.getClass().getName());

        // Run all tests
        for(Method method : testMethods){
            try{
                // Call the @Test method
                method.invoke(this.testInstance);
                if(!passSilently) System.out.println("PASSED | "+method.getName());
                // Record a pass
                testsPassed++;
            } catch (Exception e) {
                System.out.println("FAILED | "+ method.getName());
                // Use e.getCause() because `method.invoke()` wraps the raised exception with `InvocationTargetException`
                if(showErrors) System.out.println("\t - "+e.getCause());
            }
        }

        // Print results
        System.out.print(this.testInstance.getClass().getName()+": ");

        if (testsPassed == this.testMethods.size()) System.out.println("All "+ this.testMethods.size()+testPlural+"Passed");
        else System.out.println(testsPassed + "/"+ this.testMethods.size()+testPlural+"Passed");
    }

}