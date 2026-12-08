package interface_adapters.import_quercus;

import use_cases.import_quercus.ImportQuercusOutputBoundary;
import use_cases.import_quercus.ImportQuercusOutputData;

public class ImportQuercusPresenter implements ImportQuercusOutputBoundary {

    private final ImportQuercusViewModel viewModel;

    public ImportQuercusPresenter(ImportQuercusViewModel viewModel) {
        this.viewModel = viewModel;
    }

    @Override
    public void prepareSuccessView(ImportQuercusOutputData outputData) {
        viewModel.setResult(true, String.format("Imported %d course(s) and %d assignment(s) from Quercus.",
                outputData.getCourseCount(), outputData.getAssignmentCount()));
    }

    @Override
    public void prepareFailView(String errorMessage) {
        viewModel.setResult(false, errorMessage);
    }
}
