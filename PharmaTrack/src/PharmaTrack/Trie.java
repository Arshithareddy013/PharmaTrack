package PharmaTrack;

import java.util.*;

public class Trie {
    private static class Node {
        Map<Character, Node> children = new HashMap<>();
        Set<String> productIds = new HashSet<>();
        boolean isEnd;
    }
    private final Node root = new Node();

    public void insert(String word, String productId) {
        Node cur = root;
        for (char c : word.toLowerCase().toCharArray()) {
            cur = cur.children.computeIfAbsent(c, k -> new Node());
        }
        cur.isEnd = true;
        cur.productIds.add(productId);
    }

    public List<String> searchPrefix(String prefix) {
        Node cur = root;
        for (char c : prefix.toLowerCase().toCharArray()) {
            cur = cur.children.get(c);
            if (cur == null) return Collections.emptyList();
        }
        return collectIds(cur);
    }

    private List<String> collectIds(Node node) {
        List<String> ids = new ArrayList<>(node.productIds);
        for (Node child : node.children.values()) {
            ids.addAll(collectIds(child));
        }
        return ids;
    }
}