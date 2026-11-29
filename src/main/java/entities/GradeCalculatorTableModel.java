package entities;
import javax.swing.*;
import javax.swing.event.TableModelEvent;
import javax.swing.event.TableModelListener;
import javax.swing.table.AbstractTableModel;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableModel;

public class GradeCalculatorTableModel extends DefaultTableModel {
    private String[] columnNames;
    private Object[][] data;

    public GradeCalculatorTableModel(String[] columnNames, Object[][] data) {
        super(data, columnNames);
    }

    /*
    * Takes a course ID and uses the data access interface to get assessment data (name, weight, grade)
    * to store as a data vector
    */
    public GradeCalculatorTableModel(int courseID) {

    }

    public int getColumnCount() {return columnNames.length;}
    public int getRowCount() {return data.length;}
    public String getColumnName(int col) {return columnNames[col];}
    public Object getValueAt(int row, int col) {return data[row][col];}
    public Class<?> getColumnClass(int col) {return getValueAt(0, col).getClass();}

}
