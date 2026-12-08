package entities;

/**
 * A course the student is enrolled in. Courses own academic {@link Event}s and have a
 * colour so they can be told apart on the calendar.
 */
public class Course {
    /** Colour used when a course has not been given one. */
    public static final String DEFAULT_COLOUR = "#0000FF";
    private static final String HEX_COLOUR_PATTERN = "^#[0-9A-Fa-f]{6}$";

    private final String id;
    private String code;
    private String name;
    private String colourHex;

    /**
     * Creates a course.
     *
     * @param id        unique identifier (the Quercus course id when imported)
     * @param code      short code such as {@code CSC207H1}
     * @param name      full course title
     * @param colourHex colour in {@code #RRGGBB} form
     * @throws IllegalArgumentException if the colour is not a hex colour
     */
    public Course(String id, String code, String name, String colourHex) {
        validateColourHex(colourHex);

        this.id = id;
        this.code = code;
        this.name = name;
        this.colourHex = colourHex;
    }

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
        return this.code + " - " + this.name;
    }

    private static void validateColourHex(String colourHex) {
        if (colourHex == null || !colourHex.matches(HEX_COLOUR_PATTERN)) {
            throw new IllegalArgumentException("Colour should be in Hexcode");
        }
    }
}
