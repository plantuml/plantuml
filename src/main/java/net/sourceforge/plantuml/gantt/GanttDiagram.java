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
package net.sourceforge.plantuml.gantt;

import java.io.IOException;
import java.io.OutputStream;
import java.time.DayOfWeek;
import java.time.Duration;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import net.sourceforge.plantuml.FileFormat;
import net.sourceforge.plantuml.FileFormatOption;
import net.sourceforge.plantuml.TitledDiagram;
import net.sourceforge.plantuml.api.ImageDataSimple;
import net.sourceforge.plantuml.asciiverse.ATable;
import net.sourceforge.plantuml.asciiverse.InfinitePlan;
import net.sourceforge.plantuml.command.CommandExecutionResult;
import net.sourceforge.plantuml.core.DiagramDescription;
import net.sourceforge.plantuml.core.DiagramType;
import net.sourceforge.plantuml.core.ImageData;
import net.sourceforge.plantuml.core.UmlSource;
import net.sourceforge.plantuml.gantt.core.Moment;
import net.sourceforge.plantuml.gantt.core.MomentImpl;
import net.sourceforge.plantuml.gantt.core.PrintScale;
import net.sourceforge.plantuml.gantt.core.Resource;
import net.sourceforge.plantuml.gantt.core.Task;
import net.sourceforge.plantuml.gantt.core.TaskAttribute;
import net.sourceforge.plantuml.gantt.core.TaskCode;
import net.sourceforge.plantuml.gantt.core.TaskGroup;
import net.sourceforge.plantuml.gantt.core.TaskImpl;
import net.sourceforge.plantuml.gantt.core.TaskInstant;
import net.sourceforge.plantuml.gantt.core.TaskSeparator;
import net.sourceforge.plantuml.gantt.core.TimeRange;
import net.sourceforge.plantuml.gantt.data.DayCalendarData;
import net.sourceforge.plantuml.gantt.data.DisplayConfigData;
import net.sourceforge.plantuml.gantt.data.GanttModelData;
import net.sourceforge.plantuml.gantt.data.TaskDrawRegistryData;
import net.sourceforge.plantuml.gantt.data.TimeBoundsData;
import net.sourceforge.plantuml.gantt.data.TimeScaleConfigData;
import net.sourceforge.plantuml.gantt.data.TimelineStyleData;
import net.sourceforge.plantuml.gantt.data.WeekConfigData;
import net.sourceforge.plantuml.gantt.draw.TaskDrawRegular;
import net.sourceforge.plantuml.gantt.draw.WeeklyHeaderStrategy;
import net.sourceforge.plantuml.gantt.draw.header.TimeHeader;
import net.sourceforge.plantuml.gantt.draw.header.TimeHeaderFactory;
import net.sourceforge.plantuml.gantt.lang.CenterBorderColor;
import net.sourceforge.plantuml.gantt.ngm.math.PiecewiseConstant;
import net.sourceforge.plantuml.gantt.solver.ImpossibleSolvingException;
import net.sourceforge.plantuml.gantt.time.TimePoint;
import net.sourceforge.plantuml.gantt.time.WeekNumberStrategy;
import net.sourceforge.plantuml.klimt.color.HColor;
import net.sourceforge.plantuml.klimt.color.HColorSet;
import net.sourceforge.plantuml.klimt.color.HColors;
import net.sourceforge.plantuml.klimt.creole.Display;
import net.sourceforge.plantuml.klimt.font.StringBounder;
import net.sourceforge.plantuml.klimt.shape.TextBlock;
import net.sourceforge.plantuml.preproc.PreprocessingArtifact;
import net.sourceforge.plantuml.stereo.Stereotype;
import net.sourceforge.plantuml.style.ClockwiseTopRightBottomLeft;
import net.sourceforge.plantuml.style.SName;
import net.sourceforge.plantuml.style.Style;
import net.sourceforge.plantuml.style.StyleQueries;
import net.sourceforge.plantuml.utils.MyCollections;
import net.sourceforge.plantuml.utils.NumberParser;

