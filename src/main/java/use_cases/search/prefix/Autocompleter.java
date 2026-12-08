package use_cases.search.prefix;

import java.util.List;

/** Weighted prefix index contract shared by simple and compressed strategies. */
public interface Autocompleter<V, P> {
    /** @return number of values stored */
    int size();

    /** Adds a positive weight to a value associated with its prefix sequence. */
    void insert(V value, double weight, List<P> prefix);

    /** Returns matching values ordered by non-increasing weight. */
    List<WeightedValue<V>> autocomplete(List<P> prefix, Integer limit);

    /** Removes all values whose prefix sequence starts with the supplied prefix. */
    void remove(List<P> prefix);
}
