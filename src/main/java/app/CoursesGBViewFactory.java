package app;

import frameworks_and_drivers.view.CoursesGBView;
import interface_adapters.courses_grade_breakdown.CoursesGBController;
import interface_adapters.courses_grade_breakdown.CoursesGBPresenter;
import interface_adapters.courses_grade_breakdown.CoursesGBViewModel;
import use_cases.courses_grade_breakdown.CoursesGBInputBoundary;
import use_cases.courses_grade_breakdown.CoursesGBInteractor;
import use_cases.courses_grade_breakdown.GradeDataAccessInterface;
import use_cases.courses_grade_breakdown.table.CourseTableInputBoundary;
import use_cases.courses_grade_breakdown.table.CourseTableInteractor;

// Creates the grade breakdown view
// call it via CoursesGBViewFactory.create(DataAccess)
// returns CoursesGBView which extends JPanel
public class CoursesGBViewFactory {

    private  CoursesGBViewFactory() {};

    public static CoursesGBView create(GradeDataAccessInterface gradeDataAccess) {
        CoursesGBViewModel viewModel = new CoursesGBViewModel();
        CoursesGBPresenter presenter = new CoursesGBPresenter(viewModel);
        CourseTableInputBoundary courseTable = new CourseTableInteractor(gradeDataAccess, presenter);
        CoursesGBInputBoundary coursesGB = new CoursesGBInteractor(gradeDataAccess, courseTable, presenter);
        CoursesGBController controller = new CoursesGBController(coursesGB, courseTable);
        return new CoursesGBView(viewModel, controller);
    }

}