public class GanttDiagram extends TitledDiagram implements GanttStyle {

	// ------------------------------------------------------------------------
	// model / prepared state
	// ------------------------------------------------------------------------
	private final GanttModelData modelData = new GanttModelData();
	private final TimeBoundsData timeBounds = new TimeBoundsData();
	private final TimeScaleConfigData scaleConfig = new TimeScaleConfigData();
	private final WeekConfigData weekConfig = new WeekConfigData();
	private final DayCalendarData dayCalendar = new DayCalendarData();
	private final DisplayConfigData displayConfig = new DisplayConfigData();
	private final TaskDrawRegistryData drawRegistry = new TaskDrawRegistryData();
	private final TimelineStyleData timelineStyle;

	// ------------------------------------------------------------------------
	// diagram configuration (styling / options)
	// ------------------------------------------------------------------------

	private TimePoint today;

	private int defaultCompletion = 100;

	// ------------------------------------------------------------------------
	// parsing / "current" pointers (stateful command interpretation)
	// ------------------------------------------------------------------------
	private Task it;
	private Resource they;
	private TaskGroup currentGroup = null;

	// ------------------------------------------------------------------------
	// constants / patterns
	// ------------------------------------------------------------------------
	private static final Pattern RESOURCE_ASSIGNMENT_PATTERN = Pattern.compile("([^:]+)(:(\\d+))?");

	public CommandExecutionResult changeLanguage(String lang) {
		this.weekConfig.setLocale(new Locale(lang));
		return CommandExecutionResult.ok();
	}

	public DiagramDescription getDescription() {
		return new DiagramDescription("(Gantt)");
	}

	public void setWeekNumberStrategy(DayOfWeek firstDayOfWeek, int minimalDaysInFirstWeek) {
		this.weekConfig.setWeekNumberStrategy(new WeekNumberStrategy(firstDayOfWeek, minimalDaysInFirstWeek));
	}

	public GanttDiagram(UmlSource source, PreprocessingArtifact preprocessing) {
		super(source, DiagramType.GANTT, null, preprocessing);
		this.timelineStyle = new TimelineStyleData(getSkinParam(), this, HColorSet.instance());
	}

	public final int getDpi(FileFormatOption fileFormatOption) {
		return 96;
	}

	public void setPrintScale(PrintScale printScale) {
		this.scaleConfig.setPrintScale(printScale);
	}

	public void setFactorScale(double factorScale) {
		this.scaleConfig.setFactorScale(factorScale);
	}

	@Override
	public String checkFinalError() {
		try {
			initMinMax();
			if (timeBounds.durationInDays() > 365 * 20)
				return "Gantt diagrams cannot last more than 20 years";
		} catch (ImpossibleSolvingException ex) {
			return ex.getMessage();
		}
		return null;
	}

	@Override
	public TextBlock getTextBlock(int num, FileFormatOption fileFormatOption) {
		final StringBounder stringBounder = fileFormatOption.getDefaultStringBounder(getSkinParam(), getPragma());
		if (this.timeBounds.getPrintStart() == null) {
			initMinMax();
		} else {
			this.timeBounds.setMinDay(this.timeBounds.getPrintStart());
			this.timeBounds.setMaxDay(this.timeBounds.getPrintEnd());
		}
		final TimeHeaderFactory factory = new TimeHeaderFactory(this.weekConfig, this.dayCalendar, this.timeBounds,
				this.scaleConfig, this.timelineStyle);

		final TimeHeader timeHeader = factory.createTimeHeader();

		return new GanttDiagramMainBlock(this.timeBounds, this.modelData, this.drawRegistry, this.displayConfig,
				this.timelineStyle, this, timeHeader, this.weekConfig.getLocale(), stringBounder);
	}

	private void initMinMax() {
		timeBounds.initMinMax(modelData, dayCalendar);
	}

