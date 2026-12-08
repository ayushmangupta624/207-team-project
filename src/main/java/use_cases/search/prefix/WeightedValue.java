package use_cases.search.prefix;

/** A value and its accumulated autocomplete weight. */
public record WeightedValue<V>(V value, double weight) { }
