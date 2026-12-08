package frameworks_and_drivers.view;

import javax.swing.JDialog;
import javax.swing.JTextField;
import javax.swing.JComboBox;
import javax.swing.JCheckBox;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import java.awt.Window;
import java.awt.GridLayout;
import java.awt.FlowLayout;
import java.awt.BorderLayout;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.util.List;

import interface_adapters.modify_calendar.ModifyCalendarController;
import interface_adapters.modify_calendar.ModifyCalendarViewModel;

// uses Controller to send information; uses ViewModel to recieve results
public class ModifyEventView extends JDialog {

    // send the user's request to the interactor
    private final ModifyCalendarController controller;
    // stores results prepared by the presenter
    private final ModifyCalendarViewModel viewModel;


    // input fields (name, date, etc.)
    private final JTextField nameField = new JTextField(20); // text boxes
    private final JTextField dateField = new JTextField(20);

    private final JComboBox<String> courseBox = new JComboBox<>(); // dropdown menu

    private final JCheckBox completedBox = new JCheckBox(); // check boxes (boolean)
    private final JCheckBox gradedBox = new JCheckBox();

    // optional grade fields (weight, etc.)
    private final JTextField weightField = new JTextField(10);
    private final JTextField totalField = new JTextField(10);
    private final JTextField earnedField = new JTextField(10);

    // buttons
    private final JButton saveButton = new JButton("Save Event");
    private final JButton cancelButton = new JButton("Cancel");
    private final JButton deleteButton = new JButton("Delete Event");


    // ID is null when creating a new event
    // if existing ID, then we are editing
    private String eventId;

    // listener will run handleResult when it receives a notification
    private final PropertyChangeListener resultListener = this::handleResult;

