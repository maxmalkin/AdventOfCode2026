import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class Part2 {
    record Pt(int r, int c) {}

    public static long solve(String input) {
        Set<Pt> trees = new HashSet<>();
        List<String> lines = input.lines().toList();
        for (int r = 0; r < lines.size(); r++) {
            for (int c = 0; c < lines.get(r).length(); c++) {
                if (lines.get(r).charAt(c) == '#') {
                    trees.add(new Pt(r, c));
                }
            }
        }

        long sides = 0;
        for (Pt a : trees) {
            for (Pt b : trees) {
                int dr = b.r() - a.r();
                int dc = b.c() - a.c();
                if ((dr != 0 || dc != 0)
                        && trees.contains(new Pt(a.r() + dc, a.c() - dr))
                        && trees.contains(new Pt(b.r() + dc, b.c() - dr))) {
                    sides++;
                }
            }
        }
        return sides / 4;
    }

    public static void main(String[] args) throws IOException {
        String input = new String(Files.readAllBytes(Paths.get("../inputs/day3.txt")));
        long result = solve(input);
        System.out.println(result);
    }
}
