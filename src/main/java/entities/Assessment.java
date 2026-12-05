package entities;

public class Assessment extends GradeInfo{
    private String name;
    public Assessment(String name, Double total, Double earned, Double weight) {
        super(weight, total, earned);
        this.name = name;
    }

    public String getName() {return this.name;}

    public void setName(String name) {this.name = name;}

    // Returns a collection of the asssessment name, total points, points earned and weight
    public Object[] getInfo() {
        return new Object[]{this.getName(), this.getTotal(), this.getEarned(), this.getWeight()};
    }
}
