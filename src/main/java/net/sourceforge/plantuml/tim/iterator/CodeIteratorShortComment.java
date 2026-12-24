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
package net.sourceforge.plantuml.tim.iterator;

import java.util.List;

import net.sourceforge.plantuml.regex.Pattern2;
import net.sourceforge.plantuml.teavm.TeaVM;
import net.sourceforge.plantuml.text.StringLocated;
import net.sourceforge.plantuml.text.TLineType;
import net.sourceforge.plantuml.tim.EaterException;

public class CodeIteratorShortComment extends AbstractCodeIterator {

	/**
	 * An EBNF terminal at the start of a line: a closed quote followed by a blank, a comment, an
	 * EBNF symbol or the end of the line. A comment such as {@code ' it's here} does not match.
	 */
	private static final Pattern2 EBNF_TERMINAL = Pattern2
			.cmpile("^[%s]*'([^%s'][^']*|[%s])'[%s]*([-,|;=*(){}\\[\\]].*)?$");

	private final List<StringLocated> logs;
	private final boolean ebnf;

	public CodeIteratorShortComment(CodeIterator source, List<StringLocated> logs, boolean ebnf) {
		super(source);
		this.logs = logs;
		this.ebnf = ebnf;
	}

	private boolean isComment(StringLocated line) {
		return line.getType() == TLineType.COMMENT_SIMPLE
				&& (ebnf == false || EBNF_TERMINAL.matcher(line.getString(), 0).find() == false);
	}

	public StringLocated peek() throws EaterException {
		while (true) {
			final StringLocated result = source.peek();
			if (result == null) {
				return null;
			}
			if (isComment(result)) {
				logs.add(result);
				next();
				continue;
			}
			if (TeaVM.a()) assert result != null && isComment(result) == false;
			return result;
		}
	}
}
