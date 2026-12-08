package use_cases.search.prefix;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

class PrefixTreeSemanticsTest {
    @Test
    void portsSimpleTreeExamples() {
        final SimplePrefixTree<String, String> tree = new SimplePrefixTree<>();
        assertTreeExamples(tree);
    }

    @Test
    void portsCompressedTreeExamples() {
        final CompressedPrefixTree<String, String> tree = new CompressedPrefixTree<>();
        assertTreeExamples(tree);
        final var root = tree.rootNode();
        assertTrue(root == null || root.children.stream()
                .noneMatch(child -> !child.leaf && child.children.size() == 1
                        && !child.children.first().leaf));
    }

    @Test
    void keepsTiedValuesAndSupportsUnboundedAndOversizedLimits() {
        for (Autocompleter<String, String> tree : List.<Autocompleter<String, String>>of(
                new SimplePrefixTree<>(), new CompressedPrefixTree<>())) {
            tree.insert("alpha", 2.0, List.of("a", "l", "p", "h", "a"));
            tree.insert("alpine", 2.0, List.of("a", "l", "p", "i", "n", "e"));
            final var all = tree.autocomplete(List.of("a", "l"), null);
            assertEquals(2, all.size());
            assertEquals(2.0, all.get(0).weight());
            assertEquals(2.0, all.get(1).weight());
            assertEquals(2, tree.autocomplete(List.of("a", "l"), 99).size());
            assertEquals(1, tree.autocomplete(List.of("a", "l"), 1).size());
        }
    }

    private static void assertTreeExamples(Autocompleter<String, String> tree) {
        tree.insert("cat", 5.0, List.of("c", "a", "t"));
        tree.insert("car", 3.0, List.of("c", "a", "r"));
        tree.insert("dog", 4.0, List.of("d", "o", "g"));
        tree.insert("cat", 1.0, List.of("c", "a", "t"));
        assertEquals(3, tree.size());
        assertEquals(13.0, ((AbstractPrefixTree<String, String>) tree).rootNode().weight);
        assertEquals(List.of(new WeightedValue<>("cat", 6.0), new WeightedValue<>("dog", 4.0),
                new WeightedValue<>("car", 3.0)), tree.autocomplete(List.of(), null));
        assertEquals(List.of(new WeightedValue<>("cat", 6.0), new WeightedValue<>("car", 3.0)),
                tree.autocomplete(List.of("c", "a"), 4));
        assertEquals(List.of(), tree.autocomplete(List.of("c", "a", "t", "x"), null));
        assertEquals(List.of(new WeightedValue<>("cat", 6.0)), tree.autocomplete(List.of(), 1));
        tree.remove(List.of("c", "a", "t"));
        assertEquals(List.of(new WeightedValue<>("dog", 4.0), new WeightedValue<>("car", 3.0)),
                tree.autocomplete(List.of(), null));
        tree.remove(List.of("c"));
        assertEquals(List.of(new WeightedValue<>("dog", 4.0)), tree.autocomplete(List.of(), null));
        tree.remove(List.of("x"));
        assertEquals(4.0, ((AbstractPrefixTree<String, String>) tree).rootNode().weight);
        tree.remove(List.of());
        assertEquals(0, tree.size());
        assertTrue(tree.autocomplete(List.of(), null).isEmpty());
    }
}
