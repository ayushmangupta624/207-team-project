package interface_adapters.modify_calendar;

import use_cases.modify_calendar.ModifyCalendarInputBoundary;
import use_cases.modify_calendar.ModifyCalendarInputData;

// takes information from GUI and packages it into a single object to be handed to the interactor
public class ModifyCalendarController {

    private final ModifyCalendarInputBoundary interactor;

    public ModifyCalendarController(ModifyCalendarInputBoundary interactor) {
        this.interactor = interactor;
    }

    // recieves event information from the GUI
    public void saveEvent(String eventId, String name, String date, String courseId,
                          boolean completed, boolean graded, Double weight, Double total, Double earned) {

        // package the information into an InputData object
        ModifyCalendarInputData inputData = new ModifyCalendarInputData(
                eventId, name, date, courseId, completed, graded, weight, total, earned);

        // passes the request to the interactor
        interactor.saveEvent(inputData);
    }


    public void deleteEvent(String eventId) {
        interactor.deleteEvent(eventId);
    }

    public void setCompleted(String eventId, boolean completed) {
        interactor.setCompleted(eventId, completed);
    }


}
