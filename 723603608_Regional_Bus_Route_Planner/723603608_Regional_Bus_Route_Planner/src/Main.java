import algorithms.Dijkstra;
import data.CSVLoader;
import data.NetworkRules;
import model.Road;
import model.Stop;
import structures.Graph;
import structures.StopHashTable;
import java.io.IOException;
import java.nio.file.Path;

public class Main {
    public static void main(String[] args) {
        NetworkRules rules = new NetworkRules(723603608);
        try {
            CSVLoader network = new CSVLoader(Path.of("data"), rules);
            var roads = network.openRoads();
            var closed = network.closedIds();
            Stop[] stops = network.allStops();
            Graph graph = new Graph(stops);
            for (Road road : roads) graph.addRoad(road);

            StopHashTable names = new StopHashTable(101);
            for (Stop stop : stops) names.insert(stop);

            if (args.length == 1 && args[0].equals("--menu")) {
                menu(network, graph, names);
                return;
            }
            System.out.printf("R = %02d | Home: %d - %s%n", rules.r(),
                    network.home().stopId(), network.home().stopName());
            System.out.printf("Stops: %d | Original roads: %d | Open: %d%n",
                    network.stopCount(), roads.size() + closed.size(), roads.size());
            System.out.printf("Closed roads (%d): %s%n", closed.size(), closed);
            System.out.println("Changed travel times (minutes)");
            int congested = 0;
            for (Road road : roads) {
                if (road.timeMinutes() != road.originalMinutes()) {
                    System.out.printf("Road %d: %d -> %d%n", road.roadId(),
                            road.originalMinutes(), road.timeMinutes());
                    congested++;
                }
            }
            System.out.println("Open congested roads: " + congested);

            System.out.printf("%nStage 2: %d stops, %d directed edges, %d indexed names%n",
                    graph.vertexCount(), graph.edgeCount(), names.size());
            String[] request = String.join(" ", args).split("--to", 2);
            String query = request[0].isBlank() ? network.home().stopName() : request[0].strip();
            String target = request.length == 2 ? request[1].strip() : "Colombo";
            String choice = "both";
            if (query.equals("--interactive")) {
                var input = new java.util.Scanner(System.in);
                System.out.print("Start (Enter for home): ");
                query = input.nextLine().strip();
                if (query.isEmpty()) query = network.home().stopName();
                System.out.print("Destination: ");
                target = input.nextLine().strip();
                System.out.print("Cost (time/fare/both): ");
                choice = input.nextLine().strip();
            }
            Stop match = names.find(query);
            if (match == null) {
                System.out.println("Stop not found: " + query);
                return;
            }
            connections(graph, match);
            Stop destination = names.find(target);
            if (destination == null) {
                System.out.println("Stop not found: " + target);
                return;
            }
            System.out.println("\nStage 3: " + match.stopName() + " to " + destination.stopName());
            switch (choice.toLowerCase(java.util.Locale.ROOT)) {
                case "time" -> showRoutes(graph, match, destination, Dijkstra.Metric.TIME);
                case "fare" -> showRoutes(graph, match, destination, Dijkstra.Metric.FARE);
                case "both" -> {
                    showRoutes(graph, match, destination, Dijkstra.Metric.TIME);
                    showRoutes(graph, match, destination, Dijkstra.Metric.FARE);
                }
                default -> System.out.println("Choose time, fare or both.");
            }
        } catch (IOException e) {
            System.err.println("Unable to load network: " + e.getMessage());
            System.exit(1);
        }
    }

    private static void showRoutes(Graph graph, Stop start, Stop end, Dijkstra.Metric metric) {
        Dijkstra paths = new Dijkstra(graph, start.stopId(), metric);
        boolean time = metric == Dijkstra.Metric.TIME;
        printRanking(graph, paths, metric);
        printTrip(paths, graph, start, end, time);
    }

    private static void printRanking(Graph graph, Dijkstra paths, Dijkstra.Metric metric) {
        boolean time = metric == Dijkstra.Metric.TIME;
        String unit = time ? "min" : "Rs";
        int[] sorted = paths.sortedDestinations();
        System.out.printf("%n%d reachable destinations by %s (%s)%n", sorted.length, metric, unit);
        for (int id : sorted) {
            System.out.printf("  %-24s %d%n", graph.stop(id).stopName(), paths.cost(id));
        }
    }

