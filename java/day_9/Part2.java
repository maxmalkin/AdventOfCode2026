import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

public class Part2 {
    static final char[] SHAPE_CHARS = {'|', '-', 'F', '7', 'L', 'J'};
    static final long[] SHAPE_COSTS = {2, 3, 5, 7, 11, 13};
    static final int[] SHAPE_MASKS = {3, 12, 10, 6, 9, 5};
    static final int[][] STEPS = {{1, -1, 0}, {2, 1, 0}, {4, 0, -1}, {8, 0, 1}};

    static int opposite(int bit) {
        switch (bit) {
            case 1: return 2;
            case 2: return 1;
            case 4: return 8;
            default: return 4;
        }
    }

    static class Board {
        final int height;
        final int width;

        Board(int height, int width) {
            this.height = height;
            this.width = width;
        }

        int neighbor(int index, int dr, int dc) {
            int r = index / width + dr;
            int c = index % width + dc;
            if (r < 0 || c < 0 || r >= height || c >= width) {
                return -1;
            }
            return r * width + c;
        }

        boolean fits(int[] options, int index, int mask) {
            for (int[] step : STEPS) {
                boolean connects = (mask & step[0]) != 0;
                int n = neighbor(index, step[1], step[2]);
                if (n < 0) {
                    if (connects) {
                        return false;
                    }
                    continue;
                }
                boolean any = false;
                for (int other = 0; other < 16; other++) {
                    if (((options[n] >> other) & 1) == 1 && ((other & opposite(step[0])) != 0) == connects) {
                        any = true;
                        break;
                    }
                }
                if (!any) {
                    return false;
                }
            }
            return true;
        }

        boolean propagate(int[] options, List<Integer> queue) {
            while (!queue.isEmpty()) {
                int index = queue.remove(queue.size() - 1);
                int kept = 0;
                for (int mask = 0; mask < 16; mask++) {
                    if (((options[index] >> mask) & 1) != 0 && fits(options, index, mask)) {
                        kept |= 1 << mask;
                    }
                }
                if (kept == 0) {
                    return false;
                }
                if (kept != options[index]) {
                    options[index] = kept;
                    queue.add(index);
                    for (int[] step : STEPS) {
                        int n = neighbor(index, step[1], step[2]);
                        if (n >= 0) {
                            queue.add(n);
                        }
                    }
                }
            }
            return true;
        }

        boolean singleLoop(int[] options) {
            int[] masks = new int[options.length];
            int total = 0;
            int start = -1;
            for (int i = 0; i < options.length; i++) {
                masks[i] = Integer.numberOfTrailingZeros(options[i]);
                if (masks[i] != 0) {
                    total++;
                    if (start < 0) {
                        start = i;
                    }
                }
            }
            if (start < 0) {
                return false;
            }
            int seen = 0;
            int at = start;
            int fromBit = 0;
            while (true) {
                seen++;
                int[] chosen = null;
                for (int[] step : STEPS) {
                    if ((masks[at] & step[0]) != 0 && step[0] != fromBit) {
                        chosen = step;
                        break;
                    }
                }
                if (chosen == null) {
                    throw new IllegalStateException("no exit");
                }
                at = neighbor(at, chosen[1], chosen[2]);
                if (at < 0) {
                    throw new IllegalStateException("off board");
                }
                fromBit = opposite(chosen[0]);
                if (at == start) {
                    return seen == total;
                }
            }
        }

        static int find(int[] parent, int a) {
            while (parent[a] != a) {
                parent[a] = parent[parent[a]];
                a = parent[a];
            }
            return a;
        }