	@Override
	public final Style getStyle(SName param) {
		return getCurrentStyleBuilder().getMergedStyle(StyleQueries.GANTTDIAG.add(param));
	}

	@Override
	public final Style getStyle(SName param1, SName param2) {
		return getCurrentStyleBuilder().getMergedStyle(StyleQueries.GANTTDIAG.addSNames(param1, param2));
	}

	public void closeDayOfWeek(DayOfWeek day, String task) {
		this.dayCalendar.getOpenClose().close(day);
	}

	public void openDayOfWeek(DayOfWeek day, String task) {
		if (task.length() == 0)
			this.dayCalendar.getOpenClose().open(day);
		else
			this.dayCalendar.getOpenCloseForTask(task).open(day);
	}

	public void closeDayAsDate(LocalDate day, String task) {
		if (task.length() == 0)
			this.dayCalendar.getOpenClose().close(day);
		else
			this.dayCalendar.getOpenCloseForTask(task).close(day);

	}

	public void openDayAsDate(LocalDate day, String task) {
		if (task.length() == 0)
			this.dayCalendar.getOpenClose().open(day);
		else
			this.dayCalendar.getOpenCloseForTask(task).open(day);

	}

	public TimePoint getThenDate() {
		TimePoint result = TimePoint.ofStartOfDay(this.timeBounds.getMinDay());
		for (TimePoint d : this.dayCalendar.getColorDays())
			if (d.compareTo(result) > 0)
				result = d;

		for (TimePoint d : this.dayCalendar.getNameDays().keySet())
			if (d.compareTo(result) > 0)
				result = d;

		return result;
	}

	public Task getExistingTask(String id) {
		final TaskCode code = TaskCode.fromId(Objects.requireNonNull(id));
		return this.modelData.getTask(code);
	}

	public GanttConstraint forceTaskOrder(Task task1, Task task2) {
		final TaskInstant end1 = new TaskInstant(task1, TaskAttribute.END);
		task2.setStart(end1.getInstantPrecise());
		final GanttConstraint result = new GanttConstraint(this.getIHtmlColorSet(),
				getSkinParam().getCurrentStyleBuilder(), end1, new TaskInstant(task2, TaskAttribute.START));
		addContraint(result);
		return result;
	}

	public boolean isStartAfterEndOfAnotherTask(Task task) {
		for (GanttConstraint constraint : this.modelData.getConstraints())
			if (constraint.isEndToStartOf(task))
				return true;

		return false;
	}

	public Task getOrCreateTask(TaskCode code, boolean linkedToPrevious) {
		Task result = this.modelData.getTask(Objects.requireNonNull(code));
		if (result == null) {
			Task previous = null;
			if (linkedToPrevious)
				previous = getLastCreatedTask();

			result = new TaskImpl(this, getSkinParam().getCurrentStyleBuilder(), code,
					TimePoint.ofStartOfDay(this.timeBounds.getMinDay()), defaultCompletion);
			if (currentGroup != null)
				currentGroup.addTask(result);

			this.modelData.putTask(code, result);

			if (previous != null)
				forceTaskOrder(previous, result);

		}
		return result;
	}

	public PiecewiseConstant getLoadPlanableForTask(String taskId) {
		return this.dayCalendar.getOpenClose().mutateMe(this.dayCalendar.getOpenCloseForTask(taskId))
				.asPiecewiseConstant();
	}

	private Task getLastCreatedTask() {
		final List<Task> all = new ArrayList<>(this.modelData.getTasks());
		for (int i = all.size() - 1; i >= 0; i--)
			if (all.get(i) instanceof TaskImpl)
				return all.get(i);

		return null;
	}

	public void addSeparator(String comment) {
		TaskSeparator separator = new TaskSeparator(getSkinParam().getCurrentStyleBuilder(), comment,
				this.modelData.getTasks().size());
		this.modelData.putTask(separator.getCode(), separator);
	}

