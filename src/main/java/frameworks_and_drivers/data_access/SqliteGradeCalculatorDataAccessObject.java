package frameworks_and_drivers.data_access;

import entities.Assessment;
import entities.Event;
import use_cases.grade_calc.GradeCalculatorDataAccessInterface;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** Supplies the grade calculator with a course's graded events, stored in SQLite. */
public class SqliteGradeCalculatorDataAccessObject implements GradeCalculatorDataAccessInterface {

    private final SqliteCourseDataAccessObject courses;
    private final SqliteEventDataAccessObject events;

    public SqliteGradeCalculatorDataAccessObject(Database db) {
        this.courses = new SqliteCourseDataAccessObject(db);
        this.events = new SqliteEventDataAccessObject(db);
    }

    @Override
    public boolean courseExists(String courseId) {
        try {
            return courses.findById(courseId).isPresent();
        } catch (SQLException e) {
            throw new IllegalStateException("Could not look up course", e);
        }
    }

    /** Returns one assessment per graded event; ungraded events have no marks to calculate with. */
    @Override
    public Assessment[] get(String courseId) {
        List<Assessment> assessments = new ArrayList<>();
        try {
            for (Event event : events.findByCourse(courseId)) {
                event.getGrade().ifPresent(grade -> assessments.add(new Assessment(
                        event.getName(), grade.getTotal(), grade.getEarned(), grade.getWeight())));
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Could not load assessments", e);
        }
        return assessments.toArray(new Assessment[0]);
    }
}
