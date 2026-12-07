package entities;


import java.util.ArrayList;

public class RunningGradeCalc {
    private RunningGradeCalc() {}

    /**
     * Using only events that have an earned grade, calculates the
     * current running grade
     * @param events events all belonging to a single Course
     * @return running grade
     */
    public static Double calculate(ArrayList<Event> events) {
        double totalWeight = 0;  // max weight could've earned
        double earnedWeightSum = 0;  // sum of weight earned

        for (Event e: events) {
            if (!countsTowardsCalc(e)) {
                continue;
            }
            // safe since countsTowardCalc checks
            GradeInfo gradeInfo = e.getGrade().get();
            totalWeight += gradeInfo.getWeight();
            earnedWeightSum += gradeInfo.getWeight() * gradeInfo.getPercent();
        }

        // No marks to be processed
        if (totalWeight == 0) {
            return null;
        }

        return (earnedWeightSum / totalWeight);
    }

    /**
     * If an event contributes to running grade calculation
     * Event needs to be graded, be completed, and have an earned mark
     * @param e Event being checked
     * @return true if it should be included in running grade calculation
     */
    public static boolean countsTowardsCalc(Event e) {
        if (!e.isGraded()) {
            return false;
        }
        // safe because isGraded implies there is
        return (e.getGrade().get().isMarked());
    }


    // TODO: maybe not needed
    /**
     * Return the weight already graded so far
     * @param events list of all events belonging to a course
     * @return weight of all events that have already been marked
     */
    public double maxTotalWeight(ArrayList<Event> events) {
        double total = 0;
        for (Event e: events) {
            if (countsTowardsCalc(e)) {
                total += e.getGrade().get().getWeight();
            }
        }
        return total;
    }

}
