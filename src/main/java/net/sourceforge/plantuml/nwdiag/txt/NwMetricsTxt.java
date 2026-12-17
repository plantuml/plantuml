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
package net.sourceforge.plantuml.nwdiag.txt;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import net.sourceforge.plantuml.klimt.creole.Display;
import net.sourceforge.plantuml.klimt.geom.XDimension2D;
import net.sourceforge.plantuml.nwdiag.geometry.NwMetrics;
import net.sourceforge.plantuml.nwdiag.model.NwGroup;
import net.sourceforge.plantuml.nwdiag.model.NwNetwork;
import net.sourceforge.plantuml.nwdiag.model.NwNode;
import net.sourceforge.plantuml.skin.Pragma;

/**
 * The metrics of the text output: one cell per character (NWDIAG.md, 4.3). A box is
 * its label plus a border all around, the gaps are a few characters.
 * <p>
 * It also gives the lines of text the renderer writes: sprites
 * ({@code <$sprite>}) and OpenIconic ({@code <&icon>}) have no text, they are left
 * out.
 */
public final class NwMetricsTxt implements NwMetrics {

	private final Pragma pragma;

	public NwMetricsTxt(Pragma pragma) {
		this.pragma = pragma;
	}

	private List<String> lines(String text) {
		final List<String> result = new ArrayList<>();
		if (text == null)
			return result;
		for (CharSequence line : Display.getWithNewlines(pragma, text)) {
			final String s = line.toString().replaceAll("<[$&][^>]*>", "").trim();
			if (s.length() > 0)
				result.add(s);
		}
		return result;
	}

	private static int width(List<String> lines) {
		int result = 0;
		for (String line : lines)
			result = Math.max(result, line.length());
		return result;
	}

	/**
	 * The lines of the label of the node; its name when nothing is left.
	 */
	public List<String> getNodeLines(NwNode node) {
		final List<String> result = lines(node.getLabel());
		if (result.isEmpty())
			return Collections.singletonList(node.getName());
		return result;
	}

	/**
	 * The addresses, one per line: a comma separates them.
	 */
	public List<String> getAddressLines(String address) {
		final List<String> result = new ArrayList<>();
		if (address == null)
			return result;
		for (String part : address.split(","))
			result.addAll(lines(part));
		return result;
	}

	/**
	 * The label of the network, then its own address.
	 */
	public List<String> getNetworkLines(NwNetwork network) {
		final List<String> result = lines(network.getLabel());
		result.addAll(getAddressLines(network.getAddress()));
		return result;
	}

	/**
	 * The label of the group on one line, or null.
	 */
	public String getGroupLabel(NwGroup group) {
		final List<String> lines = lines(group.getDescription());
		if (lines.isEmpty())
			return null;
		return String.join(" ", lines);
	}

	@Override
	public XDimension2D getNodeSize(NwNode node) {
		final List<String> lines = getNodeLines(node);
		return new XDimension2D(width(lines) + 2, lines.size() + 2);
	}

	@Override
	public double getLineOffset(NwNode node) {
		return Math.floor(getNodeSize(node).getWidth() / 2);
	}

	@Override
	public XDimension2D getAddressSize(String address) {
		final List<String> lines = getAddressLines(address);
		return new XDimension2D(width(lines), lines.size());
	}

	@Override
	public XDimension2D getNetworkLabelSize(NwNetwork network) {
		final List<String> lines = getNetworkLines(network);
		return new XDimension2D(width(lines), lines.size());
	}

	@Override
	public double getNetworkLabelTop(NwNetwork network) {
		return 0;
	}

	@Override
	public double getNetworkLabelSpacing() {
		return 0;
	}

	@Override
	public double getGroupLabelWidth(NwGroup group) {
		final String label = getGroupLabel(group);
		return label == null ? 0 : label.length();
	}

	@Override
	public double getMinimalHalfColumn() {
		return 1;
	}

	@Override
	public double getAddressMargin() {
		return 2;
	}

	@Override
	public double getAddressGap() {
		return 1;
	}

	@Override
	public double getLabelGap() {
		return 1;
	}

	@Override
	public double getColumnGap() {
		return 3;
	}

	@Override
	public double getGroupGap() {
		return 6;
	}

	@Override
	public double getGroupPadding() {
		return 2;
	}

	@Override
	public double getGroupLabelMargin() {
		return 6;
	}

	@Override
	public double getGroupLabelInset() {
		return 2;
	}

	@Override
	public double getGroupLabelPadding() {
		return 1;
	}

	// The label is written on the top border
	@Override
	public double getGroupHeader(NwGroup group) {
		return 1;
	}

	@Override
	public double getGroupFooter() {
		return 1;
	}

	@Override
	public double getGroupLabelTop() {
		return 0;
	}

	@Override
	public double getMinimalRoom() {
		return 1;
	}

	@Override
	public double getBusHeight() {
		return 1;
	}

	@Override
	public double getBusOverhang() {
		return 1;
	}

	@Override
	public double getEmptyBusWidth() {
		return 12;
	}

	@Override
	public double getLineWidth() {
		return 1;
	}

}
