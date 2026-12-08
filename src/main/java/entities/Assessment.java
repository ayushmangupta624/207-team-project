package entities;

public class Assessment extends GradeInfo{
    private String name;
    public Assessment(String name, Double total, Double earned, Double weight) {
        super(weight, total, earned);
        this.name = name;
    }

    public String getName() {return this.name;}

    public void setName(String name) {this.name = name;}

    public void setWeight(double newWeight) {
        if (newWeight < 0 || newWeight > 100) {
            throw new IllegalArgumentException("Weight must be a value from 0 - 100");
        }
        super.setWeight(newWeight);
    }
    public void setTotal(double newTotal) {
        if (newTotal <= 0 ) {
            throw new IllegalArgumentException("total mark must be positive");
        }
        super.setTotal(newTotal);
    }
    public void setEarned(Double newEarned) {
        if (newEarned != null && newEarned < 0) {
            throw new IllegalArgumentException("Earned mark must be positive");
        }
        super.setEarned(newEarned);
    }

    // Returns a collection of the asssessment name, total points, points earned and weight
    public Object[] getInfo() {
        return new Object[]{this.getName(), this.getTotal(), this.getEarned(), this.getWeight()};
    }
}
