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
package net.sourceforge.plantuml.error.messages;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.function.DoubleSupplier;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.parallel.Execution;
import org.junit.jupiter.api.parallel.ExecutionMode;
import org.junit.jupiter.api.parallel.Isolated;

import net.sourceforge.plantuml.core.UmlSource;
import net.sourceforge.plantuml.log.Logme;
import net.sourceforge.plantuml.text.StringLocated;
import net.sourceforge.plantuml.version.LicenseInfo;

@Isolated
@Execution(ExecutionMode.SAME_THREAD)
class MessageSelectorTest {

	private static final DoubleSupplier ALWAYS_WIN = () -> 0.0;
	private static final DoubleSupplier ALWAYS_LOSE = () -> 0.999999;

	// Wednesday 2026-12-02, 10:<minute>
	private static MessageMoment at(int minute) {
		return new MessageMoment(2026, 12, 2, 10, minute, 3);
	}

	private static UmlSource source(String text) {
		final List<StringLocated> list = new ArrayList<>();
		list.add(new StringLocated(text, null));
		return UmlSource.create(list, false);
	}

	private static MessagesConfig config(String... rules) {
		final List<String> lines = new ArrayList<>(Arrays.asList("rules:"));
		lines.addAll(Arrays.asList(rules));
		lines.addAll(Arrays.asList("messages:", "  m:", "    text: hi"));
		final MessagesConfig result = MessagesLoader.load(lines);
		assertEquals(new ArrayList<String>(), result.getProblems());
		return result;
	}

	private static String id(MessageRule rule) {
		return rule == null ? null : rule.getId();
	}

	@Test
	void firstMatchWins() {
		final MessagesConfig config = config( //
				"  - id: a", "    cron: \"5 * * * *\"", "    message: m", //
				"  - id: b", "    message: m", //
				"  - id: c", "    message: m");
		assertEquals("a", id(MessageSelector.select(config, at(5), null, ALWAYS_WIN)));
		assertEquals("b", id(MessageSelector.select(config, at(6), null, ALWAYS_WIN)));
	}

	@Test
	void noMatchNoMessage() {
		final MessagesConfig config = config("  - id: a", "    cron: \"5 * * * *\"", "    message: m");
		assertNull(MessageSelector.select(config, at(6), null, ALWAYS_WIN));
	}

	@Test
	void lostDrawLetsTheNextRuleTry() {
		final MessagesConfig config = config( //
				"  - id: a", "    probability: 0.5", "    message: m", //
				"  - id: b", "    message: m");
		assertEquals("a", id(MessageSelector.select(config, at(0), null, () -> 0.49)));
		assertEquals("b", id(MessageSelector.select(config, at(0), null, () -> 0.5)));
	}

	@Test
	void probabilityBounds() {
		final MessagesConfig never = config("  - id: a", "    probability: 0", "    message: m");
		assertNull(MessageSelector.select(never, at(0), null, ALWAYS_WIN));
		final MessagesConfig always = config("  - id: a", "    message: m");
		assertEquals("a", id(MessageSelector.select(always, at(0), null, ALWAYS_LOSE)));
	}

	@Test
	void probabilityIsOnlyDrawnForMatchingRules() {
		final int[] draws = { 0 };
		final MessagesConfig config = config( //
				"  - id: a", "    cron: \"5 * * * *\"", "    probability: 0.5", "    message: m", //
				"  - id: b", "    probability: 0.5", "    message: m");
		MessageSelector.select(config, at(6), null, () -> {
			draws[0]++;
			return 0.0;
		});
		assertEquals(1, draws[0]);
	}

	@Test
	void sourceCondition() {
		final MessagesConfig config = config("  - id: a", "    source-contains: arecibo", "    message: m");
		assertEquals("a", id(MessageSelector.select(config, at(0), source("Arecibo"), ALWAYS_WIN)));
		assertNull(MessageSelector.select(config, at(0), source("foo"), ALWAYS_WIN));
	}

	@Test
	void realFile() {
		final MessagesConfig config = MessagesLoader.loadDefault();
		assertNull(MessageSelector.select(config, at(2), source("foo"), ALWAYS_WIN));
		assertEquals("patreon", id(MessageSelector.select(config, at(1), source("foo"), ALWAYS_WIN)));
		assertEquals("liberapay", id(MessageSelector.select(config, at(15), source("foo"), ALWAYS_WIN)));
		assertEquals("github-sponsors", id(MessageSelector.select(config, at(20), source("foo"), ALWAYS_WIN)));
		assertEquals("arecibo", id(MessageSelector.select(config, at(2), source("arecibo"), ALWAYS_WIN)));
		assertEquals("github-sponsors", id(MessageSelector.select(config, at(20), source("arecibo"), ALWAYS_WIN)));
	}

