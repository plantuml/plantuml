/* ========================================================================
 * PlantUML : a free UML diagram generator
 * ========================================================================
 *
 * (C) Copyright 2009-2024, Arnaud Roques
 *
 * Project Info:  https://plantuml.com
 * 
 * If you like this project or if you find it useful, you can support us at:
 * 
 * https://plantuml.com/patreon (only 1$ per month!)
 * https://plantuml.com/paypal
 * 
 * This file is part of PlantUML.
 *
 * PlantUML is free software; you can redistribute it and/or modify it
 * under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * PlantUML distributed in the hope that it will be useful, but
 * WITHOUT ANY WARRANTY; without even the implied warranty of MERCHANTABILITY
 * or FITNESS FOR A PARTICULAR PURPOSE. See the GNU General Public
 * License for more details.
 *
 * You should have received a copy of the GNU General Public
 * License along with this library; if not, write to the Free Software
 * Foundation, Inc., 51 Franklin Street, Fifth Floor, Boston, MA  02110-1301,
 * USA.
 *
 *
 * Original Author:  Arnaud Roques
 *
 */
package net.sourceforge.plantuml.error.cron;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class CronExpressionTest {

	// Day of week constants, Sunday is 0
	private static final int SUN = 0;
	private static final int MON = 1;
	private static final int TUE = 2;
	private static final int WED = 3;
	private static final int THU = 4;
	private static final int FRI = 5;
	private static final int SAT = 6;

	private static CronExpression cron(String expression) throws CronSyntaxException {
		return CronExpression.parse(expression);
	}

	// Which minutes of an hour match, as a compact string such as "1,8,13,55"
	private static String minutes(CronExpression cron) {
		final StringBuilder sb = new StringBuilder();
		for (int m = 0; m < 60; m++)
			if (cron.matches(m, 10, 15, 6, WED)) {
				if (sb.length() > 0)
					sb.append(',');
				sb.append(m);
			}
		return sb.toString();
	}

	@Test
	void everyMinute() throws CronSyntaxException {
		final CronExpression cron = cron("* * * * *");
		for (int m = 0; m < 60; m++)
			for (int h = 0; h < 24; h++)
				assertTrue(cron.matches(m, h, 1, 1, SUN));
		assertTrue(cron.matches(59, 23, 31, 12, SAT));
	}

	@Test
	void list() throws CronSyntaxException {
		assertEquals("1,8,13,55", minutes(cron("1,8,13,55 * * * *")));
	}

	@Test
	void singleValue() throws CronSyntaxException {
		assertEquals("15", minutes(cron("15 * * * *")));
	}

	@Test
	void range() throws CronSyntaxException {
		assertEquals("10,11,12", minutes(cron("10-12 * * * *")));
	}

	@Test
	void stepOverEveryValue() throws CronSyntaxException {
		assertEquals("0,10,20,30,40,50", minutes(cron("*/10 * * * *")));
		assertEquals("0,7,14,21,28,35,42,49,56", minutes(cron("*/7 * * * *")));
	}

	@Test
	void stepOverRange() throws CronSyntaxException {
		assertEquals("0,5,10,15,20,25,30", minutes(cron("0-30/5 * * * *")));
		assertEquals("3,7", minutes(cron("3-10/4 * * * *")));
	}

	@Test
	void mixedList() throws CronSyntaxException {
		assertEquals("0,1,2,30,45,50,55", minutes(cron("0-2,30,45-59/5 * * * *")));
	}

	@Test
	void duplicatesAreHarmless() throws CronSyntaxException {
		assertEquals("5,6", minutes(cron("5,5,5-6 * * * *")));
	}

	@Test
	void hour() throws CronSyntaxException {
		final CronExpression cron = cron("0-5 9-18 * * *");
		assertFalse(cron.matches(0, 8, 1, 1, MON));
		assertTrue(cron.matches(0, 9, 1, 1, MON));
		assertTrue(cron.matches(5, 18, 1, 1, MON));
		assertFalse(cron.matches(6, 18, 1, 1, MON));
		assertFalse(cron.matches(0, 19, 1, 1, MON));
	}

	@Test
	void monthRange() throws CronSyntaxException {
		final CronExpression cron = cron("* * 24-26 12 *");
		assertFalse(cron.matches(0, 0, 23, 12, MON));
		assertTrue(cron.matches(0, 0, 24, 12, TUE));
		assertTrue(cron.matches(59, 23, 26, 12, THU));
		assertFalse(cron.matches(0, 0, 27, 12, FRI));
		assertFalse(cron.matches(0, 0, 25, 11, MON));
	}

	@Test
	void everyMonth() throws CronSyntaxException {
		for (int i = 1; i <= 12; i++) {
			final CronExpression cron = cron("* * * " + i + " *");
			for (int month = 1; month <= 12; month++)
				assertEquals(month == i, cron.matches(0, 0, 1, month, MON), i + " / " + month);
		}
	}

	@Test
	void everyDayOfWeek() throws CronSyntaxException {
		for (int i = 0; i <= 6; i++) {
			final CronExpression cron = cron("* * * * " + i);
			for (int dow = 0; dow <= 6; dow++)
				assertEquals(dow == i, cron.matches(0, 0, 1, 1, dow), i + " / " + dow);
		}
	}

	@Test
	void weekdays() throws CronSyntaxException {
		final CronExpression cron = cron("* * * * 1-5");
		assertFalse(cron.matches(0, 0, 1, 1, SUN));
		assertTrue(cron.matches(0, 0, 1, 1, MON));
		assertTrue(cron.matches(0, 0, 1, 1, FRI));
		assertFalse(cron.matches(0, 0, 1, 1, SAT));
	}

	@Test
	void weekend() throws CronSyntaxException {
		final CronExpression cron = cron("*/10 * * * 6,0");
		assertTrue(cron.matches(0, 12, 1, 1, SAT));
		assertTrue(cron.matches(50, 12, 1, 1, SUN));
		assertFalse(cron.matches(5, 12, 1, 1, SUN));
		assertFalse(cron.matches(0, 12, 1, 1, MON));
	}

	@Test
	void sundayIsZeroOrSeven() throws CronSyntaxException {
		for (String expression : new String[] { "* * * * 0", "* * * * 7" }) {
			final CronExpression cron = cron(expression);
			assertTrue(cron.matches(0, 0, 1, 1, 0), expression);
			assertTrue(cron.matches(0, 0, 1, 1, 7), expression);
			for (int dow = MON; dow <= SAT; dow++)
				assertFalse(cron.matches(0, 0, 1, 1, dow), expression);
		}
	}

	@Test
	void rangeEndingWithSeven() throws CronSyntaxException {
		final CronExpression cron = cron("* * * * 5-7");
		assertTrue(cron.matches(0, 0, 1, 1, FRI));
		assertTrue(cron.matches(0, 0, 1, 1, SAT));
		assertTrue(cron.matches(0, 0, 1, 1, SUN));
		assertFalse(cron.matches(0, 0, 1, 1, MON));
	}

	@Test
	void starStepOnDayOfWeekDoesNotUseSeven() throws CronSyntaxException {
		// * covers 0-6, so */3 is 0,3,6 and not 0,3,6 plus 7 counted apart
		final CronExpression cron = cron("* * * * */3");
		assertTrue(cron.matches(0, 0, 1, 1, SUN));
		assertTrue(cron.matches(0, 0, 1, 1, WED));
		assertTrue(cron.matches(0, 0, 1, 1, SAT));
		assertFalse(cron.matches(0, 0, 1, 1, MON));
	}

	@Test
	void dayOfMonthAndDayOfWeekAreCombinedWithAnd() throws CronSyntaxException {
		// Unix cron would match every 13th and every Friday
		final CronExpression cron = cron("* * 13 * 5");
		assertTrue(cron.matches(0, 0, 13, 11, FRI));
		assertFalse(cron.matches(0, 0, 13, 11, THU));
		assertFalse(cron.matches(0, 0, 14, 11, FRI));
	}

	@Test
	void dayThatDoesNotExistNeverMatches() throws CronSyntaxException {
		final CronExpression cron = cron("* * 31 2 *");
		for (int day = 1; day <= 29; day++)
			assertFalse(cron.matches(0, 0, day, 2, MON));
	}

	@Test
	void blanks() throws CronSyntaxException {
		final CronExpression cron = cron("  15\t*   *  * \t * ");
		assertEquals("15", minutes(cron));
		assertEquals("15\t*   *  * \t *", cron.toString());
	}

	@Test
	void valuesOutOfRangeDoNotMatch() throws CronSyntaxException {
		final CronExpression cron = cron("* * * * *");
		assertFalse(cron.matches(60, 0, 1, 1, MON));
		assertFalse(cron.matches(-1, 0, 1, 1, MON));
		assertFalse(cron.matches(0, 24, 1, 1, MON));
		assertFalse(cron.matches(0, 0, 0, 1, MON));
		assertFalse(cron.matches(0, 0, 32, 1, MON));
		assertFalse(cron.matches(0, 0, 1, 0, MON));
		assertFalse(cron.matches(0, 0, 1, 13, MON));
		assertFalse(cron.matches(0, 0, 1, 1, 8));
		assertFalse(cron.matches(0, 0, 1, 1, -1));
	}

	@Test
	void legacyRules() throws CronSyntaxException {
		// The rules removed in 20f1ebbef4f2, written as cron expressions
		assertEquals("1,8,13,55", minutes(cron("1,8,13,55 * * * *")));
		assertEquals("15", minutes(cron("15 * * * *")));
		assertEquals("30,39,48", minutes(cron("30,39,48 * * * *")));
	}

	@ParameterizedTest
	@ValueSource(strings = { //
			"", //
			"   ", //
			"* * * *", //
			"* * * * * *", //
			"60 * * * *", //
			"* 24 * * *", //
			"* * 0 * *", //
			"* * 32 * *", //
			"* * * 0 *", //
			"* * * 13 *", //
			"* * * * 8", //
			"-1 * * * *", //
			"+1 * * * *", //
			"1, * * * *", //
			",1 * * * *", //
			"1,,2 * * * *", //
			"10-5 * * * *", //
			"1-2-3 * * * *", //
			"-5 * * * *", //
			"5- * * * *", //
			"*/0 * * * *", //
			"*/60 * * * *", //
			"*/ * * * *", //
			"*/x * * * *", //
			"5/10 * * * *", //
			"*/5/2 * * * *", //
			"** * * * *", //
			"*-5 * * * *", //
			"? * * * *", //
			"L * * * *", //
			"* * L * *", //
			"* * * * 5#3", //
			"* * 15W * *", //
			"* * * * MONDAY", //
			"* * * * MO", //
			"* * * JANUARY *", //
			// No names: only numbers
			"* * * JAN *", //
			"* * * dec *", //
			"* * * JAN-MAR *", //
			"* * * * SUN", //
			"* * * * mon-fri", //
			"* * * * SAT,SUN", //
			"MON * * * *", //
			"0001234 * * * *", //
			"99999999999 * * * *", //
			"1.5 * * * *", //
			"a * * * *", //
	})
	void invalid(String expression) {
		assertThrows(CronSyntaxException.class, () -> CronExpression.parse(expression), expression);
	}

	@Test
	void nullIsInvalid() {
		assertThrows(CronSyntaxException.class, () -> CronExpression.parse(null));
	}

	@Test
	void errorMessageNamesTheField() {
		final CronSyntaxException e = assertThrows(CronSyntaxException.class,
				() -> CronExpression.parse("* 25 * * *"));
		assertTrue(e.getMessage().contains("hour"), e.getMessage());
		assertTrue(e.getMessage().contains("25"), e.getMessage());
	}

	@Test
	void errorMessageGivesTheFieldCount() {
		final CronSyntaxException e = assertThrows(CronSyntaxException.class,
				() -> CronExpression.parse("* * * * * * * *"));
		assertTrue(e.getMessage().contains("found 8"), e.getMessage());
	}

}
