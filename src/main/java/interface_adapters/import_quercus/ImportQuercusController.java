package interface_adapters.import_quercus;

import use_cases.import_quercus.ImportQuercusInputBoundary;

public class ImportQuercusController {

    private final ImportQuercusInputBoundary interactor;

    public ImportQuercusController(ImportQuercusInputBoundary interactor) {
        this.interactor = interactor;
    }

    public void importFromQuercus() {
        interactor.execute();
    }
}
