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
package net.sourceforge.plantuml.svek;

import static java.nio.charset.StandardCharsets.UTF_8;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import net.sourceforge.plantuml.StringUtils;
import net.sourceforge.plantuml.abel.Entity;
import net.sourceforge.plantuml.core.DiagramType;
import net.sourceforge.plantuml.dot.DotSplines;
import net.sourceforge.plantuml.dot.Graphviz;
import net.sourceforge.plantuml.dot.GraphvizRuntimeEnvironment;
import net.sourceforge.plantuml.dot.GraphvizVersion;
import net.sourceforge.plantuml.dot.ProcessState;
import net.sourceforge.plantuml.klimt.awt.XColor;
import net.sourceforge.plantuml.klimt.font.StringBounder;
import net.sourceforge.plantuml.klimt.geom.Moveable;
import net.sourceforge.plantuml.klimt.geom.Rankdir;
import net.sourceforge.plantuml.klimt.geom.RectangleArea;
import net.sourceforge.plantuml.klimt.geom.XCubicCurve2D;
import net.sourceforge.plantuml.klimt.geom.XPoint2D;
import net.sourceforge.plantuml.security.SFile;
import net.sourceforge.plantuml.skin.PragmaKey;
import net.sourceforge.plantuml.style.ISkinParam;
import net.sourceforge.plantuml.teavm.TeaVM;
import net.sourceforge.plantuml.utils.Position;
import net.sourceforge.plantuml.vizjs.GraphvizJs;
import net.sourceforge.plantuml.vizjs.GraphvizJsRuntimeException;

public final class DotStringFactory implements Moveable {

	private final DiagramType diagramType;
	private final ISkinParam skinParam;
	private final Bibliotekon bibliotekon;
	private final Cluster root;

	public DotStringFactory(Bibliotekon bibliotekon, Cluster root, DiagramType diagramType, ISkinParam skinParam) {
		this.bibliotekon = bibliotekon;
		this.skinParam = skinParam;
		this.diagramType = diagramType;
		this.root = root;
	}

	public Bibliotekon getBibliotekon() {
		return bibliotekon;
	}

	private boolean newrank;

	/**
	 * Asks Graphviz to use its global ranking algorithm ({@code newrank=true}).
	 * <p>
	 * It is only used as a fallback: on some graphs with nested clusters the
	 * default ranking reports "trouble in init_rank" and Graphviz silently drops
	 * edges, and since Graphviz 11 even nodes, from its output.
	 */
	public void setNewrank(boolean newrank) {
		this.newrank = newrank;
	}

	/**
	 * Tells whether the layout has to be done again with {@code newrank=true}:
	 * Graphviz gave nothing back, or left out a node or a visible edge.
	 */
	public boolean needsNewrankRetry(String svg) {
		return svg == null || svg.length() == 0 || isLayoutComplete(svg) == false;
	}

	/**
	 * Tells whether Graphviz laid out every node and every visible edge.
	 */
	public boolean isLayoutComplete(String svg) {
		for (SvekNode node : getBibliotekon().allNodes())
			if (svg.contains("<title>" + node.getUid() + "</title>") == false)
				return false;

		final SvgResult svgResult = new SvgResult(svg, null);
		for (SvekEdge line : getBibliotekon().allLines())
			if (line.isMissingFrom(svgResult))
				return false;

		return true;
	}

	private double getHorizontalDzeta(StringBounder stringBounder) {
		double max = 0;
		for (SvekEdge l : getBibliotekon().allLines()) {
			final double c = l.getHorizontalDzeta(stringBounder);
			if (c > max)
				max = c;

		}
		return max / 10;
	}

	private double getVerticalDzeta(StringBounder stringBounder) {
		double max = 0;
		for (SvekEdge l : getBibliotekon().allLines()) {
			final double c = l.getVerticalDzeta(stringBounder);
			if (c > max)
				max = c;

		}
		if (root.diagram.getPragma().isTrue(PragmaKey.KERMOR))
			return max / 100;
		return max / 10;
	}

