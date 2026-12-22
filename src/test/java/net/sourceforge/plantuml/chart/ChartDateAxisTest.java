package net.sourceforge.plantuml.chart;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

import org.junit.jupiter.api.Test;

import net.sourceforge.plantuml.SourceStringReader;

class ChartDateAxisTest {

	private static CartesianChart chart(String body) {
		final String source = "@startchart\n" + body + "\n@endchart\n";
		final ChartDiagram diagram = (ChartDiagram) new SourceStringReader(source).getBlocks().get(0).getDiagram();
		return diagram.resolveCartesian();
	}

	@Test
	void scatterDatesAreSpacedByElapsedDays() {
		final CartesianChart chart = chart("v-axis 2.06 --> 2.1\nscatter\n"
				+ "* 1984-07-20 : 2.07\n* 1986-05-25 : 2.07\n* 1986-05-31 : 2.08\n"
				+ "* 1987-08-30 : 2.09\n* 2024-07-07 : 2.10");
		assertTrue(chart.hasCoordinatePairs());
		assertTrue(chart.getCategories().isEmpty());
		final ChartAxis axis = chart.getNumericAxis();
		final List<Double> x = chart.getSeries().get(0).getXValues();
		assertEquals(6.0, x.get(2) - x.get(1));
		assertEquals(LocalDate.parse("1984-07-20").toEpochDay(), axis.getMin());
		assertEquals(LocalDate.parse("2024-07-07").toEpochDay(), axis.getMax());
		assertEquals(6.0 / (axis.getMax() - axis.getMin()), axis.valueToPixel(x.get(2), 0, 1)
				- axis.valueToPixel(x.get(1), 0, 1), 1e-12);
		final List<ChartTicks.Tick> ticks = ChartTicks.numericTicks(axis, null);
		assertEquals("1984-07-20", ticks.get(0).getLabel());
		assertEquals("2024-07-07", ticks.get(ticks.size() - 1).getLabel());
	}

	@Test
	void multipleSeriesShareTheDateRangeAndKeepRepeatedDates() {
		final CartesianChart chart = chart("scatter [2024-03-01: 5, 2024-02-28: 1, 2024-02-28: 2]\n"
				+ "line [2024-02-29: 3, 2024-03-02: 4]");
		assertTrue(chart.hasCoordinatePairs());
		final ChartAxis axis = chart.getNumericAxis();
		assertEquals(3.0, axis.getMax() - axis.getMin());
		final ChartSeries scatter = chart.getSeries().get(0);
		assertEquals(Arrays.asList(5.0, 1.0, 2.0), scatter.getValues());
		assertEquals(scatter.getXValues().get(1), scatter.getXValues().get(2));
		final List<ChartTicks.Tick> ticks = ChartTicks.numericTicks(axis, null);
		assertEquals(4, ticks.size());
		assertEquals("2024-02-29", ticks.get(1).getLabel());
	}

	@Test
	void singleDateHasNonzeroRange() {
		final CartesianChart chart = chart("scatter [1969-12-31: 2]");
		final ChartAxis axis = chart.getNumericAxis();
		assertEquals(-2.0, axis.getMin());
		assertEquals(0.0, axis.getMax());
		assertEquals("1969-12-31", ChartTicks.numericTicks(axis, null).get(1).getLabel());
	}

	@Test
	void dateTickSpacingIsInDays() {
		final CartesianChart chart = chart("h-axis spacing 2\nline [1969-12-30: 1, 1970-01-04: 2]");
		final ChartAxis axis = chart.getNumericAxis();
		final List<ChartTicks.Tick> ticks = ChartTicks.numericTicks(axis, chart.getCategoryTickSpacing());
		assertEquals(3, ticks.size());
		assertEquals("1970-01-01", ticks.get(1).getLabel());
		assertEquals("1970-01-03", ticks.get(2).getLabel());
		final ChartAxis longRange = chart("scatter [0001-01-01: 1, 9999-12-31: 2]").getNumericAxis();
		assertTrue(ChartTicks.numericTicks(longRange, 1).size() <= 5);
	}

	@Test
	void dateLabelsOfAShortRangeKeepTheirDistance() {
		assertEquals(Arrays.asList("2024-01-01", "2024-01-03", "2024-01-06", "2024-01-08"),
				labels("scatter [2024-01-01: 1, 2024-01-08: 2]"));
		assertEquals(Arrays.asList("2024-01-01", "2024-01-03", "2024-01-05", "2024-01-07"),
				labels("scatter [2024-01-01: 1, 2024-01-07: 2]"));
	}

	private static List<String> labels(String body) {
		return ChartTicks.numericTicks(chart(body).getNumericAxis(), null).stream().map(ChartTicks.Tick::getLabel)
				.collect(Collectors.toList());
	}

	@Test
	void explicitCategoriesAndNondateKeysKeepTheirExistingMeaning() {
		final CartesianChart explicit = chart("h-axis [2024-03-01, 2024-01-01]\n"
				+ "scatter [2024-01-01: 2, 2024-03-01: 1]");
		assertFalse(explicit.hasCoordinatePairs());
		assertEquals(Arrays.asList("2024-03-01", "2024-01-01"), explicit.getCategories());
		final CartesianChart mixed = chart("scatter [2024-01-01: 1, 2024-02-30: 2]");
		assertFalse(mixed.hasCoordinatePairs());
		assertEquals(Arrays.asList("2024-01-01", "2024-02-30"), mixed.getCategories());
		final CartesianChart bars = chart("bar [2024-01-01: 1, 2024-03-01: 2]");
		assertFalse(bars.hasCoordinatePairs());
	}
}
