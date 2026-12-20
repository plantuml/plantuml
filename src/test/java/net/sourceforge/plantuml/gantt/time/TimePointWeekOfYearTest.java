package net.sourceforge.plantuml.gantt.time;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.DayOfWeek;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class TimePointWeekOfYearTest {

	private static final WeekNumberStrategy ISO = new WeekNumberStrategy(DayOfWeek.MONDAY, 4);
	private static final WeekNumberStrategy US = new WeekNumberStrategy(DayOfWeek.SUNDAY, 1);

	@ParameterizedTest
	@CsvSource({ //
			"2024, 12, 23, 52", //
			"2024, 12, 30, 1", // 2024 has 52 ISO weeks, this Monday starts week 1 of 2025
			"2025, 1, 6, 2", //
			"2020, 12, 28, 53", // 2020 has 53 ISO weeks
			"2021, 1, 4, 1", //
			"2025, 12, 29, 1", //
			"2026, 12, 28, 53", //
	})
	void isoWeekNumber(int year, int month, int day, int expected) {
		assertEquals(expected, TimePoint.ofStartOfDay(year, month, day).getWeekOfYear(ISO));
	}

	@ParameterizedTest
	@CsvSource({ //
			"2024, 12, 22, 52", //
			"2024, 12, 29, 1", // the week of 2025-01-01 is week 1
			"2025, 1, 5, 2", //
	})
	void usWeekNumber(int year, int month, int day, int expected) {
		assertEquals(expected, TimePoint.ofStartOfDay(year, month, day).getWeekOfYear(US));
	}

}