    private static void printTrip(Dijkstra paths, Graph graph, Stop start, Stop end, boolean time) {
        if (!paths.reachable(end.stopId())) {
            System.out.println("No route to " + end.stopName());
            return;
        }
        System.out.print((time ? "Fastest: " : "Cheapest: ") + start.stopName());
        long minutes = 0;
        long fare = 0;
        for (Graph.Edge step : paths.routeTo(end.stopId())) {
            Road road = step.road();
            System.out.printf(" --Bus %s--> %s", road.routeNo(), graph.stop(step.to()).stopName());
            minutes += road.timeMinutes();
            fare += road.fareRs();
        }
        System.out.printf("%nTotal: %d min, Rs. %d%n", minutes, fare);
    }
    private static void connections(Graph graph, Stop match) {
        System.out.printf("Direct connections from %s (ID %d, %s)%n",
                match.stopName(), match.stopId(), match.district());
        for (Graph.Edge edge : graph.neighbors(match.stopId())) {
            Road road = edge.road();
            System.out.printf("  %s | Road %d | Bus %s | %d min | Rs. %d%n",
                    graph.stop(edge.to()).stopName(), road.roadId(), road.routeNo(),
                    road.timeMinutes(), road.fareRs());
        }
    }

    private static String ask(java.util.Scanner input, String prompt) {
        System.out.print(prompt);
        return input.hasNextLine() ? input.nextLine().strip() : null;
    }

    private static void menu(CSVLoader network, Graph graph, StopHashTable names) throws IOException {
        var input = new java.util.Scanner(System.in);
        var home = network.home();
        while (true) {
            System.out.println("""

                    Regional Bus Route Planner
                    1. Network information    2. Closed roads      3. Congested roads
                    4. Search stop            5. Fastest route     6. Cheapest route
                    7. Reachable stops        8. Run benchmark     9. Exit""");
            String option = ask(input, "Choose 1-9: ");
            if (option == null || option.equals("9")) return;
            switch (option) {
                case "1" -> System.out.printf("Home: %s (%d) | Stops: %d | Open roads: %d | Closed: %d%n",
                        home.stopName(), home.stopId(), graph.vertexCount(), graph.edgeCount()/2,
                        network.closedIds().size());
                case "2" -> System.out.println("Closed roads: " + network.closedIds());
                case "3" -> {
                    int count = 0;
                    for (Road road : network.openRoads()) {
                        if (road.originalMinutes() == road.timeMinutes()) continue;
                        System.out.printf("Road %d: %d -> %d min%n", road.roadId(),
                                road.originalMinutes(), road.timeMinutes());
                        count++;
                    }
                    System.out.println("Open congested roads: " + count);
                }
                case "4", "5", "6", "7" -> {
                    String query = ask(input, "Stop name (Enter for " + home.stopName() + "): ");
                    if (query == null) return;
                    Stop start = query.isEmpty() ? home : names.find(query);
                    if (start == null) {
                        System.out.println("Stop not found: " + query);
                        continue;
                    }
                    if (option.equals("4")) {
                        connections(graph, start);
                        continue;
                    }
                    if (option.equals("7")) {
                        String cost = ask(input, "Rank by time or fare: ");
                        if (cost == null) return;
                        if (!cost.equalsIgnoreCase("time") && !cost.equalsIgnoreCase("fare")) {
                            System.out.println("Choose time or fare.");
                            continue;
                        }
                        var metric = cost.equalsIgnoreCase("time") ? Dijkstra.Metric.TIME : Dijkstra.Metric.FARE;
                        printRanking(graph, new Dijkstra(graph, start.stopId(), metric), metric);
                        continue;
                    }
                    String target = ask(input, "Destination: ");
                    if (target == null) return;
                    Stop end = names.find(target);
                    if (end == null) {
                        System.out.println("Stop not found: " + target);
                        continue;
                    }
                    boolean time = option.equals("5");
                    var metric = time ? Dijkstra.Metric.TIME : Dijkstra.Metric.FARE;
                    printTrip(new Dijkstra(graph, start.stopId(), metric), graph, start, end, time);
                }
                case "8" -> {
                    String confirm = ask(input, "Replace benchmark files in results? (yes/no): ");
                    if ("yes".equalsIgnoreCase(confirm)) performance.Benchmark.main(new String[0]);
                }
                default -> System.out.println("Invalid choice. Enter 1 to 9.");
            }
        }
    }
}
