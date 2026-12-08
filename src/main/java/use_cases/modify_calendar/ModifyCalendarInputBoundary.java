package use_cases.modify_calendar;

// defines which operations the interactor must support
public interface ModifyCalendarInputBoundary {

    // create or update event
    void saveEvent(ModifyCalendarInputData inputData);

    // delete event using ID
    void deleteEvent(String eventID);

    // mark an event as completed or not completed
    void setCompleted(String eventId, boolean completed);
}
