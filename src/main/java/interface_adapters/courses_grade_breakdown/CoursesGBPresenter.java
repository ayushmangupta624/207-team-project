package interface_adapters.courses_grade_breakdown;

import use_cases.courses_grade_breakdown.CoursesGBOutputBoundary;
import use_cases.courses_grade_breakdown.CoursesGBOutputData;
import use_cases.courses_grade_breakdown.CoursesGBOutputData.CourseSummary;
import use_cases.courses_grade_breakdown.FilterOptions;
import use_cases.courses_grade_breakdown.table.CourseTableOutputBoundary;
import use_cases.courses_grade_breakdown.table.CourseTableOutputData;
import use_cases.courses_grade_breakdown.table.CourseTableOutputData.Row;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;

public class CoursesGBPresenter implements CoursesGBOutputBoundary, CourseTableOutputBoundary {

    private final CoursesGBViewModel viewModel;

    public CoursesGBPresenter(CoursesGBViewModel viewModel) {
        this.viewModel = viewModel;
    }

    @Override
    public void present(CoursesGBOutputData outputData) {
        ArrayList<CoursePanelState> panels = new ArrayList<>();

        for (CourseSummary summary : outputData.getCourses()) {
            CoursePanelState panel = new CoursePanelState(summary.getCourseID());
            panel.setHeaderText(formatPercent(summary.getCurrentGrade()) + " " +
                    summary.getCode() + " " + summary.getName());
            panels.add(panel);
        }
        viewModel.setPanels(panels);
        viewModel.notifyListeners();
    }

    // The table for a course panel
    @Override
    public void present(CourseTableOutputData outputData) {
        CoursePanelState panel = viewModel.getPanel(outputData.getCourseId());
        if (panel == null) {
            panel = new CoursePanelState(outputData.getCourseId());
            viewModel.addPanel(panel);
        }

        FilterOptions filters = outputData.getFilters();
        panel.setFilters(filters.isShowPendingMark(), filters.isShowIncomplete(),
                filters.isShowUngraded());
        panel.setSort(outputData.getSortColumn(), outputData.isAscending());

        ArrayList<String[]> displayRows = new ArrayList<>();
        for (Row row : outputData.getRows()) {
            displayRows.add(new String[] {
                    formatPercent(row.getCourseGradePercent()),
                    formatPercent(row.getWeight()),
                    formatNumber(row.getEarned()),
                    formatNumber(row.getTotal()),
                    row.getName(),
                    formatDate(row.getDueDate())
            });
        }
        panel.setRows(displayRows);
        viewModel.notifyListeners();

    }


    // Formatting
    private static final String EMPTY = "--";
    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("MMM. d, yyyy");

    private String formatPercent(Double value) {
        if (value == null) { return EMPTY; }
        return String.format("%.1f%%", value);
    }

    private String formatNumber(Double value) {
        if (value == null) { return EMPTY; }
        return String.format("%.1f", value);
    }

    private String formatDate(LocalDate date) {
        if (date == null) { return EMPTY; }
        return date.format(DATE_FORMAT);
    }

}
