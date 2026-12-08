package app;

import javax.swing.SwingUtilities;
import java.util.List;
import frameworks_and_drivers.data_access.Database;
import frameworks_and_drivers.data_access.SqliteEventDataAccessObject;
import frameworks_and_drivers.data_access.SqliteModifyCalendarDataAccess;
import frameworks_and_drivers.data_access.SqliteCourseDataAccessObject;
import java.io.IOException;
import java.sql.SQLException;
import javax.swing.JOptionPane;
import interface_adapters.modify_calendar.ModifyCalendarController;
import interface_adapters.modify_calendar.ModifyCalendarPresenter;
import interface_adapters.modify_calendar.ModifyCalendarViewModel;
import use_cases.modify_calendar.ModifyCalendarInteractor;
import frameworks_and_drivers.view.ModifyEventView;
import javax.swing.JFrame;
import javax.swing.JButton;
import java.awt.BorderLayout;
import entities.GradeInfo;
import interface_adapters.calendar.CalendarViewModel;
import frameworks_and_drivers.view.CalendarView;

// connect instances of all the classes for a preview of app
public class ModifyEventPreview {

    public static void main(String[] args) {

        // runs the following code on the special thread responsible for handing the GUI
        SwingUtilities.invokeLater(() -> {

            SqliteModifyCalendarDataAccess dao;
            List<String> courseIds;

            try {
                // open database and initialize tables
                Database db = Database.atDefaultLocation();
                db.initSchema();

                // connect to event storage
                dao = new SqliteModifyCalendarDataAccess(new SqliteEventDataAccessObject(db));

                // retrieve courses from database
                SqliteCourseDataAccessObject courseDao = new SqliteCourseDataAccessObject(db);

                // get IDs of existing courses
                courseIds = courseDao.findAll().stream()
                        .map(course -> course.getId())
                        .toList();

            } catch (IOException | SQLException e) {
                // display error if database setup fails
                JOptionPane.showMessageDialog(null, e.getMessage());
                return;
            }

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
            // retrieves events from DAO and display them
            calendarViewModel.setEvents(dao.getAllEvents());
            calendarView.refresh();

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
                    ModifyEventView eventView = new ModifyEventView(frame, controller, viewModel, courseIds);

                    // Fill the popup with the existing event information.
                    eventView.loadEvent(event.getId(), event.getName(), event.getDate(), event.getCourseID(),
                            event.isCompleted(), event.isGraded(), weight, total, earned);

                    // display popup
                    eventView.setVisible(true);

                    // when popup closes, retrieve latest stored events and update calendar
                    calendarViewModel.setEvents(dao.getAllEvents());
                    calendarView.refresh();
                });
            });

            // new events
            JButton addButton = new JButton("Add Event");

            addButton.addActionListener(e -> {

                // create empty event popup
                ModifyEventView eventView = new ModifyEventView(frame, controller, viewModel, courseIds);

                eventView.setVisible(true);

                // refresh calendar after popup closes
                calendarViewModel.setEvents(dao.getAllEvents());
                calendarView.refresh();
            });

            frame.add(addButton, BorderLayout.NORTH); // add event on top
            frame.add(calendarView.getGrid(), BorderLayout.CENTER); // add calendar panel to main window

            frame.setSize(1000, 700);
            frame.setLocationRelativeTo(null); // center on screen
            frame.setVisible(true);
        });
    }
}
