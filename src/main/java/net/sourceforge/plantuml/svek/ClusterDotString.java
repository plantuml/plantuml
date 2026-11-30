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
 * Contribution :  Hisashi Miyashita
 *
 *
 */
package net.sourceforge.plantuml.svek;

import java.util.ArrayList;
import java.util.Collection;
import java.util.EnumSet;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import net.sourceforge.plantuml.abel.EntityPosition;
import net.sourceforge.plantuml.core.DiagramType;
import net.sourceforge.plantuml.decoration.symbol.USymbols;
import net.sourceforge.plantuml.dot.GraphvizVersion;
import net.sourceforge.plantuml.klimt.awt.XColor;
import net.sourceforge.plantuml.klimt.font.StringBounder;
import net.sourceforge.plantuml.klimt.geom.Rankdir;
import net.sourceforge.plantuml.klimt.geom.HorizontalAlignment;
import net.sourceforge.plantuml.skin.AlignmentParam;
import net.sourceforge.plantuml.skin.PragmaKey;
import net.sourceforge.plantuml.style.ISkinParam;
import net.sourceforge.plantuml.teavm.TeaVM;
import net.sourceforge.plantuml.utils.MyCollections;

public class ClusterDotString {

	private final Cluster cluster;
	private final ISkinParam skinParam;
	private static final String ID_EE = "ee";

	public ClusterDotString(Cluster cluster, ISkinParam skinParam) {
		this.cluster = cluster;
		this.skinParam = skinParam;
	}

	private boolean isPacked() {
		return cluster.getGroup().isPacked();
	}

	void printInternal(StringBuilder sb, Collection<SvekEdge> lines, StringBounder stringBounder, DotMode dotMode,
			GraphvizVersion graphvizVersion, DiagramType type) {
		if (cluster.diagram.getPragma().isTrue(PragmaKey.KERMOR)) {
			new ClusterDotStringKermor(cluster, skinParam).printInternal(sb, lines, stringBounder, dotMode,
					graphvizVersion, type);
			return;
		}
		final boolean packed = isPacked();

		if (packed) {
			cluster.printCluster1(sb, lines, stringBounder);
			final SvekNode added = cluster.printCluster2(sb, lines, stringBounder, dotMode, graphvizVersion, type);
			return;

		}
		final boolean thereALinkFromOrToGroup2 = isThereALinkFromOrToGroup(lines);
		boolean thereALinkFromOrToGroup1 = thereALinkFromOrToGroup2;
		final boolean useProtectionWhenThereALinkFromOrToGroup = TeaVM.isTeaVM() ? true
				: graphvizVersion.useProtectionWhenThereALinkFromOrToGroup();
		if (useProtectionWhenThereALinkFromOrToGroup == false)
			thereALinkFromOrToGroup1 = false;

		if (thereALinkFromOrToGroup1)
			subgraphClusterNoLabel(sb, "a");

		final Set<EntityPosition> entityPositionsExceptNormal = entityPositionsExceptNormal();
		if (entityPositionsExceptNormal.size() > 0)
			for (SvekEdge line : lines)
				if (line.isLinkFromOrTo(cluster.getGroup()))
					line.setProjectionCluster(cluster);

		boolean protection0 = protection0(type);
		boolean protection1 = protection1(type);
		if (entityPositionsExceptNormal.size() > 0 || useProtectionWhenThereALinkFromOrToGroup == false) {
			protection0 = false;
			protection1 = false;
		}

		if (protection0)
			subgraphClusterNoLabel(sb, "p0");

		sb.append("subgraph " + cluster.getClusterId() + " {");
		sb.append("style=solid;");
		sb.append("color=\"" + XColor.toHexRGBColor(cluster.getColor()) + "\";");

		final String label;
		if (cluster.isLabel()) {
			final StringBuilder sblabel = new StringBuilder("<");
			SvekEdge.appendTable(sblabel, cluster.getTitleAndAttributeWidth(), cluster.getTitleAndAttributeHeight() - 5,
					cluster.getTitleColor());
			sblabel.append(">");
			label = sblabel.toString();
			final HorizontalAlignment align = skinParam.getHorizontalAlignment(AlignmentParam.packageTitleAlignment,
					null, false, null);
			sb.append("labeljust=\"" + align.getGraphVizValue() + "\";");
		} else {
			label = "\"\"";
		}

		if (entityPositionsExceptNormal.size() > 0) {
			printRanks(Cluster.RANK_SOURCE, withPosition(EntityPosition.getInputs()), sb, stringBounder);
			final List<SvekNode> outputs = withPosition(EntityPosition.getOutputs());
			if (PortoutRanking.print(cluster, outputs, sb, stringBounder) == false)
				printRanks(Cluster.RANK_SINK, outputs, sb, stringBounder);
			printSiblingClusterChain(sb, outputs, lines);
			if (hasPort())
				subgraphClusterNoLabel(sb, ID_EE);
			else
				subgraphClusterWithLabel(sb, ID_EE, label);

		} else {
			sb.append("label=" + label + ";");
			SvekUtils.println(sb);
		}

		if (thereALinkFromOrToGroup2)
			sb.append(Cluster.getSpecialPointId(cluster.getGroup()) + " [shape=point,width=.01,label=\"\"];");

		if (thereALinkFromOrToGroup1)
			subgraphClusterNoLabel(sb, "i");

		if (protection1)
			subgraphClusterNoLabel(sb, "p1");

		if (skinParam.useSwimlanes(type)) {
			sb.append("{rank = source; ");
			sb.append(getSourceInPoint(type));
			sb.append(" [shape=point,width=.01,label=\"\"];");
			sb.append(cluster.getMinPoint(type) + "->" + getSourceInPoint(type) + "  [weight=999];");
			sb.append("}");
			SvekUtils.println(sb);
			sb.append("{rank = sink; ");
			sb.append(getSinkInPoint(type));
			sb.append(" [shape=point,width=.01,label=\"\"];");
			sb.append("}");
			sb.append(getSinkInPoint(type) + "->" + cluster.getMaxPoint(type) + "  [weight=999];");
			SvekUtils.println(sb);
		}
		SvekUtils.println(sb);

		// -----------
		cluster.printCluster1(sb, lines, stringBounder);

		final SvekNode added = cluster.printCluster2(sb, lines, stringBounder, dotMode, graphvizVersion, type);
		if (entityPositionsExceptNormal.size() > 0)
			if (hasPort()) {
				sb.append(empty() + " [shape=rect,width=.01,height=.01,label=");
				sb.append(label);
				sb.append("];");
			} else if (added == null) {
				sb.append(empty() + " [shape=point,width=.01,label=\"\"];");
			}
		SvekUtils.println(sb);

		// -----------

		sb.append("}");
		if (protection1)
			sb.append("}");

		if (thereALinkFromOrToGroup1) {
			sb.append("}");
			sb.append("}");
		}
		if (entityPositionsExceptNormal.size() > 0)
			sb.append("}");

		if (protection0)
			sb.append("}");

		SvekUtils.println(sb);
	}

