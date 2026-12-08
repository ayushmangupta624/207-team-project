package interface_adapters.import_quercus;

/** Result of the last import, read by the view once the import finishes. */
public class ImportQuercusViewModel {

    private boolean successful;
    private String message;

    public void setResult(boolean successful, String message) {
        this.successful = successful;
        this.message = message;
    }

    public boolean isSuccessful() {
        return successful;
    }

    public String getMessage() {
        return message;
    }
}
