import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class Part2 {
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

    static final int[][] ANCHORS = {{1, 47, 30}, {2, 29, 59}, {3, 56, 35}};
    static final int TARGET = 2026;

    static int[] turn(int[] at, boolean swap, int flipX, int flipY) {
        int a = swap ? at[1] : at[0];
        int b = swap ? at[0] : at[1];
        return new int[] {a * flipX, b * flipY};
    }

    static int[] place(Map<Integer, int[]> at, int light, boolean swap, int flipX, int flipY, int dx, int dy) {
        int[] t = turn(at.get(light), swap, flipX, flipY);
        return new int[] {t[0] + dx, t[1] + dy};
    }

    public static String solve(String input) {
        Map<Integer, int[]> at = new HashMap<>();
        List<List<Integer>> grid = buildGrid(input);
        for (int row = 0; row < grid.size(); row++) {
            for (int col = 0; col < grid.get(row).size(); col++) {
                at.put(grid.get(row).get(col), new int[] {col, row});
            }
        }

        for (boolean swap : new boolean[] {false, true}) {
            for (int flipX : new int[] {1, -1}) {
                for (int flipY : new int[] {1, -1}) {
                    int[] t = turn(at.get(ANCHORS[0][0]), swap, flipX, flipY);
                    int dx = ANCHORS[0][1] - t[0];
                    int dy = ANCHORS[0][2] - t[1];
                    boolean fits = true;
                    for (int[] anchor : ANCHORS) {
                        int[] p = place(at, anchor[0], swap, flipX, flipY, dx, dy);
                        if (p[0] != anchor[1] || p[1] != anchor[2]) {
                            fits = false;
                        }
                    }
                    if (fits) {
                        int[] p = place(at, TARGET, swap, flipX, flipY, dx, dy);
                        return p[0] + "," + p[1];
                    }
                }
            }
        }
        throw new IllegalStateException("no orientation fits");
    }

    public static void main(String[] args) throws IOException {
        String input = new String(Files.readAllBytes(Paths.get("../inputs/day6.txt")));
        String result = solve(input);
        System.out.println(result);
    }
}
