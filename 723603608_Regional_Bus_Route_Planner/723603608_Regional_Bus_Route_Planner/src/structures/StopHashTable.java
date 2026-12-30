package structures;

import model.Stop;
import java.util.Locale;

public class StopHashTable {
    // Separate chaining keeps different names in the same bucket.
    private record Node(String key, Stop stop, Node next) {}
    private final Node[] buckets;
    private int size;

    public StopHashTable(int capacity) {
        if (capacity < 1) throw new IllegalArgumentException("Capacity must be positive");
        buckets = new Node[capacity];
    }

    private String normalize(String name) {
        return name.strip().toLowerCase(Locale.ROOT);
    }

    private int index(String key) {
        int hash = 0;
        for (int i = 0; i < key.length(); i++) {
            hash = (int) ((31L * hash + key.charAt(i)) % buckets.length);
        }
        return hash;
    }

    public void insert(Stop stop) {
        String key = normalize(stop.stopName());
        if (key.isEmpty() || find(key) != null) {
            throw new IllegalArgumentException("Empty or duplicate stop name: " + key);
        }
        int bucket = index(key);
        buckets[bucket] = new Node(key, stop, buckets[bucket]);
        size++;
    }

    public Stop find(String name) {
        String key = normalize(name);
        Node current = buckets[index(key)];
        while (current != null) {
            if (current.key().equals(key)) return current.stop();
            current = current.next();
        }
        return null;
    }

    public int size() { return size; }
}
