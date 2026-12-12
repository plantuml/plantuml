package net.sourceforge.plantuml.regexdiagram;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import net.sourceforge.plantuml.SourceStringReader;
import net.sourceforge.plantuml.core.Diagram;
import net.sourceforge.plantuml.error.PSystemError;

class RegexMissingOperandTest {

	private static Diagram diagram(String regex) {
		return new SourceStringReader("@startregex\n" + regex + "\n@endregex\n").getBlocks().get(0).getDiagram();
	}

	@ParameterizedTest
	@ValueSource(strings = { "*", "+a", "?", "{2}", "(*)", "a|", "|", "(a)|", "(|)", "a(|b)", "(?=)", "(?<=)", "(?<n>)",
			")", "a)", "[]", "()", "(?:)", "[^]", "(", "a(b" })
	void aMissingOperandIsAParseErrorNotACrash(String regex) {
		final Diagram diagram = diagram(regex);
		assertTrue(diagram instanceof PSystemError, "expected an error diagram, got " + diagram.getClass());
		final String errors = ((PSystemError) diagram).getErrorsUml().toString();
		assertTrue(errors.contains("Error parsing"), errors);
		assertFalse(errors.contains("Exception"), errors);
	}

	@ParameterizedTest
	@ValueSource(strings = { "(", "a(b", ")", "a)" })
	void anUnbalancedParenthesisSaysSo(String regex) {
		final String errors = ((PSystemError) diagram(regex)).getErrorsUml().toString();
		assertTrue(errors.contains("Unbalanced parenthesis"), errors);
	}

	@ParameterizedTest
	@ValueSource(strings = { "a|b", "(a|b)*", "(?=a)b", "(?<n>a)", "[a-z]+", "a{2,3}", "(a)", "(?:a)", "[^a]" })
	void wellFormedRegexStillRenders(String regex) {
		assertTrue(diagram(regex) instanceof PSystemRegex);
	}

}
