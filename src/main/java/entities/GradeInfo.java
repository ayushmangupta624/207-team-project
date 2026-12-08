package entities;

/**
 * Grade details for a graded {@link Event}: its weight in the course, the maximum mark,
 * and (once marked) the mark earned.
 */
public class GradeInfo {
    /** Largest allowed weight, in percent. */
    public static final double MAX_WEIGHT = 100.0;
    private static final double PERCENT = 100.0;

    private double weight;
    private double total;
    private Double earned;

    /**
     * Creates grade information.
     *
     * @param weight percent of the course grade (0-100)
     * @param total  maximum mark, strictly positive
     * @param earned mark earned, or {@code null} if not marked yet
     * @throws IllegalArgumentException if any value is out of range
     */
    public GradeInfo(Double weight, Double total, Double earned) {
        validateWeight(weight);
        validateTotal(total);
        validateEarned(earned);

        this.weight = weight;
        this.total = total;
        this.earned = earned;
    }

    public double getWeight() {
        return this.weight;
    }

    public double getTotal() {
        return this.total;
    }

    /**
     * Returns the mark earned.
     *
     * @return the earned mark
     * Returns null when the event has not been marked yet.
     */
    public Double getEarned() {
        return this.earned;
    }

    public boolean isMarked() {
        return this.earned != null;
    }

    void setWeight(double newWeight) {
        validateWeight(newWeight);
        this.weight = newWeight;
    }

    void setTotal(double newTotal) {
        validateTotal(newTotal);
        this.total = newTotal;
    }

    void setEarned(Double newEarned) {
        validateEarned(newEarned);
        this.earned = newEarned;
    }

    /**
     * Returns the earned mark as a percentage of the total.
     *
     * @return percentage in the range 0-100 (or more for bonus marks)
     * @throws IllegalArgumentException if the event has not been marked yet
     */
    public double getPercent() {
        if (this.earned == null) {
            throw new IllegalArgumentException("No earned mark");
        }
        return this.earned / this.total * PERCENT;
    }

    private static void validateWeight(Double value) {
        if (value == null || !Double.isFinite(value) || value < 0 || value > MAX_WEIGHT) {
            throw new IllegalArgumentException("Weight must be a value from 0 - 100");
        }
    }

    private static void validateTotal(Double value) {
        if (value == null || !Double.isFinite(value) || value <= 0) {
            throw new IllegalArgumentException("Total mark must be positive");
        }
    }

    private static void validateEarned(Double value) {
        if (value != null && (!Double.isFinite(value) || value < 0)) {
            throw new IllegalArgumentException("Earned mark must be positive");
        }
    }
}
