package frameworks_and_drivers.view;


import interface_adapters.courses_grade_breakdown.CoursePanelState;
import interface_adapters.courses_grade_breakdown.CoursesGBController;
import use_cases.courses_grade_breakdown.table.SortColumn;

import javax.swing.JPanel;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JCheckBox;
import javax.swing.JTable;
import javax.swing.BorderFactory;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.FlowLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

// The panel for a course
public class CoursePanel extends JPanel {

    private static final String COLLAPSED_ARROW = "▶";
    private static final String EXPANDED_ARROW = "▼";
    private static final String SORTED_ASCENDING = "▴";
    private static final String SORTED_DESCENDING = "▾";

    // Table columns in order
    private static final String[] COLUMN_NAMES = {"Earned %", "Weight %", "Mark", "Total", "Name", "Due Date"};
    private static final String[] COLUMN_KEYS = {SortColumn.PERCENT, SortColumn.WEIGHT,
            SortColumn.MARK, SortColumn.TOTAL, SortColumn.NAME, SortColumn.DUE_DATE};

    public CoursePanel(CoursesGBController controller) {
        this.controller = controller;
        buildLayout();
        addListeners();
    }

    private final CoursesGBController controller;
    private CoursePanelState state;

    private final JButton toggleButton = new JButton(EXPANDED_ARROW);
    private final JLabel headerLabel = new JLabel();
    private final JCheckBox pendingBox = new JCheckBox("mark pending");
    private final JCheckBox incompleteBox = new JCheckBox("incomplete");
    private final JCheckBox unweightedBox = new JCheckBox("unweighted");
    private final JTable table = new JTable();
    private final JPanel body = new JPanel(new BorderLayout());

    public String getCourseId() {
        return state.getCourseId();
    }

    public void update(CoursePanelState newState) {
        this.state = newState;

        headerLabel.setText(state.getHeaderText());
        pendingBox.setSelected(state.isShowPendingMark());
        incompleteBox.setSelected(state.isShowIncomplete());
        unweightedBox.setSelected(state.isShowUnweighted());

        showTable();
        showExpanded(state.isExpanded());
    }


    // Building the layout
    private void buildLayout() {
        setLayout(new BorderLayout());
        setBorder(BorderFactory.createMatteBorder(0,0,1,0, new Color(40,40,40)));

        toggleButton.setBorderPainted(false);
        toggleButton.setContentAreaFilled(false);
        toggleButton.setFocusPainted(false);
        headerLabel.setFont(headerLabel.getFont().deriveFont(Font.BOLD, 16f));

        JPanel headerRow = new JPanel(new FlowLayout(FlowLayout.LEFT));
        headerRow.add(toggleButton);
        headerRow.add(headerLabel);

        JPanel filterRow = new JPanel(new FlowLayout(FlowLayout.LEFT));
        filterRow.add(new JLabel("Show:"));
        filterRow.add(pendingBox);
        filterRow.add(incompleteBox);
        filterRow.add(unweightedBox);

        table.getTableHeader().setReorderingAllowed(false);
        JPanel tablePanel = new JPanel(new BorderLayout());
        tablePanel.add(table.getTableHeader(), BorderLayout.NORTH);
        tablePanel.add(table, BorderLayout.CENTER);

        body.add(filterRow, BorderLayout.NORTH);
        body.add(tablePanel, BorderLayout.CENTER);

        add(headerRow, BorderLayout.NORTH);
        add(body, BorderLayout.CENTER);
    }

    private void addListeners() {
        toggleButton.addActionListener(new ToggleListener());

        OptionsListener optionsListener = new OptionsListener();
        pendingBox.addActionListener(optionsListener);
        incompleteBox.addActionListener(optionsListener);
        unweightedBox.addActionListener(optionsListener);

        table.getTableHeader().addMouseListener(new HeaderClickListener());
    }

    // Showing table
    private void showTable() {
        Object[][] data = new Object[state.getRows().size()][];
        for (int i = 0; i < data.length; i++) {
            data[i] = state.getRows().get(i);
        }

        String[] columnNames = new String[COLUMN_NAMES.length];
        for (int i = 0; i < columnNames.length; i++) {
            columnNames[i] = COLUMN_NAMES[i];
            if (COLUMN_KEYS[i].equals(state.getSortColumn())) {
                if (state.isAscending()) {
                    columnNames[i] += SORTED_ASCENDING;
                } else {
                    columnNames[i] += SORTED_DESCENDING;
                }
            }
        }

        table.setModel(new ReadOnlyTableModel(data, columnNames));
    }

    private void showExpanded(boolean expanded) {
        body.setVisible(expanded);
        if (expanded) {
            toggleButton.setText(EXPANDED_ARROW);
        } else {
            toggleButton.setText(COLLAPSED_ARROW);
        }
        revalidate();
        repaint();
    }

    // tells controller to reload table
    private void reload(String sortColumn, boolean ascending) {
        controller.onTableOptionsChanged(state.getCourseId(),
                pendingBox.isSelected(), incompleteBox.isSelected(), unweightedBox.isSelected(),
                sortColumn, ascending);
    }

    // Listeners

    // Expanding and collapsing panel
    private class ToggleListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            state.setExpanded(!state.isExpanded());
            showExpanded(state.isExpanded());
        }
    }

    // filter checkbox clicked causes reload
    private class OptionsListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            reload(state.getSortColumn(), state.isAscending());
        }
    }

    // Column header clicked causes rows to be sorted
    private class HeaderClickListener extends MouseAdapter {
        @Override
        public void mouseClicked(MouseEvent e) {
            int column = table.columnAtPoint(e.getPoint());
            if (column < 0) {
                return;
            }

            String clicked = COLUMN_KEYS[column];
            boolean ascending = true;
            if (clicked.equals(state.getSortColumn())) {
                ascending = !state.isAscending();
            }
            reload(clicked, ascending);
        }
    }

    // table uneditable
    private static class ReadOnlyTableModel extends DefaultTableModel {
        ReadOnlyTableModel(Object[][] data, Object[] columnNames) {
            super(data, columnNames);
        }

        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    }

}
