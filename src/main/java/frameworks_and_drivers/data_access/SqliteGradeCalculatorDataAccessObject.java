package frameworks_and_drivers.data_access;

import entities.Assessment;
import entities.Event;
import entities.GradeInfo;
import use_cases.grade_calc.GradeCalculatorDataAccessInterface;

import java.sql.SQLException;

public class SqliteGradeCalculatorDataAccessObject extends SqliteEventDataAccessObject implements GradeCalculatorDataAccessInterface {

    public SqliteGradeCalculatorDataAccessObject(Database db) {super(db);}

    @Override
    public boolean courseExists(String courseId) {
        SqliteCourseDataAccessObject courseDAO = new SqliteCourseDataAccessObject(super.getDb());
        try {
            courseDAO.findById(courseId);
            return true;
        } catch (SQLException e) {
            return false;
        }
    }


    @Override
    public Assessment[] get(String courseId) {
        Event[] events;
        try {
            events =  super.findByCourse(courseId).toArray(new Event[]{});
        } catch (SQLException e) {
            return new Assessment[]{new Assessment(null, null, null, null)};
        }

        Assessment[] assessments = new Assessment[events.length];
        for (int i = 0; i < events.length; i++) {
            Event event = events[i];
            GradeInfo gradeInfo;
            if (event.isGraded()) {
                gradeInfo = event.getGrade().get();
            } else {
                gradeInfo = new GradeInfo(null, null, null);
            }
            Assessment newAssessment = new Assessment(event.getName(), gradeInfo.getTotal(), gradeInfo.getEarned(),
                    gradeInfo.getWeight());
            assessments[i] = newAssessment;
        }
        return assessments;
    }
}
