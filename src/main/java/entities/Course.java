package entities;

public class Course {
    private static final String HEX_COLOUR_PATTERN = "^#[0-9A-Fa-f]{6}$";

    private final String id;
    private String code;      // Course code
    private String name;      // Course name
    private String colourHex; // Colour to appear in calendar

    public Course(String id, String code, String name, String colourHex) {
        validateColourHex(colourHex);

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

    public String getId() {
        return this.id;
    }

    public String getCode() {
        return this.code;
    }

    public String getName() {
        return this.name;
    }

    public String getColourHex() {
        return this.colourHex;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setColourHex(String colourHex) {
        validateColourHex(colourHex);
        this.colourHex = colourHex;
    }

    @Override
    public String toString() {
        return this.name;
    }

    private static void validateColourHex(String colourHex) {
        if (colourHex == null || !colourHex.matches(HEX_COLOUR_PATTERN)) {
            throw new IllegalArgumentException("Colour should be in Hexcode");
        }
    }
}