	// ----- The Vega clock

	private static MessageRule selectInVegaMode(String clock, String text) {
		final boolean old = Logme.MODE_VEGA;
		Logme.MODE_VEGA = true;
		try {
			if (clock != null)
				MessageSelector.setVegaClock(clock);
			return MessageSelector.selectNow(source(text));
		} finally {
			MessageSelector.clearVegaClock();
			Logme.MODE_VEGA = old;
		}
	}

	@Test
	void noMessageInVegaModeWithoutClock() {
		assertNull(selectInVegaMode(null, "arecibo"));
	}

	@Test
	void vegaClockChoosesTheMessage() {
		assertEquals("patreon", id(selectInVegaMode("2026-12-02 10:01", "foo")));
		assertEquals("liberapay", id(selectInVegaMode("2026-12-02 23:15", "foo")));
		assertEquals("github-sponsors", id(selectInVegaMode("2027-01-01 00:00", "foo")));
		assertEquals("arecibo", id(selectInVegaMode("2026-12-02 10:02", "Arecibo")));
		assertNull(selectInVegaMode("2026-12-02 10:02", "foo"));
	}

	@Test
	void vegaClockIsClearedAndPerThread() throws InterruptedException {
		final boolean old = Logme.MODE_VEGA;
		Logme.MODE_VEGA = true;
		try {
			MessageSelector.setVegaClock("2026-12-02 10:01");
			final MessageRule[] other = { null };
			final Thread thread = new Thread(() -> other[0] = MessageSelector.selectNow(source("foo")));
			thread.start();
			thread.join();
			assertNull(other[0], "another thread has no clock");
			assertEquals("patreon", id(MessageSelector.selectNow(source("foo"))));
			MessageSelector.clearVegaClock();
			assertNull(MessageSelector.selectNow(source("foo")));
		} finally {
			MessageSelector.clearVegaClock();
			Logme.MODE_VEGA = old;
		}
	}

	@Test
	void vegaClockHasNoEffectOutsideVegaMode() {
		// Outside Vega mode the local clock is used: the Vega clock cannot remove a message
		final boolean old = Logme.MODE_VEGA;
		Logme.MODE_VEGA = false;
		try {
			MessageSelector.setVegaClock("2026-12-02 10:02");
			final MessageRule actual = MessageSelector.selectNow(source("arecibo"));
			if (LicenseInfo.retrieveNamedOrDistributorQuickIsValid())
				assertNull(actual);
			else
				// arecibo is shown at every minute that has no other rule: never null
				assertNotNull(actual, "local clock, not the Vega one");
		} finally {
			MessageSelector.clearVegaClock();
			Logme.MODE_VEGA = old;
		}
	}

	@Test
	void invalidVegaClock() {
		for (String clock : new String[] { "2026-12-02", "2026-12-02T10:15", "2026-13-02 10:15", "2027-02-30 10:15",
				"2026-12-02 24:00", "2026-12-02 10:60", "2026-12-2 10:15", "now", "" })
			assertThrows(IllegalArgumentException.class, () -> MessageSelector.setVegaClock(clock), clock);
		assertThrows(IllegalArgumentException.class, () -> MessageSelector.setVegaClock(null));
		MessageSelector.clearVegaClock();
	}

	@Test
	void momentDayOfWeek() {
		// 2026-12-02 is a Wednesday, 2027-01-03 a Sunday, 2024-02-29 a Thursday
		assertEquals(3, MessageMoment.parse("2026-12-02 10:15").getDayOfWeek());
		assertEquals(0, MessageMoment.parse("2027-01-03 00:00").getDayOfWeek());
		assertEquals(4, MessageMoment.parse(" 2024-02-29 23:59 ").getDayOfWeek());
		assertEquals(20241231, MessageMoment.parse("2024-12-31 08:05").getDate());
		assertEquals(8, MessageMoment.parse("2024-12-31 08:05").getHour());
		assertEquals(5, MessageMoment.parse("2024-12-31 08:05").getMinute());
	}

	@Test
	void selectNowNeverFails() {
		// The result depends on the clock: it is only checked that it works
		MessageSelector.selectNow(source("foo"));
		MessageSelector.selectNow(null);
	}

}
