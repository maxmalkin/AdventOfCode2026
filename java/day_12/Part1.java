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

public class Part1 {
    static final int EXPANSIONS = 8;
    static final long INF = Long.MAX_VALUE;

    record Port(int side, long idx) {}

    record Link(Port from, Port to, long w) {}

    record Key(int r, int c, int side, long idx) {}

    record Room(List<String> template, List<String> mundane) {}

    static Map<Character, Room> parse(String input) {
        Map<Character, Room> rooms = new HashMap<>();
        List<String> lines = input.lines().toList();
        int i = 0;
        while (i < lines.size()) {
            if (lines.get(i).startsWith("Room \"")) {
                char name = lines.get(i).charAt("Room \"".length());
                i += 2;
                List<String> template = new ArrayList<>();
                while (!lines.get(i).isEmpty()) {
                    template.add(lines.get(i));
                    i++;
                }
                i++;
                List<String> mundane = new ArrayList<>();
                while (i < lines.size() && !lines.get(i).isEmpty()) {
                    mundane.add(lines.get(i));
                    i++;
                }
                rooms.put(name, new Room(template, mundane));
            } else {
                i++;
            }
        }
        return rooms;
    }

    static int[][] doors(List<String> mundane) {
        int last = mundane.size() - 1;
        int left = -1;
        int right = -1;
        for (int i = 0; i < mundane.size(); i++) {
            if (left < 0 && mundane.get(i).charAt(0) == '.') {
                left = i;
            }
            if (right < 0 && mundane.get(i).charAt(last) == '.') {
                right = i;
            }
        }
        int top = mundane.get(0).indexOf('.');
        int bottom = mundane.get(last).indexOf('.');
        if (left < 0 || right < 0 || top < 0 || bottom < 0) {
            throw new IllegalStateException("missing door");
        }
        return new int[][] {{left, 0}, {right, last}, {0, top}, {last, bottom}};
    }

    static long along(int side, int[] door) {
        return side < 2 ? door[0] : door[1];
    }

