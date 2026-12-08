package use_cases.search.prefix;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeSet;

/** Shared weighted trie behavior; subclasses select whether internal paths are compressed. */
public abstract class AbstractPrefixTree<V, P> implements Autocompleter<V, P> {
    private Node<V, P> root;
    private long nextOrder;

    /** @return whether this implementation merges single internal-child paths */
    protected abstract boolean compressed();

    @Override
    public int size() {
        return count(root);
    }

    @Override
    public void insert(V value, double weight, List<P> prefix) {
        if (value == null || prefix == null || !Double.isFinite(weight) || weight <= 0.0) {
            throw new IllegalArgumentException("Value, prefix, and positive finite weight are required.");
        }
        final List<P> path = List.copyOf(prefix);
        if (root == null) {
            root = node(compressed() ? path : List.of(), false, null, 0.0);
        }
        if (compressed()) {
            final int shared = common(root.prefix, path);
            if (shared < root.prefix.size()) {
                final Node<V, P> oldRoot = root;
                root = node(path.subList(0, shared), false, null, 0.0);
                addChild(root, oldRoot);
            }
            insertCompressed(root, value, weight, path);
        } else {
            insertSimple(root, value, weight, path);
        }
    }

    @Override
    public List<WeightedValue<V>> autocomplete(List<P> prefix, Integer limit) {
        if (prefix == null || (limit != null && limit <= 0)) {
            throw new IllegalArgumentException("Prefix is required and limit must be positive.");
        }
        final Node<V, P> match = find(root, prefix);
        if (match == null) {
            return List.of();
        }
        final List<WeightedValue<V>> values = new ArrayList<>();
        collect(match, values);
        values.sort(Comparator.comparingDouble(WeightedValue<V>::weight).reversed());
        return limit == null || limit >= values.size() ? List.copyOf(values)
                : List.copyOf(values.subList(0, limit));
    }

    @Override
    public void remove(List<P> prefix) {
        if (prefix == null) {
            throw new IllegalArgumentException("Prefix is required.");
        }
        final List<P> path = List.copyOf(prefix);
        if (root == null || path.isEmpty() || startsWith(root.prefix, path)) {
            root = null;
            return;
        }
        if (startsWith(path, root.prefix)) {
            removeBelow(root, path);
            if (root.children.isEmpty()) {
                root = null;
            } else if (compressed()) {
                compressRoot();
            }
        }
    }

    final Node<V, P> rootNode() {
        return root;
    }

    private void insertSimple(Node<V, P> parent, V value, double weight, List<P> path) {
        if (parent.prefix.size() == path.size()) {
            addLeaf(parent, value, weight, path);
            return;
        }
        final List<P> childPrefix = path.subList(0, parent.prefix.size() + 1);
        Node<V, P> child = parent.childByNextToken.getOrDefault(childPrefix.get(childPrefix.size() - 1), List.of())
                .stream().filter(candidate -> !candidate.leaf && candidate.prefix.equals(childPrefix))
                .findFirst().orElse(null);
        if (child == null) {
            child = node(childPrefix, false, null, 0.0);
            addChild(parent, child);
        }
        removeChild(parent, child);
        insertSimple(child, value, weight, path);
        addChild(parent, child);
    }

    private void insertCompressed(Node<V, P> parent, V value, double weight, List<P> path) {
        if (parent.prefix.size() == path.size()) {
            addLeaf(parent, value, weight, path);
            return;
        }
        final P nextToken = path.get(parent.prefix.size());
        Node<V, P> child = parent.childByNextToken.getOrDefault(nextToken, List.of()).stream()
                .filter(candidate -> common(candidate.prefix, path) > parent.prefix.size())
                .findFirst().orElse(null);
        if (child == null) {
            addChild(parent, node(path, true, value, weight));
            return;
        }

        removeChild(parent, child);
        final int shared = common(child.prefix, path);
        if (child.leaf) {
            if (child.prefix.equals(path)) {
                if (child.value.equals(value)) {
                    child.weight += weight;
                    addChild(parent, child);
                } else {
                    addChild(parent, child);
                    addChild(parent, node(path, true, value, weight));
                }
            } else if (shared == child.prefix.size()) {
                final Node<V, P> branch = node(child.prefix, false, null, 0.0);
                addChild(branch, child);
                insertCompressed(branch, value, weight, path);
                addChild(parent, branch);
            } else {
                final Node<V, P> branch = node(path.subList(0, shared), false, null, 0.0);
                addChild(branch, child);
                addChild(branch, node(path, true, value, weight));
                addChild(parent, branch);
            }
        } else if (shared == child.prefix.size()) {
            insertCompressed(child, value, weight, path);
            addChild(parent, child);
        } else if (shared == path.size()) {
            final Node<V, P> branch = node(path, false, null, 0.0);
            addChild(branch, child);
            addChild(branch, node(path, true, value, weight));
            addChild(parent, branch);
        } else {
            final Node<V, P> branch = node(path.subList(0, shared), false, null, 0.0);
            addChild(branch, child);
            addChild(branch, node(path, true, value, weight));
            addChild(parent, branch);
        }
    }

