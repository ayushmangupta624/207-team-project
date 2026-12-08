package interface_adapters.courses_grade_breakdown;

import java.util.ArrayList;

// Holds the screen
// One CoursePanelState per course
public class CoursesGBViewModel {
    private final ArrayList<CoursesGBViewModelListener> listeners = new ArrayList<>();

    private ArrayList<CoursePanelState> panels = new ArrayList<>();

    public ArrayList<CoursePanelState> getPanels() { return panels; }
    // return panel for the given courseId, null if no panel
    public CoursePanelState getPanel(String courseId) {
        for (CoursePanelState panel : panels) {
            if (panel.getCourseId().equals(courseId)) {
                return panel;
            }
        }
        return null;
    }

    public void setPanels(ArrayList<CoursePanelState> panels) {
        this.panels = panels;
    }

    public void addPanel(CoursePanelState panel) {
        this.panels.add(panel);
    }

    public void addListener(CoursesGBViewModelListener listener) {
        listeners.add(listener);
    }

    public void notifyListeners() {
        for (CoursesGBViewModelListener listener : listeners) {
            listener.viewModelChanged();
        }
    }

}
