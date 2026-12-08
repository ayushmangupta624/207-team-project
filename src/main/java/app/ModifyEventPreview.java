package app;

import javax.swing.SwingUtilities;
import java.util.List;

import data_access.InMemoryModifyCalendarDataAccess;
import interface_adapters.modify_calendar.ModifyCalendarController;
import interface_adapters.modify_calendar.ModifyCalendarPresenter;
import interface_adapters.modify_calendar.ModifyCalendarViewModel;
import use_cases.modify_calendar.ModifyCalendarInteractor;
import view.ModifyEventView;
import entities.Event;
import interface_adapter.calendar.CalendarEntry;
import java.time.LocalDate;
import java.util.ArrayList;
import interface_adapter.calendar.CalendarViewModel;
import view.CalendarView;
import javax.swing.JFrame;
import javax.swing.JButton;
import java.awt.BorderLayout;
import entities.GradeInfo;

// connect instances of all the classes for a preview of app
public class ModifyEventPreview {

    public static void main(String[] args) {

        // runs the following code on the special thread responsible for handing the GUI
        SwingUtilities.invokeLater(() -> {

            // temporary storage for events
            InMemoryModifyCalendarDataAccess dao = new InMemoryModifyCalendarDataAccess();

            // create ViewModel to store results
            ModifyCalendarViewModel viewModel = new ModifyCalendarViewModel();

            // connect presenter to ViewModel
            ModifyCalendarPresenter presenter = new ModifyCalendarPresenter(viewModel);

            // connect interactor's access to storage and presenter (which receives outputdata and update viewmodel)
            ModifyCalendarInteractor interactor = new ModifyCalendarInteractor(dao, presenter);

            // connect controller to interactor
            ModifyCalendarController controller = new ModifyCalendarController(interactor);

            // create ViewModel that stores entries
            CalendarViewModel calendarViewModel = new CalendarViewModel();

            // create calendar using ViewModel
            CalendarView calendarView = new CalendarView(calendarViewModel);

            // fill calendar with existing events
            // retrieves events from DAO, convert them to calendar entries, then updates ViewModel
            calendarViewModel.setEvents(getCalendarEntries(dao));

            // create main window
            JFrame frame = new JFrame("QuercusPro");

            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setLayout(new BorderLayout()); // north, south, etc.

            // edit exiting event
            // go from calendar info to full event info
            calendarView.setEventClickListener(eventId -> {
                // find the event in storage (returns Optional<Event>)
                dao.findById(eventId).ifPresent(event -> {

                    // get the event's grade information or null
                    GradeInfo grade = event.getGrade().orElse(null);

                    // get grading values if available
                    Double weight = grade == null ? null : grade.getWeight();
                    Double total = grade == null ? null : grade.getTotal();

                    // get earned grade if applicable
                    Double earned = grade == null || !grade.isMarked()
                            ? null : grade.getEarned();

                    // create popup for editing
                    ModifyEventView eventView = new ModifyEventView(frame, controller, viewModel,
                            List.of("CSC207", "CSC236", "CSC258", "MAT235", "STA237"));

                    // Fill the popup with the existing event information.
                    eventView.loadEvent(event.getId(), event.getName(), event.getDate(), event.getCourseID(),
                            event.isCompleted(), event.isGraded(), weight, total, earned);

                    // display popup
                    eventView.setVisible(true);

                    // when popup closes, retrieve latest stored events and update calendar
                    calendarViewModel.setEvents(getCalendarEntries(dao));
                });
            });

            // new events
            JButton addButton = new JButton("Add Event");

            addButton.addActionListener(e -> {

                // create empty event popup
                ModifyEventView eventView = new ModifyEventView(frame, controller, viewModel,
                        List.of("CSC207", "CSC236", "CSC258", "MAT235", "STA237"));

                eventView.setVisible(true);

                // refresh calendar after popup closes
                calendarViewModel.setEvents(getCalendarEntries(dao));
            });

            frame.add(addButton, BorderLayout.NORTH); // add event on top
            frame.add(calendarView, BorderLayout.CENTER);

            frame.setSize(1000, 700);
            frame.setLocationRelativeTo(null); // center on screen
            frame.setVisible(true);
        });
    }

    // convert the events (all info) into calendar entries to display (only ID, name, date)
    private static List<CalendarEntry> getCalendarEntries(InMemoryModifyCalendarDataAccess dao) {
        List<CalendarEntry> entries = new ArrayList<>();
        // create calendar entry then add to entries list
        for (Event event : dao.getAllEvents()) {
            CalendarEntry entry = new CalendarEntry(event.getId(), event.getName(), LocalDate.parse(event.getDate()));
            entries.add(entry);
        }
        return entries;
    }
}