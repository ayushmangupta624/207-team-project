package frameworks_and_drivers.view;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class CalendarCellFactory {

    public static JLabel makeEmpty() {
        return new JLabel();
    }

    public static JLabel makeTitle(String text) {
        JLabel label = new JLabel(text, SwingConstants.CENTER);
        label.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 32));
        return label;
    }

    public static JButton makeButton(String text, Runnable action) {
        JButton button = new JButton(text);
        button.addActionListener(e -> action.run());
        return button;
    }

    public static JButton makeDate(int date, int eventCount, Runnable onAdd, Runnable onRemove) {
        JButton button = new JButton(String.valueOf(date));
        button.setVerticalAlignment(SwingConstants.TOP);
        button.setHorizontalAlignment(SwingConstants.LEFT);

        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (SwingUtilities.isRightMouseButton(e) && eventCount > 3) {
                    onRemove.run();
                }
                else onAdd.run();
            }
        });
        return button;
    }
}