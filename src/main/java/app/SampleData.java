package app;

import entities.Course;
import entities.Event;
import entities.GradeInfo;
import frameworks_and_drivers.data_access.Database;
import frameworks_and_drivers.data_access.SqliteCourseDataAccessObject;
import frameworks_and_drivers.data_access.SqliteEventDataAccessObject;

import java.sql.SQLException;
import java.util.List;

/** Fills an empty database with a few courses and events, for demos ({@code Main --demo}). */
final class SampleData {

    private SampleData() {
    }

    static void seedIfEmpty(Database db) throws SQLException {
        SqliteCourseDataAccessObject courses = new SqliteCourseDataAccessObject(db);
        if (!courses.findAll().isEmpty()) {
            return;
        }
        courses.saveAll(List.of(
                new Course("CSC207", "CSC207", "Software Design", "#ABCDDE"),
                new Course("CSC111", "CSC111", "Intro Python 2", "#D5EDF8")));

        new SqliteEventDataAccessObject(db).saveAll(List.of(
                new Event("csc207-t1", "Lab 1", "2026-10-12", true, "CSC207", new GradeInfo(15.0, 10.0, 8.0)),
                new Event("csc207-t2", "Midterm", "2026-10-15", true, "CSC207", new GradeInfo(20.0, 40.0, 36.0)),
                new Event("csc207-t3", "Project phase 1", "2026-11-27", true, "CSC207",
                        new GradeInfo(25.0, 36.0, null)),
                new Event("csc207-t4", "Final project", "2026-12-14", false, "CSC207",
                        new GradeInfo(35.0, 54.0, null)),
                new Event("csc111-t1", "Assignment 1", "2026-09-12", true, "CSC111", new GradeInfo(25.0, 42.0, 35.7)),
                new Event("csc111-t2", "Assignment 2", "2026-09-18", true, "CSC111", new GradeInfo(10.0, 20.0, 15.0)),
                new Event("csc111-t3", "Quiz", "2026-09-20", true, "CSC111", new GradeInfo(5.0, 5.0, 5.0)),
                new Event("csc111-t4", "Assignment 3", "2026-10-15", true, "CSC111", new GradeInfo(20.0, 30.0, 22.5)),
                new Event("csc111-t5", "Final exam", "2026-12-18", false, "CSC111", new GradeInfo(40.0, 60.0, null)),
                new Event("csc111-t6", "Office hours", "2026-12-10", false, "CSC111", null),
                new Event("personal-1", "Dentist", "2026-12-11", false, null, null)));
    }
}