	public CommandExecutionResult addGroup(TaskCode code) {
		TaskGroup group = new TaskGroup(this.currentGroup, getSkinParam().getCurrentStyleBuilder(), code);

		if (this.currentGroup != null)
			this.currentGroup.addTask(group);

		this.currentGroup = group;
		this.modelData.putTask(group.getCode(), group);
		return CommandExecutionResult.ok();
	}

	public CommandExecutionResult endGroup() {
		if (this.currentGroup == null)
			return CommandExecutionResult.error("No group to be closed");

		this.currentGroup = this.currentGroup.getParent();

		return CommandExecutionResult.ok();
	}

	public void addContraint(GanttConstraint constraint) {
		this.modelData.addConstraint(constraint);
	}

	public CommandExecutionResult updateStartingPoint(LocalDate start) {
		if (this.modelData.getTasks().size() > 0)
			return CommandExecutionResult.error("Starting point must be set before task definition");

		this.timeBounds.setMinDay(start);
		return CommandExecutionResult.ok();
	}

	public LocalDate getMinDay() {
		return this.timeBounds.getMinDay();
	}

	public LocalDate getMaxDay() {
		initMinMax();
		return this.timeBounds.getMaxDay();
	}

	public TimePoint getMinTimePoint() {
		return TimePoint.ofStartOfDay(this.timeBounds.getMinDay());
	}

	public TimePoint getMaxTimePoint() {
		initMinMax();
		return TimePoint.ofStartOfDay(this.timeBounds.getMaxDay());
	}

	public int daysInWeek() {
		return this.dayCalendar.getOpenClose().daysInWeek();
	}

	public int daysInMonth() {
		return 30;
	}

	public boolean isOpen(LocalDate day) {
		return this.dayCalendar.isOpen(day);
	}

	public boolean affectResource(Task result, String description) {
		final Matcher m = RESOURCE_ASSIGNMENT_PATTERN.matcher(description);
		if (m.find() == false)
			throw new IllegalArgumentException();

		final Resource resource = getResource(m.group(1));
		int percentage = 100;
		if (m.group(3) != null)
			// -1 when too large for an int: a bad argument, as 0
			percentage = NumberParser.parseInt(m.group(3), -1);

		if (percentage == 0 || percentage == -1)
			return false;

		result.addResource(resource, percentage);
		return true;
	}

	public Resource getResource(String resourceName) {
		Resource resource = this.modelData.getResource(resourceName);
		if (resource == null)
			resource = new Resource(resourceName);

		this.modelData.putResource(resourceName, resource);
		return resource;
	}

	public Moment getExistingMoment(String id) {
		Moment result = getExistingTask(id);
		if (result == null) {
			TimePoint start = null;
			TimePoint end = null;
			for (Map.Entry<TimePoint, String> ent : this.dayCalendar.getNameDays().entrySet()) {
				if (ent.getValue().equalsIgnoreCase(id) == false)
					continue;

				start = min(start, ent.getKey());
				end = max(end, ent.getKey());
			}
			if (start != null)
				result = new MomentImpl(start, end.increment());

		}
		return result;
	}

	private TimePoint min(TimePoint d1, TimePoint d2) {
		if (d1 == null)
			return d2;

		if (d1.compareTo(d2) > 0)
			return d2;

		return d1;
	}

	private TimePoint max(TimePoint d1, TimePoint d2) {
		if (d1 == null)
			return d2;

		if (d1.compareTo(d2) < 0)
			return d2;

		return d1;
	}

	public void colorDay(LocalDate day, HColor color) {
		this.dayCalendar.putColorDay(TimePoint.ofStartOfDay(day), color);
	}

	public void colorDay(DayOfWeek day, HColor color) {
		this.dayCalendar.putColorDayOfWeek(day, color);
	}

	public void nameDay(LocalDate day, String name) {
		this.dayCalendar.putNameDay(TimePoint.ofStartOfDay(day), name);
	}

