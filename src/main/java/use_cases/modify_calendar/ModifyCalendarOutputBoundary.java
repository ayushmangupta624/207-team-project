package use_cases.modify_calendar;

// defines how results (successful or errors) are communicated to presenter
public interface ModifyCalendarOutputBoundary {

    void prepareSuccessView(ModifyCalendarOutputData outputData);

    void prepareFailView(String errorMessage);
}
