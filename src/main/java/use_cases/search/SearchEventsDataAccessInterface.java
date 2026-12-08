package use_cases.search;

import use_cases.load_calendar.LoadCalendarDataAccessInterface;

/** Read-only event and course data needed to build the autocomplete index. */
public interface SearchEventsDataAccessInterface extends LoadCalendarDataAccessInterface { }
