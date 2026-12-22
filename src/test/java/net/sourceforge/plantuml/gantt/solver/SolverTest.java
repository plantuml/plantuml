package net.sourceforge.plantuml.gantt.solver;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.LocalDate;

import org.junit.jupiter.api.Test;

import net.sourceforge.plantuml.gantt.core.TaskAttribute;
import net.sourceforge.plantuml.gantt.time.TimePoint;

class SolverTest {

	private static final TimePoint EARLY = TimePoint.ofStartOfDay(LocalDate.of(2023, 8, 5));
	private static final TimePoint LATE = TimePoint.ofStartOfDay(LocalDate.of(2023, 8, 12));

	@Test
	void latestStartIsKeptWhateverTheOrder() {
		assertEquals(LATE, valueAfter(TaskAttribute.START, EARLY, LATE));
		assertEquals(LATE, valueAfter(TaskAttribute.START, LATE, EARLY));
	}

	@Test
	void latestEndIsKeptWhateverTheOrder() {
		assertEquals(LATE, valueAfter(TaskAttribute.END, EARLY, LATE));
		assertEquals(LATE, valueAfter(TaskAttribute.END, LATE, EARLY));
	}

	private static Object valueAfter(TaskAttribute attribute, TimePoint first, TimePoint second) {
		final Solver solver = new Solver();
		solver.setData(attribute, first);
		solver.setData(attribute, second);
		// The attribute is set, so no allocation is needed to compute it.
		return solver.getData(null, attribute);
	}

}
