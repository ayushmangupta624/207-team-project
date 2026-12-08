package frameworks_and_drivers.data_access;

import entities.Course;
import entities.Event;
import entities.GradeInfo;
import use_cases.courses_grade_breakdown.GradeDataAccessInterface;

import java.time.LocalDate;
import java.util.ArrayList;

public class MemoryGradeDataAccess implements GradeDataAccessInterface {

    private final ArrayList<Course> courses = new ArrayList<>();
    private final ArrayList<Event> events = new ArrayList<>();

    public void addCourse(Course course) {
        courses.add(course);
    }

    public void addEvent(Event event) {
        events.add(event);
    }

    @Override
    public ArrayList<Course> getAllCourses() {
        return new ArrayList<>(courses);
    }

    @Override
    public ArrayList<Event> getEventsByCourseID(String courseId) {
        ArrayList<Event> result = new ArrayList<>();
        for (Event event : events) {
            if (event.getCourseID().equals(courseId)) {
                result.add(event);
            }
        }
        return result;
    }

    public static MemoryGradeDataAccess sampleData() {
        MemoryGradeDataAccess data = new MemoryGradeDataAccess();

        data.addCourse(new Course("CSC207", "CSC207", "Software Design", "#ABCDDE"));
        data.addEvent(new Event("csc207-t1", "Completed 1", LocalDate.of(2026, 10, 2),
                true, "CSC207", new GradeInfo(15.0, 10.0, 8.0)));
        data.addEvent(new Event("csc207-t2", "Completed 2", LocalDate.of(2026, 10, 15),
                true, "CSC207", new GradeInfo(20.0, 40.0, 36.0)));
        data.addEvent(new Event("csc207-t3", "Completed, waiting for grade", LocalDate.of(2026, 11, 27),
                true, "CSC207", new GradeInfo(25.0, 36.0, null)));
        data.addEvent(new Event("csc207-t4", "Incomplete, weighted (implies no earned grade)", LocalDate.of(2026, 12, 14),
                false, "CSC207", new GradeInfo(35.0, 54.0, null)));

        data.addCourse(new Course("CSC111", "CSC111", "Intro Python 2", "#D5EDF8"));
        data.addEvent(new Event("csc111-t1", "completed 1", LocalDate.of(2026, 9, 12),
                true, "CSC111", new GradeInfo(25.0, 42.0, 35.7)));
        data.addEvent(new Event("csc111-t2", "completed 2", LocalDate.of(2026, 9, 18),
                true, "CSC111", new GradeInfo(10.0, 20.0, 15.0)));
        data.addEvent(new Event("csc111-t3", "completed 3", LocalDate.of(2026, 9, 20),
                true, "CSC111", new GradeInfo(5.0, 5.0, 5.0)));
        data.addEvent(new Event("csc111-t4", "completed 4", LocalDate.of(2026, 10, 15),
                true, "CSC111", new GradeInfo(20.0, 30.0, 22.5)));
        data.addEvent(new Event("csc111-t5", "Completed, awaiting", LocalDate.of(2026, 10, 24),
                true, "CSC111", new GradeInfo(40.0, 60.0, null)));
        data.addEvent(new Event("csc111-t6", "Unweighted 1", LocalDate.of(2026, 10, 26),
                true, "CSC111", null));
        data.addEvent(new Event("csc111-t7", "Unweighted 2", LocalDate.of(2026, 11, 14),
                false, "CSC111", null));
        data.addEvent(new Event("csc111-t8", "Incomplete, but weighted (no grade earned yet)", LocalDate.of(2026, 11, 2),
                false, "CSC111", new GradeInfo(1.0, 1.0, null)));

        return data;
    }

}
