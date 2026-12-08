package use_cases.search.prefix;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

import org.junit.jupiter.api.Test;

class PrefixTreeRandomizedTest {
    @Test
    void bothTreesMatchNaivePrefixScanAndMaintainInvariants() {
        verify(new SimplePrefixTree<>());
        verify(new CompressedPrefixTree<>());
    }

    @Test
    void tenThousandEntriesSupportRankedPrefixQueries() {
        for (Autocompleter<String, String> tree : List.<Autocompleter<String, String>>of(
                new SimplePrefixTree<>(), new CompressedPrefixTree<>())) {
            for (int i = 0; i < 10_000; i++) {
                tree.insert("value" + i, i + 1.0,
                        List.of("common", "branch" + i, "value" + i));
            }
            final var results = tree.autocomplete(List.of("common"), 10);
            assertEquals(10, results.size());
            assertEquals(10_000.0, results.getFirst().weight());
        }
    }

    private static void verify(Autocompleter<String, String> tree) {
        final Map<String, Stored> naive = new HashMap<>();
        final Random random = new Random(207);
        for (int i = 0; i < 400; i++) {
            final String value = "v" + random.nextInt(80);
            final List<String> prefix = naive.containsKey(value) ? naive.get(value).prefix
                    : List.of("p" + random.nextInt(5), "q" + random.nextInt(8), value);
            final double weight = random.nextInt(10) + 1.0;
            tree.insert(value, weight, prefix);
            naive.compute(value, (key, old) -> old == null
                    ? new Stored(prefix, weight) : new Stored(prefix, old.weight + weight));
            final List<String> query = List.of("p" + random.nextInt(5));
            assertEquals(asMap(expected(naive, query)), asMap(tree.autocomplete(query, null)));
            checkInvariants((AbstractPrefixTree<String, String>) tree);
        }
        tree.remove(List.of("p1"));
        naive.entrySet().removeIf(entry -> startsWith(entry.getValue().prefix, List.of("p1")));
        assertEquals(asMap(expected(naive, List.of())), asMap(tree.autocomplete(List.of(), null)));
        checkInvariants((AbstractPrefixTree<String, String>) tree);
    }

    private static List<WeightedValue<String>> expected(Map<String, Stored> values, List<String> prefix) {
        return values.entrySet().stream().filter(entry -> startsWith(entry.getValue().prefix, prefix))
                .map(entry -> new WeightedValue<>(entry.getKey(), entry.getValue().weight))
                .sorted((left, right) -> Double.compare(right.weight(), left.weight())).toList();
    }

    private static Map<String, Double> asMap(List<WeightedValue<String>> values) {
        final Map<String, Double> result = new HashMap<>();
        values.forEach(value -> result.put(value.value(), value.weight()));
        return result;
    }

    private static boolean startsWith(List<String> sequence, List<String> prefix) {
        return sequence.size() >= prefix.size() && sequence.subList(0, prefix.size()).equals(prefix);
    }

    private static void checkInvariants(AbstractPrefixTree<String, String> tree) {
        final var root = tree.rootNode();
        if (root != null) {
            checkNode(root, tree instanceof CompressedPrefixTree<?, ?>);
        }
    }

    private static double checkNode(AbstractPrefixTree.Node<String, String> node, boolean compressed) {
        double sum = 0.0;
        double previousWeight = Double.POSITIVE_INFINITY;
        for (var child : node.children) {
            assertTrue(child.weight <= previousWeight);
            previousWeight = child.weight;
            assertTrue(child.weight > 0.0);
            if (!child.leaf) {
                assertTrue(!child.children.isEmpty());
                if (compressed) {
                    assertTrue(child.children.size() != 1 || child.children.first().leaf);
                }
                sum += checkNode(child, compressed);
            } else {
                sum += child.weight;
            }
        }
        assertEquals(sum, node.weight, 1e-8);
        return sum;
    }

    private record Stored(List<String> prefix, double weight) { }
}
