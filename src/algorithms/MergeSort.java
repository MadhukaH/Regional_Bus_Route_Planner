package algorithms;

public class MergeSort {
    public static void sort(int[] ids, long[] costs) {
        sort(ids, costs, new int[ids.length], 0, ids.length);
    }

    // Sort the half-open interval [start, end). Equal costs retain input order.
    private static void sort(int[] ids, long[] costs, int[] buffer, int start, int end) {
        if (end - start < 2) return;
        int mid = start + (end - start) / 2;
        sort(ids, costs, buffer, start, mid);
        sort(ids, costs, buffer, mid, end);
        int left = start;
        int right = mid;
        for (int k = start; k < end; k++) {
            if (right == end || (left < mid && costs[ids[left]] <= costs[ids[right]])) {
                buffer[k] = ids[left++];
            } else {
                buffer[k] = ids[right++];
            }
        }
        for (int k = start; k < end; k++) ids[k] = buffer[k];
    }
}
