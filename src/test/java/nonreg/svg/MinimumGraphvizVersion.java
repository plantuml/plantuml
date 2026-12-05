package nonreg.svg;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import org.junit.jupiter.api.extension.ExtendWith;

/**
 * Skips a test class, or a test method, when the dot executable found is older
 * than {@link #value()}, written as "major.minor.patch" (as "12.1.2").
 * <p>
 * Use it for a layout that only some graphviz versions produce. A missing dot
 * is left to {@link GraphvizRequiredTestFilter}.
 */
@Target({ ElementType.TYPE, ElementType.METHOD })
@Retention(RetentionPolicy.RUNTIME)
@ExtendWith(MinimumGraphvizVersionCondition.class)
public @interface MinimumGraphvizVersion {

	String value();

}
