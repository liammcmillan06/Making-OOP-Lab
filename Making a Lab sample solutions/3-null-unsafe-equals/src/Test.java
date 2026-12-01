import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

// Keep the annotation at runtime, so that the Reflection API can see it
@Retention(RetentionPolicy.RUNTIME)
// Only allow the annotation on methods
@Target(ElementType.METHOD)
public @interface Test {
}
