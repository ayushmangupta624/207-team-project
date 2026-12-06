package view;

import javax.swing.*;
import java.awt.*;
import java.util.List;

import interface_adapters.modify_calendar.ModifyCalendarController;
import interface_adapters.modify_calendar.ModifyCalendarViewModel;

// uses Controller to send information; uses ViewModel to recieve results
public class ModifyEventView extends JDialog {

    private final ModifyCalendarController controller;
    private final ModifyCalendarViewModel viewModel;

    // input fields (name, date, etc.)
    private final JTextField nameField = new JTextField(20); // text boxes
    private final JTextField dateField = new JTextField(20);

    private final JComboBox<String> courseBox = new JComboBox<>(); // dropdown menu

    private final JCheckBox completedBox = new JCheckBox(); // check boxes
    private final JCheckBox gradedBox = new JCheckBox();

    // optional grade fields (weight, etc.)
    private final JTextField weightField = new JTextField(10);
    private final JTextField totalField = new JTextField(10);
    private final JTextField earnedField = new JTextField(10);

    // buttons
    private final JButton saveButton = new JButton("Save Event");
    private final JButton cancelButton = new JButton("Cancel");

    // ID is null when creating a new event
    private String eventId;


    public ModifyEventView(Window owner, ModifyCalendarController controller,
                           ModifyCalendarViewModel viewModel, List<String> courseIds) {

        // Configure the popup window.
        super(owner, "Add Event", ModalityType.APPLICATION_MODAL);

        this.controller = controller;
        this.viewModel = viewModel;

        // Populate the course dropdown.
        courseBox.addItem("Personal");

        for (String courseId : courseIds) {
            if (!"ID-Personal".equals(courseId)) {
                courseBox.addItem(courseId);
            }
        }

        // Create a form with two columns.
        JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));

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

        // Create a separate panel for the buttons.
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));

        buttons.add(cancelButton);
        buttons.add(saveButton);

        // Place both panels inside the window.
        setLayout(new BorderLayout());
        add(form, BorderLayout.CENTER);
        add(buttons, BorderLayout.SOUTH);

        // Close the window when Cancel is clicked.
        cancelButton.addActionListener(e -> dispose());

        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        pack();
        setLocationRelativeTo(owner);
    }
}