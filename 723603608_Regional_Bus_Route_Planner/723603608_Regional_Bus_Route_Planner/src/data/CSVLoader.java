package data;

import model.Road;
import model.Stop;
import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;

public class CSVLoader {
    // Stop IDs in the supplied dataset run from 1 to 50.
    private final Stop[] stops = new Stop[51];
    private final ArrayList<Road> openRoads = new ArrayList<>();
    private final ArrayList<Integer> closedIds = new ArrayList<>();
    private final boolean[] seenRoad = new boolean[101];
    private final NetworkRules rules;

    public CSVLoader(Path directory, NetworkRules rules) throws IOException {
        this.rules = rules;
        read(directory.resolve("stops.csv"), "stop_id,stop_name,district", true);
        for (int id = 1; id < stops.length; id++) {
            if (stops[id] == null) throw new IOException("Missing stop " + id);
        }
        read(directory.resolve("roads.csv"), "road_id,stop_a,stop_b,route_no,time_min,fare_rs", false);
        for (int id = 1; id < seenRoad.length; id++) {
            if (!seenRoad[id]) throw new IOException("Missing road " + id);
        }
    }

    private void read(Path file, String header, boolean loadingStops) throws IOException {
        try (BufferedReader reader = Files.newBufferedReader(file)) {
            if (!header.equals(reader.readLine())) {
                throw new IOException("Unexpected header in " + file);
            }
            int lineNumber = 1;
            String line;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                if (line.isBlank()) continue;
                try {
                    // The supplied CSV files use simple, unquoted fields.
                    String[] fields = line.split(",", -1);
                    if (fields.length != (loadingStops ? 3 : 6)) {
                        throw new IllegalArgumentException("Incorrect field count");
                    }
                    for (int i = 0; i < fields.length; i++) {
                        fields[i] = fields[i].trim();
                        if (fields[i].isEmpty()) throw new IllegalArgumentException("Empty field");
                    }
                    if (loadingStops) addStop(fields);
                    else addRoad(fields);
                } catch (IllegalArgumentException e) {
                    throw new IOException(file + " line " + lineNumber + ": " + e.getMessage(), e);
                }
            }
        }
    }

    private int stopId(String value) {
        int id = Integer.parseInt(value);
        if (id < 1 || id >= stops.length) throw new IllegalArgumentException("Invalid stop " + id);
        return id;
    }

    private void addStop(String[] fields) {
        int id = stopId(fields[0]);
        if (stops[id] != null) throw new IllegalArgumentException("Duplicate stop " + id);
        stops[id] = new Stop(id, fields[1], fields[2]);
    }



    private void addRoad(String[] fields) {
        int id = Integer.parseInt(fields[0]);
        if (id < 1 || id >= seenRoad.length || seenRoad[id]) {
            throw new IllegalArgumentException("Invalid or duplicate road " + id);
        }
        seenRoad[id] = true;
        int a = stopId(fields[1]);
        int b = stopId(fields[2]);
        int minutes = Integer.parseInt(fields[4]);
        int fare = Integer.parseInt(fields[5]);
        if (minutes <= 0 || fare < 0) throw new IllegalArgumentException("Invalid time or fare");

        if (rules.isClosed(id)) {
            closedIds.add(id);
            return;
        }
        openRoads.add(new Road(id, a, b, fields[3], minutes, rules.adjustedTime(id, minutes), fare));
    }

    public Stop[] allStops() {
        Stop[] result = new Stop[stopCount()];
        System.arraycopy(stops, 1, result, 0, result.length);
        return result;
    }

    public Stop home() { return stops[rules.homeId()]; }
    public int stopCount() { return stops.length - 1; }
    public ArrayList<Road> openRoads() { return new ArrayList<>(openRoads); }
    public ArrayList<Integer> closedIds() { return new ArrayList<>(closedIds); }
}


