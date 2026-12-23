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
 *
 */
package net.sourceforge.plantuml.gantt.solver;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Map.Entry;

import net.sourceforge.plantuml.gantt.PValue;
import net.sourceforge.plantuml.gantt.core.TaskAttribute;
import net.sourceforge.plantuml.gantt.ngm.Load;
import net.sourceforge.plantuml.gantt.ngm.NGMAllocation;
import net.sourceforge.plantuml.gantt.ngm.NGMTask;
import net.sourceforge.plantuml.gantt.time.TimePoint;
import net.sourceforge.plantuml.teavm.TeaVM;

public class Solver {
	private final Map<TaskAttribute, PValue> values = new LinkedHashMap<TaskAttribute, PValue>();

//	public Solver(NGMAllocation allocation) {
//		this.allocation = allocation;
//	}

	public final void setData(TaskAttribute attribute, PValue value) {
//		if (value instanceof TimePoint) {
//			if (value.toString().endsWith("T00:00") == false)
//				throw new IllegalArgumentException(value.toString());
//		}
		final PValue previous = values.remove(attribute);
		// Several constraints on the same start (or on the same end): keep the latest date.
		if (previous != null && (attribute == TaskAttribute.START || attribute == TaskAttribute.END)) {
			final TimePoint previousInstant = (TimePoint) previous;
			if (previousInstant.compareTo((TimePoint) value) > 0)
				value = previous;

		}
		values.put(attribute, value);
		if (values.size() > 2)
			removeFirstElement();

		if (TeaVM.a())
			assert values.size() <= 2;

	}

	public final void forceStart(TimePoint start) {
		values.remove(TaskAttribute.START);
		values.put(TaskAttribute.START, start);
		if (values.size() > 2)
			removeFirstElement();
	}

	private void removeFirstElement() {
		final Iterator<Entry<TaskAttribute, PValue>> it = values.entrySet().iterator();
		it.next();
		it.remove();
	}

	public final PValue getData(NGMAllocation allocation, TaskAttribute attribute) {
		PValue result = values.get(attribute);
		if (result == null) {
			if (attribute == TaskAttribute.END)
				return computeEnd(allocation);

			if (attribute == TaskAttribute.START)
				return computeStart(allocation);

			return Load.of(Duration.ofDays(1));
			// throw new UnsupportedOperationException(attribute.toString());
		}
		return result;
	}

	private TimePoint computeEnd(NGMAllocation allocation) {
		final TimePoint start = (TimePoint) values.get(TaskAttribute.START);
		final Load fullLoad = (Load) values.get(TaskAttribute.LOAD);
		final NGMTask task = NGMTask.withFixedTotalEffort(allocation, start.toLocalDateTime(), fullLoad);
		final LocalDateTime result = task.getEnd();
		return TimePoint.of(result);
	}

	private TimePoint computeStart(NGMAllocation allocation) {
		final TimePoint end = (TimePoint) values.get(TaskAttribute.END);
		final Load fullLoad = (Load) values.get(TaskAttribute.LOAD);
		final NGMTask task = NGMTask.withFixedTotalEffort(allocation, end.toLocalDateTime(), fullLoad);
		task.setEnd(end.toLocalDateTime());
		final LocalDateTime result = task.getStart();
		return TimePoint.of(result);
	}

}
