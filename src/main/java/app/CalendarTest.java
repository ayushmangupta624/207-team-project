package app;

import frameworks_and_drivers.view.CalendarView;

import javax.swing.*;
import java.awt.*;

public class CalendarTest {
    static void main(String[] args) {
        JFrame frame = new JFrame("Calendar");
        frame.add(new CalendarView().getGrid(), BorderLayout.CENTER);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.pack();
        frame.setVisible(true);
    }
}