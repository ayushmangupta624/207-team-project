package use_cases.search;

/** A view-ready event autocomplete result. */
public record SearchSuggestion(String eventId, String title, String course, String date, double weight) {
    @Override
    public String toString() {
        return title + " — " + course + " — " + date;
    }
}
