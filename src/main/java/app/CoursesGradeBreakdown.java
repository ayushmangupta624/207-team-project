package app;

import frameworks_and_drivers.data_access.MemoryGradeDataAccess;
import frameworks_and_drivers.data_access.NoSQLMemoryDataAccess;
import frameworks_and_drivers.view.CoursesGBView;
import use_cases.courses_grade_breakdown.GradeDataAccessInterface;

import javax.swing.*;
import java.awt.Dimension;

public class CoursesGradeBreakdown {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(new GradeBreakdownDemo());
    }

    private static class GradeBreakdownDemo implements Runnable {

        @Override
        public void run() {
            // No SQL database, just creates temp objects
            GradeDataAccessInterface dataAccess = NoSQLMemoryDataAccess.sampleData();

            /* *** If want to use SQL as database, comment prev line and uncomment following line *** */
            //GradeDataAccessInterface dataAccess = MemoryGradeDataAccess.sampleData();

            CoursesGBView view = CoursesGBViewFactory.create(dataAccess);

            JFrame frame = new JFrame("Courses Grade Breakdown");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setPreferredSize(new Dimension(700, 500));
            frame.setContentPane(view);
            frame.pack();
            frame.setVisible(true);

            view.loadCourses();
        }
    }

}
