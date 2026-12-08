package app;

import java.awt.Dimension;
import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

import javax.swing.JFrame;
import javax.swing.JOptionPane;

import entities.Course;
import frameworks_and_drivers.data_access.SqliteModifyCalendarDataAccess;
import interface_adapters.modify_calendar.ModifyCalendarController;
import interface_adapters.modify_calendar.ModifyCalendarPresenter;
import interface_adapters.modify_calendar.ModifyCalendarViewModel;
import use_cases.modify_calendar.ModifyCalendarInteractor;
import frameworks_and_drivers.data_access.Database;
import frameworks_and_drivers.data_access.MemoryGradeDataAccess;
import frameworks_and_drivers.view.CoursesGBView;
import frameworks_and_drivers.data_access.SqliteCalendarDataAccessAdapter;
import frameworks_and_drivers.data_access.SqliteCourseDataAccessObject;
import frameworks_and_drivers.data_access.SqliteEventDataAccessObject;
import frameworks_and_drivers.data_access.syllabus.HttpCanvasAssignmentApi;
import frameworks_and_drivers.data_access.syllabus.QuercusSyllabusSource;
import frameworks_and_drivers.data_access.syllabus.SelectingSyllabusSource;
import frameworks_and_drivers.data_access.syllabus.SyllabusSourceFactory;
import use_cases.import_syllabus.ImportSyllabusInteractor;
import use_cases.import_syllabus.SyllabusParser;
import frameworks_and_drivers.view.CalendarWorkspaceView;
import frameworks_and_drivers.view.GradeCalculatorView;
import interface_adapters.calendar.CalendarController;
import interface_adapters.calendar.CalendarPresenter;
import interface_adapters.calendar.CalendarViewModel;
import interface_adapters.grade_calc.GradeCalculatorController;
import interface_adapters.grade_calc.GradeCalculatorPresenter;
import interface_adapters.grade_calc.GradeCalculatorState;
import interface_adapters.grade_calc.GradeCalculatorViewModel;
import interface_adapters.grade_calc.GradeTableController;
import interface_adapters.grade_calc.GradeTablePresenter;
import use_cases.add_event.AddEventInteractor;
import use_cases.delete_event.DeleteEventInteractor;
import use_cases.edit_event.EditEventInteractor;
import use_cases.filter_events.FilterEventsInteractor;
import use_cases.grade_calc.GradeCalculatorInteractor;
import use_cases.grade_calc.GradeTableInteractor;
import use_cases.load_calendar.LoadCalendarInteractor;
import use_cases.search.SearchEventsInteractor;
import use_cases.search.prefix.PrefixTreeConfiguration;
import use_cases.mark_complete.MarkCompleteInteractor;

/** Builds and launches the SQLite-backed desktop application. */
public final class QuercusProApplication {
    private QuercusProApplication() { }

    /** Opens the calendar workspace and initializes its persistent data source. */
    public static void start() {
        try {
            start(Database.atDefaultLocation());
        } catch (IOException ex) {
            showStartupError(ex);
        }
    }

    /** Opens the presentation workspace using an isolated database preloaded with demo rows. */
    public static void startDemo() {
        try {
            final Database database = Database.atDemoLocation();
            DemoDataLoader.seed(database);
            start(database);
        } catch (IOException | SQLException ex) {
            showStartupError(ex);
        }
    }

    /** Opens the workspace against the supplied database. */
    public static void start(Database database) {
        try {
            database.initSchema();
            final SqliteCourseDataAccessObject courseDao = new SqliteCourseDataAccessObject(database);
            final SqliteEventDataAccessObject eventDao = new SqliteEventDataAccessObject(database);
            seedDemoCourseWhenEmpty(courseDao);

            final SqliteCalendarDataAccessAdapter dataAccess =
                    new SqliteCalendarDataAccessAdapter(courseDao, eventDao);
            final CalendarViewModel viewModel = new CalendarViewModel();
            final CalendarPresenter presenter = new CalendarPresenter(viewModel);
            final GradeCalculatorViewModel gradeViewModel = new GradeCalculatorViewModel();
            final GradeCalculatorState gradeState = new GradeCalculatorState();
            gradeState.setCourses(courseDao.findAll().toArray(Course[]::new));
            gradeViewModel.setState(gradeState);
            final GradeCalculatorView gradeView = new GradeCalculatorView(gradeViewModel);
            final GradeTablePresenter gradeTablePresenter = new GradeTablePresenter(gradeViewModel);
            gradeView.setGradeTableController(new GradeTableController(
                    new GradeTableInteractor(gradeTablePresenter, dataAccess)));
            gradeView.setGradeCalculatorController(new GradeCalculatorController(
                    new GradeCalculatorInteractor(new GradeCalculatorPresenter(gradeViewModel))));
            final LoadCalendarInteractor load = new LoadCalendarInteractor(dataAccess, presenter);
            final ImportSyllabusInteractor syllabusImport = new ImportSyllabusInteractor(dataAccess,
                    presenter, new SyllabusParser(), new SelectingSyllabusSource(new SyllabusSourceFactory(
                    new QuercusSyllabusSource(new HttpCanvasAssignmentApi()))));
            final SearchEventsInteractor search = new SearchEventsInteractor(dataAccess, presenter,
                    new PrefixTreeConfiguration(PrefixTreeConfiguration.Mode.COMPRESSED));
            final CalendarController controller = new CalendarController(
                    new AddEventInteractor(dataAccess, presenter),
                    new EditEventInteractor(dataAccess, presenter),
                    new DeleteEventInteractor(dataAccess, presenter),
                    load,
                    new FilterEventsInteractor(dataAccess, presenter), syllabusImport, search,
                    new MarkCompleteInteractor(dataAccess, presenter));
            presenter.setReloadAction(controller::load);

            final JFrame frame = new JFrame("QuercusPro");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            final CoursesGBView breakdown = CoursesGBViewFactory.create(
                    new MemoryGradeDataAccess(database));
            final ModifyCalendarViewModel modifyModel = new ModifyCalendarViewModel();
            final ModifyCalendarController modifyController = new ModifyCalendarController(
                    new ModifyCalendarInteractor(new SqliteModifyCalendarDataAccess(eventDao),
                            new ModifyCalendarPresenter(modifyModel)));
            final CalendarWorkspaceView workspace = new CalendarWorkspaceView(
                    viewModel, controller, gradeView, breakdown);
            workspace.setModification(modifyController, modifyModel);
            frame.setContentPane(workspace);
            frame.setMinimumSize(new Dimension(1200, 760));
            frame.pack();
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        } catch (IOException | SQLException ex) {
            showStartupError(ex);
        }
    }

    private static void showStartupError(Exception ex) {
        JOptionPane.showMessageDialog(null, "Could not start QuercusPro: " + ex.getMessage(),
                "Startup error", JOptionPane.ERROR_MESSAGE);
    }

    private static void seedDemoCourseWhenEmpty(SqliteCourseDataAccessObject courseDao) throws SQLException {
        if (courseDao.findAll().isEmpty()) {
            courseDao.saveAll(List.of(new Course("demo-csc207", "CSC207H1",
                    "Software Design", "#3568A8")));
        }
    }
}