    static List<Link> baseSummary(List<String> mundane) {
        int size = mundane.size();
        int[][] doors = doors(mundane);
        List<Link> summary = new ArrayList<>();
        for (int a = 0; a < doors.length; a++) {
            int[] start = doors[a];
            long[][] dist = new long[size][size];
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
                int[][] candidates = {{r - 1, c}, {r + 1, c}, {r, c - 1}, {r, c + 1}};
                for (int[] n : candidates) {
                    if (n[0] >= 0 && n[0] < size && n[1] >= 0 && n[1] < size
                            && mundane.get(n[0]).charAt(n[1]) == '.' && dist[n[0]][n[1]] == INF) {
                        dist[n[0]][n[1]] = dist[r][c] + 1;
                        queue.add(n);
                    }
                }
            }
            for (int b = 0; b < doors.length; b++) {
                int[] end = doors[b];
                if (a != b && dist[end[0]][end[1]] != INF) {
                    summary.add(new Link(new Port(a, along(a, start)), new Port(b, along(b, end)), dist[end[0]][end[1]]));
                }
            }
        }
        return summary;
    }

    static int idOf(Map<Key, Integer> ids, List<List<long[]>> edges, Key key) {
        Integer found = ids.get(key);
        if (found != null) {
            return found;
        }
        edges.add(new ArrayList<>());
        ids.put(key, edges.size() - 1);
        return edges.size() - 1;
    }

    static List<Link> compose(List<String> template, Map<Character, List<Link>> children, long size) {
        int n = template.size();
        Map<Key, Integer> ids = new HashMap<>();
        List<List<long[]>> edges = new ArrayList<>();

        for (int r = 0; r < n; r++) {
            for (int c = 0; c < n; c++) {
                for (Link link : children.get(template.get(r).charAt(c))) {
                    int from = idOf(ids, edges, new Key(r, c, link.from().side(), link.from().idx()));
                    int to = idOf(ids, edges, new Key(r, c, link.to().side(), link.to().idx()));
                    edges.get(from).add(new long[] {to, link.w()});
                }
            }
        }

        List<Key> keys = new ArrayList<>(ids.keySet());
        for (Key k : keys) {
            Key neighbor = null;
            if (k.side() == 1 && k.c() + 1 < n) {
                neighbor = new Key(k.r(), k.c() + 1, 0, k.idx());
            } else if (k.side() == 3 && k.r() + 1 < n) {
                neighbor = new Key(k.r() + 1, k.c(), 2, k.idx());
            }
            if (neighbor != null && ids.containsKey(neighbor)) {
                int other = ids.get(neighbor);
                int here = ids.get(k);
                edges.get(here).add(new long[] {other, 1});
                edges.get(other).add(new long[] {here, 1});
            }
        }

        List<Integer> boundaryNodes = new ArrayList<>();
        List<Port> boundaryPorts = new ArrayList<>();
        for (Key k : keys) {
            long port = -1;
            if (k.side() == 0 && k.c() == 0) {
                port = k.r() * size + k.idx();
            } else if (k.side() == 1 && k.c() == n - 1) {
                port = k.r() * size + k.idx();
            } else if (k.side() == 2 && k.r() == 0) {
                port = k.c() * size + k.idx();
            } else if (k.side() == 3 && k.r() == n - 1) {
                port = k.c() * size + k.idx();
            }
            if (port >= 0) {
                boundaryNodes.add(ids.get(k));
                boundaryPorts.add(new Port(k.side(), port));
            }
        }

        List<Link> summary = new ArrayList<>();
        for (int s = 0; s < boundaryNodes.size(); s++) {
            long[] dist = new long[edges.size()];
            Arrays.fill(dist, INF);
            int source = boundaryNodes.get(s);
            dist[source] = 0;
            PriorityQueue<long[]> heap = new PriorityQueue<>((x, y) -> Long.compare(x[0], y[0]));
            heap.add(new long[] {0, source});
            while (!heap.isEmpty()) {
                long[] top = heap.poll();
                long d = top[0];
                int node = (int) top[1];
                if (d > dist[node]) {
                    continue;
                }
                for (long[] e : edges.get(node)) {
                    int next = (int) e[0];
                    if (d + e[1] < dist[next]) {
                        dist[next] = d + e[1];
                        heap.add(new long[] {d + e[1], next});
                    }
                }
            }
            for (int t = 0; t < boundaryNodes.size(); t++) {
                if (!boundaryPorts.get(t).equals(boundaryPorts.get(s)) && dist[boundaryNodes.get(t)] != INF) {
                    summary.add(new Link(boundaryPorts.get(s), boundaryPorts.get(t), dist[boundaryNodes.get(t)]));
                }
            }
        }
        return summary;
    }

    public static long solve(String input) {
        Map<Character, Room> rooms = parse(input);
        Map<Character, List<Link>> summaries = new HashMap<>();
        for (Map.Entry<Character, Room> e : rooms.entrySet()) {
            summaries.put(e.getKey(), baseSummary(e.getValue().mundane()));
        }
        long size = rooms.get('T').mundane().size();
        for (int i = 0; i <= EXPANSIONS; i++) {
            Map<Character, List<Link>> next = new HashMap<>();
            for (Map.Entry<Character, Room> e : rooms.entrySet()) {
                next.put(e.getKey(), compose(e.getValue().template(), summaries, size));
            }
            summaries = next;
            size *= rooms.get('T').template().size();
        }
        long best = INF;
        for (Link link : summaries.get('T')) {
            if (link.from().side() == 0 && link.to().side() == 1) {
                best = Math.min(best, link.w());
            }
        }
        if (best == INF) {
            throw new IllegalStateException("no route");
        }
        return best;
    }

    public static void main(String[] args) throws IOException {
        String input = new String(Files.readAllBytes(Paths.get("../inputs/day12.txt")));
        long result = solve(input);
        System.out.println(result);
    }
}
