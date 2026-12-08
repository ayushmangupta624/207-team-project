package interface_adapters.modify_calendar;

import use_cases.modify_calendar.ModifyCalendarOutputBoundary;
import use_cases.modify_calendar.ModifyCalendarOutputData;

// recieves result from interactor; updates ViewModel and prepares result for displaying
public class ModifyCalendarPresenter implements ModifyCalendarOutputBoundary {

    private final ModifyCalendarViewModel viewModel;

    public ModifyCalendarPresenter(ModifyCalendarViewModel viewModel) {
        this.viewModel = viewModel;
    }

    @Override
    public void prepareSuccessView(ModifyCalendarOutputData outputData) {
        viewModel.setResult(true, outputData.getEventId(), outputData.getMessage());
    }

    @Override
    public void prepareFailView(String errorMessage) {
        viewModel.setResult(false, null, errorMessage);
    }
}
