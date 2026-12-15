import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;

public class Part2 {
    static final int[][] MOVES = {{-1, 0}, {1, 0}, {0, -1}, {0, 1}};
    static final int FAR = Integer.MAX_VALUE;

    static class Room {
        int[][] trans = new int[4][];
        int[][][] before = new int[4][][];
        int start;
        int shelter;
    }

    record Node(int f, int steps, String state) {}

    record Table(int i, int j, int width, int[] dist) {}

    static int find(List<int[]> cells, List<String> grid, char tile) {
        int found = -1;
        int count = 0;
        for (int i = 0; i < cells.size(); i++) {
            if (grid.get(cells.get(i)[0]).charAt(cells.get(i)[1]) == tile) {
                found = i;
                count++;
            }
        }
        if (count != 1) {
            throw new IllegalStateException("room needs one robot and one shelter");
        }
        return found;
    }

    static List<Room> rooms(List<String> grid) {
        int height = grid.size();
        int width = grid.get(0).length();
        int[][] owner = new int[height][width];
        for (int[] row : owner) {
            Arrays.fill(row, -1);
        }
        int[][] local = new int[height][width];
        List<Room> result = new ArrayList<>();
        for (int r = 0; r < height; r++) {
            for (int c = 0; c < width; c++) {
                if (grid.get(r).charAt(c) == '#' || owner[r][c] != -1) {
                    continue;
                }
                int id = result.size();
                List<int[]> cells = new ArrayList<>();
                cells.add(new int[] {r, c});
                owner[r][c] = id;
                ArrayDeque<int[]> queue = new ArrayDeque<>();
                queue.add(new int[] {r, c});
                while (!queue.isEmpty()) {
                    int[] cur = queue.poll();
                    for (int[] m : MOVES) {
                        int na = cur[0] + m[0];
                        int nb = cur[1] + m[1];
                        if (grid.get(na).charAt(nb) != '#' && owner[na][nb] == -1) {
                            owner[na][nb] = id;
                            queue.add(new int[] {na, nb});
                            cells.add(new int[] {na, nb});
                        }
                    }
                }
                for (int i = 0; i < cells.size(); i++) {
                    local[cells.get(i)[0]][cells.get(i)[1]] = i;
                }
                Room room = new Room();
                for (int d = 0; d < 4; d++) {
                    room.trans[d] = new int[cells.size()];
                    List<List<Integer>> before = new ArrayList<>();
                    for (int i = 0; i < cells.size(); i++) {
                        before.add(new ArrayList<>());
                    }
                    for (int i = 0; i < cells.size(); i++) {
                        int na = cells.get(i)[0] + MOVES[d][0];
                        int nb = cells.get(i)[1] + MOVES[d][1];
                        int to = grid.get(na).charAt(nb) == '#' ? i : local[na][nb];
                        room.trans[d][i] = to;
                        before.get(to).add(i);
                    }
                    room.before[d] = new int[cells.size()][];
                    for (int i = 0; i < cells.size(); i++) {
                        room.before[d][i] = before.get(i).stream().mapToInt(Integer::intValue).toArray();
                    }
                }
                room.start = find(cells, grid, '@');
                room.shelter = find(cells, grid, 'S');
                result.add(room);
            }
        }
        return result;
    }

    static int[] pairDistances(Room x, Room y) {
        int width = y.trans[0].length;
        int[] dist = new int[x.trans[0].length * width];
        Arrays.fill(dist, FAR);
        dist[x.shelter * width + y.shelter] = 0;
        ArrayDeque<int[]> queue = new ArrayDeque<>();
        queue.add(new int[] {x.shelter, y.shelter});
        while (!queue.isEmpty()) {
            int[] cur = queue.poll();
            int here = dist[cur[0] * width + cur[1]];
            for (int d = 0; d < 4; d++) {
                for (int pa : x.before[d][cur[0]]) {
                    for (int pb : y.before[d][cur[1]]) {
                        if (dist[pa * width + pb] == FAR) {
                            dist[pa * width + pb] = here + 1;
                            queue.add(new int[] {pa, pb});
                        }
                    }
                }
            }
        }
        return dist;
    }

    static int estimate(List<Table> tables, String state) {
        int max = 0;
        for (Table t : tables) {
            max = Math.max(max, t.dist()[state.charAt(t.i()) * t.width() + state.charAt(t.j())]);
        }
        return max;
    }

    static long regionCost(String region) {
        List<String> grid = region.lines().toList();
        List<Room> rooms = rooms(grid);
        int count = rooms.size();

        List<Table> tables = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            for (int j = i + 1; j < count; j++) {
                tables.add(new Table(i, j, rooms.get(j).trans[0].length, pairDistances(rooms.get(i), rooms.get(j))));
            }
        }

        char[] startChars = new char[count];
        char[] goalChars = new char[count];
        for (int i = 0; i < count; i++) {
            startChars[i] = (char) rooms.get(i).start;
            goalChars[i] = (char) rooms.get(i).shelter;
        }
        String start = new String(startChars);
        String goal = new String(goalChars);
        Map<String, Integer> best = new HashMap<>();
        best.put(start, 0);
        PriorityQueue<Node> heap = new PriorityQueue<>((a, b) -> {
            if (a.f() != b.f()) {
                return Integer.compare(a.f(), b.f());
            }
            if (a.steps() != b.steps()) {
                return Integer.compare(a.steps(), b.steps());
            }
            return a.state().compareTo(b.state());
        });
        heap.add(new Node(estimate(tables, start), 0, start));
        while (!heap.isEmpty()) {
            Node node = heap.poll();
            String state = node.state();
            int steps = node.steps();
            if (state.equals(goal)) {
                return steps;
            }
            if (best.get(state) < steps) {
                continue;
            }
            for (int d = 0; d < 4; d++) {
                char[] nextChars = new char[count];
                for (int i = 0; i < count; i++) {
                    nextChars[i] = (char) rooms.get(i).trans[d][state.charAt(i)];
                }
                String next = new String(nextChars);
                int left = estimate(tables, next);
                if (left == FAR) {
                    continue;
                }
                Integer known = best.get(next);
                if (known == null || steps + 1 < known) {
                    best.put(next, steps + 1);
                    heap.add(new Node(steps + 1 + left, steps + 1, next));
                }
            }
        }
        throw new IllegalStateException("no way to shelter");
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
