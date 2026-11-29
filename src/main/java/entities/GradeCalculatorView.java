package entities;

import javax.swing.*;
import javax.swing.event.TableModelEvent;
import javax.swing.event.TableModelListener;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableModel;

public class GradeCalculatorView extends JPanel implements TableModelListener{
    private int courseIDs;
    private JTable gradeTable;
    private JTable resultTable;


    public GradeCalculatorView() {
        SwingUtilities.invokeLater(() -> {
            JPanel tablePanel = new JPanel();
            String[] names = {"one", "two"};
            Object[][] data = {{123, "test"},{456, "blah"}};
            gradeTable = new JTable(new DefaultTableModel(data, names));
            gradeTable.getModel().addTableModelListener(this);

            this.add(gradeTable);

            JFrame frame = new JFrame();
            frame.setContentPane(tablePanel);
            frame.pack();
            frame.setVisible(true);
        });
    }

    public void tableChanged(TableModelEvent e) {
        int row = e.getFirstRow();
        int column = e.getColumn();
        TableModel model = (TableModel)e.getSource();
        String columnName = model.getColumnName(column);
        Object data = model.getValueAt(row, column);

    };

    public void configTable() {
        DefaultTableModel defaultTableModel = new DefaultTableModel();
        gradeTable.setModel(defaultTableModel);
    }
}