	String createDotString(StringBounder stringBounder, DotMode dotMode, String... dotStrings) {
		final StringBuilder sb = new StringBuilder();

		double nodesep = getHorizontalDzeta(stringBounder);
		if (nodesep < getMinNodeSep())
			nodesep = getMinNodeSep();

		if (skinParam.getNodesep() != 0)
			nodesep = skinParam.getNodesep();

		final String nodesepInches = SvekUtils.pixelToInches(nodesep);
		// Log.println("nodesep=" + nodesepInches);
		double ranksep = getVerticalDzeta(stringBounder);
		if (ranksep < getMinRankSep())
			ranksep = getMinRankSep();

		if (skinParam.getRanksep() != 0)
			ranksep = skinParam.getRanksep();

		final String ranksepInches = SvekUtils.pixelToInches(ranksep);
		// Log.println("ranksep=" + ranksepInches);
		sb.append("digraph unix {");
		SvekUtils.println(sb);

		for (String s : dotStrings) {
			if (s.startsWith("ranksep"))
				sb.append("ranksep=" + ranksepInches + ";");
			else if (s.startsWith("nodesep"))
				sb.append("nodesep=" + nodesepInches + ";");
			else
				sb.append(s);

			SvekUtils.println(sb);
		}
		if (newrank) {
			sb.append("newrank=true;");
			SvekUtils.println(sb);
		}
		sb.append("remincross=true;");
		SvekUtils.println(sb);
		sb.append("searchsize=500;");
		SvekUtils.println(sb);
		// if (OptionFlags.USE_COMPOUND) {
		// sb.append("compound=true;");
		// SvekUtils.println(sb);
		// }

		final DotSplines dotSplines = skinParam.getDotSplines();
		if (dotSplines == DotSplines.POLYLINE) {
			sb.append("splines=polyline;");
			SvekUtils.println(sb);
		} else if (dotSplines == DotSplines.ORTHO) {
			sb.append("splines=ortho;");
			sb.append("forcelabels=true;");
			SvekUtils.println(sb);
		}

		if (skinParam.getRankdir() == Rankdir.LEFT_TO_RIGHT) {
			sb.append("rankdir=LR;");
			SvekUtils.println(sb);
		}

		manageMinMaxCluster(sb);

		if (root.diagram.getPragma().isTrue(PragmaKey.KERMOR)) {
			for (SvekEdge line : getBibliotekon().lines0())
				line.appendLine(getGraphvizVersion(), sb, dotMode, dotSplines);
			for (SvekEdge line : getBibliotekon().lines1())
				line.appendLine(getGraphvizVersion(), sb, dotMode, dotSplines);

			root.printCluster3_forKermor(sb, getBibliotekon().allLines(), stringBounder, dotMode, getGraphvizVersion(),
					diagramType);

		} else {
			root.printCluster1(sb, getBibliotekon().allLines(), stringBounder);

			for (SvekEdge line : getBibliotekon().lines0())
				line.appendLine(getGraphvizVersion(), sb, dotMode, dotSplines);

			root.printCluster2(sb, getBibliotekon().allLines(), stringBounder, dotMode, getGraphvizVersion(),
					diagramType);

			for (SvekEdge line : getBibliotekon().lines1())
				line.appendLine(getGraphvizVersion(), sb, dotMode, dotSplines);

		}

		SvekUtils.println(sb);
		sb.append("}");

		return sb.toString();
	}

	private void manageMinMaxCluster(final StringBuilder sb) {
		final List<String> minPointCluster = new ArrayList<>();
		final List<String> maxPointCluster = new ArrayList<>();
		for (Cluster cluster : getBibliotekon().allCluster()) {
			final String minPoint = cluster.getMinPoint(diagramType);
			if (minPoint != null)
				minPointCluster.add(minPoint);

			final String maxPoint = cluster.getMaxPoint(diagramType);
			if (maxPoint != null)
				maxPointCluster.add(maxPoint);

		}
		if (minPointCluster.size() > 0) {
			sb.append("{rank=min;");
			for (String s : minPointCluster) {
				sb.append(s);
				sb.append(" [shape=point,width=.01,label=\"\"]");
				sb.append(";");
			}
			sb.append("}");
			SvekUtils.println(sb);
		}
		if (maxPointCluster.size() > 0) {
			sb.append("{rank=max;");
			for (String s : maxPointCluster) {
				sb.append(s);
				sb.append(" [shape=point,width=.01,label=\"\"]");
				sb.append(";");
			}
			sb.append("}");
			SvekUtils.println(sb);
		}
	}

