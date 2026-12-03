package entities;

public class Assessment extends GradeInfo{
    private String name;
    public Assessment(String name, Double weight, Double total, Double earned) {
        super(weight, total, earned);
        this.name = name;
    }

    public String getName() {return this.name;}

    public void setName(String name) {this.name = name;}
}
