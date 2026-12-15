import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

public class Part1 {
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

    static List<Integer> initial(char c) {
        List<Integer> out = new ArrayList<>();
        if (c == '#') {
            out.add(0);
        } else if (c == '.') {
            for (int m : SHAPE_MASKS) {
                out.add(m);
            }
        } else {
            for (int i = 0; i < SHAPE_CHARS.length; i++) {
                if (SHAPE_CHARS[i] == c) {
                    out.add(SHAPE_MASKS[i]);
                    return out;
                }
            }
            throw new IllegalStateException("bad tile");
        }
        return out;
    }

    static boolean fits(List<List<List<Integer>>> options, int height, int width, int r, int c, int mask) {
        for (int[] step : STEPS) {
            boolean connects = (mask & step[0]) != 0;
            int nr = r + step[1];
            int nc = c + step[2];
            if (nr < 0 || nc < 0 || nr >= height || nc >= width) {
                if (connects) {
                    return false;
                }
                continue;
            }
            boolean any = false;
            for (int other : options.get(nr).get(nc)) {
                if (((other & opposite(step[0])) != 0) == connects) {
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

    public static long solve(String input) {
        List<String> grid = input.lines().toList();
        int height = grid.size();
        int width = grid.get(0).length();

        List<List<List<Integer>>> options = new ArrayList<>();
        for (String row : grid) {
            List<List<Integer>> line = new ArrayList<>();
            for (char c : row.toCharArray()) {
                line.add(initial(c));
            }
            options.add(line);
        }

        boolean changed = true;
        while (changed) {
            changed = false;
            for (int r = 0; r < height; r++) {
                for (int c = 0; c < width; c++) {
                    List<Integer> current = options.get(r).get(c);
                    List<Integer> kept = new ArrayList<>();
                    for (int mask : current) {
                        if (fits(options, height, width, r, c, mask)) {
                            kept.add(mask);
                        }
                    }
                    if (kept.size() != current.size()) {
                        options.get(r).set(c, kept);
                        changed = true;
                    }
                }
            }
        }

        long total = 0;
        for (int r = 0; r < height; r++) {
            for (int c = 0; c < width; c++) {
                if (grid.get(r).charAt(c) != '#' && options.get(r).get(c).size() == 1) {
                    int mask = options.get(r).get(c).get(0);
                    long cost = 0;
                    for (int i = 0; i < SHAPE_MASKS.length; i++) {
                        if (SHAPE_MASKS[i] == mask) {
                            cost = SHAPE_COSTS[i];
                        }
                    }
                    if (cost == 0) {
                        throw new IllegalStateException("no shape");
                    }
                    total += cost * (1 + r + 1000L * c);
                }
            }
        }
        return total;
    }

    public static void main(String[] args) throws IOException {
        String input = new String(Files.readAllBytes(Paths.get("../inputs/day9.txt")));
        long result = solve(input);
        System.out.println(result);
    }
}
