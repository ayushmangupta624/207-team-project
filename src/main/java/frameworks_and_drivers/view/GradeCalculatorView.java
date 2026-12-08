package frameworks_and_drivers.view;

import entities.*;
import interface_adapters.grade_calc.GradeCalculatorController;
import interface_adapters.grade_calc.GradeCalculatorViewModel;
import interface_adapters.grade_calc.GradeCalculatorViewModelListener;
import interface_adapters.grade_calc.GradeTableController;
import use_cases.grade_calc.GradeCalculatorInputData;

import javax.swing.*;
import javax.swing.event.TableModelEvent;
import javax.swing.event.TableModelListener;
import javax.swing.table.DefaultTableModel;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.Vector;

public class GradeCalculatorView extends JPanel implements TableModelListener, GradeCalculatorViewModelListener {

    private JTable gradeTable;
    private JTable resultTable;
    private JButton calculate;
    private JButton addRow;
    private JButton removeRow;
    private JComboBox<Course> courseDropdown;
    private final JTextField targetField = new JTextField(5);
    private final String[] gradeTableNames = new String[]{"name", "total points", "points earned", "weight"};

    private GradeCalculatorViewModel gradeCalculatorViewModel;
    private GradeTableController gradeTableController = null;
    private GradeCalculatorController gradeCalculatorController = null;

    public GradeCalculatorView(GradeCalculatorViewModel gradeCalculatorViewModel) {
        this.gradeCalculatorViewModel = gradeCalculatorViewModel;
        this.gradeCalculatorViewModel.addListener(this);
        Course[] courses = this.gradeCalculatorViewModel.getState().getCourses();

        JPanel coursesPanel = new JPanel();
        courseDropdown = new JComboBox<>(courses);
        courseDropdown.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                Course course = (Course) courseDropdown.getSelectedItem();
                gradeTableController.display(course);
            }
        });
        coursesPanel.add(courseDropdown);

        gradeTable = new JTable(new GradeCalculatorTableModel(this.gradeTableNames, 0));
        gradeTable.getModel().addTableModelListener(this);
        gradeTable.putClientProperty("terminateEditOnFocusLost", true);
        JScrollPane tablePanel = new JScrollPane(gradeTable);

        JPanel buttons = new JPanel();
        addRow = new JButton("Add Row");
        buttons.add(addRow);
        removeRow = new JButton("Delete Row");
        buttons.add(removeRow);

        // add row to end of table when button is clicked
        addRow.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                DefaultTableModel model = (DefaultTableModel) gradeTable.getModel();
                model.addRow(new Object[]{});
            }
        });

        //remove all selected rows from table when button is clicked
        removeRow.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                int[] rows = gradeTable.getSelectedRows();
                int count = 0;
                DefaultTableModel model = (DefaultTableModel) gradeTable.getModel();
                // delete all selected rows
                for (int row : rows) {
                    model.removeRow(row - count);
                    count++;
                }
            }
        });

        resultTable = new JTable(new DefaultTableModel(new Object[][]{{0, 0, "-"}},
                new String[]{"predicted", "average", "needed on remaining"}));
        resultTable.getModel().addTableModelListener(this);
        JScrollPane resultTablePanel = new JScrollPane(resultTable);

        JPanel calculateButton = new JPanel();
        calculate = new JButton("Calculate");
        calculate.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                DefaultTableModel model = (DefaultTableModel) gradeTable.getModel();
                Vector<Vector> dataVector = model.getDataVector();
                Object[][] data = new Object[dataVector.size()][4];
                for (int row = 0; row < dataVector.size(); row++) {
                    data[row] = dataVector.get(row).toArray();
                }
                Double target;
                try {
                    String text = targetField.getText().trim();
                    target = text.isEmpty() ? null : Double.valueOf(text);
                } catch (NumberFormatException ex) {
                    errorRisen("Target grade must be a number.");
                    return;
                }
                gradeCalculatorController.execute(data, target);
            }
        });
        calculateButton.add(new JLabel("Target grade (%):"));
        calculateButton.add(targetField);
        calculateButton.add(calculate);


        this.setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        this.add(coursesPanel);
        this.add(tablePanel);
        this.add(buttons);
        this.add(calculateButton);
        this.add(resultTablePanel);

    }

    public void tableChanged(TableModelEvent e) {
    };

    @Override
    public void tableChanged() {
        DefaultTableModel model = (DefaultTableModel) this.gradeTable.getModel();
        // Delete all current rows from the grade table
        model.setRowCount(0);
        model.setDataVector(gradeCalculatorViewModel.getState().getData(), gradeTableNames);
    }


    @Override
    public void gradesChanged(double predicted, double average, Double required) {
        DefaultTableModel model = (DefaultTableModel) resultTable.getModel();
        model.setValueAt(String.format("%.02f", predicted), 0, 0);
        model.setValueAt(String.format("%.02f", average), 0, 1);
        model.setValueAt(required == null ? "-" : String.format("%.02f", required), 0, 2);
    }

    @Override
    public void errorRisen(String error) {
        JOptionPane.showMessageDialog(null, error);
    }

    /*
     * Reloads the course dropdown from the view model, keeping the selected course if it still exists.
     * Loads the table if no course was selected before.
     */
    public void refreshCourses() {
        Course previous = (Course) courseDropdown.getSelectedItem();
        Course[] courses = gradeCalculatorViewModel.getState().getCourses();
        courseDropdown.setModel(new DefaultComboBoxModel<>(courses));
        if (previous != null) {
            for (Course course : courses) {
                if (course.getId().equals(previous.getId())) {
                    courseDropdown.setSelectedItem(course);
                    return;
                }
            }
        }
        if (courseDropdown.getSelectedItem() != null && gradeTableController != null) {
            gradeTableController.display((Course) courseDropdown.getSelectedItem());
        }
    }

    public void setGradeTableController(GradeTableController gradeTableController) {
        this.gradeTableController = gradeTableController;
    }

    public void setGradeCalculatorController(GradeCalculatorController gradeCalculatorController) {
        this.gradeCalculatorController = gradeCalculatorController;
    }
}
