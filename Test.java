import java.lang.annotation.*;

// Keep the annotation at runtime, so that Reflection API can access it.
@Retention(RetentionPolicy.RUNTIME)
// Restrict the annotation to Methods only
@Target(ElementType.METHOD)
public @interface Test {
}