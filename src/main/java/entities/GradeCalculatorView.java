package entities;

import javax.swing.*;
import javax.swing.event.TableModelEvent;
import javax.swing.event.TableModelListener;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class GradeCalculatorView extends JPanel implements TableModelListener, GradeCalculatorViewModelListener{

    private JTable gradeTable;
    private JTable resultTable;
    private JButton calculate;
    private JButton addRow;
    private JButton removeRow;
    private JComboBox<Course> courseDropdown;

    private GradeCalculatorViewModel gradeCalculatorViewModel;
    private GradeCalculatorController gradeCalculatorController;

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
                    System.out.println(course);
                }
            });
            coursesPanel.add(courseDropdown);

            String[] names = {"one", "two"};
            Object[][] data = {{123, "test"},{456, "blah"}};
            gradeTable = new JTable(new DefaultTableModel(data, names));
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
                    model.addRow(new Object[]{4123, "a"});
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
                    Object[][] data = {{68, 60}};
                    String[] names = {"predicted", "average"};
                    DefaultTableModel model = (DefaultTableModel) resultTable.getModel();
                    resultTable.setValueAt(data[0][0], 0, 0);
                    resultTable.setValueAt(data[0][1], 0, 1);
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
            String columnName = model.getColumnName(column);
            Object data = model.getValueAt(row, column);
            System.out.println("change at row" + row);
            System.out.println(data);
        } else {
            System.out.println("row added or deleted");
        }
    };

    @Override
    public void stateChanged() {
        System.out.println("when does this get used again?");
    }
}
