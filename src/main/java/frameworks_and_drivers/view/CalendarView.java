package frameworks_and_drivers.view;

import java.awt.GridLayout;
import java.time.YearMonth;
import java.time.format.TextStyle;
import java.util.Locale;
import java.util.function.Consumer;

import javax.swing.JButton;
import javax.swing.JPanel;

import interface_adapters.calendar.CalendarViewModel;
import interface_adapters.calendar.CalendarViewModelListener;
import interface_adapters.calendar.EventDisplay;

import static frameworks_and_drivers.view.CalendarCellFactory.makeButton;
import static frameworks_and_drivers.view.CalendarCellFactory.makeDate;
import static frameworks_and_drivers.view.CalendarCellFactory.makeEmpty;
import static frameworks_and_drivers.view.CalendarCellFactory.makeTitle;

public class CalendarView implements CalendarViewModelListener {
    private final JPanel grid;
    private final CalendarViewModel viewModel;
    private YearMonth month = YearMonth.now();
    private Consumer<String> eventClickListener;

    public void setEventClickListener(Consumer<String> listener) {
        this.eventClickListener = listener;
        refresh();
    }

    private Consumer<String> addAction;
    private Consumer<String> removeAction;
    private Runnable importAction = () -> { };
    private Runnable searchAction = () -> { };

    public CalendarView() {
        this(new CalendarViewModel());
    }

    public CalendarView(CalendarViewModel viewModel) {
        this.grid = new JPanel();
        this.viewModel = viewModel;
        this.addAction = date -> {
            this.viewModel.addEvent(date);
            refresh();
        };
        this.removeAction = date -> {
            this.viewModel.removeEvent(date);
            refresh();
        };
        this.viewModel.addListener(this);

        grid.setLayout(new GridLayout(0, 7, 2, 2));
        refresh();
    }

    /** Connects cell gestures to use cases owned by the workspace. */
    public void setDateActions(Consumer<String> addAction, Consumer<String> removeAction) {
        this.addAction = addAction;
        this.removeAction = removeAction;
    }

    /** Connects the syllabus import navigation button to its use case. */
    public void setImportAction(Runnable importAction) {
        this.importAction = importAction;
        refresh();
    }

    /** Connects the calendar navigation button to the workspace search field. */
    public void setSearchAction(Runnable searchAction) {
        this.searchAction = searchAction;
    }

    /** Refreshes the month grid after the shared calendar state changes. */
    public void refreshEvents() {
        refresh();
    }

    @Override
    public void calendarChanged() {
        refresh();
    }

    public JPanel getGrid() {
        return grid;
    }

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
        grid.add(makeButton("Today", () -> {
            month = YearMonth.now();
            refresh();
        }));
        grid.add(makeButton("Search", searchAction));
        grid.add(makeEmpty());
        grid.add(makeEmpty());
        grid.add(makeButton("Import", importAction));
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
            final int count = viewModel.eventCount(date);
            final java.util.List<String> names = viewModel.getState().getEvents().stream()
                    .filter(event -> event.date().equals(date)).limit(3).map(EventDisplay::name).toList();
            final JButton day = makeDate(i, count,
                    () -> addAction.accept(date), () -> removeAction.accept(date));
            final String labels = names.stream().map(CalendarView::escapeHtml)
                    .collect(java.util.stream.Collectors.joining("<br>"));
            day.setText("<html><b>" + i + "</b> (" + count + ")<br>" + labels + "</html>");
            if (!names.isEmpty()) {
                day.setToolTipText(String.join(", ", names));
            }
            if (eventClickListener != null) {
                JPanel cell = new JPanel();
                cell.setLayout(new javax.swing.BoxLayout(
                    cell, javax.swing.BoxLayout.Y_AXIS));
                cell.add(day);
                for (EventDisplay event : viewModel.getState().getEvents()) {
                    if (event.date().equals(date)) {
                        cell.add(makeButton(event.name(),
                            () -> eventClickListener.accept(event.id())));
                    }
                }
                grid.add(cell);
            } else {
                grid.add(day);
            }
        }
    }

    private static String escapeHtml(String text) {
        return text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }
}
