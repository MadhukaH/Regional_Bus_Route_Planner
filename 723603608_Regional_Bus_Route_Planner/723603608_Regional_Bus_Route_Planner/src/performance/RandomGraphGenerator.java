package performance;

import model.Road;
import model.Stop;
import structures.Graph;
import java.util.Random;

public class RandomGraphGenerator {
    public static Graph generate(int n, long seed) {
        if (n < 7) throw new IllegalArgumentException("At least seven stops required");
        Random random = new Random(seed);
        Stop[] stops = new Stop[n];
        for (int i = 0; i < n; i++) stops[i] = new Stop(i + 1, "Stop " + (i + 1), "Test");
        Graph graph = new Graph(stops);

        // Attach each new vertex to an earlier one to guarantee connectivity.
        int roads = 0;
        for (int v = 2; v <= n; v++) {
            add(graph, ++roads, v, random.nextInt(1, v), random);
        }
        // Three undirected roads per vertex on average gives mean degree six.
        while (roads < 3 * n) {
            int a = random.nextInt(1, n + 1);
            int b = random.nextInt(1, n + 1);
            if (a == b || connected(graph, a, b)) continue;
            add(graph, ++roads, a, b, random);
        }
        return graph;
    }

    private static boolean connected(Graph graph, int a, int b) {
        for (Graph.Edge edge : graph.neighbors(a)) {
            if (edge.to() == b) return true;
        }
        return false;
    }

    private static void add(Graph graph, int id, int a, int b, Random random) {
        int time = random.nextInt(1, 121);
        graph.addRoad(new Road(id, a, b, "Test", time, time, random.nextInt(1, 501)));
    }
}
