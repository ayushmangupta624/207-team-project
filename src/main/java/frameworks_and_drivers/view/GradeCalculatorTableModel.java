package frameworks_and_drivers.view;
import javax.swing.table.DefaultTableModel;

public class GradeCalculatorTableModel extends DefaultTableModel {
    public GradeCalculatorTableModel(Object[][] data, String[] columnNames) {
        super(data, columnNames);
    }
    public GradeCalculatorTableModel(Object[] columnNames, int rowCount) {super(columnNames, rowCount);}

    @Override
    public Class<?> getColumnClass(int columnIndex) {
        if (columnIndex == 1 || columnIndex == 2 || columnIndex == 3) {
            return Double.class;
        } else if (columnIndex == 0) {
            return String.class;
        }
        return super.getColumnClass(columnIndex);
    }
}
