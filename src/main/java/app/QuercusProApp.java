package app;

import api.QuercusGet;
import entities.Course;
import entities.Event;
import entities.GradeInfo;
import frameworks_and_drivers.data_access.Database;
import frameworks_and_drivers.data_access.SqliteCourseDataAccessObject;
import frameworks_and_drivers.data_access.SqliteEventDataAccessObject;
import frameworks_and_drivers.data_access.SqliteGradeCalculatorDataAccessObject;
import frameworks_and_drivers.data_access.SqliteGradeDataAccess;
import frameworks_and_drivers.data_access.SqliteImportQuercusDataAccess;
import frameworks_and_drivers.data_access.SqliteModifyCalendarDataAccess;
import frameworks_and_drivers.view.CalendarView;
import frameworks_and_drivers.view.CoursesGBView;
import frameworks_and_drivers.view.GradeCalculatorView;
import frameworks_and_drivers.view.ModifyEventView;
import interface_adapters.calendar.CalendarViewModel;
import interface_adapters.filter_calendar.FilterCalendarController;
import interface_adapters.filter_calendar.FilterCalendarPresenter;
import interface_adapters.grade_calc.GradeCalculatorController;
import interface_adapters.grade_calc.GradeCalculatorPresenter;
import interface_adapters.grade_calc.GradeCalculatorViewModel;
import interface_adapters.grade_calc.GradeTableController;
import interface_adapters.grade_calc.GradeTablePresenter;
import interface_adapters.import_quercus.ImportQuercusController;
import interface_adapters.import_quercus.ImportQuercusPresenter;
import interface_adapters.import_quercus.ImportQuercusViewModel;
import interface_adapters.modify_calendar.ModifyCalendarController;
import interface_adapters.modify_calendar.ModifyCalendarPresenter;
import interface_adapters.modify_calendar.ModifyCalendarViewModel;
import use_cases.filter_calendar.FilterCalendarInteractor;
import use_cases.grade_calc.GradeCalculatorInteractor;
import use_cases.grade_calc.GradeTableInteractor;
import use_cases.import_quercus.ImportQuercusInteractor;
import use_cases.modify_calendar.ModifyCalendarInteractor;

