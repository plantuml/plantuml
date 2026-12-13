package net.sourceforge.plantuml.timingdiagram;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import net.sourceforge.plantuml.SourceStringReader;
import net.sourceforge.plantuml.core.Diagram;
import net.sourceforge.plantuml.error.PSystemError;

class TimingClockStateTest {

	private static final String HEAD = "@startuml\nclock \"Clock\" as clk with period 10\nbinary \"B\" as B\nanalog \"A\" as A\ndigital \"D\" as D\n@0\nB is low\n";

	private static final String HEAD_CLOCK_LAST = "@startuml\nclock \"C\" as clk with period 10\n@clk\n";

	@ParameterizedTest
	@ValueSource(strings = { //
			"clk is high", //
			"clk@10 is high", //
			"@20\nclk is low", //
			"clk has high,low", //
			"clk has \"High\" as high", //
			"clk@0 <-> @5 : c" })
	void aClockHasNoStatesOrConstraints(String lines) {
		final String source = HEAD + lines + "\n@enduml\n";
		final Diagram diagram = new SourceStringReader(source).getBlocks().get(0).getDiagram();
		assertTrue(diagram instanceof PSystemError, "expected an error diagram, got " + diagram.getClass());

		final PSystemError error = (PSystemError) diagram;
		assertFalse(error.getErrorsUml().toString().contains("Exception"), error.getErrorsUml().toString());
		assertEquals(source.split("\n").length - 2, error.getLineLocation().getPosition());
	}

	@ParameterizedTest
	@ValueSource(strings = { //
			"B has high,low", //
			"B has \"H\" as high", //
			"A has x,y", //
			"D has x,y" })
	void definedStatesAreRejectedForBinaryAndNumericPlayers(String lines) {
		final String source = HEAD + lines + "\n@enduml\n";
		final Diagram diagram = new SourceStringReader(source).getBlocks().get(0).getDiagram();
		assertTrue(diagram instanceof PSystemError, "expected an error diagram, got " + diagram.getClass());

		final PSystemError error = (PSystemError) diagram;
		assertFalse(error.getErrorsUml().toString().contains("Exception"), error.getErrorsUml().toString());
		assertEquals(source.split("\n").length - 2, error.getLineLocation().getPosition());
	}

	@ParameterizedTest
	@ValueSource(strings = { "@0 <-> @5 : c" })
	void constraintOnLastPlayerIsRejectedWhenLastPlayerIsAClock(String lines) {
		final String source = HEAD_CLOCK_LAST + lines + "\n@enduml\n";
		final Diagram diagram = new SourceStringReader(source).getBlocks().get(0).getDiagram();
		assertTrue(diagram instanceof PSystemError, "expected an error diagram, got " + diagram.getClass());

		final PSystemError error = (PSystemError) diagram;
		assertFalse(error.getErrorsUml().toString().contains("Exception"), error.getErrorsUml().toString());
		assertEquals(source.split("\n").length - 2, error.getLineLocation().getPosition());
	}

}