    public ModifyEventView(Window owner, ModifyCalendarController controller,
                           ModifyCalendarViewModel viewModel, List<String> courseIds) {

        // configure the popup window
        // calls the constructor of JDialog (parent class)
        // application model only allows user to interact with the popup when open
        super(owner, "Add Event", ModalityType.APPLICATION_MODAL);

        this.controller = controller;
        this.viewModel = viewModel;

        // populate the course dropdown
        courseBox.addItem("Personal");

        for (String courseId : courseIds) {
            if (!"ID-Personal".equals(courseId)) {
                courseBox.addItem(courseId);
            }
        }

        // create the panel containing the input fields
        // GridLayout automatically arranges in rows
        // 0 automatic rows, 2 columns
        JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));

        // create border for panel
        form.setBorder(BorderFactory.createEmptyBorder(
                15, 15, 15, 15));

        form.add(new JLabel("Event name:"));
        form.add(nameField);

        form.add(new JLabel("Date (YYYY-MM-DD):"));
        form.add(dateField);

        form.add(new JLabel("Course:"));
        form.add(courseBox);

        form.add(new JLabel("Completed:"));
        form.add(completedBox);

        form.add(new JLabel("Graded:"));
        form.add(gradedBox);

        form.add(new JLabel("Weight (%):"));
        form.add(weightField);

        form.add(new JLabel("Total marks:"));
        form.add(totalField);

        form.add(new JLabel("Earned marks:"));
        form.add(earnedField);

        // create a separate panel for the buttons
        // FlowLayout arranges thing horizontally
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));

        buttons.add(deleteButton);
        buttons.add(cancelButton);
        buttons.add(saveButton);

        // place both panels inside the window
        setLayout(new BorderLayout());
        add(form, BorderLayout.CENTER);
        add(buttons, BorderLayout.SOUTH);

        // close the window
        cancelButton.addActionListener(e -> dispose());

        // save event, send information to controller
        saveButton.addActionListener(e -> saveEvent());

        // ask for confirmation before deleting
        deleteButton.addActionListener(e -> deleteEvent());

        // enable or disable grade fields based on if graded or not
        gradedBox.addActionListener(e -> updateGradeFields());

        // enable or disable grade fields based on if personal or course
        courseBox.addActionListener(e -> updateGradeFields());
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        // connect view to viewmodel so it gets notified when a change occurs
        viewModel.addPropertyChangeListener(resultListener);

        // deleteButton is initially not needed (should not be visible)
        deleteButton.setVisible(false);

        // disable or enable grading fields based on choice
        updateGradeFields();

        // dispose of information on close
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        pack(); // automatically fit components
        setLocationRelativeTo(owner); // centers the popup over main app
    }

    // when save is clicked, reads information and sends to controller
    public void setInitialDate(String date) {
        dateField.setText(date);
    }

    private void saveEvent() {

        String name = nameField.getText();
        String date = dateField.getText();
        String courseId = (String) courseBox.getSelectedItem();

        boolean completed = completedBox.isSelected();
        boolean graded = gradedBox.isSelected();

        if ("Personal".equals(courseId)) { // for handling personal events
            courseId = "ID-Personal";
        }

        Double weight; // Double can be null
        Double total;
        Double earned;

        try {
            weight = graded ? parseNumber(weightField) : null; // ternary operator for if-else
            total = graded ? parseNumber(totalField) : null;
            earned = graded ? parseNumber(earnedField) : null;
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(
                    this, "Please enter valid numbers",
                    "Invalid input", JOptionPane.ERROR_MESSAGE);
            return;
        }
        // controller makes inputData, sends to interactor
        controller.saveEvent(eventId, name, date, courseId, completed, graded, weight, total, earned);
    }

    // parse text from fields into numbers or null
    private Double parseNumber(JTextField field) {
        String text = field.getText().trim();
        if (text.isEmpty()) {
            return null;
        }
        return Double.valueOf(text);
    }

    // decide whether grade fields should be enabled
    private void updateGradeFields() {
        boolean isPersonal = "Personal".equals(courseBox.getSelectedItem());
        if (isPersonal) {
            gradedBox.setSelected(false); // unchecks box
        }
        gradedBox.setEnabled(!isPersonal); // prevent user from interacting
        boolean enableGradeFields = !isPersonal && gradedBox.isSelected(); // not personal and gradable
        weightField.setEnabled(enableGradeFields); // should they be enabled based on boolean above
        totalField.setEnabled(enableGradeFields);
        earnedField.setEnabled(enableGradeFields);
    }

    // put existing information into the fields for event editing purposes
    public void loadEvent(String eventId, String name, String date, String courseId, boolean completed,
                          boolean graded, Double weight, Double total, Double earned) {

        // store ID of event being edited
        this.eventId = eventId;

        // title of window
        setTitle("Edit Event");

        // fill in the existing information
        nameField.setText(name);
        dateField.setText(date);

        // select course/personal
        if (courseId == null || "ID-Personal".equals(courseId)) {
            courseBox.setSelectedItem("Personal");
        }
        else {
            courseBox.setSelectedItem(courseId);
        }

        // set existing checkbox values
        completedBox.setSelected(completed);
        gradedBox.setSelected(graded);

        // fill in weight (if-else for null)
        weightField.setText(weight == null ? "" : weight.toString());
        totalField.setText(total == null ? "" : total.toString());
        earnedField.setText(earned == null ? "" : earned.toString());

        deleteButton.setVisible(true); // user can delete event
        updateGradeFields(); // since we could be switching to personal
        pack(); // fit to window
        setLocationRelativeTo(getOwner()); // recenter popup against window
    }

    // when delete is clicked
    private void deleteEvent() {
        // does event exist
        if (eventId == null) {
            return;
        }
        // ask user to confirm
        int choice = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to delete?", "Delete Event", JOptionPane.YES_NO_OPTION);
        // if yes, send deletion request to controller
        if (choice == JOptionPane.YES_OPTION) {
            controller.deleteEvent(eventId);
        }
    }

    // tell user whether request worked or failed (and why)
    private void handleResult(PropertyChangeEvent event) {
        // show success message
        if (viewModel.isSuccessful()) {
            JOptionPane.showMessageDialog(this, viewModel.getMessage(),
                    "Success", JOptionPane.INFORMATION_MESSAGE);
            dispose(); // close window
        }
        // show error message
        else {
            JOptionPane.showMessageDialog(this, viewModel.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // remove listener then close
    @Override
    public void dispose() {
        // if viewModel does exist, remove window's listener
        if (viewModel != null) {
            // the window will no longer receive notifications, which should be reserved for active windows
            viewModel.removePropertyChangeListener(resultListener);
        }
        super.dispose(); // actually close window
    }
}