	public LocalDate getToday() {
		if (today == null)
			this.today = TimePoint.todayAtMidnight();

		return today.toDay();
	}

	public void setTodayColors(CenterBorderColor colors) {
		if (today == null)
			this.today = TimePoint.todayAtMidnight();

		this.dayCalendar.putColorDayToday(today, colors.getCenter());
	}

	public CommandExecutionResult setToday(LocalDate date) {
		this.today = TimePoint.ofStartOfDay(date);
		return CommandExecutionResult.ok();
	}

	public CommandExecutionResult deleteTask(Task task) {
		task.setColors(new CenterBorderColor(HColors.WHITE, HColors.BLACK));
		return CommandExecutionResult.ok();
	}

	public void setPrintInterval(LocalDate start, LocalDate end) {
		this.timeBounds.setPrintStart(start);
		this.timeBounds.setPrintEnd(end);
	}

	public CommandExecutionResult addNote(Display note, Stereotype stereotype) {
		Task last = null;
		for (Task current : this.modelData.getTasks())
			last = current;
		if (last == null)
			return CommandExecutionResult.error("No task defined");

		last.setNote(note, stereotype);
		return CommandExecutionResult.ok();
	}

	public void setShowFootbox(boolean footbox) {
		this.displayConfig.setShowFootbox(footbox);
	}

	@Override
	public ClockwiseTopRightBottomLeft getDefaultMargins() {
		return ClockwiseTopRightBottomLeft.none();
	}

//	public void setLabelStrategy(LabelStrategy strategy) {
//		this.displayConfig.setLabelStrategy(strategy);
//	}

	public void setWeeklyHeaderStrategy(WeeklyHeaderStrategy weeklyHeaderStrategy, int weekStartingNumber) {
		this.weekConfig.setWeeklyHeaderStrategy(weeklyHeaderStrategy);
		this.weekConfig.setWeekStartingNumber(weekStartingNumber);
	}

	public CommandExecutionResult hideResourceName() {
		this.displayConfig.setHideResourceName(true);
		return CommandExecutionResult.ok();
	}

	public CommandExecutionResult hideResourceFootbox() {
		this.displayConfig.setHideResourceFootbox(true);
		return CommandExecutionResult.ok();
	}

	public void addVerticalSeparatorBefore(LocalDate day) {
		this.dayCalendar.addSeparatorBefore(day);
	}

	public void setTaskDefaultCompletion(int defaultCompletion) {
		this.defaultCompletion = defaultCompletion;
	}

	public List<TaskDrawRegular> getAllTasksForResource(Resource res) {
		final List<TaskDrawRegular> result = new ArrayList<TaskDrawRegular>();
		for (Task task : this.modelData.getTasks())
			if (task.isAssignedTo(res)) {
				final TaskDrawRegular draw = (TaskDrawRegular) this.drawRegistry.getTaskDraw(task);
				result.add(draw);
			}

		return MyCollections.unmodifiableList(result);
	}

	public void setIt(Task result) {
		this.it = result;
	}

	public Task getIt() {
		return it;
	}

	public final Resource getThey() {
		return they;
	}

	public final void setThey(Resource they) {
		this.they = they;
	}

	public void setHideClosed(boolean hideClosed) {
		this.scaleConfig.setHideClosed(hideClosed);
	}

	public PiecewiseConstant getDefaultPlan() {
		return this.dayCalendar.getDefaultPlan();
	}

	public HColorSet getIHtmlColorSet() {
		return this.timelineStyle.getColorSet();
	}

	public CommandExecutionResult addWorkingTimeRange(TimeRange timeRange) {
		this.dayCalendar.addWorkingTimeRange(timeRange);
		return CommandExecutionResult.ok();
	}

	public Duration durationOfDays(int totalDays) {
		return dayCalendar.durationOfDays(totalDays);
	}

