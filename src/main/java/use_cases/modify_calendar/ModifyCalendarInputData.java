package use_cases.modify_calendar;

// stores information entered by user
public class ModifyCalendarInputData {

    private final String eventId; // null when creating a new event
    private final String name;
    private final String date;
    private final String courseId;
    private final boolean completed;
    private final boolean graded;

    // Double (not double) allows these values to be null
    private final Double weight;
    private final Double total;
    private final Double earned;

    // constructor
    public ModifyCalendarInputData(
            String eventId, String name, String date,
            String courseId, boolean completed, boolean graded,
            Double weight, Double total, Double earned) {

        this.eventId = eventId;
        this.name = name;
        this.date = date;
        this.courseId = courseId;
        this.completed = completed;
        this.graded = graded;
        this.weight = weight;
        this.total = total;
        this.earned = earned;
    }

    // getters
    public String getEventId() { return eventId; }
    public String getName() { return name; }
    public String getDate() { return date; }
    public String getCourseId() { return courseId; }
    public boolean isCompleted() { return completed; }
    public boolean isGraded() { return graded; }
    public Double getWeight() { return weight; }
    public Double getTotal() { return total; }
    public Double getEarned() { return earned; }
}
