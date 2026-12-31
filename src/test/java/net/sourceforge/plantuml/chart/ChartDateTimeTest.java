package net.sourceforge.plantuml.chart;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Instant;
import java.util.List;

import org.junit.jupiter.api.Test;

class ChartDateTimeTest {

	private static double seconds(String text) {
		return Instant.parse(text).getEpochSecond();
	}

	@Test
	void accepts_iso_date_times() {
		assertTrue(ChartDateTime.isIsoDateTime("2026-12-28T07:20:47"));
		assertTrue(ChartDateTime.isIsoDateTime("2026-12-28T07:20"));
		assertTrue(ChartDateTime.isIsoDateTime("2026-12-28 07:20:47"));
		assertTrue(ChartDateTime.isIsoDateTime("2026-12-28T07:20:47.5"));
		assertTrue(ChartDateTime.isIsoDateTime("2026-12-28T07:20:47Z"));
		assertTrue(ChartDateTime.isIsoDateTime("2026-12-28T07:20:47+03:00"));
		assertTrue(ChartDateTime.isIsoDateTime("2026-12-28T07:20:47-0330"));
	}

	@Test
	void rejects_texts_that_are_not_date_times() {
		assertFalse(ChartDateTime.isIsoDateTime(null));
		assertFalse(ChartDateTime.isIsoDateTime(""));
		assertFalse(ChartDateTime.isIsoDateTime("Jan"));
		assertFalse(ChartDateTime.isIsoDateTime("2026-12-28"));
		assertFalse(ChartDateTime.isIsoDateTime("07:20:47"));
		assertFalse(ChartDateTime.isIsoDateTime("2026-12-28T25:20:47"));
		assertFalse(ChartDateTime.isIsoDateTime("2026-12-28T07:20:47X"));
	}

	@Test
	void a_date_time_without_offset_counts_as_utc() {
		assertEquals(seconds("2026-12-28T07:20:47Z"), ChartDateTime.parseSeconds("2026-12-28T07:20:47"));
	}

	@Test
	void a_space_stands_for_the_t_of_a_date_time() {
		assertEquals(seconds("2026-12-28T07:20:47Z"), ChartDateTime.parseSeconds("2026-12-28 07:20:47"));
	}

	@Test
	void an_offset_is_read_as_it_is_written() {
		assertEquals(seconds("2026-12-28T07:20:47Z"), ChartDateTime.parseSeconds("2026-12-28T10:20:47+03:00"));
		assertEquals(seconds("2026-12-28T07:20:47Z"), ChartDateTime.parseSeconds("2026-12-28T04:20:47-03:00"));
		assertEquals(seconds("2026-12-28T07:20:47Z"), ChartDateTime.parseSeconds("2026-12-28T10:20:47+0300"));
	}

	@Test
	void the_epoch_starts_at_zero() {
		assertEquals(0, ChartDateTime.parseSeconds("1970-01-01T00:00:00"));
		assertEquals(3600, ChartDateTime.parseSeconds("1970-01-01T01:00"));
	}

	@Test
	void minutes_and_seconds_are_both_read() {
		assertEquals(seconds("2026-12-28T07:20:00Z"), ChartDateTime.parseSeconds("2026-12-28T07:20"));
		assertEquals(seconds("2026-12-28T07:20:47.5Z"), ChartDateTime.parseSeconds("2026-12-28T07:20:47.5"));
	}

	@Test
	void ticks_of_one_day_or_more_are_labeled_with_the_date() {
		assertEquals("2026-12-28", ChartDateTime.formatTick(seconds("2026-12-28T00:00:00Z"), 86400, 5 * 86400));
	}

	@Test
	void ticks_of_a_chart_spanning_one_day_at_most_are_labeled_with_the_time() {
		assertEquals("07:30", ChartDateTime.formatTick(seconds("2026-12-28T07:30:00Z"), 1800, 17653));
		assertEquals("07:30:20", ChartDateTime.formatTick(seconds("2026-12-28T07:30:20Z"), 15, 17653));
	}

	@Test
	void ticks_of_a_chart_spanning_several_days_carry_the_date() {
		assertEquals("12-28 07:30", ChartDateTime.formatTick(seconds("2026-12-28T07:30:00Z"), 3600, 5 * 86400));
		assertEquals("12-28 07:30:20", ChartDateTime.formatTick(seconds("2026-12-28T07:30:20Z"), 30, 5 * 86400));
	}

	@Test
	void the_rows_of_a_value_table_are_labeled_in_full() {
		assertEquals("2026-12-28T07:20:47", ChartDateTime.formatFull(seconds("2026-12-28T07:20:47Z")));
		assertEquals("2026-12-28T07:20", ChartDateTime.formatFull(seconds("2026-12-28T07:20:00Z")));
	}

	@Test
	void a_date_time_axis_has_about_ten_round_ticks() {
		final ChartAxis axis = new ChartAxis("", ChartDateTime.parseSeconds("2026-12-28T07:20:47"),
				ChartDateTime.parseSeconds("2026-12-28T12:15:00"));
		final List<ChartTicks.Tick> ticks = ChartTicks.dateTimeTicks(axis, null);
		assertEquals(10, ticks.size());
		assertEquals("07:30", ticks.get(0).getLabel());
		assertEquals("12:00", ticks.get(ticks.size() - 1).getLabel());
		assertEquals(1800, ticks.get(1).getValue() - ticks.get(0).getValue(), 1e-9);
	}

	@Test
	void a_date_time_axis_follows_the_spacing_given() {
		final ChartAxis axis = new ChartAxis("", ChartDateTime.parseSeconds("2026-12-28T07:20:47"),
				ChartDateTime.parseSeconds("2026-12-28T12:15:00"));
		final List<ChartTicks.Tick> ticks = ChartTicks.dateTimeTicks(axis, 3600);
		assertEquals("08:00", ticks.get(0).getLabel());
		assertEquals("12:00", ticks.get(ticks.size() - 1).getLabel());
	}
}