	private int getMinRankSep() {
		if (diagramType == DiagramType.ACTIVITY) {
			// return 29;
			return 40;
		}
		if (root.diagram.getPragma().isTrue(PragmaKey.KERMOR))
			return 40;
		return 60;
	}

	private int getMinNodeSep() {
		if (diagramType == DiagramType.ACTIVITY) {
			// return 15;
			return 20;
		}
		return 35;
	}

	private GraphvizVersion graphvizVersion;

	/**
	 * Fixes the Graphviz version the DOT text is written for, instead of asking
	 * the dot executable for it: with it, building the DOT text runs nothing.
	 */
	public void setGraphvizVersion(GraphvizVersion graphvizVersion) {
		this.graphvizVersion = graphvizVersion;
	}

	public GraphvizVersion getGraphvizVersion() {
		if (TeaVM.isTeaVM())
			return null;
		else {
			if (graphvizVersion == null)
				graphvizVersion = getGraphvizVersionInternal();

			return graphvizVersion;
		}
	}

	private GraphvizVersion getGraphvizVersionInternal() {
		if (TeaVM.isTeaVM())
			return null;
		else {
			final Graphviz graphviz = GraphvizRuntimeEnvironment.getInstance().create(skinParam, "foo;", "svg");
			if (graphviz instanceof GraphvizJs)
				return GraphvizJs.getGraphvizVersion(false);

			final File f = graphviz.getDotExe();
			return GraphvizRuntimeEnvironment.getInstance().getVersion(f);
		}
	}

	public String getSvg(StringBounder stringBounder, DotMode dotMode, BaseFile basefile, String[] dotOptions)
			throws IOException {
		String dotString = createDotString(stringBounder, dotMode, dotOptions);

		if (TeaVM.isC())
			throw new IOException("Graphviz is not available in the TeaVM C build");

		if (TeaVM.isTeaVM()) {
			// Surface layout-engine failures (e.g. viz-global.js not loaded) as an
			// IOException so GraphvizImageBuilder turns them into a crash report
			// image instead of an uncaught exception escaping the render call.
			// ::revert when JAVA8
			try {
				return net.sourceforge.plantuml.teavm.js.GraphVizEngineJs.renderDotToSvg(dotString);
			} catch (RuntimeException e) {
				throw new IOException(e.getMessage(), e);
			}
			// return null;
			// ::done
		} else {

			if (basefile != null) {
				final SFile f = basefile.getTraceFile("svek.dot");
				SvekUtils.traceString(f, dotString);
			}

			Graphviz graphviz = GraphvizRuntimeEnvironment.getInstance().create(skinParam, dotString, "svg");
			ByteArrayOutputStream baos = new ByteArrayOutputStream();
			try {
				final ProcessState state = graphviz.createFile3(baos);
				baos.close();
				if (state.differs(ProcessState.TERMINATED_OK()))
					throw new IllegalStateException("Timeout4 " + state, state.getCause());

			} catch (GraphvizJsRuntimeException e) {
				System.err.println("GraphvizJsRuntimeException");
				graphvizVersion = GraphvizJs.getGraphvizVersion(true);
				dotString = createDotString(stringBounder, dotMode, dotOptions);
				graphviz = GraphvizRuntimeEnvironment.getInstance().create(skinParam, dotString, "svg");
				baos = new ByteArrayOutputStream();
				final ProcessState state = graphviz.createFile3(baos);
				baos.close();
				if (state.differs(ProcessState.TERMINATED_OK()))
					throw new IllegalStateException("Timeout4 " + state, state.getCause());

			}
			final byte[] result = baos.toByteArray();
			final String s = new String(result, UTF_8);

			if (basefile != null) {
				final SFile f = basefile.getTraceFile("svek.svg");
				SvekUtils.traceString(f, s);
			}

			return s;
		}
	}

	public boolean illegalDotExe() {
		if (TeaVM.isTeaVM())
			return false;
		final Graphviz graphviz = GraphvizRuntimeEnvironment.getInstance().create(skinParam, "svg");
		if (graphviz instanceof GraphvizJs)
			return false;

		final File dotExe = graphviz.getDotExe();
		return dotExe == null || dotExe.isFile() == false || dotExe.canRead() == false;
	}

