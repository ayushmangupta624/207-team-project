package entities;

public class Course {
    private String id;
    private String code;  // Course code
    private String name;  // Course name
    private String colourHex;  // Colour to appear in calendar

    public Course(String id, String code, String name, String colourHex) {
        if (colourHex == null || colourHex.matches("^#[0-9A-Fa-f]{6}$")) {
            throw new IllegalArgumentException("Colour should be in Hexcode (#RRGGBB)");
        }

        this.id = id;
        this.code = code;
        this.name = name;
        this.colourHex = colourHex;
    }
    public String getId() {return this.id;}
    public String getCode() {return this.code;}
    public String getName() {return this.name;}
    public String getColourHex() {return this.colourHex;}
    public void setId(String id) {this.id = id;}
    public void setCode(String code) {this.code = code;}
    public void setName(String name) {this.name = name;}
    public void setColourHex(String colourHex) {this.colourHex = colourHex;}
    public String toString() {return this.name;}

}
