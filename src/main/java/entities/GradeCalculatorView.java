package entities;

import javax.swing.*;
import javax.swing.event.TableModelEvent;
import javax.swing.event.TableModelListener;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class GradeCalculatorView extends JPanel implements TableModelListener{
    private int courseIDs;
    private JTable gradeTable;
    private JTable resultTable;
    private JButton calculate;
    private JButton addRow;
    private JButton removeRow;
    private GradeCalculatorViewModel gradeCalculatorViewModel;
    private JComboBox<Course> courseDropdown;

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame();
            GradeCalculatorView test = new GradeCalculatorView();
            test.setOpaque(true);
            frame.setPreferredSize(new Dimension(600, 400));
            frame.setContentPane(test);
            frame.pack();
            frame.setVisible(true);
        });
    }

    public GradeCalculatorView() {
        SwingUtilities.invokeLater(() -> {
            courseDropdown = new JComboBox<Course>();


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

            this.setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
            this.add(tablePanel);
            this.add(buttons);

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
}