	public File getDotExe() {
		if (!TeaVM.isTeaVM()) {
			final Graphviz graphviz = GraphvizRuntimeEnvironment.getInstance().create(skinParam, "svg");
			return graphviz.getDotExe();
		} else {
			throw new UnsupportedOperationException("TEAVM777");
		}
	}

	private static final Pattern pGraph = Pattern.compile("(?m)\\<svg\\s+width=\"(\\d+)pt\"\\s+height=\"(\\d+)pt\"");

	public void solve(final String svg) throws IOException, InterruptedException {
		if (svg.length() == 0)
			throw new EmptySvgException();

		final Matcher mGraph = pGraph.matcher(svg);
		if (mGraph.find() == false)
			throw new IllegalStateException();

		final int fullHeight = Integer.parseInt(mGraph.group(2));

		final Point2DFunction move = new YDelta(fullHeight);
		final SvgResult svgResult = new SvgResult(svg, move);
		for (SvekNode node : getBibliotekon().allNodes()) {
			int idx = svg.indexOf("<title>" + node.getUid() + "</title>");
			if (idx == -1)
				throw new IllegalStateException("Graphviz did not lay out node " + node.getUid());
			if (node.getType() == ShapeType.RECTANGLE || node.getType() == ShapeType.RECTANGLE_HTML_FOR_PORTS
					|| node.getType() == ShapeType.RECTANGLE_WITH_CIRCLE_INSIDE || node.getType() == ShapeType.FOLDER
					|| node.getType() == ShapeType.DIAMOND || node.getType() == ShapeType.RECTANGLE_PORT) {
				final List<XPoint2D> points = svgResult.substring(idx).extractList(SvgResult.POINTS_EQUALS);
				final XPoint2D min = SvekUtils.getMinXY(points);
				node.moveDelta(min.getX(), min.getY());
			} else if (node.getType() == ShapeType.ROUND_RECTANGLE) {
				final int idx2 = svg.indexOf("d=\"", idx + 1);
				idx = svg.indexOf("points=\"", idx + 1);
				final List<XPoint2D> points;
				if (idx2 != -1 && (idx == -1 || idx2 < idx)) {
					// GraphViz 2.30
					points = svgResult.substring(idx2).extractList(SvgResult.D_EQUALS);
				} else {
					points = svgResult.substring(idx).extractList(SvgResult.POINTS_EQUALS);
					for (int i = 0; i < 3; i++) {
						idx = svg.indexOf("points=\"", idx + 1);
						points.addAll(svgResult.substring(idx).extractList(SvgResult.POINTS_EQUALS));
					}
				}
				final XPoint2D min = SvekUtils.getMinXY(points);
				node.moveDelta(min.getX(), min.getY());
			} else if (node.getType() == ShapeType.OCTAGON || node.getType() == ShapeType.HEXAGON) {
				idx = svg.indexOf("points=\"", idx + 1);
				final int starting = idx;
				final List<XPoint2D> points = svgResult.substring(starting).extractList(SvgResult.POINTS_EQUALS);
				final XPoint2D min = SvekUtils.getMinXY(points);
				// corner1.manage(minX, minY);
				node.moveDelta(min.getX(), min.getY());
				node.setPolygon(min.getX(), min.getY(), points);
			} else if (node.getType() == ShapeType.CIRCLE || node.getType() == ShapeType.OVAL) {
				final double cx = SvekUtils.getValue(svg, idx, "cx");
				final double cy = SvekUtils.getValue(svg, idx, "cy") + fullHeight;
				final double rx = SvekUtils.getValue(svg, idx, "rx");
				final double ry = SvekUtils.getValue(svg, idx, "ry");
				node.moveDelta(cx - rx, cy - ry);
			} else {
				throw new IllegalStateException(node.getType().toString() + " " + node.getUid());
			}
		}

		for (Cluster cluster : getBibliotekon().allCluster()) {
			if (cluster.getGroup().isPacked())
				continue;

			int idx = getClusterIndex(svg, cluster.getColor());
			final int starting = idx;
			final List<XPoint2D> points = svgResult.substring(starting).extractList(SvgResult.POINTS_EQUALS);
			final XPoint2D min = SvekUtils.getMinXY(points);
			final XPoint2D max = SvekUtils.getMaxXY(points);
			cluster.setPosition(min, max);

			if (cluster.getTitleAndAttributeWidth() == 0 || cluster.getTitleAndAttributeHeight() == 0)
				continue;

			idx = getClusterIndex(svg, cluster.getTitleColor());
			final List<XPoint2D> pointsTitle = svgResult.substring(idx).extractList(SvgResult.POINTS_EQUALS);
			cluster.setTitlePosition(SvekUtils.getMinXY(pointsTitle));

			if (root.diagram.getPragma().isTrue(PragmaKey.KERMOR)) {
				if (cluster.getGroup().getNotes(Position.TOP).size() > 0) {
					final List<XPoint2D> noteUp = svgResult.substring(getClusterIndex(svg, cluster.getColorNoteTop()))
							.extractList(SvgResult.POINTS_EQUALS);
					cluster.setNoteTopPosition(SvekUtils.getMinXY(noteUp));
				}
				if (cluster.getGroup().getNotes(Position.BOTTOM).size() > 0) {
					final List<XPoint2D> noteBottom = svgResult
							.substring(getClusterIndex(svg, cluster.getColorNoteBottom()))
							.extractList(SvgResult.POINTS_EQUALS);
					cluster.setNoteBottomPosition(SvekUtils.getMinXY(noteBottom));
				}
			}
		}

		for (SvekEdge line : getBibliotekon().allLines())
			line.solveLine(svgResult);

		// Align edges at label nodes for orthogonal routing
		if (skinParam.getDotSplines() == DotSplines.ORTHO) {
			alignEdgesAtLabelNodes();

			// Entry/exit points: done last, on the final paths, so a jog added
			// next to a point can keep clear of every node and label.
			final List<RectangleArea> labels = new ArrayList<>();
			for (SvekEdge line : getBibliotekon().allLines())
				labels.addAll(line.getLabelAreas());
			for (SvekEdge line : getBibliotekon().allLines())
				line.alignOnBorderPoints(getBibliotekon().allNodes(), labels, getBibliotekon().allLines());

			// Then every other end touching a state, so it leaves the state at
			// right angles rather than along its side.
			final List<RectangleArea> frames = new ArrayList<>();
			for (Cluster cluster : getBibliotekon().allCluster())
				if (cluster.getRectangleArea() != null)
					frames.add(cluster.getRectangleArea());
			for (SvekEdge line : getBibliotekon().allLines())
				line.alignStems(getBibliotekon().allNodes(), labels, frames, getBibliotekon().allLines());
		}

		for (SvekEdge line : getBibliotekon().allLines())
			line.manageCollision(getBibliotekon().allNodes());

	}

