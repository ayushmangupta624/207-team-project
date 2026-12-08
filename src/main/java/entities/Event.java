package entities;

import java.time.LocalDate;
import java.util.Optional;

public class Event {
    public static final String PERSONAL_COURSE_ID = "ID-Personal";

    private String id;
    private String name;
    private String date;
    private boolean completed;
    private final String courseID;  // null = personal
    private GradeInfo grade;  // null = no grade associated

    public Event(String id, String name, String date, boolean completed,
                 String courseID, GradeInfo grade) {
        // Personal events can't be graded
        if (courseID == null && grade != null) {
            throw new IllegalArgumentException("Personal events can't be graded");
        }

        this.id = id;
        this.name = name;
        this.date = date;
        this.completed = completed;
        this.courseID = courseID;
        this.grade = grade;
    }

    // Getters
    public String getId() { return this.id; }
    public String getName() { return this.name; }
    public String getDate() { return this.date; }
    public LocalDate getLocalDate() {
        return LocalDate.parse(this.getDate());
    }
    public boolean isCompleted() { return this.completed; }
    // Personal is a "Course" ?
    public String getCourseID() {
        if (this.courseID == null || this.courseID.isBlank()) {
            return PERSONAL_COURSE_ID;
        }
        return this.courseID;
    }
    // Graded means it has a weight in a course
    public boolean isGraded() { return this.grade != null; }
    // Checks if it's an event with a grade that has been completed by user,
    //      but earned mark has not yet been received
    public boolean isPendingMark() { return (isGraded() && isCompleted() && !grade.isMarked()); }
    // Returns Optional.grade if it's not null, if null then it's Optional.empty
    public Optional<GradeInfo> getGrade() { return Optional.ofNullable(grade); }

    // Setters
    public void setGradeWeight(double newWeight) {
        requireGraded();
        this.grade.setWeight(newWeight);
    }
    public void setGradeTotal(double newTotal) {
        requireGraded();
        this.grade.setTotal(newTotal);
    }
    public void setGradeEarned(Double newEarned) {
        requireGraded();
        this.grade.setEarned(newEarned);
        // Adding a valid mark (should be valid if got to this point) marks event as completed
        if (newEarned != null) {
            this.completed = true;
        }
    }


    // Methods
    
    private void requireGraded() {
        if (this.grade == null) {
            throw new IllegalStateException("Event is not graded");
        }
    }
  
    /**
     * Control completion of this Event object, true = Completed
     * Marked events cannot be uncompleted
     * @param done boolean if Event object is completed
     */
    public void markCompleted(boolean done) {
        if (grade != null && grade.isMarked()) {
            throw new IllegalArgumentException("Marked events cannot be uncompleted.");
        }
        this.completed = done;
    }


}
