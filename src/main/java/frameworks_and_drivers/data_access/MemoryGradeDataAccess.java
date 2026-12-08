package frameworks_and_drivers.data_access;

import entities.Course;
import entities.Event;
import entities.GradeInfo;
import use_cases.courses_grade_breakdown.GradeDataAccessInterface;

import java.io.IOException;
import java.sql.Array;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class MemoryGradeDataAccess extends SqliteEventDataAccessObject implements GradeDataAccessInterface {

    // private final ArrayList<Course> courses = new ArrayList<>();
    // private final ArrayList<Event> events = new ArrayList<>();

    public MemoryGradeDataAccess(Database db) {super(db);}

    public void addCourse(Course course) {
        SqliteCourseDataAccessObject courseDAO = new SqliteCourseDataAccessObject(super.getDb());
        try {
            courseDAO.save(course);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        // courses.add(course);
    }

    public void addEvent(Event event) {
        try {
            super.save(event);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

       // events.add(event);
    }

    @Override
    public ArrayList<Course> getAllCourses() {
        SqliteCourseDataAccessObject courseDAO = new SqliteCourseDataAccessObject(super.getDb());
        List<Course> listResult = null;
        try {
            listResult = courseDAO.findAll();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return new ArrayList<Course>(listResult);
    }

    @Override
    public ArrayList<Event> getEventsByCourseID(String courseId) {
        List<Event> listResult = null;
        try {
            listResult = super.findByCourse(courseId);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

        return new ArrayList<>(listResult);
    }

    public static MemoryGradeDataAccess sampleData() {
        Database db = null;
        try {
            db = Database.atDefaultLocation();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        MemoryGradeDataAccess data = new MemoryGradeDataAccess(db);

        data.addCourse(new Course("CSC207", "CSC207", "Software Design", "#ABCDDE"));
        data.addEvent(new Event("csc207-t1", "Completed 1", "2026-10-12",
                true, "CSC207", new GradeInfo(15.0, 10.0, 8.0)));
        data.addEvent(new Event("csc207-t2", "Completed 2", "2026-10-15",
                true, "CSC207", new GradeInfo(20.0, 40.0, 36.0)));
        data.addEvent(new Event("csc207-t3", "Completed, waiting for grade", "2026-11-27",
                true, "CSC207", new GradeInfo(25.0, 36.0, null)));
        data.addEvent(new Event("csc207-t4", "Incomplete, weighted (implies no earned grade)", "2026-12-14",
                false, "CSC207", new GradeInfo(35.0, 54.0, null)));

        data.addCourse(new Course("CSC111", "CSC111", "Intro Python 2", "#D5EDF8"));
        data.addEvent(new Event("csc111-t1", "completed 1", "2026-09-12",
                true, "CSC111", new GradeInfo(25.0, 42.0, 35.7)));
        data.addEvent(new Event("csc111-t2", "completed 2", "2026-09-18",
                true, "CSC111", new GradeInfo(10.0, 20.0, 15.0)));
        data.addEvent(new Event("csc111-t3", "completed 3", "2026-09-20",
                true, "CSC111", new GradeInfo(5.0, 5.0, 5.0)));
        data.addEvent(new Event("csc111-t4", "completed 4", "2026-10-15",
                true, "CSC111", new GradeInfo(20.0, 30.0, 22.5)));
        data.addEvent(new Event("csc111-t5", "Completed, awaiting", "2026-10-24",
                true, "CSC111", new GradeInfo(40.0, 60.0, null)));
        data.addEvent(new Event("csc111-t6", "Unweighted 1", "2026-10-26",
                true, "CSC111", null));
        data.addEvent(new Event("csc111-t7", "Unweighted 2", "2026-11-14",
                false, "CSC111", null));
        data.addEvent(new Event("csc111-t8", "Incomplete, but weighted (no grade earned yet)", "2026-11-02",
                false, "CSC111", new GradeInfo(1.0, 1.0, null)));

        return data;
    }

}