	/**
	 * Insert horizontal corners in orthogonal edges to align them through label
	 * node centers. This handles the case where edges entering and leaving a label
	 * node are horizontally misaligned.
	 */
	private void alignEdgesAtLabelNodes() {
		// Find all nodes that are edge labels (typically named "transition_...")
		final List<SvekNode> labelNodes = new ArrayList<>();
		for (SvekNode node : getBibliotekon().allNodes()) {
			final Entity entity = getBibliotekon().getLeaf(node);
			if (entity != null && entity.getName() != null && entity.getName().startsWith("transition_")) {
				labelNodes.add(node);
			}
		}

		// For each label node, find edges connecting through it and align them
		for (SvekNode labelNode : labelNodes) {
			alignEdgesThroughLabel(labelNode);
		}
	}

	/**
	 * Align edges that pass through a specific label node
	 */
	private void alignEdgesThroughLabel(SvekNode labelNode) {
		// Find edges coming into and out of this label node
		final Entity labelEntity = getBibliotekon().getLeaf(labelNode);
		if (labelEntity == null)
			return;

		// Get all edges connected to this label node
		final List<SvekEdge> connectedEdges = getBibliotekon().getAllLineConnectedTo(labelEntity);
		if (connectedEdges.size() != 2)
			return; // We need exactly 2 edges (one in, one out)

		// Determine which edge is incoming and which is outgoing
		final SvekEdge edge0 = connectedEdges.get(0);
		final SvekEdge edge1 = connectedEdges.get(1);

		if (edge0.getDotPath() == null || edge1.getDotPath() == null)
			return;

		// The edge whose endpoint is above the label is incoming (ends at label)
		// The edge whose startpoint is below the label is outgoing (starts from label)
		final double labelCenterY = labelNode.getMinY() + labelNode.getHeight() / 2.0;
		final double edge0EndY = edge0.getDotPath().getEndPoint().getY();
		final double edge0StartY = edge0.getDotPath().getStartPoint().getY();

		SvekEdge edgeIn, edgeOut;
		// If edge0 ends near the label (incoming to label), then edge1 starts from
		// label (outgoing)
		if (Math.abs(edge0EndY - labelCenterY) < Math.abs(edge0StartY - labelCenterY)) {
			edgeIn = edge0;
			edgeOut = edge1;
		} else {
			edgeIn = edge1;
			edgeOut = edge0;
		}

		insertCornersForAlignment(edgeIn, edgeOut, labelNode);
	}

