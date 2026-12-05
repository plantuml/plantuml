package net.sourceforge.plantuml.chart;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Locale;
import java.util.Random;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/**
 * ChartTicks.formatScientific stands in for String.format("%.2e"), which TeaVM does not
 * have: on the JVM, both must give the same text.
 */
class ChartTicksTest {

	@ParameterizedTest
	@ValueSource(doubles = { 4.9e-324, -4.9e-324, 9.9e-324, 1e-310, 2.2250738585072014E-308, 0.001, 0.00125,
			0.001255, 0.0095, 0.00999, 0.009995, 0.0099999, -0.0025, 1e-5, 0.5, 1, 9.995, 99.95, 123,
			12345678.9, 1e300, Double.MAX_VALUE })
	void formatScientific_is_the_jvm_format(double value) {
		assertEquals(String.format(Locale.ROOT, "%.2e", value), ChartTicks.formatScientific(value));
	}

	@Test
	void formatScientific_is_the_jvm_format_on_random_values() {
		final Random random = new Random(42);
		for (int i = 0; i < 200000; i++) {
			final double value;
			if (i % 3 == 0)
				value = Double.longBitsToDouble(random.nextLong());
			else if (i % 3 == 1)
				value = random.nextDouble() * 0.01;
			else
				value = (random.nextInt(20000) - 10000) * Math.pow(10, -random.nextInt(12));
			if (Double.isNaN(value) || Double.isInfinite(value) || value == 0)
				continue;
			assertEquals(String.format(Locale.ROOT, "%.2e", value), ChartTicks.formatScientific(value),
					"value " + value);
		}
	}

}
