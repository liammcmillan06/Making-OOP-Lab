import java.lang.annotation.ElementType;
import java.lang.annotation.Target;

// MISTAKE: no @Retention, so it defaults to CLASS and reflection can't see it
@Target(ElementType.METHOD)
public @interface Test {
}
