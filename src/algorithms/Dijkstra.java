package algorithms;

import model.Road;
import structures.Graph;
import structures.MinHeap;
import java.util.ArrayList;

public class Dijkstra {
    public enum Metric { TIME, FARE }
    private final long[] distance;
    private final int[] previous;
    private final Road[] incoming;
    private final int source;

    public Dijkstra(Graph graph, int source, Metric metric) {
        graph.stop(source);
        this.source = source;
        int n = graph.vertexCount();
        distance = new long[n + 1];
        previous = new int[n + 1];
        incoming = new Road[n + 1];
        for (int id = 1; id <= n; id++) distance[id] = Long.MAX_VALUE;
        distance[source] = 0;
        MinHeap queue = new MinHeap(n);
        queue.insertOrDecrease(source, 0);

        // Nonnegative weights ensure an extracted stop has its final distance.
        while (!queue.isEmpty()) {
            int u = queue.extractMin();
            for (Graph.Edge edge : graph.neighbors(u)) {
                Road road = edge.road();
                int weight = metric == Metric.TIME ? road.timeMinutes() : road.fareRs();
                if (weight < 0) throw new IllegalArgumentException("Negative road weight");
                int v = edge.to();
                long candidate = distance[u] + weight;
                if (candidate < distance[v]) {
                    distance[v] = candidate;
                    previous[v] = u;
                    incoming[v] = road;
                    queue.insertOrDecrease(v, candidate);
                }
            }
        }
    }

    public long cost(int id) { return distance[id]; }
    public boolean reachable(int id) { return distance[id] != Long.MAX_VALUE; }

    public ArrayList<Graph.Edge> routeTo(int destination) {
        ArrayList<Graph.Edge> route = new ArrayList<>();
        if (!reachable(destination)) return route;
        int length = 0;
        for (int v = destination; v != source; v = previous[v]) length++;
        Graph.Edge[] steps = new Graph.Edge[length];
        for (int v = destination; v != source; v = previous[v]) {
            steps[--length] = new Graph.Edge(v, incoming[v]);
        }
        for (Graph.Edge step : steps) route.add(step);
        return route;
    }

    public int[] sortedDestinations() {
        int count = 0;
        for (int id = 1; id < distance.length; id++) {
            if (id != source && reachable(id)) count++;
        }
        int[] ids = new int[count];
        int i = 0;
        for (int id = 1; id < distance.length; id++) {
            if (id != source && reachable(id)) ids[i++] = id;
        }
        MergeSort.sort(ids, distance);
        return ids;
    }
}