	/**
	 * Insert horizontal corners in edges to align them at the label node center.
	 * This creates new paths with straight line segments and right-angle corners.
	 */
	private void insertCornersForAlignment(SvekEdge edgeIn, SvekEdge edgeOut, SvekNode labelNode) {
		final net.sourceforge.plantuml.klimt.shape.DotPath pathIn = edgeIn.getDotPath();
		final net.sourceforge.plantuml.klimt.shape.DotPath pathOut = edgeOut.getDotPath();

		if (pathIn == null || pathOut == null)
			return;

		// Get the label node center position
		final double labelCenterX = labelNode.getMinX() + labelNode.getWidth() / 2.0;
		final double labelCenterY = labelNode.getMinY() + labelNode.getHeight() / 2.0;

		// Get edge endpoints
		final XPoint2D inStart = pathIn.getStartPoint();
		final XPoint2D inEnd = pathIn.getEndPoint();
		final XPoint2D outStart = pathOut.getStartPoint();
		final XPoint2D outEnd = pathOut.getEndPoint();

		// Check if edges are misaligned horizontally
		final double xDiff = Math.abs(inEnd.getX() - outStart.getX());
		if (xDiff < 5.0) // Already aligned
			return;

		// Check if they connect through this label (vertically adjacent)
		final double yGap = Math.abs(inEnd.getY() - outStart.getY());
		if (yGap > 30.0) // Not connected through this label
			return;

		// Graphviz may leave or reach the label from its left or right side, at
		// mid-height: move the incoming end onto the top or bottom border facing
		// where the edge comes from, so the realigned stem does not run through the
		// label text.
		final XPoint2D inEndAligned = new XPoint2D(inEnd.getX(), labelBorderY(labelNode, inStart));

		// Rebuild incoming edge with corner to align at label center
		final net.sourceforge.plantuml.klimt.shape.DotPath newPathIn = rebuildPathWithCorner(inStart, inEndAligned,
				labelCenterX, jogY(inEndAligned.getY(), inStart.getY()), true);
		if (newPathIn != null) {
			edgeIn.replaceDotPath(newPathIn);
		}

		// When the edge runs through the label, from one side to the other, the
		// outgoing end goes on the opposite border. A loop, back to the side it came
		// from, leaves the label from its left or right side instead, so it neither
		// runs along the incoming stem nor through the text.
		final boolean through = (inStart.getY() < labelCenterY) != (outEnd.getY() < labelCenterY);
		final net.sourceforge.plantuml.klimt.shape.DotPath newPathOut;
		if (through) {
			final XPoint2D outStartAligned = new XPoint2D(outStart.getX(), labelBorderY(labelNode, outEnd));
			newPathOut = rebuildPathWithCorner(outStartAligned, outEnd, labelCenterX,
					jogY(outStartAligned.getY(), outEnd.getY()), false);
		} else {
			newPathOut = rebuildLoopFromLabelSide(pathOut, labelNode);
		}
		if (newPathOut != null) {
			edgeOut.replaceDotPath(newPathOut);
		}
	}

