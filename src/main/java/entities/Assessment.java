package entities;

/**
 * A named piece of graded work used by the grade calculator. Unlike {@link GradeInfo},
 * which is owned by an {@link Event}, an assessment can be freely edited because it
 * represents a row in the "what-if" table rather than a stored fact.
 */
public class Assessment extends GradeInfo {
    private static final int INFO_COLUMNS = 4;

    private String name;

    /**
     * Creates an assessment.
     *
     * @param name   the display name
     * @param total  maximum mark, strictly positive
     * @param earned mark earned, or {@code null} if unknown
     * @param weight percent of the course grade (0-100)
     */
    public Assessment(String name, Double total, Double earned, Double weight) {
        super(weight, total, earned);
        this.name = name;
    }

    public String getName() {
        return this.name;
    }

    public void setName(String name) {
        this.name = name;
    }

    @Override
    public void setWeight(double newWeight) {
        super.setWeight(newWeight);
    }

    @Override
    public void setTotal(double newTotal) {
        super.setTotal(newTotal);
    }

    @Override
    public void setEarned(Double newEarned) {
        super.setEarned(newEarned);
    }

    /**
     * Returns the earned mark without throwing when it is absent.
     *
     * @return the earned mark, or {@code null} if not marked
     */
    public Double getEarnedOrNull() {
        return isMarked() ? getEarned() : null;
    }

    /**
     * Returns the row shown in the grade table: name, total, earned, weight.
     *
     * @return a four-element array
     */
    public Object[] getInfo() {
        final Object[] info = new Object[INFO_COLUMNS];
        info[0] = this.getName();
        info[1] = this.getTotal();
        info[2] = this.getEarnedOrNull();
        info[INFO_COLUMNS - 1] = this.getWeight();
        return info;
    }
}
