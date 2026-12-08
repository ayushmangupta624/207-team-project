package use_cases.import_quercus;

import entities.Course;
import entities.Event;
import entities.GradeInfo;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Imports courses and assignments from Quercus into local storage.
 * Importing again updates names, dates and weights, but keeps what the student entered:
 * whether an assignment is completed, the mark they earned, and the weight and total they
 * entered themselves when Quercus doesn't know them.
 */
public class ImportQuercusInteractor implements ImportQuercusInputBoundary {

    private final QuercusGateway gateway;
    private final ImportQuercusDataAccessInterface dataAccess;
    private final ImportQuercusOutputBoundary presenter;

    public ImportQuercusInteractor(QuercusGateway gateway, ImportQuercusDataAccessInterface dataAccess,
                                   ImportQuercusOutputBoundary presenter) {
        this.gateway = gateway;
        this.dataAccess = dataAccess;
        this.presenter = presenter;
    }

    @Override
    public void execute() {
        List<Course> courses;
        List<Event> assignments = new ArrayList<>();
        try {
            courses = gateway.fetchCourses();
            for (Course course : courses) {
                for (Event assignment : gateway.fetchAssignments(course.getId())) {
                    assignments.add(keepStudentProgress(assignment));
                }
            }
        } catch (IOException e) {
            presenter.prepareFailView("Could not reach Quercus: " + e.getMessage());
            return;
        } catch (RuntimeException e) {
            // e.g. a response that is not the JSON we expect
            presenter.prepareFailView("Unexpected response from Quercus: " + e.getMessage());
            return;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            presenter.prepareFailView("Import was interrupted.");
            return;
        }

        try {
            dataAccess.saveCourses(courses);
            dataAccess.saveEvents(assignments);
        } catch (IllegalStateException e) {
            presenter.prepareFailView(e.getMessage());
            return;
        }
        presenter.prepareSuccessView(new ImportQuercusOutputData(courses.size(), assignments.size()));
    }

    // carry over completion and earned mark from a previous import of the same assignment
    private Event keepStudentProgress(Event imported) {
        Event existing = dataAccess.findEvent(imported.getId()).orElse(null);
        if (existing == null) {
            return imported;
        }
        // Quercus has no weight for it, so keep whatever the student entered
        GradeInfo grade = imported.getGrade().orElse(existing.getGrade().orElse(null));
        Double earned = existing.getGrade().map(GradeInfo::getEarned).orElse(null);
        if (grade != null && earned != null) {
            grade = new GradeInfo(grade.getWeight(), grade.getTotal(), earned);
        }
        boolean completed = existing.isCompleted() || (grade != null && grade.isMarked());
        return new Event(imported.getId(), imported.getName(), imported.getDate(), completed,
                imported.getCourseID(), grade);
    }
}
