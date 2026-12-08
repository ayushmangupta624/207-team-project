package app;

import entities.Course;
import frameworks_and_drivers.data_access.Database;
import frameworks_and_drivers.data_access.InMemoryGradeCalculatorDataAccess;
import frameworks_and_drivers.data_access.SqliteCourseDataAccessObject;
import frameworks_and_drivers.data_access.SqliteEventDataAccessObject;
import frameworks_and_drivers.view.GradeCalculatorView;
import interface_adapters.grade_calc.*;
import use_cases.grade_calc.GradeCalculatorInteractor;
import use_cases.grade_calc.GradeTableInteractor;

import javax.swing.*;
import java.awt.*;
import java.nio.file.Path;
import java.sql.SQLException;

public class GradeCalculatorInteractorTestWithSQLite {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame();
            GradeCalculatorViewModel testView = new GradeCalculatorViewModel();
            Database db = new Database("jdbc:sqlite:" + "test.db");
            SqliteEventDataAccessObject EventDAO = new SqliteEventDataAccessObject(db);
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
            GradeTableInteractor tableInteractor = new GradeTableInteractor(presenter, dataAccess);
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
