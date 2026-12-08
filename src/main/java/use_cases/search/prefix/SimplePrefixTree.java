package use_cases.search.prefix;

/** Uncompressed prefix trie. Every non-leaf edge represents one additional prefix token. */
public final class SimplePrefixTree<V, P> extends AbstractPrefixTree<V, P> {
    @Override
    protected boolean compressed() { return false; }
}