    private void addLeaf(Node<V, P> parent, V value, double weight, List<P> path) {
        for (Node<V, P> child : parent.children) {
            if (child.leaf && child.prefix.equals(path) && child.value.equals(value)) {
                removeChild(parent, child);
                child.weight += weight;
                addChild(parent, child);
                return;
            }
        }
        addChild(parent, node(path, true, value, weight));
    }

    private Node<V, P> find(Node<V, P> node, List<P> prefix) {
        if (node == null) {
            return null;
        }
        if (startsWith(node.prefix, prefix)) {
            return node;
        }
        if (!startsWith(prefix, node.prefix) || node.leaf) {
            return null;
        }
        for (Node<V, P> child : node.children) {
            final Node<V, P> result = find(child, prefix);
            if (result != null) {
                return result;
            }
        }
        return null;
    }

    private void removeBelow(Node<V, P> parent, List<P> prefix) {
        final List<Node<V, P>> children = new ArrayList<>(parent.children);
        for (Node<V, P> child : children) {
            if (startsWith(child.prefix, prefix)) {
                removeChild(parent, child);
            } else if (!child.leaf && startsWith(prefix, child.prefix)) {
                removeChild(parent, child);
                removeBelow(child, prefix);
                if (child.children.isEmpty()) {
                    // The empty branch has already been detached from its parent.
                } else if (compressed() && child.children.size() == 1
                        && !child.children.first().leaf) {
                    final Node<V, P> onlyChild = child.children.first();
                    addChild(parent, onlyChild);
                } else {
                    addChild(parent, child);
                }
            }
        }
    }

    private void compressRoot() {
        while (root.children.size() == 1 && !root.children.first().leaf) {
            root = root.children.first();
        }
    }

    private Node<V, P> node(List<P> prefix, boolean leaf, V value, double weight) {
        return new Node<>(List.copyOf(prefix), leaf, value, weight, nextOrder++);
    }

    private void addChild(Node<V, P> parent, Node<V, P> child) {
        if (!parent.children.add(child)) {
            return;
        }
        parent.weight += child.weight;
        if (child.prefix.size() > parent.prefix.size()) {
            final P token = child.prefix.get(parent.prefix.size());
            parent.childByNextToken.computeIfAbsent(token, ignored -> new ArrayList<>()).add(child);
        }
    }

    private void removeChild(Node<V, P> parent, Node<V, P> child) {
        if (!parent.children.remove(child)) {
            return;
        }
        parent.weight -= child.weight;
        if (child.prefix.size() > parent.prefix.size()) {
            final P token = child.prefix.get(parent.prefix.size());
            final List<Node<V, P>> siblings = parent.childByNextToken.get(token);
            if (siblings != null) {
                siblings.remove(child);
                if (siblings.isEmpty()) {
                    parent.childByNextToken.remove(token);
                }
            }
        }
    }

    private static <V, P> int count(Node<V, P> node) {
        if (node == null) {
            return 0;
        }
        if (node.leaf) {
            return 1;
        }
        return node.children.stream().mapToInt(AbstractPrefixTree::count).sum();
    }

    private static <V, P> void collect(Node<V, P> node, List<WeightedValue<V>> result) {
        if (node.leaf) {
            result.add(new WeightedValue<>(node.value, node.weight));
        } else {
            node.children.forEach(child -> collect(child, result));
        }
    }

    private static <P> int common(List<P> left, List<P> right) {
        int index = 0;
        while (index < left.size() && index < right.size()
                && left.get(index).equals(right.get(index))) {
            index++;
        }
        return index;
    }

    private static <P> boolean startsWith(List<P> sequence, List<P> prefix) {
        return sequence.size() >= prefix.size()
                && sequence.subList(0, prefix.size()).equals(prefix);
    }

    static final class Node<V, P> {
        final List<P> prefix;
        final boolean leaf;
        final V value;
        final long order;
        final TreeSet<Node<V, P>> children;
        final Map<P, List<Node<V, P>>> childByNextToken = new HashMap<>();
        double weight;

        Node(List<P> prefix, boolean leaf, V value, double weight, long order) {
            this.prefix = prefix;
            this.leaf = leaf;
            this.value = value;
            this.weight = weight;
            this.order = order;
            this.children = new TreeSet<>(Comparator
                    .<Node<V, P>>comparingDouble(child -> child.weight).reversed()
                    .thenComparing(child -> child.prefix.toString())
                    .thenComparingLong(child -> child.order));
        }
    }
}
