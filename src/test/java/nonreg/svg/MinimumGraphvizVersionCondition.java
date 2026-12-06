package nonreg.svg;

import java.io.File;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.junit.jupiter.api.extension.ConditionEvaluationResult;
import org.junit.jupiter.api.extension.ExecutionCondition;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.junit.platform.commons.support.AnnotationSupport;

import net.sourceforge.plantuml.dot.GraphvizRuntimeEnvironment;
import net.sourceforge.plantuml.dot.GraphvizVersionFinder;

/**
 * Evaluates {@link MinimumGraphvizVersion}.
 */
public class MinimumGraphvizVersionCondition implements ExecutionCondition {

	private static final Pattern VERSION = Pattern.compile("(\\d+)\\.(\\d+)(?:\\.(\\d+))?");

	// "dot -V" starts a process: ask once per JVM.
	private static String installed;

	@Override
	public ConditionEvaluationResult evaluateExecutionCondition(ExtensionContext context) {
		final Optional<MinimumGraphvizVersion> annotation = AnnotationSupport.findAnnotation(context.getElement(),
				MinimumGraphvizVersion.class);
		if (annotation.isPresent() == false)
			return ConditionEvaluationResult.enabled("No minimum graphviz version");

		final String required = annotation.get().value();
		final String found = installedVersion();
		if (found == null)
			return ConditionEvaluationResult.enabled("No dot version to check against " + required);

		final int[] foundVersion = parse(found);
		if (foundVersion == null)
			return ConditionEvaluationResult.disabled("Needs graphviz " + required + ", cannot read: " + found);

		final String shown = foundVersion[0] + "." + foundVersion[1] + "." + foundVersion[2];
		if (compare(foundVersion, parse(required)) < 0)
			return ConditionEvaluationResult.disabled("Needs graphviz " + required + ", found " + shown);

		return ConditionEvaluationResult.enabled("graphviz " + shown + " is at least " + required);
	}

	private static synchronized String installedVersion() {
		if (installed == null) {
			final File dot = GraphvizRuntimeEnvironment.getInstance().getDotExe();
			if (dot == null || dot.exists() == false)
				return null;

			installed = new GraphvizVersionFinder(dot).dotVersion();
		}
		return installed;
	}

	static int[] parse(String version) {
		final Matcher m = VERSION.matcher(version);
		if (m.find() == false)
			return null;

		final int patch = m.group(3) == null ? 0 : Integer.parseInt(m.group(3));
		return new int[] { Integer.parseInt(m.group(1)), Integer.parseInt(m.group(2)), patch };
	}

	static int compare(int[] a, int[] b) {
		for (int i = 0; i < a.length; i++)
			if (a[i] != b[i])
				return Integer.compare(a[i], b[i]);

		return 0;
	}

}
