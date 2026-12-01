import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import static org.junit.jupiter.api.Assertions.*;

/*
Tests for the TestLab (Test, Assertions and TestRunner)

Our lab has its own Test annotation and Assertions class which have the same names as JUnit's
so in this file @Test means our annotation and JUnit's one is written out in full as @org.junit.jupiter.api.Test
Assertions.assertEquals(...) with the class name in front is our Assertions class, assertEquals(...) on its own is JUnit's

Strategy: to test the functionality of the lab ive made tests across these areas:
 - Annotation tests to see the Test annotation has the right retention and target
 - Assertions tests with valid input (should not throw) and invalid input (should throw an AssertionError)
 - assertThrows tests for the right exception, a subclass of it, the wrong exception and no exception at all
 - TestRunner constructor tests, including classes that have no tests or cant be created
 - runTests tests that check what gets printed, using the small test classes below

The retention test and the getCause() test matter most, they are the two mistakes this lab is built around
*/
class TestLabTests {

    // small classes for the TestRunner to run, they have to be public static with a public no argument constructor
    // because the TestRunner creates them with reflection

    // 4 tests, 2 pass and 2 fail, plus a method without @Test that would fail if it got run
    public static class Sample {
        @Test public void passEquals() { Assertions.assertEquals(2, 1 + 1); }
        @Test public void failEquals() { Assertions.assertEquals(3, 2); }
        @Test public void passNotEquals() { Assertions.assertNotEquals(3, 2); }
        @Test public void throwsException() { throw new IllegalArgumentException("Boo"); }

        public void helper() { throw new RuntimeException("helper should not run"); }
    }

    // every test passes
    public static class AllPass {
        @Test public void a() { Assertions.assertEquals("x", "x"); }
        @Test public void b() { Assertions.assertNotEquals(1, 2); }
    }

    // only one test so the output should say "Test" and not "Tests"
    public static class Single {
        @Test public void only() { Assertions.assertEquals(1, 1); }
    }

    // no @Test methods at all
    public static class NoTests {
        public void notATest() { }
    }

    // no constructor without arguments so the TestRunner cant create it
    public static class NoDefaultConstructor {
        public NoDefaultConstructor(int x) { }
        @Test public void t() { }
    }

    private PrintStream originalOut;
    private ByteArrayOutputStream output;

    // runTests prints its results, so setUp sends System.out into a buffer that the tests can read
    @BeforeEach
    void setUp() {
        originalOut = System.out;
        output = new ByteArrayOutputStream();
        System.setOut(new PrintStream(output));
    }

    // puts System.out back after each test so the next one starts clean
    @AfterEach
    void tearDown() {
        System.setOut(originalOut);
    }

    // annotation tests

    // this test sees if Test has RUNTIME retention
    // the default is CLASS which reflection cant see, so without this the runner would find no tests and give no error
    @org.junit.jupiter.api.Test
    void test_retentionRuntime() {
        Retention r = Test.class.getAnnotation(Retention.class);
        assertNotNull(r);
        assertEquals(RetentionPolicy.RUNTIME, r.value());
    }

    // this test sees if Test can only be used on methods
    @org.junit.jupiter.api.Test
    void test_targetMethod() {
        Target t = Test.class.getAnnotation(Target.class);
        assertNotNull(t);
        assertArrayEquals(new ElementType[]{ElementType.METHOD}, t.value());
    }

    // Assertions valid input

    // this test sees that assertEquals doesnt throw when the values are equal
    @org.junit.jupiter.api.Test
    void test_assertEqualsValid() {
        assertDoesNotThrow(() -> Assertions.assertEquals(2, 1 + 1));
    }

    // this test sees that two equal Strings made separately count as equal
    // == would say these are different, so this fails if the student compared with == instead of equals
    @org.junit.jupiter.api.Test
    void test_assertEqualsStrings() {
        assertDoesNotThrow(() -> Assertions.assertEquals(new String("Hi"), new String("Hi")));
    }

    // this test sees that two nulls count as equal
    @org.junit.jupiter.api.Test
    void test_assertEqualsBothNull() {
        assertDoesNotThrow(() -> Assertions.assertEquals(null, null));
    }

    // this test sees that assertNotEquals doesnt throw when the values are different
    @org.junit.jupiter.api.Test
    void test_assertNotEqualsValid() {
        assertDoesNotThrow(() -> Assertions.assertNotEquals(3, 2));
    }

    // Assertions invalid input

    // this test sees that assertEquals throws an AssertionError when the values are different
    @org.junit.jupiter.api.Test
    void test_assertEqualsInvalid() {
        assertThrows(AssertionError.class, () -> Assertions.assertEquals(3, 2));
    }

    // this test sees that a null against a value throws an AssertionError and not a NullPointerException
    // if the student wrote expected.equals(actual) the first line would throw a NullPointerException and fail
    @org.junit.jupiter.api.Test
    void test_assertEqualsNull() {
        assertThrows(AssertionError.class, () -> Assertions.assertEquals(null, 1));
        assertThrows(AssertionError.class, () -> Assertions.assertEquals(1, null));
    }

    // this test sees that an Integer 1 and a Long 1 are not equal, as they get boxed into different types
    @org.junit.jupiter.api.Test
    void test_assertEqualsDifferentTypes() {
        assertThrows(AssertionError.class, () -> Assertions.assertEquals(1, 1L));
    }

