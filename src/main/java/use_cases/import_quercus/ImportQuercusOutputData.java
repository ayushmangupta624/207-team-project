package use_cases.import_quercus;

public class ImportQuercusOutputData {

    private final int courseCount;
    private final int assignmentCount;

    public ImportQuercusOutputData(int courseCount, int assignmentCount) {
        this.courseCount = courseCount;
        this.assignmentCount = assignmentCount;
    }

    public int getCourseCount() {
        return courseCount;
    }

    public int getAssignmentCount() {
        return assignmentCount;
    }
}
