package frameworks_and_drivers.view;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.DefaultListModel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.JTabbedPane;
import javax.swing.ListSelectionModel;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;

import entities.EventCategory;
import javax.swing.SwingUtilities;
import interface_adapters.modify_calendar.ModifyCalendarController;
import interface_adapters.modify_calendar.ModifyCalendarViewModel;
import interface_adapters.calendar.CalendarController;
import interface_adapters.calendar.CalendarState;
import interface_adapters.calendar.CalendarViewModel;
import interface_adapters.calendar.CalendarViewModelListener;
import interface_adapters.calendar.CourseDisplay;
import interface_adapters.calendar.EventDisplay;
import use_cases.common.EventFields;
import use_cases.import_syllabus.ConfirmSyllabusImportInputData;
import use_cases.import_syllabus.SyllabusItem;
import use_cases.import_syllabus.SyllabusPreview;
import use_cases.import_syllabus.SyllabusSourceRequest;
import use_cases.search.SearchSuggestion;

/** Swing workspace showing the month grid and event table from the same calendar state. */
public final class CalendarWorkspaceView extends JPanel implements CalendarViewModelListener {
    private static final String ALL_CATEGORIES = "All categories";
    private static final String PERSONAL_ID = "ID-Personal";

    private final CalendarViewModel viewModel;
    private final CalendarController controller;
    private final CalendarView calendarView;
    private final JPanel courseFilters = new JPanel(new FlowLayout(FlowLayout.LEFT));
    private final JComboBox<Object> categoryFilter = new JComboBox<>();
    private final JTextField searchField = new JTextField(18);
    private final DefaultListModel<SearchSuggestion> suggestionModel = new DefaultListModel<>();
    private final JList<SearchSuggestion> suggestionList = new JList<>(suggestionModel);
    private final JPanel suggestionPanel = new JPanel(new BorderLayout());
    private final JLabel status = new JLabel(" ");
    private final DefaultTableModel tableModel = new DefaultTableModel(
            new Object[]{"Event", "Date", "Course", "Categories", "Grade"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable eventTable = new JTable(tableModel);
    private final Set<String> visibleCourseIds = new LinkedHashSet<>();
    private final Set<String> knownCourseIds = new LinkedHashSet<>();
    private ModifyCalendarController modifyController;
    private ModifyCalendarViewModel modifyModel;
    private String selectedDate;

    public void setModification(ModifyCalendarController controller,
                                ModifyCalendarViewModel model) {
        this.modifyController = controller;
        this.modifyModel = model;
    }

    private void deleteThroughModification(String id) {
        if (modifyController == null) {
            controller.delete(id);
        } else {
            modifyController.deleteEvent(id);
            if (modifyModel.isSuccessful()) {
                controller.load();
            } else {
                JOptionPane.showMessageDialog(this, modifyModel.getMessage());
            }
        }
    }
    private String selectedSuggestionId;
    private boolean applyingSuggestion;

    /**
     * Creates the calendar/table workspace.
     *
     * @param viewModel shared display state
     * @param controller event use-case controller
     */
    public CalendarWorkspaceView(CalendarViewModel viewModel, CalendarController controller) {
        this(viewModel, controller, null);
    }

    /** Creates the workspace with the existing grade calculator view. */
    public CalendarWorkspaceView(CalendarViewModel viewModel, CalendarController controller,
                                  JPanel gradeView) {
        this(viewModel, controller, gradeView, null);
    }

    public CalendarWorkspaceView(CalendarViewModel viewModel, CalendarController controller,
                                  JPanel gradeView, CoursesGBView breakdown) {
        this.viewModel = viewModel;
        this.controller = controller;
        this.calendarView = new CalendarView(viewModel);
        this.selectedDate = java.time.LocalDate.now().toString();
        suggestionList.setFocusable(false);
        suggestionList.setVisibleRowCount(1);
        suggestionList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        suggestionList.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent event) {
                if (event.getClickCount() == 1 && suggestionList.getSelectedValue() != null) {
                    chooseSuggestion(suggestionList.getSelectedValue());
                }
            }
        });
        suggestionPanel.add(new JScrollPane(suggestionList), BorderLayout.CENTER);
        suggestionPanel.setVisible(false);
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        add(buildToolbar(), BorderLayout.NORTH);
        eventTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        eventTable.setRowHeight(24);
        eventTable.setAutoCreateRowSorter(true);
        final JSplitPane content = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT,
                new JScrollPane(calendarView.getGrid()), new JScrollPane(eventTable));
        content.setResizeWeight(0.52);
        if (gradeView == null) {
            add(content, BorderLayout.CENTER);
        } else {
            final JTabbedPane tabs = new JTabbedPane();
            tabs.addTab("Calendar", content);
            if (breakdown != null) {
                tabs.addTab("Grade Breakdown", breakdown);
                tabs.addChangeListener(event -> {
                    if (tabs.getSelectedComponent() == breakdown) {
                        breakdown.loadCourses();
                    }
                });
            }
            tabs.addTab("Grade Calculator", gradeView);
            add(tabs, BorderLayout.CENTER);
        }
        add(status, BorderLayout.SOUTH);
        categoryFilter.addActionListener(event -> applyFilter());
        searchField.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent event) { searchChanged(); }
            @Override public void removeUpdate(DocumentEvent event) { searchChanged(); }
            @Override public void changedUpdate(DocumentEvent event) { searchChanged(); }
        });
        calendarView.setDateActions(date -> {
            selectedDate = date;
            showEventDialog(null);
        }, this::deleteFirstEventOnDate);
        calendarView.setImportAction(this::showSyllabusImport);
        calendarView.setSearchAction(() -> {
            searchField.requestFocusInWindow();
            searchField.selectAll();
        });
        viewModel.addListener(this);
        controller.load();
    }

    private JPanel buildToolbar() {
        final JPanel toolbar = new JPanel(new BorderLayout(6, 6));
        final JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT));
        final JButton add = new JButton("Add event");
        add.addActionListener(event -> showEventDialog(null));
        final JButton edit = new JButton("Edit selected");
        edit.addActionListener(event -> editSelectedEvent());
        final JButton delete = new JButton("Delete selected");
        delete.addActionListener(event -> deleteSelectedEvent());
        final JButton complete = new JButton("Mark complete");
        complete.addActionListener(event -> {
            final EventDisplay selected = selectedEvent();
            if (selected != null && !selected.completed()) {
                controller.markComplete(selected.id());
            }
        });
        eventTable.getSelectionModel().addListSelectionListener(event -> {
            final EventDisplay selectedEvent = selectedEvent();
            final boolean selected = selectedEvent != null;
            edit.setEnabled(selected);
            delete.setEnabled(selected);
            complete.setEnabled(selected && !selectedEvent.completed());
        });
        edit.setEnabled(false);
        delete.setEnabled(false);
        complete.setEnabled(false);
        actions.add(add);
        actions.add(edit);
        actions.add(delete);
        actions.add(complete);
        actions.add(new JLabel("Category:"));
        categoryFilter.addItem(ALL_CATEGORIES);
        for (EventCategory category : EventCategory.values()) {
            categoryFilter.addItem(category);
        }
        actions.add(categoryFilter);
        actions.add(new JLabel("Search:"));
        actions.add(searchField);
        toolbar.add(actions, BorderLayout.NORTH);
        toolbar.add(suggestionPanel, BorderLayout.CENTER);
        toolbar.add(courseFilters, BorderLayout.SOUTH);
        return toolbar;
    }

    @Override
    public void calendarChanged() {
        final CalendarState state = viewModel.getState();
        ensureCourseFilters(state.getCourses());
        tableModel.setRowCount(0);
        for (EventDisplay event : state.getEvents()) {
            tableModel.addRow(new Object[]{event.name(), event.date(), event.courseCode(),
                    String.join(", ", event.categories()), event.gradeSummary()});
        }
        calendarView.refreshEvents();
        updateSuggestions(state.getSuggestions());
        status.setText(state.getError() != null ? state.getError()
                : state.getMessage().isBlank()
                ? state.getEvents().isEmpty() && state.getTotalEventCount() > 0
                ? "No events match the current filters"
                : "Showing " + state.getEvents().size() + " of " + state.getTotalEventCount() + " events"
                : state.getMessage());
        if (state.getError() != null) {
            status.setToolTipText(state.getError());
        } else {
            status.setToolTipText(null);
        }
    }

    private void ensureCourseFilters(List<CourseDisplay> courses) {
        final Set<String> knownIds = new LinkedHashSet<>();
        knownIds.add(PERSONAL_ID);
        courses.forEach(course -> knownIds.add(course.id()));
        visibleCourseIds.retainAll(knownIds);
        for (String id : knownIds) {
            if (!knownCourseIds.contains(id)) {
                visibleCourseIds.add(id);
            }
        }
        knownCourseIds.clear();
        knownCourseIds.addAll(knownIds);
        courseFilters.removeAll();
        courseFilters.add(new JLabel("Courses:"));
        addCourseCheckbox(PERSONAL_ID, "Personal");
        for (CourseDisplay course : courses) {
            addCourseCheckbox(course.id(), course.code());
        }
        courseFilters.revalidate();
        courseFilters.repaint();
    }

    private void addCourseCheckbox(String courseId, String label) {
        final JCheckBox checkBox = new JCheckBox(label, visibleCourseIds.contains(courseId));
        checkBox.addActionListener(event -> {
            if (checkBox.isSelected()) {
                visibleCourseIds.add(courseId);
            } else {
                visibleCourseIds.remove(courseId);
            }
            applyFilter();
        });
        courseFilters.add(checkBox);
    }

    private void applyFilter() {
        if (categoryFilter.getSelectedItem() == null) {
            return;
        }
        final Object selected = categoryFilter.getSelectedItem();
        final EventCategory category = selected instanceof EventCategory value ? value : null;
        if (selectedSuggestionId == null) {
            controller.filter(Set.copyOf(visibleCourseIds), category, searchField.getText());
        } else {
            controller.selectSuggestion(selectedSuggestionId, Set.copyOf(visibleCourseIds), category);
        }
    }

    private void searchChanged() {
        if (applyingSuggestion) {
            return;
        }
        selectedSuggestionId = null;
        controller.suggest(searchField.getText(), 8);
        applyFilter();
    }

    private void updateSuggestions(List<SearchSuggestion> suggestions) {
        suggestionModel.clear();
        suggestions.forEach(suggestionModel::addElement);
        suggestionPanel.setVisible(!suggestions.isEmpty());
        suggestionPanel.revalidate();
        suggestionPanel.repaint();
    }

    private void chooseSuggestion(SearchSuggestion suggestion) {
        selectedSuggestionId = suggestion.eventId();
        applyingSuggestion = true;
        searchField.setText(suggestion.title());
        applyingSuggestion = false;
        applyFilter();
    }

    private void editSelectedEvent() {
        final int viewRow = eventTable.getSelectedRow();
        if (viewRow < 0) {
            return;
        }
        final int modelRow = eventTable.convertRowIndexToModel(viewRow);
        if (modelRow < viewModel.getState().getEvents().size()) {
            final EventDisplay event = viewModel.getState().getEvents().get(modelRow);
            showEventDialog(event);
        }
    }

    private void deleteSelectedEvent() {
        final EventDisplay selected = selectedEvent();
        if (selected == null) {
            return;
        }
        final int choice = JOptionPane.showConfirmDialog(this,
                "Delete “" + selected.name() + "”?", "Confirm delete", JOptionPane.YES_NO_OPTION);
        if (choice == JOptionPane.YES_OPTION) {
            deleteThroughModification(selected.id());
        }
    }

    private EventDisplay selectedEvent() {
        final int viewRow = eventTable.getSelectedRow();
        if (viewRow < 0) {
            return null;
        }
        final int modelRow = eventTable.convertRowIndexToModel(viewRow);
        return modelRow < viewModel.getState().getEvents().size()
                ? viewModel.getState().getEvents().get(modelRow) : null;
    }

    private void deleteFirstEventOnDate(String date) {
        final EventDisplay event = viewModel.getState().getEvents().stream()
                .filter(candidate -> candidate.date().equals(date)).findFirst().orElse(null);
        if (event != null && JOptionPane.showConfirmDialog(this,
                "Delete “" + event.name() + "”?", "Confirm delete", JOptionPane.YES_NO_OPTION)
                == JOptionPane.YES_OPTION) {
            deleteThroughModification(event.id());
        }
    }

    private void showEventDialog(EventDisplay existing) {
        if (modifyController != null) {
            final ModifyEventView dialog = new ModifyEventView(
                    SwingUtilities.getWindowAncestor(this), modifyController,
                    modifyModel, viewModel.getState().getCourses().stream()
                            .map(CourseDisplay::id).toList());
            dialog.setInitialDate(selectedDate);
            if (existing != null) {
                dialog.loadEvent(existing.id(), existing.name(), existing.date(),
                        existing.courseId(), existing.completed(), existing.graded(),
                        existing.weight(), existing.total(), existing.earned());
            }
            dialog.setVisible(true);
            controller.load();
            return;
        }
        final JTextField name = new JTextField(existing == null ? "" : existing.name(), 24);
        final JTextField date = new JTextField(existing == null ? selectedDate : existing.date(), 12);
        final JComboBox<CourseChoice> course = new JComboBox<>();
        course.addItem(new CourseChoice(PERSONAL_ID, "Personal"));
        for (CourseDisplay item : viewModel.getState().getCourses()) {
            course.addItem(new CourseChoice(item.id(), item.code()));
        }
        if (existing != null) {
            selectCourse(course, existing.courseId());
        }
        final JCheckBox graded = new JCheckBox("Graded assessment", existing != null && existing.graded());
        final JCheckBox completed = new JCheckBox("Completed", existing != null && existing.completed());
        final JTextField weight = new JTextField(existing != null && existing.weight() != null
                ? existing.weight().toString() : "", 6);
        final JTextField total = new JTextField(existing != null && existing.total() != null
                ? existing.total().toString() : "100", 6);
        final JTextField earned = new JTextField(existing != null && existing.earned() != null
                ? existing.earned().toString() : "", 6);
        final JPanel form = new JPanel(new GridLayout(0, 2, 6, 6));
        form.add(new JLabel("Title")); form.add(name);
        form.add(new JLabel("Date (YYYY-MM-DD)")); form.add(date);
        form.add(new JLabel("Course")); form.add(course);
        form.add(new JLabel("")); form.add(graded);
        form.add(new JLabel("")); form.add(completed);
        form.add(new JLabel("Weight (%)")); form.add(weight);
        form.add(new JLabel("Total marks")); form.add(total);
        form.add(new JLabel("Earned marks (blank if unmarked)")); form.add(earned);
        final int choice = JOptionPane.showConfirmDialog(this, form,
                existing == null ? "Add event" : "Edit event", JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE);
        if (choice != JOptionPane.OK_OPTION) {
            return;
        }
        final CourseChoice selectedCourse = (CourseChoice) course.getSelectedItem();
        final EventFields fields;
        try {
            fields = new EventFields(name.getText(), date.getText(),
                    selectedCourse == null || PERSONAL_ID.equals(selectedCourse.id()) ? null : selectedCourse.id(),
                    graded.isSelected(), numberOrNull(weight.getText()), numberOrNull(total.getText()),
                    numberOrNull(earned.getText()), completed.isSelected());
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Invalid value", JOptionPane.ERROR_MESSAGE);
            return;
        }
        if (existing == null) {
            controller.add(fields);
        } else {
            controller.edit(existing.id(), fields);
        }
    }

    private void showSyllabusImport() {
        final List<CourseDisplay> courses = viewModel.getState().getCourses();
        if (courses.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Add or sync a course before importing a syllabus.",
                    "Syllabus import", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        final JComboBox<CourseDisplay> courseChoice = new JComboBox<>(courses.toArray(CourseDisplay[]::new));
        final JComboBox<SyllabusSourceRequest.Kind> sourceChoice = new JComboBox<>(
                SyllabusSourceRequest.Kind.values());
        final JPanel choices = new JPanel(new GridLayout(0, 2, 6, 6));
        choices.add(new JLabel("Course")); choices.add(courseChoice);
        choices.add(new JLabel("Source")); choices.add(sourceChoice);
        if (JOptionPane.showConfirmDialog(this, choices, "Import syllabus", JOptionPane.OK_CANCEL_OPTION)
                != JOptionPane.OK_OPTION) {
            return;
        }
        final CourseDisplay course = (CourseDisplay) courseChoice.getSelectedItem();
        final SyllabusSourceRequest.Kind kind = (SyllabusSourceRequest.Kind) sourceChoice.getSelectedItem();
        String location = null;
        if (kind == SyllabusSourceRequest.Kind.FILE) {
            final JFileChooser chooser = new JFileChooser();
            chooser.setDialogTitle("Choose a syllabus text or CSV file");
            if (chooser.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) {
                return;
            }
            location = chooser.getSelectedFile().getAbsolutePath();
        }
        final SyllabusPreview preview = controller.previewSyllabus(
                new SyllabusSourceRequest(kind, course.id(), location));
        if (preview.items().isEmpty()) {
            return;
        }
        final DefaultTableModel previewModel = new DefaultTableModel(
                new Object[]{"Import", "Assignment", "Due date", "Weight (%)"}, 0) {
            @Override public Class<?> getColumnClass(int column) { return column == 0 ? Boolean.class : String.class; }
            @Override public boolean isCellEditable(int row, int column) { return true; }
        };
        for (SyllabusItem item : preview.items()) {
            previewModel.addRow(new Object[]{true, item.name(), item.date(),
                    item.weight() == null ? "" : item.weight().toString()});
        }
        final JTable previewTable = new JTable(previewModel);
        previewTable.setRowHeight(24);
        final JPanel previewPanel = new JPanel(new BorderLayout(4, 4));
        previewPanel.add(new JLabel("Review and edit rows. " + preview.skippedLines()
                + " source line(s) could not be parsed."), BorderLayout.NORTH);
        previewPanel.add(new JScrollPane(previewTable), BorderLayout.CENTER);
        previewPanel.setPreferredSize(new java.awt.Dimension(680, 300));
        if (JOptionPane.showConfirmDialog(this, previewPanel, "Preview syllabus deadlines",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) != JOptionPane.OK_OPTION) {
            return;
        }
        final List<SyllabusItem> selectedRows = new java.util.ArrayList<>();
        try {
            for (int row = 0; row < previewModel.getRowCount(); row++) {
                if (Boolean.TRUE.equals(previewModel.getValueAt(row, 0))) {
                    final String name = String.valueOf(previewModel.getValueAt(row, 1));
                    final String date = String.valueOf(previewModel.getValueAt(row, 2));
                    final String rawWeight = String.valueOf(previewModel.getValueAt(row, 3)).trim();
                    selectedRows.add(new SyllabusItem(name, date,
                            rawWeight.isEmpty() ? null : Double.valueOf(rawWeight)));
                }
            }
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, "Fix the selected row values: " + ex.getMessage(),
                    "Invalid syllabus row", JOptionPane.ERROR_MESSAGE);
            return;
        }
        final var result = controller.confirmSyllabusImport(
                new ConfirmSyllabusImportInputData(course.id(), selectedRows));
        status.setText("Import finished: " + result.added() + " added, " + result.duplicatesSkipped()
                + " duplicate(s) skipped, " + result.failed() + " failed.");
    }

    private static void selectCourse(JComboBox<CourseChoice> courses, String courseId) {
        for (int i = 0; i < courses.getItemCount(); i++) {
            if (courses.getItemAt(i).id().equals(courseId)) {
                courses.setSelectedIndex(i);
                return;
            }
        }
    }

    private static Double numberOrNull(String text) {
        if (text == null || text.isBlank()) {
            return null;
        }
        try {
            return Double.valueOf(text.trim());
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("Enter a valid number or leave the field blank.", ex);
        }
    }

    private record CourseChoice(String id, String label) {
        @Override public String toString() { return label; }
    }
}
