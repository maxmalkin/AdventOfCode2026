import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;

public class Part1 {
    static boolean tree(List<String> grid, int r, int c) {
        return r < grid.size() && c < grid.get(r).length() && grid.get(r).charAt(c) == '#';
    }

    public static long solve(String input) {
        List<String> grid = input.lines().toList();

        long squares = 0;
        for (int top = 0; top < grid.size(); top++) {
            for (int left = 0; left < grid.get(top).length(); left++) {
                if (!tree(grid, top, left)) {
                    continue;
                }
                for (int right = left + 1; right < grid.get(top).length(); right++) {
                    int bottom = top + (right - left);
                    if (tree(grid, top, right) && tree(grid, bottom, left) && tree(grid, bottom, right)) {
                        squares++;
                    }
                }
            }
        }
        return squares;
    }

    public static void main(String[] args) throws IOException {
        String input = new String(Files.readAllBytes(Paths.get("../inputs/day3.txt")));
        long result = solve(input);
        System.out.println(result);
    }
}
