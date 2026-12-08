package interface_adapters.calendar;

/**
 * A course as the view needs it: plain strings, no entity methods.
 *
 * @param id        course id (or {@code "ID-Personal"} for the personal pseudo-course)
 * @param code      short code shown in chips and drop-downs
 * @param name      full title shown in tooltips
 * @param colourHex colour in {@code #RRGGBB} form
 */
public record CourseDisplay(String id, String code, String name, String colourHex) {

    @Override
    public String toString() {
        return code;
    }
}
