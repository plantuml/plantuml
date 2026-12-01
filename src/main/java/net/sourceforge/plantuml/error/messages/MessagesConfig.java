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

import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * The content of messages.yaml once loaded: the valid rules in file order, the
 * valid messages, and the description of everything that was ignored.
 */
public final class MessagesConfig {

	private final List<MessageRule> rules;
	private final Map<String, MessageDefinition> messages;
	private final List<String> problems;

	MessagesConfig(List<MessageRule> rules, Map<String, MessageDefinition> messages, List<String> problems) {
		this.rules = Collections.unmodifiableList(rules);
		this.messages = Collections.unmodifiableMap(messages);
		this.problems = Collections.unmodifiableList(problems);
	}

	/** The valid rules, in the order of the file. */
	public List<MessageRule> getRules() {
		return rules;
	}

	/** The valid rule with this id, or null. */
	public MessageRule getRule(String id) {
		for (MessageRule rule : rules)
			if (rule.getId().equals(id))
				return rule;

		return null;
	}

	/** The valid messages of the {@code messages} section, by id. */
	public Map<String, MessageDefinition> getMessages() {
		return messages;
	}

	/** One line per element that was ignored, empty when the file is fully valid. */
	public List<String> getProblems() {
		return problems;
	}

}
