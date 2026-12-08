package use_cases.modify_calendar;

// stores the result of successful operation
public class ModifyCalendarOutputData {

    private final String eventId;
    private final String message;

    public ModifyCalendarOutputData(String eventId, String message) {
        this.eventId = eventId;
        this.message = message;
    }

    public String getEventId() {
        return eventId;
    }

    public String getMessage() {
        return message;
    }

}
