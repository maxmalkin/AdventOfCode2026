import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class Part1 {
    static List<List<Integer>> buildGrid(String input) {
        Map<Integer, Set<Integer>> links = new HashMap<>();
        for (String raw : input.lines().toList()) {
            String line = raw.trim();
            if (line.isEmpty()) {
                continue;
            }
            int dash = line.indexOf('-');
            int light = Integer.parseInt(line.substring(0, dash));
            for (String part : line.substring(dash + 1).split(",")) {
                int other = Integer.parseInt(part);
                links.computeIfAbsent(light, k -> new HashSet<>()).add(other);
                links.computeIfAbsent(other, k -> new HashSet<>()).add(light);
            }
        }

        int size = (int) Math.round(Math.sqrt(links.size()));
        if (size * size != links.size()) {
            throw new IllegalStateException("not a square grid");
        }

        int corner = -1;
        for (Map.Entry<Integer, Set<Integer>> e : links.entrySet()) {
            if (e.getValue().size() == 2) {
                corner = e.getKey();
                break;
            }
        }
        if (corner < 0) {
            throw new IllegalStateException("no corner");
        }
        Set<Integer> placed = new HashSet<>(List.of(corner));
        List<Integer> top = new ArrayList<>(List.of(corner));
        while (top.size() < size) {
            int here = top.get(top.size() - 1);
            int next = -1;
            for (int n : links.get(here)) {
                if (links.get(n).size() < 4 && !placed.contains(n)) {
                    next = n;
                    break;
                }
            }
            if (next < 0) {
                throw new IllegalStateException("not a grid");
            }
            placed.add(next);
            top.add(next);
        }

        List<List<Integer>> grid = new ArrayList<>();
        grid.add(top);
        for (int i = 1; i < size; i++) {
            List<Integer> row = new ArrayList<>();
            for (int above : grid.get(grid.size() - 1)) {
                int found = -1;
                for (int n : links.get(above)) {
                    if (!placed.contains(n)) {
                        found = n;
                        break;
                    }
                }
                if (found < 0) {
                    throw new IllegalStateException("not a grid");
                }
                row.add(found);
            }
            placed.addAll(row);
            grid.add(row);
        }
        return grid;
    }

    public static int solve(String input) {
        List<List<Integer>> grid = buildGrid(input);
        int size = grid.size();
        return grid.get(size / 2).get(size / 2);
    }

    public static void main(String[] args) throws IOException {
        String input = new String(Files.readAllBytes(Paths.get("../inputs/day6.txt")));
        int result = solve(input);
        System.out.println(result);
    }
}
