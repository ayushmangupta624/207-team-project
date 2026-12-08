package frameworks_and_drivers.view;

import interface_adapters.courses_grade_breakdown.CoursePanelState;
import interface_adapters.courses_grade_breakdown.CoursesGBController;
import interface_adapters.courses_grade_breakdown.CoursesGBViewModel;
import interface_adapters.courses_grade_breakdown.CoursesGBViewModelListener;

import javax.swing.JPanel;
import javax.swing.BoxLayout;
import javax.swing.JScrollPane;
import java.awt.BorderLayout;
import java.util.ArrayList;

public class CoursesGBView extends JPanel implements CoursesGBViewModelListener {

    private final CoursesGBViewModel viewModel;
    private final CoursesGBController controller;

    private final JPanel listPanel = new JPanel();
    private final ArrayList<CoursePanel> coursePanels = new ArrayList<>();

    public CoursesGBView(CoursesGBViewModel viewModel,
                         CoursesGBController controller) {
        this.viewModel = viewModel;
        this.controller = controller;
        viewModel.addListener(this);

        listPanel.setLayout(new BoxLayout(listPanel, BoxLayout.Y_AXIS));
        JPanel top = new JPanel(new BorderLayout());
        top.add(listPanel, BorderLayout.NORTH);

        setLayout(new BorderLayout());
        add(new JScrollPane(top), BorderLayout.CENTER);

    }

    // loads courses
    public void loadCourses() {
        controller.loadCourses();
    }

    @Override
    public void viewModelChanged() {
        showPanels();
    }

    private void showPanels() {
        ArrayList<CoursePanelState> states = viewModel.getPanels();

        if (sameCourses(states)) {
            for (int i = 0; i < states.size(); i++ ) {
                coursePanels.get(i).update(states.get(i));
            }
        } else {
            rebuild(states);
        }

        listPanel.revalidate();
        listPanel.repaint();

    }

    // True if there's already one CoursePanel per state
    private boolean sameCourses(ArrayList<CoursePanelState> states) {
        if (states.size() != coursePanels.size()) {
            return false;
        }
        for (int i = 0; i < states.size(); i++) {
            if (!states.get(i).getCourseId().equals(coursePanels.get(i).getCourseId())) {
                return false;
            }
        }
        return true;
    }

    // clears everything on listPanel and rebuilds
    private void rebuild(ArrayList<CoursePanelState> states) {
        listPanel.removeAll();
        coursePanels.clear();
        for (CoursePanelState state : states) {
            CoursePanel panel = new CoursePanel(controller);
            panel.update(state);
            coursePanels.add(panel);
            listPanel.add(panel);
        }
    }

}
