package frameworks_and_drivers.view;

import entities.Course;
import interface_adapters.grade_calc.GradeCalculatorController;
import interface_adapters.grade_calc.GradeCalculatorViewModel;
import interface_adapters.grade_calc.GradeCalculatorViewModelListener;
import interface_adapters.grade_calc.GradeTableController;
import use_cases.grade_calc.GradeCalculatorOutputData;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.Locale;
import java.util.Vector;

import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.event.TableModelEvent;
import javax.swing.event.TableModelListener;
import javax.swing.table.DefaultTableModel;

public class GradeCalculatorView extends JPanel implements TableModelListener, GradeCalculatorViewModelListener {

    private JTable gradeTable;
    private JTable resultTable;
    private JButton calculate;
    private JButton addRow;
    private JButton removeRow;
    private JComboBox<Course> courseDropdown;
    private final JTextField targetGrade = new JTextField(6);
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
        coursesPanel.add(new JLabel("Target grade (%):"));
        coursesPanel.add(targetGrade);

        gradeTable = new JTable(new GradeCalculatorTableModel(this.gradeTableNames, 0));
        gradeTable.getModel().addTableModelListener(this);
        gradeTable.setShowGrid(true);
        gradeTable.setGridColor(java.awt.Color.LIGHT_GRAY);
        gradeTable.setRowHeight(26);
        gradeTable.setFillsViewportHeight(true);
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
                model.addRow(new Object[]{"", null, null, null});
                int row = model.getRowCount() - 1;
                gradeTable.changeSelection(row, 0, false, false);
                gradeTable.scrollRectToVisible(gradeTable.getCellRect(row, 0, true));
                gradeTable.editCellAt(row, 0);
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

        resultTable = new JTable(new DefaultTableModel(new Object[][]{{0, 0, 0, "—"}},
                new String[]{"predicted", "current average", "marked weight (%)", "needed on remaining (%)"}));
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
                final String targetText = targetGrade.getText().trim();
                try {
                    final Double target = targetText.isEmpty() ? null : Double.valueOf(targetText);
                    gradeCalculatorController.execute(data, target);
                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(GradeCalculatorView.this,
                            "Enter a numeric target percentage or leave it blank.",
                            "Invalid target", JOptionPane.ERROR_MESSAGE);
                }
            }
        });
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
    public void gradesChanged(double predicted, double average) {
        DefaultTableModel model = (DefaultTableModel) resultTable.getModel();
        model.setValueAt(String.format(Locale.ROOT, "%.2f", predicted), 0, 0);
        model.setValueAt(String.format(Locale.ROOT, "%.2f", average), 0, 1);
    }

    @Override
    public void gradesChanged(GradeCalculatorOutputData response) {
        DefaultTableModel model = (DefaultTableModel) resultTable.getModel();
        model.setValueAt(String.format(Locale.ROOT, "%.2f", response.getPredicted()), 0, 0);
        model.setValueAt(String.format(Locale.ROOT, "%.2f", response.getAverage()), 0, 1);
        model.setValueAt(String.format(Locale.ROOT, "%.2f", response.getWeightCompleted()), 0, 2);
        final Double required = response.getRequiredAverage();
        model.setValueAt(required == null ? "—" : String.format(Locale.ROOT, "%.2f", required), 0, 3);
    }

    @Override
    public void errorRisen(String error) {
        JOptionPane.showMessageDialog(null, error);
    }

    public void setGradeTableController(GradeTableController gradeTableController) {
        this.gradeTableController = gradeTableController;
        Course selected = (Course) courseDropdown.getSelectedItem();
        if (selected != null) {
            this.gradeTableController.display(selected);
        }
    }

    public void setGradeCalculatorController(GradeCalculatorController gradeCalculatorController) {
        this.gradeCalculatorController = gradeCalculatorController;
    }
}
