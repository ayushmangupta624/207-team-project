package use_cases.search.prefix;

/** Factory for the interchangeable prefix-tree implementations. */
public final class PrefixTreeFactory {
    private PrefixTreeFactory() { }

    /** Creates a tree using the selected Strategy. */
    public static <V, P> Autocompleter<V, P> create(PrefixTreeConfiguration configuration) {
        return switch (configuration.mode()) {
            case SIMPLE -> new SimplePrefixTree<>();
            case COMPRESSED -> new CompressedPrefixTree<>();
        };
    }
}