	public Duration durationOfDaysAndHours(int totalDays, int totalHours) {
		final Duration result = durationOfDays(totalDays);
		return result.plus(Duration.ofHours(totalHours));
	}

	public Duration durationOfDaysHoursMinutesSeconds(int totalDays, int totalHours, int totalMinutes,
			int totalSeconds) {
		return durationOfDays(totalDays) //
				.plusHours(totalHours) //
				.plusMinutes(totalMinutes) //
				.plusSeconds(totalSeconds);
	}

	@Override
	protected ImageData exportTxt(OutputStream os, int index, FileFormat fileFormat) throws IOException {
		initMinMax();

		final Locale locale = weekConfig.getLocale();

		final List<Task> drawableTasks = new ArrayList<>();
		for (Task task : modelData.getTasks())
			if (isDrawable(task))
				drawableTasks.add(task);

		// One header row plus one row per drawable task; four columns.
		final ATable table = new ATable(drawableTasks.size() + 1, 4).withLeftPadding(1).withRightPadding(1);

		table.setCellContent(0, 0, Display.create(GanttI18n.task(locale)));
		table.setCellContent(0, 1, Display.create(GanttI18n.start(locale)));
		table.setCellContent(0, 2, Display.create(GanttI18n.end(locale)));
		table.setCellContent(0, 3, Display.create(GanttI18n.duration(locale)));

		int row = 1;
		for (Task task : drawableTasks) {
			table.setCellContent(row, 0, Display.create(codeOf(task)));
			table.setCellContent(row, 1, Display.create(startOf(task, locale)));
			table.setCellContent(row, 2, Display.create(endOf(task, locale)));
			table.setCellContent(row, 3, Display.create(durationOf(task, locale)));
			row++;
		}

		final InfinitePlan plan = new InfinitePlan(FileFormat.ATXT);
		table.asciiDraw(plan);

		plan.exportTxt(os);

		return ImageDataSimple.ok();
	}

	private boolean isDrawable(Task task) {
		if (task instanceof TaskImpl == false)
			return false;

		if (timeBounds.isHidden(task))
			return false;

		return true;
	}

	private String codeOf(Task task) {
		return task.getCode().getDisplay();
	}

	private boolean isRelativeMode() {
		return timeBounds.getMinDay().equals(TimePoint.epoch());
	}

	private int relativeDayNum(TimePoint point) {
		final int minAbs = TimePoint.ofStartOfDay(timeBounds.getMinDay()).getAbsoluteDayNum();
		return point.getAbsoluteDayNum() - minAbs + 1;
	}

	private String startOf(Task task, Locale locale) {
		if (isRelativeMode())
			return GanttI18n.dayNumber(locale, relativeDayNum(task.getStart()));

		return task.getStart().toStringShort(locale);
	}

	private String endOf(Task task, Locale locale) {
		if (isRelativeMode())
			return GanttI18n.dayNumber(locale, relativeDayNum(task.getEndMinusOneDayTOBEREMOVED()));

		return task.getEndMinusOneDayTOBEREMOVED().toStringShort(locale);
	}

	private String durationOf(Task task, Locale locale) {
		final TimePoint start = task.getStart();
		final TimePoint end = task.getEnd();
		final Duration duration = Duration.between(start.toLocalDateTime(), end.toLocalDateTime());

		return GanttI18n.durationHumanReadable(locale, duration);
	}

	private final Set<GanttTaskTableColumn> displayedColumn = EnumSet.of(GanttTaskTableColumn.START,
			GanttTaskTableColumn.END, GanttTaskTableColumn.DURATION);

	public CommandExecutionResult hideOrShowColumn(boolean show, GanttTaskTableColumn column) {
		if (column != null) {
			if (show)
				displayedColumn.add(column);
			else
				displayedColumn.remove(column);
		}
		return CommandExecutionResult.ok();
	}

	public List<GanttTaskTableColumn> getDisplayedColumn() {
		return new ArrayList<>(displayedColumn);
	}

}
