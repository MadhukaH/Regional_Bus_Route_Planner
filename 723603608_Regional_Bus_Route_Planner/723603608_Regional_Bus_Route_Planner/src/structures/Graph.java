package structures;

import model.Road;
import model.Stop;
import java.util.ArrayList;

public class Graph {
    // Both directions share the same road, including its time, fare and bus number.
    public record Edge(int to, Road road) {}

    private final Stop[] stops;
    private final ArrayList<ArrayList<Edge>> adjacency = new ArrayList<>();
    private int edgeCount;

    public Graph(Stop[] vertices) {
        stops = new Stop[vertices.length + 1];
        for (int i = 0; i < stops.length; i++) {
            adjacency.add(new ArrayList<>());
        }
        for (Stop stop : vertices) {
            int id = stop.stopId();
            if (id < 1 || id >= stops.length || stops[id] != null) {
                throw new IllegalArgumentException("Invalid or duplicate stop " + id);
            }
            stops[id] = stop;
        }
    }

    public Stop stop(int id) {
        if (id < 1 || id >= stops.length) throw new IllegalArgumentException("Unknown stop " + id);
        return stops[id];
    }

    public void addRoad(Road road) {
        int a = road.stopA();
        int b = road.stopB();
        // Validate both endpoints before modifying either list.
        stop(a);
        stop(b);
        adjacency.get(a).add(new Edge(b, road));
        adjacency.get(b).add(new Edge(a, road));
        edgeCount += 2;
    }

    public ArrayList<Edge> neighbors(int id) {
        stop(id);
        return new ArrayList<>(adjacency.get(id));
    }

    public int edgeCount() { return edgeCount; }
    public int vertexCount() { return stops.length - 1; }
}
