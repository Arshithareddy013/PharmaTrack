package PharmaTrack;

import java.util.*;

public class BTree<K extends Comparable<K>, V> {
    private static final int T = 3;
    private Node root;

    private static class Node {
        int n;
        Object[] keys;
        Object[] values;
        Node[] children;
        boolean leaf = true;

        Node() {
            keys = new Object[2 * T - 1];
            values = new Object[2 * T - 1];
            children = new Node[2 * T];
        }
    }

    @SuppressWarnings("unchecked")
    private K keyAt(Node x, int i) { return (K) x.keys[i]; }
    @SuppressWarnings("unchecked")
    private V valueAt(Node x, int i) { return (V) x.values[i]; }
    private void setKey(Node x, int i, K k) { x.keys[i] = k; }
    private void setValue(Node x, int i, V v) { x.values[i] = v; }

    public V search(K key) { return search(root, key); }
    private V search(Node x, K key) {
        if (x == null) return null;
        int i = 0;
        while (i < x.n && key.compareTo(keyAt(x, i)) > 0) i++;
        if (i < x.n && key.compareTo(keyAt(x, i)) == 0)
            return valueAt(x, i);
        if (x.leaf) return null;
        return search(x.children[i], key);
    }

    public void insert(K key, V value) {
        if (root == null) {
            root = new Node();
            setKey(root, 0, key);
            setValue(root, 0, value);
            root.n = 1;
            return;
        }
        Node r = root;
        if (r.n == 2 * T - 1) {
            Node s = new Node();
            s.leaf = false;
            s.children[0] = r;
            split(s, 0, r);
            root = s;
            insertNonFull(s, key, value);
        } else {
            insertNonFull(r, key, value);
        }
    }

    private void insertNonFull(Node x, K key, V value) {
        int i = x.n - 1;
        if (x.leaf) {
            while (i >= 0 && key.compareTo(keyAt(x, i)) < 0) {
                setKey(x, i + 1, keyAt(x, i));
                setValue(x, i + 1, valueAt(x, i));
                i--;
            }
            setKey(x, i + 1, key);
            setValue(x, i + 1, value);
            x.n++;
        } else {
            while (i >= 0 && key.compareTo(keyAt(x, i)) < 0) i--;
            i++;
            if (x.children[i].n == 2 * T - 1) {
                split(x, i, x.children[i]);
                if (key.compareTo(keyAt(x, i)) > 0) i++;
            }
            insertNonFull(x.children[i], key, value);
        }
    }

    private void split(Node parent, int i, Node child) {
        Node z = new Node();
        z.leaf = child.leaf;
        z.n = T - 1;
        for (int j = 0; j < T - 1; j++) {
            setKey(z, j, keyAt(child, j + T));
            setValue(z, j, valueAt(child, j + T));
        }
        if (!child.leaf) {
            for (int j = 0; j < T; j++) {
                z.children[j] = child.children[j + T];
            }
        }
        child.n = T - 1;
        for (int j = parent.n; j > i; j--) {
            parent.children[j + 1] = parent.children[j];
        }
        parent.children[i + 1] = z;
        for (int j = parent.n - 1; j >= i; j--) {
            setKey(parent, j + 1, keyAt(parent, j));
            setValue(parent, j + 1, valueAt(parent, j));
        }
        setKey(parent, i, keyAt(child, T - 1));
        setValue(parent, i, valueAt(child, T - 1));
        parent.n++;
    }

    public List<V> getAll() {
        List<V> list = new ArrayList<>();
        collect(root, list);
        return list;
    }
    private void collect(Node x, List<V> list) {
        if (x == null) return;
        for (int i = 0; i < x.n; i++) {
            if (!x.leaf) collect(x.children[i], list);
            list.add(valueAt(x, i));
        }
        if (!x.leaf) collect(x.children[x.n], list);
    }
}