    // this test sees that assertNotEquals throws when the values are equal, including two nulls
    @org.junit.jupiter.api.Test
    void test_assertNotEqualsInvalid() {
        assertThrows(AssertionError.class, () -> Assertions.assertNotEquals(2, 2));
        assertThrows(AssertionError.class, () -> Assertions.assertNotEquals(null, null));
    }

    // assertThrows

    // this test sees that assertThrows passes when the code throws the exception it expects
    @org.junit.jupiter.api.Test
    void test_assertThrowsRight() {
        assertDoesNotThrow(() -> Assertions.assertThrows(ArithmeticException.class, () -> { int x = 1 / 0; }));
    }

    // this test sees that a subclass of the expected exception still counts, IllegalArgumentException is a RuntimeException
    // this fails if the student compared the classes with == instead of using isInstance
    @org.junit.jupiter.api.Test
    void test_assertThrowsSubclass() {
        assertDoesNotThrow(() -> Assertions.assertThrows(RuntimeException.class, () -> { throw new IllegalArgumentException(); }));
    }

    // this test sees that assertThrows fails when a different exception is thrown
    @org.junit.jupiter.api.Test
    void test_assertThrowsWrong() {
        assertThrows(AssertionError.class,
                () -> Assertions.assertThrows(ArithmeticException.class, () -> { throw new IllegalStateException(); }));
    }

    // this test sees that assertThrows fails when nothing is thrown at all
    // this catches the "nothing was thrown" check being put inside the catch, where it can never run when nothing is thrown
    @org.junit.jupiter.api.Test
    void test_assertThrowsNothing() {
        assertThrows(AssertionError.class,
                () -> Assertions.assertThrows(ArithmeticException.class, () -> { int x = 1 + 1; }));
    }

    // TestRunner constructor

    // this test sees that a normal test class is accepted
    @org.junit.jupiter.api.Test
    void test_constructorValid() {
        assertDoesNotThrow(() -> new TestRunner(Sample.class));
    }

    // this test sees that a class with no @Test methods is rejected instead of running nothing
    @org.junit.jupiter.api.Test
    void test_constructorNoTests() {
        assertThrows(RuntimeException.class, () -> new TestRunner(NoTests.class));
    }

    // this test sees that a class the runner cant create is rejected
    @org.junit.jupiter.api.Test
    void test_constructorNoDefaultConstructor() {
        assertThrows(RuntimeException.class, () -> new TestRunner(NoDefaultConstructor.class));
    }

    // runTests

    // this test sees that only the 4 @Test methods get run and helper gets skipped
    @org.junit.jupiter.api.Test
    void test_onlyAnnotatedRun() {
        new TestRunner(Sample.class).runTests(false, false);
        String out = output.toString();
        assertTrue(out.contains("Running 4 Tests"));
        assertFalse(out.contains("helper"));
    }

    // this test sees that each test is reported as passed or failed correctly
    @org.junit.jupiter.api.Test
    void test_passAndFailReported() {
        new TestRunner(Sample.class).runTests(false, false);
        String out = output.toString();
        assertTrue(out.contains("PASSED | passEquals"));
        assertTrue(out.contains("PASSED | passNotEquals"));
        assertTrue(out.contains("FAILED | failEquals"));
        assertTrue(out.contains("FAILED | throwsException"));
    }

    // this test sees that the summary gives the right count when some tests fail
    @org.junit.jupiter.api.Test
    void test_summaryPartial() {
        new TestRunner(Sample.class).runTests(false, false);
        assertTrue(output.toString().contains("2/4 Tests Passed"));
    }

    // this test sees that the summary says "All" when every test passes
    @org.junit.jupiter.api.Test
    void test_summaryAllPass() {
        new TestRunner(AllPass.class).runTests(false, false);
        assertTrue(output.toString().contains("All 2 Tests Passed"));
    }

    // this test sees that one test is written as "Test" and not "Tests"
    @org.junit.jupiter.api.Test
    void test_singleTestWording() {
        new TestRunner(Single.class).runTests(false, false);
        String out = output.toString();
        assertTrue(out.contains("Running 1 Test for"));
        assertTrue(out.contains("All 1 Test Passed"));
    }

    // this test sees that the real exception is printed when errors are shown
    // invoke wraps exceptions in an InvocationTargetException, so if the student didnt use e.getCause() this fails
    @org.junit.jupiter.api.Test
    void test_showErrorsUsesCause() {
        new TestRunner(Sample.class).runTests(false, true);
        String out = output.toString();
        assertTrue(out.contains("java.lang.AssertionError"));
        assertTrue(out.contains("java.lang.IllegalArgumentException: Boo"));
        assertFalse(out.contains("InvocationTargetException"));
    }

    // this test sees that no error messages are printed when errors are hidden
    @org.junit.jupiter.api.Test
    void test_hideErrors() {
        new TestRunner(Sample.class).runTests(false, false);
        assertFalse(output.toString().contains("Boo"));
    }

    // this test sees that passing silently hides the passed tests but still shows failures and the summary
    @org.junit.jupiter.api.Test
    void test_passSilently() {
        new TestRunner(Sample.class).runTests(true, false);
        String out = output.toString();
        assertFalse(out.contains("PASSED"));
        assertTrue(out.contains("FAILED | failEquals"));
        assertTrue(out.contains("2/4 Tests Passed"));
    }
}
