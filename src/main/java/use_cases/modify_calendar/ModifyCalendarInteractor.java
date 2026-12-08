package use_cases.modify_calendar;

import entities.Event;
import entities.GradeInfo;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.UUID;

/**
 * Handles the business logic for creating, editing and deleting calendar events.
 */
public class ModifyCalendarInteractor implements ModifyCalendarInputBoundary {

    private final ModifyCalendarDataAccessInterface dataAccess;
    private final ModifyCalendarOutputBoundary presenter;

    // dependency injection: receive the DAO and presenter, instead of creating them inside the interactor
    public ModifyCalendarInteractor(ModifyCalendarDataAccessInterface dataAccess, ModifyCalendarOutputBoundary presenter) {

        this.dataAccess = dataAccess;
        this.presenter = presenter;
    }

    @Override
    public void saveEvent(ModifyCalendarInputData inputData) {

        String error = validate(inputData); // validate information before modifying

        if (error != null) { // if unsuccessful
            presenter.prepareFailView(error);
            return;
        }

        boolean isNew = inputData.getEventId() == null; // checking if event is new

        String eventId;

        if (isNew) { // if event is new, generate ID; else, retrieve ID
            eventId = UUID.randomUUID().toString();
        } else {
            eventId = inputData.getEventId();

            try {
                // check that event exists
                if (dataAccess.findById(eventId).isEmpty()) {
                    presenter.prepareFailView("Event not found.");
                    return;
                }
            } catch (IllegalStateException e) {
                // handle database lookup error
                presenter.prepareFailView(e.getMessage());
                return;
            }
        }

        String courseId = inputData.getCourseId(); // personal events have no course ID
        if ("ID-Personal".equals(courseId)) {
            courseId = null;
        }

        GradeInfo grade = null; // ungraded events do not need GradeInfo object
        if (inputData.isGraded()) {
            grade = new GradeInfo(inputData.getWeight(), inputData.getTotal(), inputData.getEarned());
        }

        // events are completed either by entering "completing" or by entering grade
        boolean completed = inputData.isCompleted() || (grade != null && grade.isMarked());

        // create the event using the validated information
        Event event = new Event(eventId, inputData.getName().trim(), inputData.getDate(), completed, courseId, grade);

        try {
            if (isNew) { // save new event
                dataAccess.add(event);
            } else { // replace existing event
                dataAccess.update(event);
            }
        } catch (IllegalStateException e) {
            // notify user if database operation fails
            presenter.prepareFailView(e.getMessage());
            return;
        }

        String message = isNew                   // condition
                ? "Event created successfully."  // if (new)
                : "Event updated successfully."; // else (existing)

        // create output data object, pass that object to the presenter
        presenter.prepareSuccessView(new ModifyCalendarOutputData(eventId, message));
    }

    @Override
    public void deleteEvent(String eventId) {

        try {
            // check that the event exists before deleting it
            if (eventId == null || dataAccess.findById(eventId).isEmpty()) {
                presenter.prepareFailView("Event not found.");
                return;
            }
            // delete event from storage
            dataAccess.delete(eventId);
        } catch (IllegalStateException e) {
            // notify user if deletion fails
            presenter.prepareFailView(e.getMessage());
            return;
        }

        // create output data object, pass that object to the presenter, notify presenter of successful deletion
        presenter.prepareSuccessView(new ModifyCalendarOutputData(eventId, "Event deleted successfully."));
    }

    @Override
    public void setCompleted(String eventId, boolean completed) {
        try {
            Event event = eventId == null ? null : dataAccess.findById(eventId).orElse(null);
            if (event == null) {
                presenter.prepareFailView("Event not found.");
                return;
            }
            // the entity refuses to un-complete an event that already has a mark
            event.markCompleted(completed);
            dataAccess.update(event);
        } catch (IllegalArgumentException | IllegalStateException e) {
            presenter.prepareFailView(e.getMessage());
            return;
        }

        String message = completed ? "Event marked complete." : "Event marked not complete.";
        presenter.prepareSuccessView(new ModifyCalendarOutputData(eventId, message));
    }

    // if input invalid, return an error message; if valid, return null
    private String validate(ModifyCalendarInputData inputData) {

        if (inputData.getName() == null || inputData.getName().isBlank()) { // name inputted
            return "Event name is required.";
        }

        if (inputData.getDate() == null) {              // date inputted
            return "Event date is required.";
        }

        try {                                           // date validity
            LocalDate.parse(inputData.getDate());
        } catch (DateTimeParseException e) {
            return "Enter a valid date (YYYY-MM-DD).";
        }

        if (inputData.getCourseId() == null || inputData.getCourseId().isBlank()) { // course/category inputted
            return "Please select a course or Personal.";
        }

        if (inputData.isGraded()) {                     // personal events are not gradable
            if ("ID-Personal".equals(inputData.getCourseId())) {
                return "Personal events cannot be graded.";
            }

            Double weight = inputData.getWeight();      // grade validity
            Double total = inputData.getTotal();
            Double earned = inputData.getEarned();

            if (weight == null || !Double.isFinite(weight) || weight < 0 || weight > 100) { // weight validity
                return "Weight must be between 0 and 100.";
            }

            if (total == null || !Double.isFinite(total) || total <= 0) { // total marks validity
                return "Total marks must be positive.";
            }

            if (earned != null && (!Double.isFinite(earned) || earned < 0)) { // earned marks validity
                return "Earned marks cannot be negative.";
            }
        }

        return null; // if everything was valid
    }
}