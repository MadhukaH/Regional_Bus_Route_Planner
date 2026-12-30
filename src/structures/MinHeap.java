package structures;

public class MinHeap {
    // One-based heap. Position zero means the stop is absent.
    private final int[] heap;
    private final int[] position;
    private final long[] key;
    private int size;

    public MinHeap(int capacity) {
        heap = new int[capacity + 1];
        position = new int[capacity + 1];
        key = new long[capacity + 1];
    }

    public boolean isEmpty() { return size == 0; }

    private void swap(int a, int b) {
        int temp = heap[a];
        heap[a] = heap[b];
        heap[b] = temp;
        position[heap[a]] = a;
        position[heap[b]] = b;
    }

    public void insertOrDecrease(int id, long cost) {
        if (id < 1 || id >= position.length) throw new IllegalArgumentException("Invalid stop ID");
        int i = position[id];
        if (i == 0) {
            i = ++size;
            heap[i] = id;
            position[id] = i;
        } else if (cost >= key[id]) {
            return;
        }
        key[id] = cost;
        while (i > 1 && key[heap[i]] < key[heap[i / 2]]) {
            swap(i, i / 2);
            i /= 2;
        }
    }

    public int extractMin() {
        if (isEmpty()) throw new IllegalStateException("Empty heap");
        int min = heap[1];
        swap(1, size);
        position[min] = 0;
        size--;
        int i = 1;
        while (2 * i <= size) {
            int child = 2 * i;
            if (child < size && key[heap[child + 1]] < key[heap[child]]) child++;
            if (key[heap[i]] <= key[heap[child]]) break;
            swap(i, child);
            i = child;
        }
        return min;
    }
}
