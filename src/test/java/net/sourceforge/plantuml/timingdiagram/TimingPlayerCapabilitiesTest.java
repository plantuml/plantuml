package net.sourceforge.plantuml.timingdiagram;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import net.sourceforge.plantuml.SourceStringReader;
import net.sourceforge.plantuml.core.Diagram;
import net.sourceforge.plantuml.error.PSystemError;

/**
 * A command that a player type does not support (a state on a clock, a named
 * state on a binary...) gives an error on its own line, never an internal
 * exception.
 */
class TimingPlayerCapabilitiesTest {

	private static final String HEAD = "@startuml\nclock \"Clock\" as clk with period 10\nbinary \"B\" as B\nanalog \"A\" as A\ndigital \"D\" as D\n@0\nB is low\n";

	@ParameterizedTest
	@ValueSource(strings = { //
			"clk is high", //
			"clk@10 is high", //
			"@20\nclk is low", //
			"clk has high,low", //
			"clk has \"High\" as high", //
			"clk@0 <-> @5 : c" })
	void aClockHasNoStatesOrConstraints(String lines) {
		assertErrorOnLastLine(HEAD + lines + "\n@enduml\n");
	}

	@ParameterizedTest
	@ValueSource(strings = { //
			"B has high,low", //
			"B has \"H\" as high", //
			"A has x,y", //
			"D has x,y" })
	void definedStatesAreRejectedForBinaryAndNumericPlayers(String lines) {
		assertErrorOnLastLine(HEAD + lines + "\n@enduml\n");
	}

	@Test
	void constraintOnLastPlayerIsRejectedWhenLastPlayerIsAClock() {
		assertErrorOnLastLine("@startuml\nclock \"C\" as clk with period 10\n@clk\n@0 <-> @5 : c\n@enduml\n");
	}

	private static void assertErrorOnLastLine(String source) {
		final Diagram diagram = new SourceStringReader(source).getBlocks().get(0).getDiagram();
		assertTrue(diagram instanceof PSystemError, "expected an error diagram, got " + diagram.getClass());

		final PSystemError error = (PSystemError) diagram;
		assertFalse(error.getErrorsUml().toString().contains("Exception"), error.getErrorsUml().toString());
		// The last line before @enduml is the culprit
		assertEquals(source.split("\n").length - 2, error.getLineLocation().getPosition());
	}

}