	private String getSourceInPoint(DiagramType type) {
		if (skinParam.useSwimlanes(type))
			return "sourceIn" + cluster.getColor();

		return null;
	}

	private String getSinkInPoint(DiagramType type) {
		if (skinParam.useSwimlanes(type))
			return "sinkIn" + cluster.getColor();

		return null;
	}

	private String empty() {
		// return "empty" + color;
		// We use the same node with one for thereALinkFromOrToGroup2 as an empty
		// because we cannot put a new node in the nested inside of the cluster
		// if thereALinkFromOrToGroup2 is enabled.
		return Cluster.getSpecialPointId(cluster.getGroup());
	}

	private boolean hasPort() {
		for (EntityPosition pos : entityPositionsExceptNormal())
			if (pos.isPort())
				return true;

		return false;
	}

	private Set<EntityPosition> entityPositionsExceptNormal() {
		final Set<EntityPosition> result = EnumSet.<EntityPosition>noneOf(EntityPosition.class);
		for (SvekNode sh : cluster.getNodes())
			if (sh.getEntityPosition() != EntityPosition.NORMAL)
				result.add(sh.getEntityPosition());

		return MyCollections.unmodifiableSet(result);
	}

	private void subgraphClusterNoLabel(StringBuilder sb, String id) {
		subgraphClusterWithLabel(sb, id, "\"\"");
	}

	private void subgraphClusterWithLabel(StringBuilder sb, String id, String label) {
		sb.append("subgraph " + cluster.getClusterId() + id + " {");
		sb.append("label=" + label + ";");
	}

	private void printRanks(String rank, List<? extends SvekNode> entries, StringBuilder sb,
			StringBounder stringBounder) {
		if (entries.size() > 0) {
			sb.append("{rank=" + rank + ";");
			for (SvekNode sh1 : entries)
				sb.append(sh1.getUid() + ";");

			sb.append("}");
			SvekUtils.println(sb);
			for (SvekNode sh2 : entries)
				sh2.appendShape(sb, stringBounder);

			SvekUtils.println(sb);
			if (hasPort()) {
				boolean arrow = false;
				String node = null;
				for (SvekNode sh : entries) {
					if (arrow)
						sb.append("->");

					arrow = true;
					node = sh.getUid();
					sb.append(node);
				}
				if (arrow)
					sb.append(" [arrowhead=none]");

				sb.append(';');
				SvekUtils.println(sb);
				sb.append(node + "->" + empty() + ";");
				SvekUtils.println(sb);
			}
		}
	}

