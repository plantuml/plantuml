package net.sourceforge.plantuml.activitydiagram3.ftile;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static test.utils.PlantUmlTestUtils.exportDiagram;

import java.io.IOException;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.junit.jupiter.api.Test;

import net.sourceforge.plantuml.FileFormat;

// kill or detach as the only instruction of an if/elseif/else branch
public class KillInEmptyBranchTest {

	private static final Pattern POLYGON = Pattern.compile("<polygon ");

	// In these diagrams, only diamonds and arrow heads are drawn as polygons
	private static int countPolygons(String... body) throws IOException {
		final String source = "@startuml\nstart\n" + String.join("\n", body) + "\n@enduml";
		final String svg = exportDiagram(source).assertNoError().asString(FileFormat.SVG);
		final Matcher matcher = POLYGON.matcher(svg);
		int count = 0;
		while (matcher.find())
			count++;
		return count;
	}

	@Test
	void killedActivityAndKilledEmptyElse() throws IOException {
		// 1 diamond, arrows: start->diamond, diamond->activity
		assertEquals(3, countPolygons("if (condition S1 ?)", ":activity S1-1;", "kill", "else", "kill", "endif"));
	}

	@Test
	void killedElseContinuesFromThen() throws IOException {
		// 1 diamond, arrows: start->diamond->A->after->stop
		assertEquals(5, countPolygons("if (c?)", ":A;", "else", "kill", "endif", ":after;", "stop"));
	}

	@Test
	void killedThenContinuesFromElse() throws IOException {
		assertEquals(5, countPolygons("if (c?)", "kill", "else", ":B;", "endif", ":after;", "stop"));
	}

	@Test
	void bothBranchesKilled() throws IOException {
		// 1 diamond, arrow: start->diamond
		assertEquals(2, countPolygons("if (c?)", "kill", "else", "kill", "endif"));
	}

	@Test
	void detachBehavesLikeKill() throws IOException {
		assertEquals(5, countPolygons("if (c?)", ":A;", "else", "detach", "endif", ":after;", "stop"));
	}

	@Test
	void killedBranchesAroundElseIf() throws IOException {
		// 2 diamonds, arrows: start->S1->S2->B->merge->after->stop
		assertEquals(8, countPolygons("if (S1?)", "kill", "elseif (S2?)", ":B;", "else", "kill", "endif", ":after;",
						"stop"));
	}

	@Test
	void killAfterActionInBothBranches() throws IOException {
		// 1 diamond, arrows: start->diamond, diamond->A, diamond->B
		assertEquals(4, countPolygons("if (c?)", ":A;", "kill", "else", ":B;", "kill", "endif"));
	}

}