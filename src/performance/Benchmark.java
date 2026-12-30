package performance;

import algorithms.Dijkstra;
import structures.Graph;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;

public class Benchmark {
    private static final int[] SIZES = {100, 1000, 10000, 50000};
    private static final int TRIALS = 10;
    private static final int SEEDS = 3;
    private static volatile Dijkstra result;

    private static long measure(Graph graph) {
        long start = System.nanoTime();
        Dijkstra paths = new Dijkstra(graph, 1, Dijkstra.Metric.TIME);
        long elapsed = System.nanoTime() - start;
        result = paths; // Keep the completed search observable outside the timed region.
        return elapsed;
    }

    public static void main(String[] args) throws IOException {
        Path folder = Files.createDirectories(Path.of("results"));
        StringBuilder raw = new StringBuilder("vertices,roads,directed_edges,seed,trial,elapsed_ns\n");
        StringBuilder summary = new StringBuilder("vertices,roads,directed_edges,runs,mean_ms,reference_ms\n");
        double[] means = new double[SIZES.length];
        double[] reference = new double[SIZES.length];
        System.out.println("Dijkstra by travel time | Java " + System.getProperty("java.version"));
        Graph warmup = RandomGraphGenerator.generate(1000, 42);
        for (int i = 0; i < 300; i++) measure(warmup);

        for (int i = 0; i < SIZES.length; i++) {
            int n = SIZES[i];
            long total = 0;
            for (int s = 0; s < SEEDS; s++) {
                long seed = 723603608L + s;
                Graph graph = RandomGraphGenerator.generate(n, seed);
                if (graph.edgeCount() != 6 * n) throw new IllegalStateException("Wrong edge count");
                for (int w = 0; w < 5; w++) measure(graph);
                for (int v = 1; v <= n; v++) {
                    if (!result.reachable(v)) throw new IllegalStateException("Disconnected graph");
                }
                for (int trial = 1; trial <= TRIALS; trial++) {
                    long ns = measure(graph);
                    total += ns;
                    raw.append(n).append(',').append(3*n).append(',').append(graph.edgeCount())
                       .append(',').append(seed).append(',').append(trial).append(',').append(ns).append('\n');
                }
            }
            means[i] = total / (1_000_000.0 * TRIALS * SEEDS);
            // E = 6V adjacency entries. Scale the growth curve to the first mean.
            reference[i] = means[0] * (7.0*n*Math.log(n)) / (7.0*SIZES[0]*Math.log(SIZES[0]));
            summary.append(String.format(Locale.ROOT, "%d,%d,%d,%d,%.9f,%.9f%n",
                    n, 3*n, 6*n, TRIALS * SEEDS, means[i], reference[i]));
            System.out.printf(Locale.ROOT, "%,6d stops | %,7d roads | mean %.6f ms%n", n, 3*n, means[i]);
        }
        Files.writeString(folder.resolve("trials.csv"), raw);
        Files.writeString(folder.resolve("summary.csv"), summary);
        PerformanceChart.save(folder.resolve("dijkstra.png"), SIZES, means, reference);
        System.out.println("Results saved in " + folder.toAbsolutePath());
    }
}