	/**
	 * Rebuild the outgoing path of a loop so it leaves the label horizontally,
	 * from the side facing its end, at mid-height, and reaches its end along the
	 * same axis as the original last segment, so it stays perpendicular to the
	 * border of the target. Returns null when no such route is found.
	 */
	private net.sourceforge.plantuml.klimt.shape.DotPath rebuildLoopFromLabelSide(
			net.sourceforge.plantuml.klimt.shape.DotPath pathOut, SvekNode labelNode) {
		final XPoint2D end = pathOut.getEndPoint();
		final List<XCubicCurve2D> beziers = pathOut.getBeziers();
		final XCubicCurve2D last = beziers.get(beziers.size() - 1);
		final boolean verticalEnd = Math.abs(last.x1 - last.x2) < Math.abs(last.y1 - last.y2);

		final double minX = labelNode.getMinX();
		final double maxX = minX + labelNode.getWidth();
		final double centerX = minX + labelNode.getWidth() / 2.0;
		final double minY = labelNode.getMinY();
		final double maxY = minY + labelNode.getHeight();
		final double centerY = minY + labelNode.getHeight() / 2.0;

		final boolean left = end.getX() < centerX;
		final double sideX = left ? minX : maxX;
		final double outward = left ? -1 : 1;
		final double laneX = sideX + outward * LOOP_LANE;
		// Is the end beyond the lane, on the side the loop leaves from?
		final boolean endOutside = (end.getX() - laneX) * outward >= 0;

		final List<XPoint2D> points = new ArrayList<>();
		points.add(new XPoint2D(sideX, centerY));
		if (verticalEnd) {
			if (endOutside) {
				points.add(new XPoint2D(end.getX(), centerY));
			} else {
				final SvekNode target = nodeAt(end, labelNode);
				if (target != null && laneX > target.getMinX() + LOOP_CORNER
						&& laneX < target.getMinX() + target.getWidth() - LOOP_CORNER) {
					// Move the end along the border of the target, onto the lane.
					points.add(new XPoint2D(laneX, centerY));
					points.add(new XPoint2D(laneX, end.getY()));
					return polyline(points);
				}
				final double borderY = end.getY() < centerY ? minY : maxY;
				final double middleY = (borderY + end.getY()) / 2.0;
				points.add(new XPoint2D(laneX, centerY));
				points.add(new XPoint2D(laneX, middleY));
				points.add(new XPoint2D(end.getX(), middleY));
			}
		} else {
			if (endOutside == false)
				return null;
			final double middleX = (sideX + end.getX()) / 2.0;
			points.add(new XPoint2D(middleX, centerY));
			points.add(new XPoint2D(middleX, end.getY()));
		}
		points.add(end);
		return polyline(points);
	}

	/** Gap between a label and the lane a loop leaving its side turns into. */
	private static final double LOOP_LANE = 8;

	/** Room kept from the rounded corners of the state a loop goes back to. */
	private static final double LOOP_CORNER = 15;

	/** The node, other than {@code except}, whose border {@code pt} is on. */
	private SvekNode nodeAt(XPoint2D pt, SvekNode except) {
		final double touch = 1.0;
		for (SvekNode node : getBibliotekon().allNodes()) {
			if (node == except)
				continue;
			final double minX = node.getMinX();
			final double minY = node.getMinY();
			if (pt.getX() >= minX - touch && pt.getX() <= minX + node.getWidth() + touch && pt.getY() >= minY - touch
					&& pt.getY() <= minY + node.getHeight() + touch)
				return node;
		}
		return null;
	}

	private static net.sourceforge.plantuml.klimt.shape.DotPath polyline(List<XPoint2D> points) {
		final List<XCubicCurve2D> beziers = new ArrayList<>();
		for (int i = 0; i + 1 < points.size(); i++) {
			final XPoint2D a = points.get(i);
			final XPoint2D b = points.get(i + 1);
			if (a.distance(b) < 0.01)
				continue;
			beziers.add(new XCubicCurve2D(a.getX(), a.getY(), a.getX(), a.getY(), b.getX(), b.getY(), b.getX(),
					b.getY()));
		}
		return net.sourceforge.plantuml.klimt.shape.DotPath.fromBeziers(beziers);
	}

	/**
	 * The Y of the top or bottom border of the label, whichever faces
	 * {@code other}.
	 */
	private static double labelBorderY(SvekNode labelNode, XPoint2D other) {
		final double centerY = labelNode.getMinY() + labelNode.getHeight() / 2.0;
		if (other.getY() < centerY)
			return labelNode.getMinY();
		return labelNode.getMinY() + labelNode.getHeight();
	}