import javax.swing.DefaultComboBoxModel;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTabbedPane;
import javax.swing.JTextField;
import javax.swing.SwingWorker;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Builds the main window and connects every feature to one shared database.
 * Each tab registers a refresher; anything that changes stored data calls {@link #refreshAll()}
 * so every tab shows the same, current data.
 */
public class QuercusProApp {

    private final Database db;
    private final SqliteCourseDataAccessObject courseDao;
    private final SqliteModifyCalendarDataAccess calendarData;

    private final JFrame frame = new JFrame("QuercusPro");
    private final JPanel calendarToolbar = new JPanel(new FlowLayout(FlowLayout.LEFT));
    private final List<Runnable> refreshers = new ArrayList<>();

    public QuercusProApp(Database db) {
        this.db = db;
        this.courseDao = new SqliteCourseDataAccessObject(db);
        this.calendarData = new SqliteModifyCalendarDataAccess(new SqliteEventDataAccessObject(db));
    }

    public void show() {
        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Calendar", buildCalendarTab());
        tabs.addTab("Grade Breakdown", buildGradeBreakdownTab());
        tabs.addTab("Grade Calculator", buildGradeCalculatorTab());

        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.add(tabs);
        frame.setSize(1100, 750);
        frame.setLocationRelativeTo(null);
        refreshAll();
        frame.setVisible(true);
    }

    /** Re-reads the database into every tab. */
    void refreshAll() {
        try {
            refreshers.forEach(Runnable::run);
        } catch (IllegalStateException e) {
            showError(e.getMessage());
        }
    }

    private JComponent buildCalendarTab() {
        ModifyCalendarViewModel modifyViewModel = new ModifyCalendarViewModel();
        ModifyCalendarController modifyController = new ModifyCalendarController(
                new ModifyCalendarInteractor(calendarData, new ModifyCalendarPresenter(modifyViewModel)));

        CalendarViewModel calendarViewModel = new CalendarViewModel();
        CalendarView calendarView = new CalendarView(calendarViewModel);

        // Clicking an event opens it for editing; the dialog is modal, so refresh once it closes.
        calendarView.setEventClickListener(eventId -> calendarData.findById(eventId).ifPresent(event -> {
            GradeInfo grade = event.getGrade().orElse(null);
            ModifyEventView dialog = new ModifyEventView(frame, modifyController, modifyViewModel, courseIds());
            dialog.loadEvent(event.getId(), event.getName(), event.getDate(), event.getCourseID(),
                    event.isCompleted(), event.isGraded(),
                    grade == null ? null : grade.getWeight(),
                    grade == null ? null : grade.getTotal(),
                    grade == null ? null : grade.getEarned());
            dialog.setVisible(true);
            refreshAll();
        }));

        // Right-click "Mark complete" uses its own presenter so that only failures pop up a message.
        ModifyCalendarViewModel completeViewModel = new ModifyCalendarViewModel();
        ModifyCalendarController completeController = new ModifyCalendarController(
                new ModifyCalendarInteractor(calendarData, new ModifyCalendarPresenter(completeViewModel)));
        completeViewModel.addPropertyChangeListener(e -> {
            if (!completeViewModel.isSuccessful()) {
                showError(completeViewModel.getMessage());
            }
        });
        calendarView.setCompleteListener((eventId, done) -> {
            completeController.setCompleted(eventId, done);
            refreshAll();
        });

        JButton addButton = new JButton("Add Event");
        addButton.addActionListener(e -> {
            new ModifyEventView(frame, modifyController, modifyViewModel, courseIds()).setVisible(true);
            refreshAll();
        });
        calendarToolbar.add(addButton);

        JButton importButton = new JButton("Import from Quercus");
        importButton.addActionListener(e -> importFromQuercus(importButton));
        calendarToolbar.add(importButton);

        // The calendar always shows events through the current filter, including after a refresh.
        FilterCalendarController filterController = new FilterCalendarController(
                new FilterCalendarInteractor(calendarData, new FilterCalendarPresenter(calendarViewModel)));
        JComboBox<CourseOption> courseFilter = new JComboBox<>();
        JCheckBox hideCompleted = new JCheckBox("Hide completed");
        JTextField search = new JTextField(15);
        Runnable applyFilter = () -> {
            CourseOption option = (CourseOption) courseFilter.getSelectedItem();
            filterController.filter(option == null ? null : option.id(), hideCompleted.isSelected(), search.getText());
            calendarView.refresh();
        };
        courseFilter.addActionListener(e -> applyFilter.run());
        hideCompleted.addActionListener(e -> applyFilter.run());
        search.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                applyFilter.run();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                applyFilter.run();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                applyFilter.run();
            }
        });
        calendarToolbar.add(courseFilter);
        calendarToolbar.add(hideCompleted);
        calendarToolbar.add(new JLabel("Search:"));
        calendarToolbar.add(search);

        refreshers.add(() -> {
            updateCourseOptions(courseFilter);
            applyFilter.run();
        });

        JPanel panel = new JPanel(new BorderLayout());
        panel.add(calendarToolbar, BorderLayout.NORTH);
        panel.add(calendarView.getGrid(), BorderLayout.CENTER);
        return panel;
    }

    /* Imports courses and assignments in the background, then reports the result and refreshes. */
    private void importFromQuercus(JButton button) {
        String token = QuercusGet.tokenFromEnvironment();
        if (token == null || token.isBlank()) {
            token = askForToken();
            if (token == null) {
                return;
            }
        }
        ImportQuercusViewModel viewModel = new ImportQuercusViewModel();
        ImportQuercusController controller = new ImportQuercusController(new ImportQuercusInteractor(
                new QuercusGet(token), new SqliteImportQuercusDataAccess(db), new ImportQuercusPresenter(viewModel)));

        button.setEnabled(false);
        new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() {
                controller.importFromQuercus();
                return null;
            }

            @Override
            protected void done() {
                button.setEnabled(true);
                if (viewModel.isSuccessful()) {
                    JOptionPane.showMessageDialog(frame, viewModel.getMessage());
                    refreshAll();
                } else {
                    showError(viewModel.getMessage());
                }
            }
        }.execute();
    }

    private String askForToken() {
        JPasswordField field = new JPasswordField(30);
        int choice = JOptionPane.showConfirmDialog(frame, new Object[]{
                "Paste your Quercus API token (Quercus > Account > Settings > New access token).",
                "Set QUERCUS_API_KEY in your environment or a .env file to skip this step.", field},
                "Import from Quercus", JOptionPane.OK_CANCEL_OPTION);
        String token = new String(field.getPassword()).trim();
        return choice == JOptionPane.OK_OPTION && !token.isEmpty() ? token : null;
    }

    private JComponent buildGradeBreakdownTab() {
        CoursesGBView view = CoursesGBViewFactory.create(new SqliteGradeDataAccess(db));
        refreshers.add(view::loadCourses);
        return view;
    }

    private JComponent buildGradeCalculatorTab() {
        GradeCalculatorViewModel viewModel = new GradeCalculatorViewModel();
        viewModel.getState().setCourses(new Course[0]);

        GradeCalculatorView view = new GradeCalculatorView(viewModel);
        view.setGradeTableController(new GradeTableController(new GradeTableInteractor(
                new GradeTablePresenter(viewModel), new SqliteGradeCalculatorDataAccessObject(db))));
        view.setGradeCalculatorController(new GradeCalculatorController(
                new GradeCalculatorInteractor(new GradeCalculatorPresenter(viewModel))));

        refreshers.add(() -> {
            viewModel.getState().setCourses(courses().toArray(new Course[0]));
            view.refreshCourses();
        });
        return view;
    }

    /** A choice in the calendar's course filter; id is null for "All courses". */
    private record CourseOption(String id, String label) {
        @Override
        public String toString() {
            return label;
        }
    }

    // Rebuilds the course filter from the database, keeping the current choice (without firing an event).
    private void updateCourseOptions(JComboBox<CourseOption> courseFilter) {
        CourseOption previous = (CourseOption) courseFilter.getSelectedItem();
        DefaultComboBoxModel<CourseOption> model = new DefaultComboBoxModel<>();
        model.addElement(new CourseOption(null, "All courses"));
        model.addElement(new CourseOption(Event.PERSONAL_COURSE_ID, "Personal"));
        for (Course course : courses()) {
            model.addElement(new CourseOption(course.getId(), course.getCode()));
        }
        for (int i = 0; previous != null && i < model.getSize(); i++) {
            if (model.getElementAt(i).equals(previous)) {
                model.setSelectedItem(model.getElementAt(i));
            }
        }
        courseFilter.setModel(model);
    }

    private List<Course> courses() {
        try {
            return courseDao.findAll();
        } catch (SQLException e) {
            throw new IllegalStateException("Could not load courses", e);
        }
    }

    private List<String> courseIds() {
        return courses().stream().map(Course::getId).toList();
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(frame, message, "QuercusPro", JOptionPane.ERROR_MESSAGE);
    }
}