        boolean noEarlyLoop(int[] options) {
            int total = 0;
            for (int o : options) {
                if (o != 1) {
                    total++;
                }
            }
            int[] parent = new int[options.length];
            int[] size = new int[options.length];
            for (int i = 0; i < options.length; i++) {
                parent[i] = i;
                size[i] = 1;
            }
            int[][] forward = {{2, 1, 0}, {8, 0, 1}};
            for (int index = 0; index < options.length; index++) {
                if (Integer.bitCount(options[index]) != 1 || options[index] == 1) {
                    continue;
                }
                int mask = Integer.numberOfTrailingZeros(options[index]);
                for (int[] step : forward) {
                    if ((mask & step[0]) == 0) {
                        continue;
                    }
                    int n = neighbor(index, step[1], step[2]);
                    if (n < 0) {
                        throw new IllegalStateException("off board");
                    }
                    if (Integer.bitCount(options[n]) != 1) {
                        continue;
                    }
                    int a = find(parent, index);
                    int b = find(parent, n);
                    if (a == b) {
                        if (size[a] != total) {
                            return false;
                        }
                    } else {
                        parent[a] = b;
                        size[b] += size[a];
                    }
                }
            }
            return true;
        }

        int[] search(int[] options) {
            int index = -1;
            for (int i = 0; i < options.length; i++) {
                if (Integer.bitCount(options[i]) > 1) {
                    index = i;
                    break;
                }
            }
            if (index < 0) {
                return singleLoop(options) ? options : null;
            }
            for (int mask = 0; mask < 16; mask++) {
                if (((options[index] >> mask) & 1) == 0) {
                    continue;
                }
                int[] trial = options.clone();
                trial[index] = 1 << mask;
                List<Integer> queue = new ArrayList<>();
                queue.add(index);
                for (int[] step : STEPS) {
                    int n = neighbor(index, step[1], step[2]);
                    if (n >= 0) {
                        queue.add(n);
                    }
                }
                if (propagate(trial, queue) && noEarlyLoop(trial)) {
                    int[] found = search(trial);
                    if (found != null) {
                        return found;
                    }
                }
            }
            return null;
        }
    }

    public static long solve(String input) {
        List<String> grid = input.lines().toList();
        Board board = new Board(grid.size(), grid.get(0).length());

        int[] options = new int[board.height * board.width];
        int i = 0;
        for (String row : grid) {
            for (char c : row.toCharArray()) {
                if (c == '#') {
                    options[i] = 1;
                } else if (c == '.') {
                    for (int m : SHAPE_MASKS) {
                        options[i] |= 1 << m;
                    }
                } else {
                    int shape = new String(SHAPE_CHARS).indexOf(c);
                    if (shape < 0) {
                        throw new IllegalStateException("bad tile");
                    }
                    options[i] = 1 << SHAPE_MASKS[shape];
                }
                i++;
            }
        }

        List<Integer> all = new ArrayList<>();
        for (int k = 0; k < options.length; k++) {
            all.add(k);
        }
        if (!board.propagate(options, all)) {
            throw new IllegalStateException("contradiction");
        }
        int[] solved = board.search(options);
        if (solved == null) {
            throw new IllegalStateException("no loop");
        }

        long total = 0;
        for (int index = 0; index < solved.length; index++) {
            int mask = Integer.numberOfTrailingZeros(solved[index]);
            if (mask != 0) {
                long cost = 0;
                for (int k = 0; k < SHAPE_MASKS.length; k++) {
                    if (SHAPE_MASKS[k] == mask) {
                        cost = SHAPE_COSTS[k];
                    }
                }
                if (cost == 0) {
                    throw new IllegalStateException("no shape");
                }
                total += cost * (1 + (long) (index / board.width) + 1000L * (index % board.width));
            }
        }
        return total;
    }

    public static void main(String[] args) throws Exception {
        String input = new String(Files.readAllBytes(Paths.get("../inputs/day9.txt")));
        long[] result = new long[1];
        Throwable[] failure = new Throwable[1];
        Thread worker = new Thread(null, () -> {
            try {
                result[0] = solve(input);
            } catch (Throwable t) {
                failure[0] = t;
            }
        }, "solver", 1L << 30);
        worker.start();
        worker.join();
        if (failure[0] != null) {
            throw new RuntimeException(failure[0]);
        }
        System.out.println(result[0]);
    }
}
