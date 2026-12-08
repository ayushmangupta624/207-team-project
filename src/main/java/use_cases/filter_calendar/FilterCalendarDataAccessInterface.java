package use_cases.filter_calendar;

import entities.Event;

import java.util.List;

public interface FilterCalendarDataAccessInterface {

    List<Event> getAllEvents();
}
