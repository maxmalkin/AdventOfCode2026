import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class Part1 {
    static final long INF = Long.MAX_VALUE;

    static long regionCost(String region) {
        List<String> grid = region.lines().toList();
        List<int[]> robots = new ArrayList<>();
        List<int[]> shelters = new ArrayList<>();
        for (int r = 0; r < grid.size(); r++) {
            for (int c = 0; c < grid.get(r).length(); c++) {
                char tile = grid.get(r).charAt(c);
                if (tile == '@') {
                    robots.add(new int[] {r, c});
                } else if (tile == 'S') {
                    shelters.add(new int[] {r, c});
                }
            }
        }

        List<long[]> costs = new ArrayList<>();
        for (int[] start : robots) {
            long[][] dist = new long[grid.size()][grid.get(0).length()];
            for (long[] row : dist) {
                Arrays.fill(row, INF);
            }
            dist[start[0]][start[1]] = 0;
            ArrayDeque<int[]> queue = new ArrayDeque<>();
            queue.add(start);
            while (!queue.isEmpty()) {
                int[] cur = queue.poll();
                int r = cur[0];
                int c = cur[1];
                int[][] around = {{r - 1, c}, {r + 1, c}, {r, c - 1}, {r, c + 1}};
                for (int[] n : around) {
                    if (grid.get(n[0]).charAt(n[1]) != '#' && dist[n[0]][n[1]] == INF) {
                        dist[n[0]][n[1]] = dist[r][c] + 1;
                        queue.add(n);
                    }
                }
            }
            long[] row = new long[shelters.size()];
            for (int s = 0; s < row.length; s++) {
                row[s] = dist[shelters.get(s)[0]][shelters.get(s)[1]];
            }
            costs.add(row);
        }

        long[] best = new long[1 << shelters.size()];
        Arrays.fill(best, INF);
        best[0] = 0;
        for (int mask = 0; mask < best.length; mask++) {
            if (best[mask] == INF) {
                continue;
            }
            int robot = Integer.bitCount(mask);
            if (robot == robots.size()) {
                continue;
            }
            long[] row = costs.get(robot);
            for (int s = 0; s < row.length; s++) {
                if (((mask >> s) & 1) == 0 && row[s] != INF) {
                    int next = mask | (1 << s);
                    best[next] = Math.min(best[next], best[mask] + row[s]);
                }
            }
        }

        long answer = INF;
        for (int mask = 0; mask < best.length; mask++) {
            if (Integer.bitCount(mask) == robots.size()) {
                answer = Math.min(answer, best[mask]);
            }
        }
        if (answer == INF) {
            throw new IllegalStateException("no assignment");
        }
        return answer;
    }

    public static long solve(String input) {
        long product = 1;
        for (String region : input.split("\n\n")) {
            if (!region.trim().isEmpty()) {
                product *= regionCost(region);
            }
        }
        return product;
    }

    public static void main(String[] args) throws IOException {
        String input = new String(Files.readAllBytes(Paths.get("../inputs/day10.txt")));
        long result = solve(input);
        System.out.println(result);
    }
}
