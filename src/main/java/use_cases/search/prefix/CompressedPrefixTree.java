package use_cases.search.prefix;

/** Compressed prefix trie with no internal node that has a single internal child. */
public final class CompressedPrefixTree<V, P> extends AbstractPrefixTree<V, P> {
    @Override
    protected boolean compressed() { return true; }
}
