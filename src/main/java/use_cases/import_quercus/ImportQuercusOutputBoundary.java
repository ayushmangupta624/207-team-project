package use_cases.import_quercus;

public interface ImportQuercusOutputBoundary {

    void prepareSuccessView(ImportQuercusOutputData outputData);

    void prepareFailView(String errorMessage);
}
