package entities;

import javax.swing.*;
import javax.swing.event.TableModelEvent;
import javax.swing.event.TableModelListener;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.Vector;

public class GradeCalculatorView extends JPanel implements TableModelListener, GradeCalculatorViewModelListener{

    private JTable gradeTable;
    private JTable resultTable;
    private JButton calculate;
    private JButton addRow;
    private JButton removeRow;
    private JComboBox<Course> courseDropdown;
    private final String[] gradeTableNames = new String[]{"name", "total points", "points earned", "weight"};

    private GradeCalculatorViewModel gradeCalculatorViewModel;
    private GradeTableController gradeTableController = null;
    private GradeCalculatorController gradeCalculatorController = null;

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame();
            GradeCalculatorViewModel testView = new GradeCalculatorViewModel();
            GradeCalculatorState testState = new GradeCalculatorState();
            Course[] testCourses = new Course[]{new Course("1", "CSC207", "software design", "E7C582"),
            new Course("2", "MAT235", "multivariable calculus", "E77577")};
            testState.setCourses(testCourses);
            testView.setState(testState);
            GradeCalculatorView test = new GradeCalculatorView(testView);
            test.setOpaque(true);
            frame.setPreferredSize(new Dimension(600, 400));
            frame.setContentPane(test);
            frame.pack();
            frame.setVisible(true);
        });
    }

    public GradeCalculatorView(GradeCalculatorViewModel gradeCalculatorViewModel) {
        this.gradeCalculatorViewModel = gradeCalculatorViewModel;
        this.gradeCalculatorViewModel.addListener(this);
        Course[] courses = this.gradeCalculatorViewModel.getState().getCourses();
        SwingUtilities.invokeLater(() -> {
            JPanel coursesPanel = new JPanel();
            courseDropdown = new JComboBox<>(courses);
            courseDropdown.addActionListener(new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    //TODO: make this call an interactor to get course data from database
                    Course course = (Course) courseDropdown.getSelectedItem();
                    gradeTableController.display(course);
                }
            });
            coursesPanel.add(courseDropdown);

            gradeTable = new JTable(new GradeCalculatorTableModel(this.gradeTableNames, 0));
            gradeTable.getModel().addTableModelListener(this);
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
                    // TODO: save deleted rows to allow undos?
                    DefaultTableModel model = (DefaultTableModel) gradeTable.getModel();
                    // delete all selected rows
                    for (int row : rows) {
                        model.removeRow(row - count);
                        count++;
                    }
                }
            });

            resultTable = new JTable(new DefaultTableModel(new Object[][]{{0,0}},
                    new String[]{"predicted", "average"}));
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
                        System.out.println(dataVector.get(row).toString());
                    }
                    GradeCalculatorInputData inputData = new GradeCalculatorInputData(data);
                    gradeCalculatorController.execute(inputData);
                }
            });
            calculateButton.add(calculate);


            this.setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
            this.add(coursesPanel);
            this.add(tablePanel);
            this.add(buttons);
            this.add(calculateButton);
            this.add(resultTablePanel);

        });
    }

    public void tableChanged(TableModelEvent e) {
        int row = e.getFirstRow();
        int column = e.getColumn();
        TableModel model = (TableModel)e.getSource();
        if (e.getType() == TableModelEvent.UPDATE) {
            System.out.println("change at row" + row + ", column" + column);
        } else {
            System.out.println("row added or deleted");
        }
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
        System.out.println("calculated grades");
        DefaultTableModel model = (DefaultTableModel) resultTable.getModel();
        model.setValueAt(String.format("%.02f", predicted), 0, 0);
        model.setValueAt(String.format("%.02f", average), 0, 1);
    }

    @Override
    public void errorRisen(String error) {
        JOptionPane.showMessageDialog(null, error);
    }

    public void setGradeTableController(GradeTableController gradeTableController) {
        this.gradeTableController = gradeTableController;
    }

    public void setGradeCalculatorController(GradeCalculatorController gradeCalculatorController) {
        this.gradeCalculatorController = gradeCalculatorController;
    }
}
