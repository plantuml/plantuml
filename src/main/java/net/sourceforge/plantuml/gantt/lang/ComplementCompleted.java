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
package net.sourceforge.plantuml.gantt.lang;

import com.plantuml.ubrex.CaptureLookup;
import com.plantuml.ubrex.builder.UBrexConcat;
import com.plantuml.ubrex.builder.UBrexLeaf;
import com.plantuml.ubrex.builder.UBrexNamed;
import com.plantuml.ubrex.builder.UBrexPart;

import net.sourceforge.plantuml.gantt.Completion;
import net.sourceforge.plantuml.gantt.Failable;
import net.sourceforge.plantuml.gantt.GanttDiagram;
import net.sourceforge.plantuml.utils.NumberParser;

public class ComplementCompleted implements Something<GanttDiagram> {

	@Override
	public UBrexPart toUnicodeBracketedExpressionComplement() {
		return UBrexConcat.build(//
				new UBrexNamed("COMPLEMENT", new UBrexLeaf("〇+〴d")), //
				new UBrexLeaf("〇+〴W complete〇?d")) //
		;
	}

	@Override
	public Failable<Completion> getMe(GanttDiagram diagram, CaptureLookup arg) {
		final String value = arg.findFirstValueByKey("COMPLEMENT");
		final Integer completion = NumberParser.parseIntOrNull(value);
		if (completion == null)
			return Failable.error("Invalid number \"" + value + "\"");
		return Failable.ok(new Completion(completion));
	}

}
