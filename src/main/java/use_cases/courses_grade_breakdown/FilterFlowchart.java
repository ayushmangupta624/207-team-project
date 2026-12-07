package use_cases.courses_grade_breakdown;

import entities.Event;

public class FilterFlowchart {
    private FilterFlowchart() {}

    // Returns true if Event e should appear given the FilterOptions filteroptions
    public static boolean isShown(Event e, FilterOptions filterOptions) {
        if (!e.isGraded()) {
            return filterOptions.isShowUngraded();  // no associated grade / unweighted
        }
        if (!e.isCompleted()) {
            return filterOptions.isShowIncomplete();    // event has a weight, but user hasn't completed
        }
        if (!e.isPendingMark()) {
            return filterOptions.isShowPendingMark();   // has weight, user completed, mark not entered
        }
        return true;
    }

}