	/**
	 * The Y of the horizontal jog of a rebuilt path: {@code JOG} away from the
	 * label border {@code fromY}, towards {@code toY}, but no further than half
	 * way so the jog cannot overshoot the other end.
	 */
	private static double jogY(double fromY, double toY) {
		final double jog = Math.min(JOG, Math.abs(toY - fromY) / 2.0);
		if (toY < fromY)
			return fromY - jog;
		return fromY + jog;
	}

	private static final double JOG = 20;

	/**
	 * Rebuild a path with a horizontal corner to route through the target X
	 * coordinate. Creates straight line segments: start -> corner1 -> corner2 ->
	 * end The horizontal segment is placed at the start/end Y coordinate to avoid
	 * obscuring the label.
	 */
	private net.sourceforge.plantuml.klimt.shape.DotPath rebuildPathWithCorner(XPoint2D start, XPoint2D end,
			double targetX, double horizontalY, boolean isIncoming) {

		final double startX = start.getX();
		final double startY = start.getY();
		final double endX = end.getX();
		final double endY = end.getY();

		// Check if we need to add a corner
		if (Math.abs(startX - targetX) < 1.0 && Math.abs(endX - targetX) < 1.0) {
			return null; // Already aligned, no change needed
		}

		// Create path with vertical alignment at targetX
		// Pattern for incoming: start → vertical → horizontal → vertical (aligned at
		// targetX) → end
		// Pattern for outgoing: start → vertical (aligned at targetX) → horizontal →
		// vertical → end
		final List<XCubicCurve2D> beziers = new ArrayList<>();

		if (isIncoming) {
			// Incoming edge: vertical → horizontal → vertical (aligned at targetX)
			// Segment 1: vertical from start down to horizontal routing level
			beziers.add(new XCubicCurve2D(startX, startY, startX, startY, startX, horizontalY, startX, horizontalY));

			// Segment 2: horizontal jog from startX to targetX
			beziers.add(new XCubicCurve2D(startX, horizontalY, startX, horizontalY, targetX, horizontalY, targetX,
					horizontalY));

			// Segment 3: vertical aligned segment at targetX down to endY (path ends at
			// targetX)
			beziers.add(new XCubicCurve2D(targetX, horizontalY, targetX, horizontalY, targetX, endY, targetX, endY));

		} else {
			// Outgoing edge: vertical (aligned at targetX) → horizontal → vertical
			// Segment 1: vertical aligned segment at targetX from startY (path starts at
			// targetX)
			beziers.add(
					new XCubicCurve2D(targetX, startY, targetX, startY, targetX, horizontalY, targetX, horizontalY));

			// Segment 2: horizontal jog from targetX to endX
			beziers.add(new XCubicCurve2D(targetX, horizontalY, targetX, horizontalY, endX, horizontalY, endX,
					horizontalY));

			// Segment 3: vertical down to actual end point
			beziers.add(new XCubicCurve2D(endX, horizontalY, endX, horizontalY, endX, endY, endX, endY));
		}

		return net.sourceforge.plantuml.klimt.shape.DotPath.fromBeziers(beziers);
	}

	private int getClusterIndex(final String svg, int colorInt) {
		final String colorString = StringUtils.goLowerCase(XColor.toHexRGBColor(colorInt));
		final String keyTitle1 = "=\"" + colorString + "\"";
		int idx = svg.indexOf(keyTitle1);
		if (idx == -1) {
			final String keyTitle2 = "stroke:" + colorString + ";";
			idx = svg.indexOf(keyTitle2);
		}
		if (idx == -1)
			throw new IllegalStateException("Cannot find color " + colorString);

		return idx;
	}

	public void moveDelta(double deltaX, double deltaY) {
		for (SvekNode sh : getBibliotekon().allNodes())
			sh.moveDelta(deltaX, deltaY);

		for (SvekEdge line : getBibliotekon().allLines())
			line.moveDelta(deltaX, deltaY);

		for (Cluster cl : getBibliotekon().allCluster())
			cl.moveDelta(deltaX, deltaY);

	}

}
