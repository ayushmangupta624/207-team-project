package frameworks_and_drivers.view;

import javax.swing.*;
import java.awt.*;
import java.time.YearMonth;
import java.time.format.TextStyle;
import java.util.Calendar;
import java.util.Locale;
import entities.Event;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

import interface_adapters.calendar.CalendarViewModel;

import static frameworks_and_drivers.view.CalendarCellFactory.*;

public class CalendarView {
    private final JPanel grid;
    private final CalendarViewModel viewModel;
    private YearMonth month = YearMonth.now();
    private Consumer<String> eventClickListener; // handles what happens when an event is clicked
    private BiConsumer<String, Boolean> completeListener; // (eventId, completed) from the right-click menu

    // create a calendar with a new ViewModel
    public CalendarView() {
        this(new CalendarViewModel());
    }

    // create a calendar with existing ViewModel
    public CalendarView(CalendarViewModel viewModel) {
        grid = new JPanel();
        this.viewModel = viewModel; // use provided view model
        grid.setLayout(new GridLayout(0, 7, 2, 2));
        refresh();
    }

    // set the function that handles event clicks
    public void setEventClickListener(Consumer<String> listener) {
        this.eventClickListener = listener;
    }

    // set the function that marks an event complete / not complete
    public void setCompleteListener(BiConsumer<String, Boolean> listener) {
        this.completeListener = listener;
    }

    public JPanel getGrid() {
        return grid;
    }

    // redraw calendar with updates
    public void refresh() {
        grid.removeAll();
        populateNavigationBar();
        populateTitle(month);
        populateBody(month);
        grid.revalidate();
        grid.repaint();
    }

    private void shiftMonth(int delta) {
        month = month.plusMonths(delta);
        refresh();
    }

    private void populateNavigationBar() {
        for (int i = 0; i < 5; i++) {
            grid.add(makeEmpty());
        }
        grid.add(makeButton("<", () -> shiftMonth(-1)));
        grid.add(makeButton(">", () -> shiftMonth(1)));
    }
    private void populateTitle(YearMonth month) {
        // meow meow small 3 letter month nom
        grid.add(makeTitle(month.getMonth().getDisplayName(TextStyle.SHORT, Locale.ENGLISH)));
        // fiwst twee s emptyyy
        for (int i = 0; i < 5 ; i++) {
            grid.add(makeEmpty());
        }
        grid.add(makeTitle(String.valueOf(month.getYear())));
    }

    private void populateBody(YearMonth month) {

        String[] days = { "Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat"};

        for (String day : days) {
            grid.add(makeTitle(day));
        }

        int daysBeforeSunday = month.atDay(1).getDayOfWeek().getValue() % 7;

        for (int i = 0; i < daysBeforeSunday; i++) {
            grid.add(makeEmpty());
        }
        for (int i = 1; i <= month.lengthOfMonth(); i++) {
            String date = month.atDay(i).toString();
            JPanel cell = new JPanel(new BorderLayout());

            cell.add(makeDate(i,
                    viewModel.eventCount(date),
                    () -> viewModel.addEvent(date),
                    () -> viewModel.removeEvent(date)),
                    BorderLayout.NORTH);

            // arranges events vertically under their date
            JPanel eventPanel = new JPanel();
            eventPanel.setLayout(new BoxLayout(eventPanel, BoxLayout.Y_AXIS));

            // find event belonging the each date
            for (Event event : viewModel.getEvents()) {
                // if date matches
                if (event.getDate().equals(date)) {
                    // each event is a button that can be clicked
                    JButton eventButton = new JButton(
                            event.isCompleted() ? "\u2713 " + event.getName() : event.getName());
                    if (event.isCompleted()) {
                        eventButton.setForeground(Color.GRAY);
                    }
                    eventButton.setComponentPopupMenu(completeMenu(event));
                    // if event clicked, send its ID to listener
                    eventButton.addActionListener(e -> {
                        if (eventClickListener != null) {
                            eventClickListener.accept(event.getId());
                        }
                    });
                    eventPanel.add(eventButton);
                }
            }
            // display events under date
            cell.add(eventPanel, BorderLayout.CENTER);
            // display cell on calendar
            grid.add(cell);
        }
    }

    // right-click menu that toggles whether an event is completed
    private JPopupMenu completeMenu(Event event) {
        boolean done = event.isCompleted();
        JMenuItem toggle = new JMenuItem(done ? "Mark not complete" : "Mark complete");
        toggle.addActionListener(e -> {
            if (completeListener != null) {
                completeListener.accept(event.getId(), !done);
            }
        });
        JPopupMenu menu = new JPopupMenu();
        menu.add(toggle);
        return menu;
    }
}