	private List<SvekNode> withPosition(Set<EntityPosition> positions) {
		final List<SvekNode> result = new ArrayList<>();
		for (final Iterator<SvekNode> it = cluster.getNodes().iterator(); it.hasNext();) {
			final SvekNode sh = it.next();
			if (positions.contains(sh.getEntityPosition()))
				result.add(sh);

		}
		return result;
	}

	// Issue #2032, left-to-right mode: two link-free sibling clusters can land
	// in overlapping rank columns and end up as a vertical staircase — graphviz
	// has no same-row constraint, only crossing heuristics, and with no edges
	// between the siblings it stays indifferent (63px top offset, 0% band
	// overlap). A declaration-ordered invisible minlen chain between each
	// sibling's nodes forces strictly ordered columns, which lets the ordering
	// phase place the rows side by side (measured: 8px/100% overlap on
	// graphviz 16, 21px/60% on graphviz 2.43). Skipped for cycle safety when
	// any visible link connects two sibling subtrees, when a visible link runs
	// from one of this cluster's portouts into a subtree (that plus the content
	// edges would close a rank cycle), and outside left-to-right mode (there
	// the chain would stack the children). Smetana mirrors this in
	// CucaDiagramFileMakerSmetana.addSiblingRankingEdges; the kermor printer is
	// untouched here and follows up separately.
	// Master moved its copy into PortoutRanking, which keeps it private; the chain
	// below needs the same test and stays self-contained.
	private static boolean containsPortout(List<SvekNode> entries) {
		for (SvekNode sh : entries)
			if (sh.getEntityPosition() == EntityPosition.PORTOUT)
				return true;

		return false;
	}

	private void printSiblingClusterChain(StringBuilder sb, List<SvekNode> outputs, Collection<SvekEdge> lines) {
		if (skinParam.getRankdir() != Rankdir.LEFT_TO_RIGHT)
			return;

		if (containsPortout(outputs) == false)
			return;

		final List<Cluster> kids = cluster.getChildren();
		if (kids.size() < 2)
			return;

		final List<Set<String>> kidUids = new ArrayList<>();
		for (Cluster kid : kids) {
			final Set<String> uids = new LinkedHashSet<>();
			collectUids(kid, uids);
			kidUids.add(uids);
		}
		if (hasVisibleOutputLinkToKids(outputs, lines, kidUids))
			return;

		for (int i = 0; i < kidUids.size(); i++)
			for (int j = i + 1; j < kidUids.size(); j++)
				if (visibleLinkBetween(kidUids.get(i), kidUids.get(j), lines))
					return;

		for (int i = 0; i + 1 < kids.size(); i++) {
			final Set<String> left = kidUids.get(i);
			final Set<String> right = kidUids.get(i + 1);
			if (left.isEmpty() || right.isEmpty())
				continue;

			for (String l : left)
				for (String r : right) {
					sb.append(l + "->" + r + " [style=invis, minlen=1];");
					SvekUtils.println(sb);
				}
		}
	}

	private void collectUids(Cluster cl, Set<String> out) {
		for (SvekNode sh : cl.getNodes())
			out.add(sh.getUid());

		for (Cluster child : cl.getChildren())
			collectUids(child, out);
	}

	private boolean visibleLinkBetween(Set<String> a, Set<String> b, Collection<SvekEdge> lines) {
		for (SvekEdge line : lines)
			if (line.isInvis() == false && line.isHidden() == false) {
				final String s = line.getStartUidPrefix();
				final String e = line.getEndUidPrefix();
				if ((a.contains(s) && b.contains(e)) || (a.contains(e) && b.contains(s)))
					return true;
			}

		return false;
	}

	private boolean hasVisibleOutputLinkToKids(List<SvekNode> outputs, Collection<SvekEdge> lines,
			List<Set<String>> kidUids) {
		final Set<String> outUids = new LinkedHashSet<>();
		for (SvekNode sh : outputs)
			outUids.add(sh.getUid());

		for (SvekEdge line : lines)
			if (line.isInvis() == false && line.isHidden() == false) {
				final String s = line.getStartUidPrefix();
				final String e = line.getEndUidPrefix();
				if (outUids.contains(s) == false || outUids.contains(e))
					continue;

				for (Set<String> kids : kidUids)
					if (kids.contains(e))
						return true;
			}

		return false;
	}

	private boolean protection0(DiagramType type) {
		if (skinParam.useSwimlanes(type))
			return false;

		return true;
	}

	private boolean protection1(DiagramType type) {
		if (cluster.getGroup().getUSymbol() == USymbols.NODE)
			return true;

		if (skinParam.useSwimlanes(type))
			return false;

		return true;
	}

	private boolean isThereALinkFromOrToGroup(Collection<SvekEdge> lines) {
		for (SvekEdge line : lines)
			if (line.isLinkFromOrTo(cluster.getGroup()))
				return true;

		return false;
	}

}
