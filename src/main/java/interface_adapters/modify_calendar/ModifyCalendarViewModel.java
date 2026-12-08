package interface_adapters.modify_calendar;

import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;

// stores information that the View needs to display; notifies View when information changes
public class ModifyCalendarViewModel {

    private boolean successful; // whether the operation worked
    private String eventId;     // which event was modified
    private String message;     // what message to display
    private final PropertyChangeSupport support = new PropertyChangeSupport(this);

    public void setResult(boolean successful, String eventId, String message) {
        this.successful = successful;
        this.eventId = eventId;
        this.message = message;

        // notifies listeners that a result is available
        support.firePropertyChange("result", null, message);
    }

    public boolean isSuccessful() {return successful;}

    public String getEventId() {return eventId;}

    public String getMessage() {return message;}

    public void addPropertyChangeListener(PropertyChangeListener listener) {
        support.addPropertyChangeListener(listener);
    }

    public void removePropertyChangeListener(PropertyChangeListener listener) {
        support.removePropertyChangeListener(listener);
    }
}
