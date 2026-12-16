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
package net.sourceforge.plantuml.nwdiag.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * A network: a visible bus, and its attachments in declaration order.
 */
public final class NwNetwork extends NwSlot {

	private final String name;
	private String description;
	private String address;
	private String color;
	private boolean fullWidth;
	private boolean alternate;
	private final Map<NwNode, NwAttachment> attachments = new LinkedHashMap<>();

	NwNetwork(int index, String name) {
		super(index);
		this.name = name == null ? "" : name;
	}

	void setAttribute(String key, String value) {
		if ("description".equals(key))
			this.description = value;
		else if ("address".equals(key))
			this.address = value;
		else if ("color".equals(key))
			this.color = value;
		else if ("width".equals(key))
			this.fullWidth = "full".equalsIgnoreCase(value);
		else if ("arrangement".equals(key))
			this.alternate = "alternate".equalsIgnoreCase(value);
	}

	/**
	 * Attaches the node, or gives it the address when it is already attached. An
	 * attachment without address keeps the address given before.
	 */
	void attach(NwNode node, String address) {
		final NwAttachment existing = attachments.get(node);
		if (existing == null)
			attachments.put(node, new NwAttachment(node, address));
		else if (address != null)
			existing.setAddress(address);
	}

	@Override
	public boolean isVisible() {
		return true;
	}

	@Override
	public List<NwNode> getMembers() {
		return Collections.unmodifiableList(new ArrayList<>(attachments.keySet()));
	}

	public List<NwAttachment> getAttachments() {
		return Collections.unmodifiableList(new ArrayList<>(attachments.values()));
	}

	/**
	 * The address written on the link of the node, as given in this network, or
	 * null.
	 */
	public String getAddressOf(NwNode node) {
		final NwAttachment attachment = attachments.get(node);
		if (attachment == null)
			return null;
		return attachment.getAddress();
	}

	/**
	 * The name after {@code network}, possibly empty.
	 */
	public String getName() {
		return name;
	}

	/**
	 * The text written next to the bus: the description, or else the name.
	 */
	public String getLabel() {
		return description == null ? name : description;
	}

	/**
	 * The address of the network itself, written under its label.
	 */
	public String getAddress() {
		return address;
	}

	public String getColor() {
		return color;
	}

	/**
	 * {@code width = full}: the bus goes across the whole diagram.
	 */
	public boolean isFullWidth() {
		return fullWidth;
	}

	/**
	 * {@code arrangement = alternate} (#2038): every other node that is only on this
	 * network sits above the bus instead of below it.
	 */
	public boolean isAlternate() {
		return alternate;
	}

	@Override
	public String toString() {
		return "network " + name;
	}

}
