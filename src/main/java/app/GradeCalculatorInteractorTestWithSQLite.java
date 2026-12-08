package app;

import entities.Course;
import frameworks_and_drivers.data_access.Database;
import frameworks_and_drivers.data_access.SqliteGradeCalculatorDataAccessObject;
import frameworks_and_drivers.data_access.SqliteCourseDataAccessObject;
import frameworks_and_drivers.data_access.InMemoryGradeCalculatorDataAccess;
import frameworks_and_drivers.view.GradeCalculatorView;
import interface_adapters.grade_calc.GradeCalculatorViewModel;
import interface_adapters.grade_calc.GradeCalculatorState;
import interface_adapters.grade_calc.GradeTablePresenter;
import interface_adapters.grade_calc.GradeCalculatorPresenter;
import interface_adapters.grade_calc.GradeCalculatorController;
import interface_adapters.grade_calc.GradeTableController;
import use_cases.grade_calc.GradeCalculatorInteractor;
import use_cases.grade_calc.GradeTableInteractor;

import javax.swing.JFrame;
import javax.swing.SwingUtilities;
import java.awt.Dimension;
import java.io.IOException;
import java.sql.SQLException;

public class GradeCalculatorInteractorTestWithSQLite {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame();
            GradeCalculatorViewModel testView = new GradeCalculatorViewModel();
            Database db = null;
            try {
                db = Database.atDefaultLocation();
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
            SqliteGradeCalculatorDataAccessObject EventDAO = new SqliteGradeCalculatorDataAccessObject(db);

            SqliteCourseDataAccessObject CourseDAO = new SqliteCourseDataAccessObject(db);
            GradeCalculatorState testState = new GradeCalculatorState();
            Course[] testCourses;
            try {
                testCourses = CourseDAO.findAll().toArray(new Course[0]);
            } catch (SQLException e) {
                throw new RuntimeException(e);
            }
            testState.setCourses(testCourses);
            testView.setState(testState);
            GradeTablePresenter presenter = new GradeTablePresenter(testView);
            GradeCalculatorPresenter calculatorPresenter = new GradeCalculatorPresenter(testView);
            InMemoryGradeCalculatorDataAccess dataAccess = new InMemoryGradeCalculatorDataAccess();
            GradeTableInteractor tableInteractor = new GradeTableInteractor(presenter, EventDAO);
            GradeCalculatorInteractor calculatorInteractor = new GradeCalculatorInteractor(calculatorPresenter);
            GradeCalculatorController calculatorController = new GradeCalculatorController(calculatorInteractor);
            GradeTableController controller = new GradeTableController(tableInteractor);
            GradeCalculatorView test = new GradeCalculatorView(testView);
            test.setGradeTableController(controller);
            test.setGradeCalculatorController(calculatorController);
            test.setOpaque(true);
            frame.setPreferredSize(new Dimension(600, 400));
            frame.setContentPane(test);
            frame.pack();
            frame.setVisible(true);
        });
    }
}
