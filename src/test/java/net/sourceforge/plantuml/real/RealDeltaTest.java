package net.sourceforge.plantuml.real;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class RealDeltaTest {

	// One link per message carrying a note, or per participant. Each used to
	// rebuild the whole chain below it, which ended in an OutOfMemoryError.
	@Test
	void a_long_chain_resolves() {
		final int length = 20000;
		final RealOrigin origin = RealUtils.createOrigin();
		Real current = origin;
		for (int i = 0; i < length; i++)
			current = current.addFixed(1).addAtLeast(2);

		origin.compileNow();
		assertEquals(3.0 * length, current.getCurrentValue());
	}

	@Test
	void a_long_chain_of_constraints_resolves() {
		final int length = 20000;
		final RealOrigin origin = RealUtils.createOrigin();
		Real current = origin;
		for (int i = 0; i < length; i++) {
			final Real next = current.addFixed(1).addAtLeast(0);
			next.addFixed(-1).ensureBiggerThan(current.addFixed(5));
			current = next;
		}

		origin.compileNow();
		assertEquals(6.0 * length, current.getCurrentValue());
	}

	@Test
	void add_at_least_can_be_pushed_away() {
		final RealOrigin origin = RealUtils.createOrigin();
		final Real a = origin.addAtLeast(10).addFixed(5);
		final Real b = a.addAtLeast(20);
		b.ensureBiggerThan(origin.addFixed(80));
		origin.compileNow();
		assertEquals(15.0, a.getCurrentValue());
		assertEquals(80.0, b.getCurrentValue());
	}

}
