package entities;


import javax.swing.*;
import java.awt.*;

public class GradeCalculatorInteractorTest {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame();
            GradeCalculatorViewModel testView = new GradeCalculatorViewModel();
            GradeCalculatorState testState = new GradeCalculatorState();
            Course[] testCourses = new Course[]{new Course("1", "CSC207", "software design", "E7C582"),
                    new Course("2", "MAT235", "multivariable calculus", "E77577")};
            testState.setCourses(testCourses);
            testView.setState(testState);
            GradeTablePresenter presenter = new GradeTablePresenter(testView);
            GradeCalculatorPresenter calculatorPresenter = new GradeCalculatorPresenter(testView);
            GradeTableDAOTest dataAccess = new GradeTableDAOTest();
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
