package use_cases.search.prefix;

/** Configuration selecting an uncompressed or compressed prefix-tree Strategy. */
public record PrefixTreeConfiguration(Mode mode) {
    /** Available storage strategies. */
    public enum Mode { SIMPLE, COMPRESSED }
}
